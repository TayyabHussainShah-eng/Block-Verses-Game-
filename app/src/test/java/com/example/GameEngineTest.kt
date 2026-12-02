package com.example

import com.example.game.BOARD_SIZE
import com.example.game.BlockColor
import com.example.game.BoardCell
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.PieceShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun `placePiece clears full row and awards combo and overdrive`() {
        val mutable = GameEngine.emptyBoard().map { it.toMutableList() }.toMutableList()
        // Fill row 0 except cols 6 and 7
        for (c in 0 until BOARD_SIZE - 2) {
            mutable[0][c] = BoardCell(BlockColor.ELECTRIC_BLUE, 0L)
        }
        val board = mutable.map { it.toList() }

        val twoWide = PieceShape(
            id = "line_h2",
            cells = listOf(0 to 0, 0 to 1),
            rows = 1,
            cols = 2,
            color = BlockColor.CYBER_CYAN,
            instanceId = 1L,
        )

        assertTrue(GameEngine.canPlacePiece(board, twoWide, 0, 6))
        val outcome = GameEngine.placePiece(
            board = board,
            piece = twoWide,
            anchorRow = 0,
            anchorCol = 6,
            currentCombo = 1,
            currentOverdrive = 0,
            mode = GameMode.ARCADE_PULSE,
            nowMs = 1000L,
        )

        assertEquals(listOf(0), outcome.clearedRows)
        assertTrue(outcome.clearedCols.isEmpty())
        assertEquals(2, outcome.newComboStreak)
        assertTrue(outcome.newOverdrivePercent > 0)
        assertTrue(outcome.triggeredPerfectClear)
        for (c in 0 until BOARD_SIZE) {
            assertNull(outcome.updatedBoard[0][c])
        }
    }

    @Test
    fun `3-line simultaneous clear triggers Mega Blast`() {
        val mutable = GameEngine.emptyBoard().map { it.toMutableList() }.toMutableList()
        for (r in 0..2) {
            for (c in 0 until BOARD_SIZE - 1) {
                mutable[r][c] = BoardCell(BlockColor.NEON_PURPLE, 0L)
            }
        }
        val board = mutable.map { it.toList() }

        val threeTall = PieceShape(
            id = "line_v3",
            cells = listOf(0 to 0, 1 to 0, 2 to 0),
            rows = 3,
            cols = 1,
            color = BlockColor.HOT_PINK,
            instanceId = 2L,
        )

        val outcome = GameEngine.placePiece(
            board = board,
            piece = threeTall,
            anchorRow = 0,
            anchorCol = BOARD_SIZE - 1,
            currentCombo = 0,
            currentOverdrive = 0,
            mode = GameMode.ARCADE_PULSE,
            nowMs = 2000L,
        )

        assertEquals(listOf(0, 1, 2), outcome.clearedRows)
        assertTrue(outcome.triggeredMegaBlast)
        assertTrue(outcome.pointsEarned >= 1000)
    }

    @Test
    fun `hasAnyValidMove returns false when board is full except non-matching gap`() {
        val mutable = MutableList(BOARD_SIZE) {
            MutableList<BoardCell?>(BOARD_SIZE) { BoardCell(BlockColor.SOLAR_GOLD, 0L) }
        }
        // Leave single 1x1 gap
        mutable[3][3] = null
        val board = mutable.map { it.toList() }

        val twoByTwo = PieceShape(
            id = "square_2",
            cells = listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
            rows = 2,
            cols = 2,
            color = BlockColor.CYBER_CYAN,
            instanceId = 3L,
        )

        assertFalse(GameEngine.hasAnyValidMove(board, listOf(twoByTwo, null, null)))
    }

    @Test
    fun `generateTray produces three pieces and finds playable fit when board is nearly full`() {
        val mutable = MutableList(BOARD_SIZE) {
            MutableList<BoardCell?>(BOARD_SIZE) { BoardCell(BlockColor.ELECTRIC_BLUE, 0L) }
        }
        mutable[4][4] = null
        val board = mutable.map { it.toList() }

        val tray = GameEngine.generateTray(board)
        assertEquals(3, tray.size)
        assertTrue(tray.all { it != null })
        assertTrue(GameEngine.hasAnyValidMove(board, tray))
    }
}
