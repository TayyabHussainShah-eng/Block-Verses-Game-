package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanDark
import com.example.ui.theme.CyberCyanLight
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDark
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.HotPink
import com.example.ui.theme.HotPinkDark
import com.example.ui.theme.HotPinkLight
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleDark
import com.example.ui.theme.NeonPurpleLight
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldDark
import com.example.ui.theme.SolarGoldLight

const val BOARD_SIZE = 8
const val BLITZ_START_SECONDS = 90

enum class GameMode {
    ARCADE_PULSE,
    BLITZ_90,
}

enum class ScreenRoute {
    HOME,
    GAME,
}

enum class BlockColor(
    val primary: Color,
    val light: Color,
    val dark: Color,
    val glow: Color,
) {
    ELECTRIC_BLUE(
        primary = ElectricBlue,
        light = ElectricBlueLight,
        dark = ElectricBlueDark,
        glow = Color(0xFF33B8FF),
    ),
    NEON_PURPLE(
        primary = NeonPurple,
        light = NeonPurpleLight,
        dark = NeonPurpleDark,
        glow = Color(0xFFC77DFF),
    ),
    CYBER_CYAN(
        primary = CyberCyan,
        light = CyberCyanLight,
        dark = CyberCyanDark,
        glow = Color(0xFF38FFE5),
    ),
    HOT_PINK(
        primary = HotPink,
        light = HotPinkLight,
        dark = HotPinkDark,
        glow = Color(0xFFFF66A8),
    ),
    SOLAR_GOLD(
        primary = SolarGold,
        light = SolarGoldLight,
        dark = SolarGoldDark,
        glow = Color(0xFFFFD147),
    ),
}

data class BoardCell(
    val color: BlockColor,
    val placedAtMs: Long = 0L,
)

data class PieceShape(
    val id: String,
    val cells: List<Pair<Int, Int>>, // (rowOffset, colOffset)
    val rows: Int,
    val cols: Int,
    val color: BlockColor,
    val instanceId: Long,
)

enum class BannerStyle {
    COMBO,
    MEGA_BLAST,
    PERFECT_CLEAR,
}

data class CinematicBanner(
    val id: Long,
    val title: String,
    val subtitle: String,
    val style: BannerStyle,
    val createdAtMs: Long,
)

data class FloatingScorePopup(
    val id: Long,
    val text: String,
    val subText: String?,
    val normX: Float,
    val normY: Float,
    val color: Color,
    val createdAtMs: Long,
)

data class ShockwaveEvent(
    val id: Long,
    val normX: Float,
    val normY: Float,
    val color: Color,
    val isMega: Boolean,
    val createdAtMs: Long,
)

data class ClearBeamEvent(
    val id: Long,
    val isRow: Boolean,
    val index: Int,
    val color: Color,
    val createdAtMs: Long,
)

data class ShatterShard(
    val id: Long,
    val normX: Float,
    val normY: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val color: BlockColor,
    val rotationSpeed: Float,
    val createdAtMs: Long,
)

data class DragState(
    val slotIndex: Int,
    val piece: PieceShape,
    val screenX: Float,
    val screenY: Float,
    val hoverRow: Int?,
    val hoverCol: Int?,
    val isValidPlacement: Boolean,
    val previewClearedRows: Set<Int>,
    val previewClearedCols: Set<Int>,
)

data class GameUiState(
    val currentScreen: ScreenRoute = ScreenRoute.HOME,
    val selectedMode: GameMode = GameMode.ARCADE_PULSE,
    val board: List<List<BoardCell?>> = List(BOARD_SIZE) { List(BOARD_SIZE) { null } },
    val trayPieces: List<PieceShape?> = listOf(null, null, null),
    val score: Int = 0,
    val highScore: Int = 0,
    val arcadeHighScore: Int = 0,
    val blitzHighScore: Int = 0,
    val bestComboRecord: Int = 0,
    val totalLinesRecord: Int = 0,
    val gamesPlayed: Int = 0,
    val comboStreak: Int = 0,
    val maxComboInRun: Int = 0,
    val linesClearedInRun: Int = 0,
    val overdrivePercent: Int = 0,
    val blitzSecondsLeft: Int = BLITZ_START_SECONDS,
    val isNewBestInRun: Boolean = false,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val gameOverReasonTimeUp: Boolean = false,
    val showSettingsModal: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dragState: DragState? = null,
    val banners: List<CinematicBanner> = emptyList(),
    val scorePopups: List<FloatingScorePopup> = emptyList(),
    val shockwaves: List<ShockwaveEvent> = emptyList(),
    val clearBeams: List<ClearBeamEvent> = emptyList(),
    val shatterShards: List<ShatterShard> = emptyList(),
    val boardShakeToken: Long = 0L,
)
