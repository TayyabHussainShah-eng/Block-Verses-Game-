package com.example.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BOARD_SIZE
import com.example.game.DragState
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.PieceShape
import com.example.ui.components.AnimatedNeonBackground
import com.example.ui.components.AnimatedRollingScore
import com.example.ui.components.BoardEffectsCanvas
import com.example.ui.components.CinematicBannerOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.drawGhostCube
import com.example.ui.components.drawGlossy3DCube
import com.example.ui.theme.BoardCellBorder
import com.example.ui.theme.BoardCellEmpty
import com.example.ui.theme.BoardWellsBg
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPure
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    uiState: GameUiState,
    onUpdateBoardMetrics: (Rect, Float) -> Unit,
    onStartDrag: (Int, Float, Float) -> Unit,
    onUpdateDrag: (Float, Float) -> Unit,
    onEndDrag: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (!uiState.isGameOver) {
            onTogglePause()
        }
    }

    val density = LocalDensity.current
    val dragLiftPx = with(density) { 86.dp.toPx() }
    var boardSizePx by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "game_pulse")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "board_pulse",
    )

    // Micro impact shake on line clears
    var shakeOffset by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(uiState.boardShakeToken) {
        if (uiState.boardShakeToken == 0L) return@LaunchedEffect
        val offsets = listOf(-8f, 8f, -6f, 5f, -3f, 2f, 0f)
        for (px in offsets) {
            shakeOffset = px
            kotlinx.coroutines.delay(22L)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedNeonBackground(intensity = 0.85f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
        ) {
            // 1. Top Glassmorphic HUD
            GameHudBar(
                uiState = uiState,
                onTogglePause = onTogglePause,
                onToggleSound = onToggleSound,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Central 8x8 3D Neon Game Board
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val boardSide = minOf(maxWidth, maxHeight).coerceAtMost(460.dp)
                val boardShape = RoundedCornerShape(22.dp)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(boardSide)
                        .offset { IntOffset(shakeOffset.roundToInt(), 0) }
                        .shadow(
                            elevation = 24.dp,
                            shape = boardShape,
                            ambientColor = ElectricBlue.copy(alpha = 0.55f),
                            spotColor = NeonPurple.copy(alpha = 0.55f),
                        )
                        .clip(boardShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xF00B1028), BoardWellsBg),
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    CyberCyan.copy(alpha = 0.7f),
                                    ElectricBlue.copy(alpha = 0.5f),
                                    NeonPurple.copy(alpha = 0.7f),
                                )
                            ),
                            shape = boardShape,
                        )
                        .padding(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                boardSizePx = bounds.width
                                onUpdateBoardMetrics(bounds, dragLiftPx)
                            },
                    ) {
                        NeonGameBoardCanvas(
                            uiState = uiState,
                            ambientPulse = ambientPulse,
                            modifier = Modifier.fillMaxSize(),
                        )

                        BoardEffectsCanvas(
                            shockwaves = uiState.shockwaves,
                            clearBeams = uiState.clearBeams,
                            shatterShards = uiState.shatterShards,
                            scorePopups = uiState.scorePopups,
                            boardSizePx = boardSizePx,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Cinematic COMBO / MEGA BLAST / PERFECT CLEAR Banner
                    CinematicBannerOverlay(
                        banner = uiState.banners.lastOrNull(),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Bottom 3-Slot Piece Dock
            PieceTrayDock(
                trayPieces = uiState.trayPieces,
                activeDragSlot = uiState.dragState?.slotIndex,
                onStartDrag = onStartDrag,
                onUpdateDrag = onUpdateDrag,
                onEndDrag = onEndDrag,
            )
        }

        // 4. Floating Dragged Piece Overlay (tracks finger smoothly above thumb)
        val drag = uiState.dragState
        if (drag != null && boardSizePx > 0f) {
            FloatingDraggedPiece(
                dragState = drag,
                boardCellSizePx = boardSizePx / BOARD_SIZE,
            )
        }
    }
}

@Composable
private fun GameHudBar(
    uiState: GameUiState,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .testTag("pause_button")
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0xB3141B3D))
                        .border(1.dp, CyberCyan.copy(alpha = 0.45f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        tint = TextPure,
                    )
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .testTag("sound_toggle_button")
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0xB3141B3D))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                ) {
                    Icon(
                        imageVector = if (uiState.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(R.string.cd_sound),
                        tint = if (uiState.soundEnabled) CyberCyan else TextMuted,
                    )
                }
            }

            // Center Score Glass Pill
            GlassCard(
                cornerRadius = 18.dp,
                borderColor = if (uiState.isNewBestInRun) SolarGold else CyberCyan.copy(alpha = 0.4f),
                glowColor = if (uiState.isNewBestInRun) SolarGold.copy(alpha = 0.5f) else null,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.score_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                        )
                        AnimatedRollingScore(
                            targetScore = uiState.score,
                            fontSizeSp = 24,
                            color = TextPure,
                            modifier = Modifier.testTag("score_value"),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.best_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarGold,
                            )
                        }
                        AnimatedRollingScore(
                            targetScore = uiState.highScore,
                            fontSizeSp = 19,
                            color = if (uiState.isNewBestInRun) SolarGold else TextPure.copy(alpha = 0.9f),
                            modifier = Modifier.testTag("best_score_value"),
                        )
                    }
                }
            }

            // Right Mode / Combo Status Pill
            if (uiState.selectedMode == GameMode.BLITZ_90) {
                val urgent = uiState.blitzSecondsLeft <= 15
                val timerColor by animateColorAsState(
                    targetValue = if (urgent) DangerRed else HotPink,
                    label = "timer_col",
                )
                GlassCard(
                    cornerRadius = 16.dp,
                    borderColor = timerColor,
                    glowColor = if (urgent) DangerRed.copy(alpha = 0.6f) else null,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = timerColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.time_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = timerColor,
                            )
                        }
                        Text(
                            text = "${uiState.blitzSecondsLeft}s",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPure,
                            modifier = Modifier.testTag("blitz_timer_value"),
                        )
                    }
                }
            } else {
                val comboActive = uiState.comboStreak >= 2
                GlassCard(
                    cornerRadius = 16.dp,
                    borderColor = if (comboActive) HotPink else NeonPurple.copy(alpha = 0.5f),
                    glowColor = if (comboActive) HotPink.copy(alpha = 0.55f) else null,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = if (comboActive) SolarGold else NeonPurple,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = stringResource(R.string.combo_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (comboActive) SolarGold else TextMuted,
                            )
                        }
                        Text(
                            text = "×${uiState.comboStreak.coerceAtLeast(1)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (comboActive) CyberCyan else TextPure,
                            modifier = Modifier.testTag("combo_value"),
                        )
                    }
                }
            }
        }

        // Overdrive Pulse Energy Meter (Arcade Mode) or Combo Streak Bar (Blitz Mode)
        Spacer(modifier = Modifier.height(8.dp))
        val progressTarget = if (uiState.selectedMode == GameMode.ARCADE_PULSE) {
            (uiState.overdrivePercent / 100f).coerceIn(0f, 1f)
        } else {
            (uiState.comboStreak.coerceAtMost(5) / 5f)
        }
        val animatedProgress by animateFloatAsState(
            targetValue = progressTarget,
            animationSpec = tween(320, easing = FastOutSlowInEasing),
            label = "overdrive_bar",
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (uiState.selectedMode == GameMode.ARCADE_PULSE) {
                    stringResource(R.string.overdrive_label)
                } else {
                    stringResource(R.string.combo_label)
                },
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xAA0C112B))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50)),
            ) {
                if (animatedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(ElectricBlue, CyberCyan, HotPink, SolarGold),
                                )
                            ),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (uiState.selectedMode == GameMode.ARCADE_PULSE) {
                    "${uiState.overdrivePercent}%"
                } else {
                    "×${uiState.comboStreak.coerceAtLeast(1)}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = SolarGold,
            )
        }
    }
}

@Composable
private fun NeonGameBoardCanvas(
    uiState: GameUiState,
    ambientPulse: Float,
    modifier: Modifier = Modifier,
) {
    // Frame ticker only while newly placed cells are bouncing (first 260ms after placement)
    var frameNowMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    val hasFreshBounces = remember(uiState.board) {
        val now = SystemClock.uptimeMillis()
        uiState.board.any { row ->
            row.any { cell -> cell != null && (now - cell.placedAtMs) < 300L }
        }
    }
    LaunchedEffect(uiState.board, hasFreshBounces) {
        if (!hasFreshBounces) {
            frameNowMs = SystemClock.uptimeMillis()
            return@LaunchedEffect
        }
        val start = SystemClock.uptimeMillis()
        while (SystemClock.uptimeMillis() - start < 320L) {
            withFrameMillis {
                frameNowMs = SystemClock.uptimeMillis()
            }
        }
    }

    Canvas(modifier = modifier) {
        val cellSize = size.width / BOARD_SIZE
        val drag = uiState.dragState
        val previewRows = drag?.previewClearedRows ?: emptySet()
        val previewCols = drag?.previewClearedCols ?: emptySet()
        val ghostCells = if (drag != null && drag.isValidPlacement && drag.hoverRow != null && drag.hoverCol != null) {
            drag.piece.cells.map { (dr, dc) -> (drag.hoverRow + dr) to (drag.hoverCol + dc) }.toSet()
        } else {
            emptySet()
        }

        // 1. Draw recessed empty wells + 3D placed cubes
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val topLeft = Offset(c * cellSize, r * cellSize)
                val inset = cellSize * 0.06f
                val wellSize = cellSize - inset * 2f
                val corner = wellSize * 0.18f

                // Recessed empty cell
                drawRoundRect(
                    color = BoardCellEmpty.copy(alpha = 0.85f),
                    topLeft = Offset(topLeft.x + inset, topLeft.y + inset),
                    size = Size(wellSize, wellSize),
                    cornerRadius = CornerRadius(corner, corner),
                )
                drawRoundRect(
                    color = BoardCellBorder.copy(alpha = 0.55f),
                    topLeft = Offset(topLeft.x + inset, topLeft.y + inset),
                    size = Size(wellSize, wellSize),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 1.2f),
                )

                val cell = uiState.board[r][c]
                if (cell != null) {
                    val ageMs = (frameNowMs - cell.placedAtMs).coerceAtLeast(0L)
                    val bounceScale = if (ageMs < 240L) {
                        val t = ageMs / 240f
                        1f + 0.18f * sin(t * PI.toFloat()) * (1f - t * 0.4f)
                    } else {
                        1f
                    }
                    val pulse = 0.5f + 0.5f * sin(ambientPulse + (r + c) * 0.35f)
                    val willClear = (r in previewRows) || (c in previewCols)
                    drawGlossy3DCube(
                        topLeft = topLeft,
                        cellSize = cellSize,
                        blockColor = if (willClear && drag != null) drag.piece.color else cell.color,
                        scale = bounceScale,
                        pulseGlow = if (willClear) 1f else pulse,
                        highlightBoost = willClear,
                    )
                }
            }
        }

        // 2. Draw Ghost Placement Preview Cubes
        if (drag != null && ghostCells.isNotEmpty()) {
            val ghostPulse = 0.5f + 0.5f * sin(ambientPulse * 3f)
            for ((r, c) in ghostCells) {
                drawGhostCube(
                    topLeft = Offset(c * cellSize, r * cellSize),
                    cellSize = cellSize,
                    blockColor = drag.piece.color,
                    pulse = ghostPulse,
                )
            }
        }

        // 3. Draw Anticipation Beams on rows/cols about to clear
        if (drag != null && (previewRows.isNotEmpty() || previewCols.isNotEmpty())) {
            val glowColor = drag.piece.color.glow
            for (r in previewRows) {
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.28f),
                    topLeft = Offset(0f, r * cellSize),
                    size = Size(size.width, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f),
                    style = Stroke(width = 3f),
                )
            }
            for (c in previewCols) {
                drawRoundRect(
                    color = glowColor.copy(alpha = 0.28f),
                    topLeft = Offset(c * cellSize, 0f),
                    size = Size(cellSize, size.height),
                    cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f),
                    style = Stroke(width = 3f),
                )
            }
        }
    }
}

@Composable
private fun PieceTrayDock(
    trayPieces: List<PieceShape?>,
    activeDragSlot: Int?,
    onStartDrag: (Int, Float, Float) -> Unit,
    onUpdateDrag: (Float, Float) -> Unit,
    onEndDrag: () -> Unit,
) {
    GlassCard(
        cornerRadius = 22.dp,
        borderColor = ElectricBlue.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            trayPieces.forEachIndexed { index, piece ->
                PieceTraySlot(
                    slotIndex = index,
                    piece = piece,
                    isBeingDragged = activeDragSlot == index,
                    onStartDrag = onStartDrag,
                    onUpdateDrag = onUpdateDrag,
                    onEndDrag = onEndDrag,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun PieceTraySlot(
    slotIndex: Int,
    piece: PieceShape?,
    isBeingDragged: Boolean,
    onStartDrag: (Int, Float, Float) -> Unit,
    onUpdateDrag: (Float, Float) -> Unit,
    onEndDrag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var slotPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    var currentFingerInRoot by remember { mutableStateOf(Offset.Zero) }

    // Smooth entry bounce when a fresh piece spawns
    val spawnScale by animateFloatAsState(
        targetValue = if (piece != null && !isBeingDragged) 1f else 0.7f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tray_piece_spawn",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("tray_slot_$slotIndex")
            .onGloballyPositioned { coords ->
                slotPositionInRoot = coords.positionInRoot()
            }
            .pointerInput(piece?.instanceId) {
                if (piece == null) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        val rootPos = slotPositionInRoot + localOffset
                        currentFingerInRoot = rootPos
                        onStartDrag(slotIndex, rootPos.x, rootPos.y)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentFingerInRoot += dragAmount
                        onUpdateDrag(currentFingerInRoot.x, currentFingerInRoot.y)
                    },
                    onDragEnd = {
                        onEndDrag()
                    },
                    onDragCancel = {
                        onEndDrag()
                    },
                )
            },
    ) {
        if (piece != null && !isBeingDragged) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val maxCells = maxOf(piece.rows, piece.cols, 3)
                val cellSize = (minOf(size.width, size.height) / maxCells) * 0.92f * spawnScale
                val totalW = piece.cols * cellSize
                val totalH = piece.rows * cellSize
                val startX = (size.width - totalW) * 0.5f
                val startY = (size.height - totalH) * 0.5f

                for ((dr, dc) in piece.cells) {
                    drawGlossy3DCube(
                        topLeft = Offset(startX + dc * cellSize, startY + dr * cellSize),
                        cellSize = cellSize,
                        blockColor = piece.color,
                        pulseGlow = 0.4f,
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingDraggedPiece(
    dragState: DragState,
    boardCellSizePx: Float,
) {
    val scaleUp by animateFloatAsState(
        targetValue = 1.04f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "drag_pickup_scale",
    )
    val piece = dragState.piece
    val cellSize = boardCellSizePx * scaleUp
    val totalW = piece.cols * cellSize
    val totalH = piece.rows * cellSize

    Canvas(modifier = Modifier.fillMaxSize()) {
        val originX = dragState.screenX - totalW * 0.5f
        val originY = dragState.screenY - totalH * 0.5f

        for ((dr, dc) in piece.cells) {
            val tl = Offset(originX + dc * cellSize, originY + dr * cellSize)
            // Elevated shadow beneath lifted floating piece
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(tl.x + 8f, tl.y + 18f),
                size = Size(cellSize * 0.90f, cellSize * 0.90f),
                cornerRadius = CornerRadius(cellSize * 0.2f, cellSize * 0.2f),
            )
            drawGlossy3DCube(
                topLeft = tl,
                cellSize = cellSize,
                blockColor = piece.color,
                pulseGlow = 0.95f,
                highlightBoost = true,
            )
        }
    }
}
