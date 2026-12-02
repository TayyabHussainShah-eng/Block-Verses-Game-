package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BOARD_SIZE
import com.example.game.BannerStyle
import com.example.game.CinematicBanner
import com.example.game.ClearBeamEvent
import com.example.game.FloatingScorePopup
import com.example.game.ShatterShard
import com.example.game.ShockwaveEvent
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPure
import kotlin.math.roundToInt

/**
 * Renders shockwave rings, laser line-clear sweeps, 3D shatter cube shards with glowing trails,
 * and floating score popups synced to the board bounds.
 */
@Composable
fun BoardEffectsCanvas(
    shockwaves: List<ShockwaveEvent>,
    clearBeams: List<ClearBeamEvent>,
    shatterShards: List<ShatterShard>,
    scorePopups: List<FloatingScorePopup>,
    boardSizePx: Float,
    modifier: Modifier = Modifier,
) {
    val hasActiveFx = shockwaves.isNotEmpty() ||
        clearBeams.isNotEmpty() ||
        shatterShards.isNotEmpty() ||
        scorePopups.isNotEmpty()

    var frameTimeMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    LaunchedEffect(hasActiveFx) {
        if (!hasActiveFx) return@LaunchedEffect
        while (true) {
            withFrameMillis {
                frameTimeMs = SystemClock.uptimeMillis()
            }
        }
    }

    val density = LocalDensity.current

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val now = frameTimeMs
            val w = size.width
            val h = size.height
            val cellSize = if (boardSizePx > 0f) boardSizePx / BOARD_SIZE else w / BOARD_SIZE

            // 1. Line Clear Laser Beams
            for (beam in clearBeams) {
                val age = ((now - beam.createdAtMs) / 500f).coerceIn(0f, 1f)
                if (age >= 1f) continue
                val fade = (1f - age)
                val thickness = cellSize * (1.15f - age * 0.65f)
                if (beam.isRow) {
                    val cy = (beam.index + 0.5f) * cellSize
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                beam.color.copy(alpha = 0.85f * fade),
                                Color.White.copy(alpha = 0.95f * fade),
                                beam.color.copy(alpha = 0.85f * fade),
                                Color.Transparent,
                            )
                        ),
                        topLeft = Offset(-cellSize * 0.4f, cy - thickness * 0.5f),
                        size = Size(w + cellSize * 0.8f, thickness),
                        cornerRadius = CornerRadius(thickness * 0.5f, thickness * 0.5f),
                    )
                } else {
                    val cx = (beam.index + 0.5f) * cellSize
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                beam.color.copy(alpha = 0.85f * fade),
                                Color.White.copy(alpha = 0.95f * fade),
                                beam.color.copy(alpha = 0.85f * fade),
                                Color.Transparent,
                            )
                        ),
                        topLeft = Offset(cx - thickness * 0.5f, -cellSize * 0.4f),
                        size = Size(thickness, h + cellSize * 0.8f),
                        cornerRadius = CornerRadius(thickness * 0.5f, thickness * 0.5f),
                    )
                }
            }

            // 2. Expanding Shockwave Rings
            for (wave in shockwaves) {
                val age = ((now - wave.createdAtMs) / if (wave.isMega) 700f else 560f).coerceIn(0f, 1f)
                if (age >= 1f) continue
                val center = Offset(w * wave.normX, h * wave.normY)
                val maxR = w * if (wave.isMega) 1.15f else 0.75f
                val radius = maxR * (0.12f + 0.88f * (1f - (1f - age) * (1f - age)))
                val fade = (1f - age)
                drawCircle(
                    color = wave.color.copy(alpha = 0.65f * fade),
                    radius = radius,
                    center = center,
                    style = Stroke(width = (18f * fade).coerceAtLeast(2f)),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f * fade),
                    radius = radius * 0.92f,
                    center = center,
                    style = Stroke(width = (5f * fade).coerceAtLeast(1f)),
                )
            }

            // 3. 3D Shatter Shards + Glowing Trails
            for (shard in shatterShards) {
                val tSec = ((now - shard.createdAtMs) / 1000f).coerceAtLeast(0f)
                val life = (tSec / 0.85f).coerceIn(0f, 1f)
                if (life >= 1f) continue

                val px = w * (shard.normX + shard.vx * tSec)
                val py = h * (shard.normY + shard.vy * tSec + 0.55f * tSec * tSec)
                val prevPx = w * (shard.normX + shard.vx * (tSec - 0.04f).coerceAtLeast(0f))
                val prevPy = h * (shard.normY + shard.vy * (tSec - 0.04f).coerceAtLeast(0f))

                val fade = (1f - life)
                val sz = with(density) { shard.sizeDp.dp.toPx() } * (1f - life * 0.45f)

                // Glowing motion trail
                drawLine(
                    color = shard.color.glow.copy(alpha = 0.55f * fade),
                    start = Offset(prevPx, prevPy),
                    end = Offset(px, py),
                    strokeWidth = (sz * 0.55f).coerceAtLeast(2f),
                )

                rotate(degrees = shard.rotationSpeed * tSec, pivot = Offset(px, py)) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                shard.color.light.copy(alpha = fade),
                                shard.color.primary.copy(alpha = fade),
                            ),
                            start = Offset(px - sz / 2f, py - sz / 2f),
                            end = Offset(px + sz / 2f, py + sz / 2f),
                        ),
                        topLeft = Offset(px - sz / 2f, py - sz / 2f),
                        size = Size(sz, sz),
                        cornerRadius = CornerRadius(sz * 0.22f, sz * 0.22f),
                    )
                }
            }
        }

        // 4. Floating Glowing Score Popups
        for (popup in scorePopups) {
            val age = ((frameTimeMs - popup.createdAtMs) / 900f).coerceIn(0f, 1f)
            if (age < 1f) {
                val px = (boardSizePx * popup.normX).roundToInt()
                val py = (boardSizePx * popup.normY - age * with(density) { 58.dp.toPx() }).roundToInt()
                val alpha = if (age < 0.2f) (age / 0.2f) else (1f - (age - 0.2f) / 0.8f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(px - 60, py - 30) },
                ) {
                    Text(
                        text = popup.text,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = popup.color.copy(alpha = alpha.coerceIn(0f, 1f)),
                    )
                    if (popup.subText != null) {
                        Text(
                            text = popup.subText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = TextPure.copy(alpha = alpha.coerceIn(0f, 1f)),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cinematic COMBO, MEGA BLAST, and PERFECT CLEAR banner overlay.
 */
@Composable
fun CinematicBannerOverlay(
    banner: CinematicBanner?,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier,
    ) {
        AnimatedVisibility(
            visible = banner != null,
            enter = scaleIn(
                initialScale = 0.45f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ) + fadeIn(tween(150)),
            exit = scaleOut(targetScale = 1.25f, animationSpec = tween(260)) + fadeOut(tween(240)),
        ) {
            if (banner != null) {
                val (gradColors, borderCol, glowCol) = when (banner.style) {
                    BannerStyle.COMBO -> Triple(
                        listOf(ElectricBlue, CyberCyan),
                        CyberCyan,
                        CyberCyan,
                    )
                    BannerStyle.MEGA_BLAST -> Triple(
                        listOf(NeonPurple, HotPink, SolarGold),
                        HotPink,
                        HotPink,
                    )
                    BannerStyle.PERFECT_CLEAR -> Triple(
                        listOf(CyberCyan, SolarGold, HotPink),
                        SolarGold,
                        SolarGold,
                    )
                }

                val shimmerScale by animateFloatAsState(
                    targetValue = 1.03f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                    label = "banner_pop",
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = glowCol,
                            spotColor = glowCol,
                        )
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xE60B1028),
                                    Color(0xE61A0D36),
                                )
                            ),
                            shape = RoundedCornerShape(22.dp),
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(gradColors),
                            shape = RoundedCornerShape(22.dp),
                        )
                        .padding(horizontal = 26.dp, vertical = 14.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = (26f * shimmerScale).sp,
                                brush = Brush.linearGradient(gradColors),
                            ),
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPure,
                                letterSpacing = 1.8.sp,
                            ),
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
