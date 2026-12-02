package com.example.game

import kotlin.random.Random

object PieceLibrary {
    private data class Template(
        val id: String,
        val cells: List<Pair<Int, Int>>,
        val weight: Int,
    )

    private val templates = listOf(
        Template("dot_1", listOf(0 to 0), weight = 3),
        Template("line_h2", listOf(0 to 0, 0 to 1), weight = 6),
        Template("line_v2", listOf(0 to 0, 1 to 0), weight = 6),
        Template("line_h3", listOf(0 to 0, 0 to 1, 0 to 2), weight = 7),
        Template("line_v3", listOf(0 to 0, 1 to 0, 2 to 0), weight = 7),
        Template("line_h4", listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3), weight = 5),
        Template("line_v4", listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0), weight = 5),
        Template("line_h5", listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4), weight = 3),
        Template("line_v5", listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0), weight = 3),
        Template("square_2", listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1), weight = 8),
        Template("square_3", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2, 2 to 0, 2 to 1, 2 to 2), weight = 3),
        Template("corner_tl", listOf(0 to 0, 0 to 1, 1 to 0), weight = 6),
        Template("corner_tr", listOf(0 to 0, 0 to 1, 1 to 1), weight = 6),
        Template("corner_bl", listOf(0 to 0, 1 to 0, 1 to 1), weight = 6),
        Template("corner_br", listOf(0 to 1, 1 to 0, 1 to 1), weight = 6),
        Template("big_l1", listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1), weight = 4),
        Template("big_l2", listOf(0 to 1, 1 to 1, 2 to 0, 2 to 1), weight = 4),
        Template("t_up", listOf(0 to 1, 1 to 0, 1 to 1, 1 to 2), weight = 5),
        Template("t_down", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1), weight = 5),
        Template("s_shape", listOf(0 to 1, 0 to 2, 1 to 0, 1 to 1), weight = 4),
        Template("z_shape", listOf(0 to 0, 0 to 1, 1 to 1, 1 to 2), weight = 4),
    )

    private val totalWeight = templates.sumOf { it.weight }
    private var nextInstanceId = 1L

    fun randomPiece(random: Random = Random.Default, forcedColor: BlockColor? = null): PieceShape {
        var pick = random.nextInt(totalWeight)
        var chosen = templates.first()
        for (template in templates) {
            if (pick < template.weight) {
                chosen = template
                break
            }
            pick -= template.weight
        }
        val rows = (chosen.cells.maxOf { it.first }) + 1
        val cols = (chosen.cells.maxOf { it.second }) + 1
        val color = forcedColor ?: BlockColor.entries[random.nextInt(BlockColor.entries.size)]
        return PieceShape(
            id = chosen.id,
            cells = chosen.cells,
            rows = rows,
            cols = cols,
            color = color,
            instanceId = nextInstanceId++,
        )
    }

    fun allTemplatePieces(random: Random = Random.Default): List<PieceShape> {
        return templates.map { t ->
            val rows = (t.cells.maxOf { it.first }) + 1
            val cols = (t.cells.maxOf { it.second }) + 1
            PieceShape(
                id = t.id,
                cells = t.cells,
                rows = rows,
                cols = cols,
                color = BlockColor.entries[random.nextInt(BlockColor.entries.size)],
                instanceId = nextInstanceId++,
            )
        }
    }
}

data class PlacementOutcome(
    val updatedBoard: List<List<BoardCell?>>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>,
    val clearedCells: List<Triple<Int, Int, BlockColor>>,
    val pointsEarned: Int,
    val newComboStreak: Int,
    val newOverdrivePercent: Int,
    val triggeredMegaBlast: Boolean,
    val triggeredPerfectClear: Boolean,
)

object GameEngine {

    fun emptyBoard(): List<List<BoardCell?>> =
        List(BOARD_SIZE) { List(BOARD_SIZE) { null } }

    fun canPlacePiece(
        board: List<List<BoardCell?>>,
        piece: PieceShape,
        anchorRow: Int,
        anchorCol: Int,
    ): Boolean {
        for ((dr, dc) in piece.cells) {
            val r = anchorRow + dr
            val c = anchorCol + dc
            if (r !in 0 until BOARD_SIZE || c !in 0 until BOARD_SIZE) return false
            if (board[r][c] != null) return false
        }
        return true
    }

    fun canPlaceAnywhere(board: List<List<BoardCell?>>, piece: PieceShape): Boolean {
        for (r in 0..(BOARD_SIZE - piece.rows)) {
            for (c in 0..(BOARD_SIZE - piece.cols)) {
                if (canPlacePiece(board, piece, r, c)) return true
            }
        }
        return false
    }

    fun hasAnyValidMove(board: List<List<BoardCell?>>, trayPieces: List<PieceShape?>): Boolean {
        return trayPieces.filterNotNull().any { canPlaceAnywhere(board, it) }
    }

    fun previewLineClears(
        board: List<List<BoardCell?>>,
        piece: PieceShape,
        anchorRow: Int,
        anchorCol: Int,
    ): Pair<Set<Int>, Set<Int>> {
        if (!canPlacePiece(board, piece, anchorRow, anchorCol)) {
            return emptySet<Int>() to emptySet()
        }
        val placedPositions = piece.cells.map { (dr, dc) -> (anchorRow + dr) to (anchorCol + dc) }.toSet()
        val fullRows = mutableSetOf<Int>()
        val fullCols = mutableSetOf<Int>()
        for (r in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { c -> board[r][c] != null || (r to c) in placedPositions }) {
                fullRows.add(r)
            }
        }
        for (c in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { r -> board[r][c] != null || (r to c) in placedPositions }) {
                fullCols.add(c)
            }
        }
        return fullRows to fullCols
    }

    fun generateTray(
        board: List<List<BoardCell?>>,
        random: Random = Random.Default,
    ): List<PieceShape?> {
        val candidates = MutableList(3) { PieceLibrary.randomPiece(random) }
        // Guarantee at least one playable piece on a fresh tray if any shape fits on the board
        if (!hasAnyValidMove(board, candidates)) {
            val playable = PieceLibrary.allTemplatePieces(random)
                .filter { canPlaceAnywhere(board, it) }
            if (playable.isNotEmpty()) {
                candidates[random.nextInt(3)] = playable[random.nextInt(playable.size)]
            }
        }
        return candidates
    }

    fun placePiece(
        board: List<List<BoardCell?>>,
        piece: PieceShape,
        anchorRow: Int,
        anchorCol: Int,
        currentCombo: Int,
        currentOverdrive: Int,
        mode: GameMode,
        nowMs: Long,
    ): PlacementOutcome {
        val mutableBoard = board.map { it.toMutableList() }.toMutableList()
        for ((dr, dc) in piece.cells) {
            val r = anchorRow + dr
            val c = anchorCol + dc
            mutableBoard[r][c] = BoardCell(color = piece.color, placedAtMs = nowMs)
        }

        val fullRows = (0 until BOARD_SIZE).filter { r ->
            (0 until BOARD_SIZE).all { c -> mutableBoard[r][c] != null }
        }
        val fullCols = (0 until BOARD_SIZE).filter { c ->
            (0 until BOARD_SIZE).all { r -> mutableBoard[r][c] != null }
        }

        val clearedPositions = mutableSetOf<Pair<Int, Int>>()
        for (r in fullRows) {
            for (c in 0 until BOARD_SIZE) clearedPositions.add(r to c)
        }
        for (c in fullCols) {
            for (r in 0 until BOARD_SIZE) clearedPositions.add(r to c)
        }

        val clearedCells = clearedPositions.mapNotNull { (r, c) ->
            mutableBoard[r][c]?.let { cell -> Triple(r, c, cell.color) }
        }

        for ((r, c) in clearedPositions) {
            mutableBoard[r][c] = null
        }

        val totalLines = fullRows.size + fullCols.size
        val modeMultiplier = if (mode == GameMode.BLITZ_90) 2 else 1
        val placementPoints = piece.cells.size * 10 * modeMultiplier

        val newCombo = if (totalLines > 0) currentCombo + 1 else 0
        var clearBonus = 0
        var triggeredMega = false
        var newOverdrive = currentOverdrive

        if (totalLines > 0) {
            val baseLinePoints = totalLines * 100 + (totalLines - 1) * 120
            val comboMultiplier = 1f + (newCombo - 1) * 0.5f
            clearBonus = (baseLinePoints * comboMultiplier * modeMultiplier).toInt()

            val gainedOverdrive = totalLines * 25 + if (newCombo >= 2) 10 else 0
            val accumulated = currentOverdrive + gainedOverdrive
            if (accumulated >= 100 || totalLines >= 3) {
                triggeredMega = true
                clearBonus += 350 * modeMultiplier
                newOverdrive = (accumulated - 100).coerceAtLeast(0)
            } else {
                newOverdrive = accumulated
            }
        }

        val isBoardEmpty = mutableBoard.all { row -> row.all { it == null } }
        val triggeredPerfectClear = totalLines > 0 && isBoardEmpty
        val perfectBonus = if (triggeredPerfectClear) 1000 * modeMultiplier else 0

        return PlacementOutcome(
            updatedBoard = mutableBoard.map { it.toList() },
            clearedRows = fullRows,
            clearedCols = fullCols,
            clearedCells = clearedCells,
            pointsEarned = placementPoints + clearBonus + perfectBonus,
            newComboStreak = newCombo,
            newOverdrivePercent = newOverdrive,
            triggeredMegaBlast = triggeredMega,
            triggeredPerfectClear = triggeredPerfectClear,
        )
    }
}
