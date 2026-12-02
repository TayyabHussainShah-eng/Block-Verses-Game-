package com.example.game

import android.app.Application
import android.os.SystemClock
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GamePreferencesRepository
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application)
    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var boardBounds: Rect = Rect.Zero
    private var dragLiftPx: Float = 220f
    private var nextFxId = 1L
    private var blitzTimerJob: Job? = null
    private var fxCleanupJob: Job? = null
    private var hapticTrigger: ((HapticType) -> Unit)? = null

    enum class HapticType {
        PICKUP,
        PLACE,
        CLEAR,
        MEGA,
    }

    init {
        viewModelScope.launch {
            repository.statsFlow.collect { stats ->
                soundEngine.enabled = stats.soundEnabled
                _uiState.update { state ->
                    val activeBest = if (state.selectedMode == GameMode.BLITZ_90) {
                        maxOf(stats.blitzHighScore, state.score)
                    } else {
                        maxOf(stats.arcadeHighScore, state.score)
                    }
                    state.copy(
                        arcadeHighScore = stats.arcadeHighScore,
                        blitzHighScore = stats.blitzHighScore,
                        highScore = if (state.currentScreen == ScreenRoute.GAME) {
                            maxOf(activeBest, state.highScore)
                        } else {
                            activeBest
                        },
                        bestComboRecord = stats.bestCombo,
                        totalLinesRecord = stats.totalLinesCleared,
                        gamesPlayed = stats.gamesPlayed,
                        soundEnabled = stats.soundEnabled,
                        hapticsEnabled = stats.hapticsEnabled,
                    )
                }
            }
        }
    }

    fun registerHapticHandler(handler: (HapticType) -> Unit) {
        hapticTrigger = handler
    }

    fun updateBoardMetrics(bounds: Rect, liftPx: Float) {
        boardBounds = bounds
        dragLiftPx = liftPx
    }

    fun selectMode(mode: GameMode) {
        _uiState.update { state ->
            val best = if (mode == GameMode.BLITZ_90) state.blitzHighScore else state.arcadeHighScore
            state.copy(selectedMode = mode, highScore = best)
        }
    }

    fun startGame(mode: GameMode = _uiState.value.selectedMode) {
        val freshBoard = GameEngine.emptyBoard()
        val initialTray = GameEngine.generateTray(freshBoard)
        val initialBest = if (mode == GameMode.BLITZ_90) {
            _uiState.value.blitzHighScore
        } else {
            _uiState.value.arcadeHighScore
        }
        _uiState.update { state ->
            state.copy(
                currentScreen = ScreenRoute.GAME,
                selectedMode = mode,
                board = freshBoard,
                trayPieces = initialTray,
                score = 0,
                highScore = initialBest,
                comboStreak = 0,
                maxComboInRun = 0,
                linesClearedInRun = 0,
                overdrivePercent = 0,
                blitzSecondsLeft = BLITZ_START_SECONDS,
                isNewBestInRun = false,
                isPaused = false,
                isGameOver = false,
                gameOverReasonTimeUp = false,
                dragState = null,
                banners = emptyList(),
                scorePopups = emptyList(),
                shockwaves = emptyList(),
                clearBeams = emptyList(),
                shatterShards = emptyList(),
            )
        }
        startBlitzTimerIfNeeded()
        scheduleFxCleanup()
    }

    fun returnHome() {
        blitzTimerJob?.cancel()
        _uiState.update { state ->
            val best = if (state.selectedMode == GameMode.BLITZ_90) {
                state.blitzHighScore
            } else {
                state.arcadeHighScore
            }
            state.copy(
                currentScreen = ScreenRoute.HOME,
                isPaused = false,
                isGameOver = false,
                dragState = null,
                highScore = best,
            )
        }
    }

    fun togglePause() {
        _uiState.update { state ->
            if (state.isGameOver || state.currentScreen != ScreenRoute.GAME) return@update state
            val nextPaused = !state.isPaused
            state.copy(isPaused = nextPaused, dragState = null)
        }
    }

    fun setShowSettings(show: Boolean) {
        _uiState.update { it.copy(showSettingsModal = show) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundEngine.enabled = next
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        viewModelScope.launch { repository.setHapticsEnabled(next) }
    }

    fun startDrag(slotIndex: Int, fingerScreenX: Float, fingerScreenY: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return
        val piece = state.trayPieces.getOrNull(slotIndex) ?: return
        soundEngine.playPickup()
        triggerHaptic(HapticType.PICKUP)
        updateDragInternal(slotIndex, piece, fingerScreenX, fingerScreenY)
    }

    fun updateDrag(fingerScreenX: Float, fingerScreenY: Float) {
        val state = _uiState.value
        val active = state.dragState ?: return
        if (state.isPaused || state.isGameOver) return
        updateDragInternal(active.slotIndex, active.piece, fingerScreenX, fingerScreenY)
    }

    private fun updateDragInternal(
        slotIndex: Int,
        piece: PieceShape,
        fingerScreenX: Float,
        fingerScreenY: Float,
    ) {
        val state = _uiState.value
        val liftedY = fingerScreenY - dragLiftPx
        var hoverRow: Int? = null
        var hoverCol: Int? = null
        var valid = false
        var previewRows = emptySet<Int>()
        var previewCols = emptySet<Int>()

        if (boardBounds.width > 0f && boardBounds.height > 0f) {
            val cellSize = boardBounds.width / BOARD_SIZE
            val pieceW = piece.cols * cellSize
            val pieceH = piece.rows * cellSize
            val topLeftCellCenterX = fingerScreenX - pieceW / 2f + cellSize / 2f
            val topLeftCellCenterY = liftedY - pieceH / 2f + cellSize / 2f

            val candidateCol = floor((topLeftCellCenterX - boardBounds.left) / cellSize).toInt()
            val candidateRow = floor((topLeftCellCenterY - boardBounds.top) / cellSize).toInt()

            if (candidateRow in -1 until BOARD_SIZE && candidateCol in -1 until BOARD_SIZE) {
                if (GameEngine.canPlacePiece(state.board, piece, candidateRow, candidateCol)) {
                    hoverRow = candidateRow
                    hoverCol = candidateCol
                    valid = true
                    val (rows, cols) = GameEngine.previewLineClears(
                        state.board,
                        piece,
                        candidateRow,
                        candidateCol,
                    )
                    previewRows = rows
                    previewCols = cols
                }
            }
        }

        _uiState.update {
            it.copy(
                dragState = DragState(
                    slotIndex = slotIndex,
                    piece = piece,
                    screenX = fingerScreenX,
                    screenY = liftedY,
                    hoverRow = hoverRow,
                    hoverCol = hoverCol,
                    isValidPlacement = valid,
                    previewClearedRows = previewRows,
                    previewClearedCols = previewCols,
                )
            )
        }
    }

    fun endDrag() {
        val state = _uiState.value
        val drag = state.dragState ?: return
        val row = drag.hoverRow
        val col = drag.hoverCol

        if (!drag.isValidPlacement || row == null || col == null) {
            soundEngine.playInvalid()
            _uiState.update { it.copy(dragState = null) }
            return
        }

        val now = SystemClock.uptimeMillis()
        val outcome = GameEngine.placePiece(
            board = state.board,
            piece = drag.piece,
            anchorRow = row,
            anchorCol = col,
            currentCombo = state.comboStreak,
            currentOverdrive = state.overdrivePercent,
            mode = state.selectedMode,
            nowMs = now,
        )

        val nextTray = state.trayPieces.toMutableList()
        nextTray[drag.slotIndex] = null
        val finalTray = if (nextTray.all { it == null }) {
            GameEngine.generateTray(outcome.updatedBoard)
        } else {
            nextTray.toList()
        }

        val newScore = state.score + outcome.pointsEarned
        val prevBest = if (state.selectedMode == GameMode.BLITZ_90) {
            state.blitzHighScore
        } else {
            state.arcadeHighScore
        }
        val newHighScore = maxOf(state.highScore, newScore)
        val surpassedRecord = newScore > prevBest && prevBest > 0
        val newMaxCombo = maxOf(state.maxComboInRun, outcome.newComboStreak)
        val linesClearedDelta = outcome.clearedRows.size + outcome.clearedCols.size
        val newLinesTotal = state.linesClearedInRun + linesClearedDelta
        val bonusSeconds = if (state.selectedMode == GameMode.BLITZ_90 && linesClearedDelta > 0) {
            linesClearedDelta * 3
        } else {
            0
        }

        val outOfMoves = !GameEngine.hasAnyValidMove(outcome.updatedBoard, finalTray)

        // Build FX events
        val newPopups = state.scorePopups.toMutableList()
        val newBanners = state.banners.toMutableList()
        val newShockwaves = state.shockwaves.toMutableList()
        val newBeams = state.clearBeams.toMutableList()
        val newShards = state.shatterShards.toMutableList()

        val centerNormX = ((col + drag.piece.cols / 2f) / BOARD_SIZE).coerceIn(0.1f, 0.9f)
        val centerNormY = ((row + drag.piece.rows / 2f) / BOARD_SIZE).coerceIn(0.1f, 0.9f)

        if (linesClearedDelta > 0) {
            val popupColor = when {
                outcome.triggeredPerfectClear -> SolarGold
                outcome.triggeredMegaBlast -> HotPink
                outcome.newComboStreak >= 2 -> CyberCyan
                else -> drag.piece.color.glow
            }
            val sub = when {
                outcome.triggeredPerfectClear -> "PERFECT!"
                outcome.triggeredMegaBlast -> "MEGA BLAST!"
                outcome.newComboStreak >= 2 -> "COMBO ×${outcome.newComboStreak}"
                bonusSeconds > 0 -> "+${bonusSeconds}s TIME"
                else -> null
            }
            newPopups.add(
                FloatingScorePopup(
                    id = nextFxId++,
                    text = "+${outcome.pointsEarned}",
                    subText = sub,
                    normX = centerNormX,
                    normY = centerNormY,
                    color = popupColor,
                    createdAtMs = now,
                )
            )

            outcome.clearedRows.forEach { r ->
                newBeams.add(
                    ClearBeamEvent(
                        id = nextFxId++,
                        isRow = true,
                        index = r,
                        color = drag.piece.color.glow,
                        createdAtMs = now,
                    )
                )
            }
            outcome.clearedCols.forEach { c ->
                newBeams.add(
                    ClearBeamEvent(
                        id = nextFxId++,
                        isRow = false,
                        index = c,
                        color = drag.piece.color.glow,
                        createdAtMs = now,
                    )
                )
            }

            newShockwaves.add(
                ShockwaveEvent(
                    id = nextFxId++,
                    normX = centerNormX,
                    normY = centerNormY,
                    color = if (outcome.triggeredMegaBlast) HotPink else drag.piece.color.glow,
                    isMega = outcome.triggeredMegaBlast || outcome.triggeredPerfectClear,
                    createdAtMs = now,
                )
            )

            // Spawn 3D cube shatter shards for cleared cells (cap total shards for 60fps smoothness)
            val shardsPerCell = if (outcome.clearedCells.size > 16) 2 else 4
            for ((cr, cc, cColor) in outcome.clearedCells) {
                val cellX = (cc + 0.5f) / BOARD_SIZE
                val cellY = (cr + 0.5f) / BOARD_SIZE
                repeat(shardsPerCell) {
                    val angle = Random.nextFloat() * (2f * Math.PI.toFloat())
                    val speed = 0.25f + Random.nextFloat() * 0.65f
                    newShards.add(
                        ShatterShard(
                            id = nextFxId++,
                            normX = cellX,
                            normY = cellY,
                            vx = cos(angle) * speed,
                            vy = sin(angle) * speed - 0.18f,
                            sizeDp = 5f + Random.nextFloat() * 7f,
                            color = cColor,
                            rotationSpeed = (Random.nextFloat() - 0.5f) * 520f,
                            createdAtMs = now,
                        )
                    )
                }
            }

            if (outcome.triggeredPerfectClear) {
                newBanners.add(
                    CinematicBanner(
                        id = nextFxId++,
                        title = "PERFECT CLEAR",
                        subtitle = "+${if (state.selectedMode == GameMode.BLITZ_90) 2000 else 1000} PRISM BONUS",
                        style = BannerStyle.PERFECT_CLEAR,
                        createdAtMs = now,
                    )
                )
                soundEngine.playMegaBlast()
                triggerHaptic(HapticType.MEGA)
            } else if (outcome.triggeredMegaBlast) {
                newBanners.add(
                    CinematicBanner(
                        id = nextFxId++,
                        title = "MEGA BLAST",
                        subtitle = if (outcome.newComboStreak >= 2) "OVERDRIVE ×${outcome.newComboStreak}" else "PULSE OVERDRIVE",
                        style = BannerStyle.MEGA_BLAST,
                        createdAtMs = now,
                    )
                )
                soundEngine.playMegaBlast()
                triggerHaptic(HapticType.MEGA)
            } else if (outcome.newComboStreak >= 2 || linesClearedDelta >= 2) {
                val title = if (outcome.newComboStreak >= 2) {
                    "COMBO ×${outcome.newComboStreak}"
                } else {
                    "${linesClearedDelta}× LINE CLEAR"
                }
                newBanners.add(
                    CinematicBanner(
                        id = nextFxId++,
                        title = title,
                        subtitle = "+${outcome.pointsEarned} PTS",
                        style = BannerStyle.COMBO,
                        createdAtMs = now,
                    )
                )
                soundEngine.playLineClear(outcome.newComboStreak)
                triggerHaptic(HapticType.CLEAR)
            } else {
                soundEngine.playLineClear(1)
                triggerHaptic(HapticType.CLEAR)
            }
        } else {
            newPopups.add(
                FloatingScorePopup(
                    id = nextFxId++,
                    text = "+${outcome.pointsEarned}",
                    subText = null,
                    normX = centerNormX,
                    normY = centerNormY,
                    color = drag.piece.color.light,
                    createdAtMs = now,
                )
            )
            soundEngine.playPlace()
            triggerHaptic(HapticType.PLACE)
        }

        if (outOfMoves) {
            soundEngine.playGameOver()
        }

        _uiState.update {
            it.copy(
                board = outcome.updatedBoard,
                trayPieces = finalTray,
                score = newScore,
                highScore = newHighScore,
                comboStreak = outcome.newComboStreak,
                maxComboInRun = newMaxCombo,
                linesClearedInRun = newLinesTotal,
                overdrivePercent = outcome.newOverdrivePercent,
                blitzSecondsLeft = (it.blitzSecondsLeft + bonusSeconds).coerceAtMost(120),
                isNewBestInRun = it.isNewBestInRun || surpassedRecord,
                isGameOver = outOfMoves,
                gameOverReasonTimeUp = false,
                dragState = null,
                banners = newBanners.takeLast(2),
                scorePopups = newPopups.takeLast(8),
                shockwaves = newShockwaves.takeLast(4),
                clearBeams = newBeams.takeLast(8),
                shatterShards = newShards.takeLast(90),
                boardShakeToken = if (linesClearedDelta > 0) now else it.boardShakeToken,
            )
        }

        viewModelScope.launch {
            repository.recordGameProgress(
                isBlitz = state.selectedMode == GameMode.BLITZ_90,
                score = newScore,
                maxCombo = newMaxCombo,
                linesClearedDelta = linesClearedDelta,
                incrementGamesPlayed = outOfMoves,
            )
        }
        scheduleFxCleanup()
    }

    private fun startBlitzTimerIfNeeded() {
        blitzTimerJob?.cancel()
        if (_uiState.value.selectedMode != GameMode.BLITZ_90) return
        blitzTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.currentScreen != ScreenRoute.GAME || current.isGameOver) break
                if (!current.isPaused) {
                    val nextSec = current.blitzSecondsLeft - 1
                    if (nextSec <= 0) {
                        soundEngine.playGameOver()
                        _uiState.update {
                            it.copy(
                                blitzSecondsLeft = 0,
                                isGameOver = true,
                                gameOverReasonTimeUp = true,
                                dragState = null,
                            )
                        }
                        repository.recordGameProgress(
                            isBlitz = true,
                            score = current.score,
                            maxCombo = current.maxComboInRun,
                            linesClearedDelta = 0,
                            incrementGamesPlayed = true,
                        )
                        break
                    } else {
                        _uiState.update { it.copy(blitzSecondsLeft = nextSec) }
                    }
                }
            }
        }
    }

    private fun scheduleFxCleanup() {
        if (fxCleanupJob?.isActive == true) return
        fxCleanupJob = viewModelScope.launch {
            while (true) {
                delay(350L)
                val now = SystemClock.uptimeMillis()
                val current = _uiState.value
                val hasFx = current.banners.isNotEmpty() ||
                    current.scorePopups.isNotEmpty() ||
                    current.shockwaves.isNotEmpty() ||
                    current.clearBeams.isNotEmpty() ||
                    current.shatterShards.isNotEmpty()
                if (!hasFx) break
                _uiState.update { state ->
                    state.copy(
                        banners = state.banners.filter { now - it.createdAtMs < 1500L },
                        scorePopups = state.scorePopups.filter { now - it.createdAtMs < 950L },
                        shockwaves = state.shockwaves.filter { now - it.createdAtMs < 750L },
                        clearBeams = state.clearBeams.filter { now - it.createdAtMs < 550L },
                        shatterShards = state.shatterShards.filter { now - it.createdAtMs < 900L },
                    )
                }
            }
        }
    }

    private fun triggerHaptic(type: HapticType) {
        if (_uiState.value.hapticsEnabled) {
            hapticTrigger?.invoke(type)
        }
    }

    override fun onCleared() {
        super.onCleared()
        blitzTimerJob?.cancel()
        fxCleanupJob?.cancel()
    }
}
