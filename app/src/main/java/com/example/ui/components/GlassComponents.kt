package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BlockColor
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPure
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = GlassStroke,
    glowColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = if (glowColor != null) {
        modifier.shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor,
        )
    } else {
        modifier
    }
    Box(
        modifier = baseMod
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlassPanel,
                        Color(0xCC0B1028),
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        borderColor,
                        Color.White.copy(alpha = 0.08f),
                    )
                ),
                shape = shape,
            ),
        content = content,
    )
}

@Composable
fun NeonPrimaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "neon_primary_button",
    gradientColors: List<Color> = listOf(CyberCyan, ElectricBlue, NeonPurple),
) {
    val transition = rememberInfiniteTransition(label = "cta_sheen")
    val sheenPos by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheen",
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag(testTag)
            .height(62.dp)
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = CyberCyan.copy(alpha = pulseAlpha),
                spotColor = NeonPurple.copy(alpha = pulseAlpha),
            )
            .clip(shape)
            .background(brush = Brush.horizontalGradient(gradientColors))
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.55f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick,
            ),
    ) {
        // Diagonal animated specular sheen sweep
        Canvas(modifier = Modifier.matchParentSize()) {
            val sheenX = size.width * sheenPos
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.34f),
                        Color.Transparent,
                    ),
                    startX = sheenX - 70f,
                    endX = sheenX + 70f,
                ),
                start = Offset(sheenX - 24f, 0f),
                end = Offset(sheenX + 24f, size.height),
                strokeWidth = 90f,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepVoid,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.8.sp,
                ),
                color = DeepVoid,
            )
        }
    }
}

@Composable
fun AnimatedRollingScore(
    targetScore: Int,
    modifier: Modifier = Modifier,
    color: Color = TextPure,
    fontSizeSp: Int = 26,
) {
    val animatedValue by animateIntAsState(
        targetValue = targetScore,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "rolling_score",
    )
    Text(
        text = animatedValue.toString(),
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * Animated 3D glossy cube emblem + kinetic PULSE BLOCKS title lockup for the Home Screen.
 */
@Composable
fun PulseBlocksHeroLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val transition = rememberInfiniteTransition(label = "hero_logo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "logo_pulse",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        // 3D Glossy Cube Cluster Emblem
        Canvas(modifier = Modifier.size(if (compact) 96.dp else 130.dp)) {
            val cell = size.minDimension * 0.28f
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.52f

            // Outer glowing halo
            val haloAlpha = 0.25f + 0.12f * sin(phase)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberCyan.copy(alpha = haloAlpha), Color.Transparent),
                    center = Offset(centerX, centerY),
                    radius = size.minDimension * 0.56f,
                ),
                radius = size.minDimension * 0.56f,
                center = Offset(centerX, centerY),
            )

            // 4-cube L-cluster with staggered 3D floating bob
            val coords = listOf(
                Triple(-1, -1, BlockColor.CYBER_CYAN),
                Triple(-1, 0, BlockColor.NEON_PURPLE),
                Triple(0, 0, BlockColor.HOT_PINK),
                Triple(1, 0, BlockColor.SOLAR_GOLD),
            )
            coords.forEachIndexed { idx, (gx, gy, blockColor) ->
                val bob = sin(phase + idx * 0.9f) * (cell * 0.08f)
                val pulse = 0.5f + 0.5f * sin(phase * 1.5f + idx)
                drawGlossy3DCube(
                    topLeft = Offset(
                        x = centerX + (gx - 0.5f) * cell,
                        y = centerY + (gy - 0.5f) * cell + bob,
                    ),
                    cellSize = cell,
                    blockColor = blockColor,
                    pulseGlow = pulse,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "PULSE",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 44.sp,
                letterSpacing = 6.sp,
                brush = Brush.horizontalGradient(
                    colors = listOf(CyberCyan, ElectricBlue, NeonPurple),
                ),
            ),
        )
        Text(
            text = "BLOCKS",
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 28.sp,
                letterSpacing = 9.sp,
                brush = Brush.horizontalGradient(
                    colors = listOf(HotPink, SolarGold),
                ),
            ),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
