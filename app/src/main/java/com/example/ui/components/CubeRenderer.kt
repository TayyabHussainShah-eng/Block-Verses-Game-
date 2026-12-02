package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.BlockColor
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Draws an ultra-crisp, glossy 3D beveled neon cube with extrusion skirt,
 * 4-sided light/shadow bevel facets, inner glass sheen, and neon rim glow.
 */
fun DrawScope.drawGlossy3DCube(
    topLeft: Offset,
    cellSize: Float,
    blockColor: BlockColor,
    scale: Float = 1f,
    alpha: Float = 1f,
    pulseGlow: Float = 0f,
    highlightBoost: Boolean = false,
) {
    if (cellSize <= 2f || scale <= 0.02f || alpha <= 0.01f) return

    val inset = cellSize * 0.055f
    val rawSize = (cellSize - inset * 2f) * scale
    val x = topLeft.x + (cellSize - rawSize) * 0.5f
    val y = topLeft.y + (cellSize - rawSize) * 0.5f
    val corner = rawSize * 0.20f
    val depth = (rawSize * 0.10f).coerceIn(2f, 8f)

    // 1. Soft neon ambient under-glow
    val glowAlpha = ((0.28f + pulseGlow * 0.22f + if (highlightBoost) 0.25f else 0f) * alpha).coerceIn(0f, 0.75f)
    drawRoundRect(
        color = blockColor.glow.copy(alpha = glowAlpha),
        topLeft = Offset(x - rawSize * 0.07f, y - rawSize * 0.05f),
        size = Size(rawSize * 1.14f, rawSize * 1.16f),
        cornerRadius = CornerRadius(corner * 1.35f, corner * 1.35f),
    )

    // 2. 3D Extruded Bottom/Right Depth Skirt (gives real physical thickness)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                blockColor.dark.copy(alpha = 0.95f * alpha),
                Color.Black.copy(alpha = 0.75f * alpha),
            ),
            startY = y + depth,
            endY = y + rawSize + depth,
        ),
        topLeft = Offset(x + depth * 0.35f, y + depth),
        size = Size(rawSize, rawSize),
        cornerRadius = CornerRadius(corner, corner),
    )

    // 3. Main Cube Body Gradient
    val bodyBrush = Brush.linearGradient(
        colors = listOf(
            blockColor.light.copy(alpha = alpha),
            blockColor.primary.copy(alpha = alpha),
            blockColor.dark.copy(alpha = alpha),
        ),
        start = Offset(x, y),
        end = Offset(x + rawSize, y + rawSize),
    )
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(x, y),
        size = Size(rawSize, rawSize),
        cornerRadius = CornerRadius(corner, corner),
    )

    // 4. Four-sided 3D Bevel Facets
    val bevel = rawSize * 0.16f
    val r = x + rawSize
    val b = y + rawSize

    // Top bright facet
    val topFacet = Path().apply {
        moveTo(x + corner * 0.45f, y + 1f)
        lineTo(r - corner * 0.45f, y + 1f)
        lineTo(r - bevel, y + bevel)
        lineTo(x + bevel, y + bevel)
        close()
    }
    drawPath(topFacet, color = Color.White.copy(alpha = (0.48f + pulseGlow * 0.15f) * alpha))

    // Left medium highlight facet
    val leftFacet = Path().apply {
        moveTo(x + 1f, y + corner * 0.45f)
        lineTo(x + bevel, y + bevel)
        lineTo(x + bevel, b - bevel)
        lineTo(x + 1f, b - corner * 0.45f)
        close()
    }
    drawPath(leftFacet, color = Color.White.copy(alpha = 0.22f * alpha))

    // Right shadow facet
    val rightFacet = Path().apply {
        moveTo(r - 1f, y + corner * 0.45f)
        lineTo(r - 1f, b - corner * 0.45f)
        lineTo(r - bevel, b - bevel)
        lineTo(r - bevel, y + bevel)
        close()
    }
    drawPath(rightFacet, color = Color.Black.copy(alpha = 0.26f * alpha))

    // Bottom deep shadow facet
    val bottomFacet = Path().apply {
        moveTo(x + bevel, b - bevel)
        lineTo(r - bevel, b - bevel)
        lineTo(r - corner * 0.45f, b - 1f)
        lineTo(x + corner * 0.45f, b - 1f)
        close()
    }
    drawPath(bottomFacet, color = Color.Black.copy(alpha = 0.42f * alpha))

    // 5. Inner Glossy Glass Core & Diagonal Specular Reflection
    val coreSize = rawSize - bevel * 2f
    if (coreSize > 4f) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.28f + pulseGlow * 0.15f) * alpha),
                    blockColor.primary.copy(alpha = 0.10f * alpha),
                    Color.Transparent,
                ),
                start = Offset(x + bevel, y + bevel),
                end = Offset(x + bevel + coreSize, y + bevel + coreSize),
            ),
            topLeft = Offset(x + bevel, y + bevel),
            size = Size(coreSize, coreSize),
            cornerRadius = CornerRadius(corner * 0.45f, corner * 0.45f),
        )
    }

    // 6. Specular Corner Glint + Luminous Rim Stroke
    drawCircle(
        color = Color.White.copy(alpha = 0.72f * alpha),
        radius = (rawSize * 0.055f).coerceAtLeast(1.5f),
        center = Offset(x + bevel * 0.85f, y + bevel * 0.85f),
    )

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.75f * alpha)),
                blockColor.glow.copy(alpha = (0.65f * alpha)),
                blockColor.dark.copy(alpha = (0.80f * alpha)),
            ),
            start = Offset(x, y),
            end = Offset(r, b),
        ),
        topLeft = Offset(x, y),
        size = Size(rawSize, rawSize),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = (rawSize * 0.04f).coerceIn(1f, 2.6f)),
    )
}

/**
 * Draws a translucent neon ghost preview cube on the board when hovering a valid placement.
 */
fun DrawScope.drawGhostCube(
    topLeft: Offset,
    cellSize: Float,
    blockColor: BlockColor,
    pulse: Float,
) {
    val inset = cellSize * 0.06f
    val rawSize = cellSize - inset * 2f
    val x = topLeft.x + inset
    val y = topLeft.y + inset
    val corner = rawSize * 0.20f

    drawRoundRect(
        color = blockColor.glow.copy(alpha = 0.20f + pulse * 0.14f),
        topLeft = Offset(x, y),
        size = Size(rawSize, rawSize),
        cornerRadius = CornerRadius(corner, corner),
    )
    drawRoundRect(
        color = blockColor.light.copy(alpha = 0.65f + pulse * 0.25f),
        topLeft = Offset(x, y),
        size = Size(rawSize, rawSize),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 2.2f),
    )
}

private data class FloatingCubeSpec(
    val normX: Float,
    val normY: Float,
    val radiusFactor: Float,
    val speedX: Float,
    val speedY: Float,
    val driftPhase: Float,
    val color: Color,
    val alpha: Float,
)

private data class EnergyParticleSpec(
    val normX: Float,
    val baseY: Float,
    val speed: Float,
    val radius: Float,
    val swayAmp: Float,
    val color: Color,
    val phase: Float,
)

/**
 * Animated deep-space neon arcade backdrop featuring perspective cyber-grid,
 * real 3D projected rotating neon wireframe/translucent cubes, and rising energy particles.
 */
@Composable
fun AnimatedNeonBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
) {
    val transition = rememberInfiniteTransition(label = "neon_bg")
    val timePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bg_cycle",
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particle_cycle",
    )

    val cubes = remember {
        val palette = listOf(ElectricBlue, NeonPurple, CyberCyan, HotPink, SolarGold)
        List(7) { idx ->
            val r = Random(100 + idx * 31)
            FloatingCubeSpec(
                normX = 0.10f + r.nextFloat() * 0.80f,
                normY = 0.08f + r.nextFloat() * 0.82f,
                radiusFactor = 0.045f + r.nextFloat() * 0.045f,
                speedX = (if (idx % 2 == 0) 1f else -1f) * (1f + idx % 2),
                speedY = (if (idx % 3 == 0) 1f else -1f) * (1f + idx % 2),
                driftPhase = r.nextFloat() * 6.28f,
                color = palette[idx % palette.size],
                alpha = 0.22f + r.nextFloat() * 0.16f,
            )
        }
    }

    val particles = remember {
        val palette = listOf(CyberCyan, ElectricBlue, NeonPurple, HotPink, SolarGold)
        List(28) { idx ->
            val r = Random(500 + idx * 17)
            EnergyParticleSpec(
                normX = r.nextFloat(),
                baseY = r.nextFloat(),
                speed = 0.6f + r.nextFloat() * 1.4f,
                radius = 1.6f + r.nextFloat() * 3.2f,
                swayAmp = 10f + r.nextFloat() * 24f,
                color = palette[idx % palette.size],
                phase = r.nextFloat() * 6.28f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base deep obsidian cosmic gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    DeepVoid,
                    MidnightNavy,
                    Color(0xFF140B2E),
                    DeepVoid,
                )
            )
        )

        // Ambient radial neon nebula glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricBlue.copy(alpha = 0.18f * intensity), Color.Transparent),
                center = Offset(w * 0.2f, h * 0.18f),
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.2f, h * 0.18f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(HotPink.copy(alpha = 0.14f * intensity), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.72f),
                radius = w * 0.60f,
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.85f, h * 0.72f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPurple.copy(alpha = 0.16f * intensity), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = w * 0.70f,
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.5f, h * 0.45f),
        )

        // Perspective cyber grid along lower & upper horizons
        val gridCols = 8
        val horizonY = h * 0.46f
        val vanishX = w * 0.5f
        for (i in -gridCols..gridCols) {
            val bottomX = vanishX + i * (w * 0.18f)
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, CyberCyan.copy(alpha = 0.08f * intensity)),
                    startY = horizonY,
                    endY = h,
                ),
                start = Offset(vanishX + i * (w * 0.02f), horizonY),
                end = Offset(bottomX, h),
                strokeWidth = 1.2f,
            )
        }
        for (row in 1..6) {
            val p = ((row / 6f + particlePhase * 0.5f) % 1f)
            val eased = p * p
            val yLine = horizonY + eased * (h - horizonY)
            drawLine(
                color = ElectricBlue.copy(alpha = 0.09f * eased * intensity),
                start = Offset(0f, yLine),
                end = Offset(w, yLine),
                strokeWidth = 1.2f,
            )
        }

        // Real 3D rotated projected floating neon cubes
        for (cube in cubes) {
            val cx = w * cube.normX + sin(timePhase + cube.driftPhase) * (w * 0.03f)
            val cy = h * cube.normY + cos(timePhase + cube.driftPhase) * (h * 0.025f)
            val half = minOf(w, h) * cube.radiusFactor
            val rx = timePhase * cube.speedX + cube.driftPhase
            val ry = timePhase * cube.speedY + cube.driftPhase * 0.5f
            drawProjected3DCube(
                center = Offset(cx, cy),
                halfExtent = half,
                rotX = rx,
                rotY = ry,
                color = cube.color,
                alpha = cube.alpha * intensity,
            )
        }

        // Rising glowing energy particles
        for (pt in particles) {
            val progress = (pt.baseY - particlePhase * pt.speed).let { v ->
                ((v % 1f) + 1f) % 1f
            }
            val px = w * pt.normX + sin(timePhase * 2f + pt.phase) * pt.swayAmp
            val py = h * progress
            val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            drawCircle(
                color = pt.color.copy(alpha = 0.55f * fade * intensity),
                radius = pt.radius * 2.3f,
                center = Offset(px, py),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.80f * fade * intensity),
                radius = pt.radius * 0.7f,
                center = Offset(px, py),
            )
        }
    }
}

private val cubeVertices = arrayOf(
    floatArrayOf(-1f, -1f, -1f),
    floatArrayOf(1f, -1f, -1f),
    floatArrayOf(1f, 1f, -1f),
    floatArrayOf(-1f, 1f, -1f),
    floatArrayOf(-1f, -1f, 1f),
    floatArrayOf(1f, -1f, 1f),
    floatArrayOf(1f, 1f, 1f),
    floatArrayOf(-1f, 1f, 1f),
)

private val cubeEdges = arrayOf(
    0 to 1, 1 to 2, 2 to 3, 3 to 0,
    4 to 5, 5 to 6, 6 to 7, 7 to 4,
    0 to 4, 1 to 5, 2 to 6, 3 to 7,
)

private val cubeFaces = arrayOf(
    intArrayOf(0, 1, 2, 3),
    intArrayOf(4, 5, 6, 7),
    intArrayOf(0, 1, 5, 4),
    intArrayOf(2, 3, 7, 6),
    intArrayOf(1, 2, 6, 5),
    intArrayOf(0, 3, 7, 4),
)

private fun DrawScope.drawProjected3DCube(
    center: Offset,
    halfExtent: Float,
    rotX: Float,
    rotY: Float,
    color: Color,
    alpha: Float,
) {
    val cosX = cos(rotX)
    val sinX = sin(rotX)
    val cosY = cos(rotY)
    val sinY = sin(rotY)

    val projected = Array(8) { Offset.Zero }
    val zDepths = FloatArray(8)

    for (i in 0 until 8) {
        val vx = cubeVertices[i][0]
        val vy = cubeVertices[i][1]
        val vz = cubeVertices[i][2]

        // Rotate Y
        val x1 = vx * cosY - vz * sinY
        val z1 = vx * sinY + vz * cosY
        // Rotate X
        val y2 = vy * cosX - z1 * sinX
        val z2 = vy * sinX + z1 * cosX

        val perspective = 3.2f / (3.2f - z2 * 0.55f)
        projected[i] = Offset(
            x = center.x + x1 * halfExtent * perspective,
            y = center.y + y2 * halfExtent * perspective,
        )
        zDepths[i] = z2
    }

    // Soft glowing aura behind the 3D cube
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha * 0.45f), Color.Transparent),
            center = center,
            radius = halfExtent * 1.9f,
        ),
        radius = halfExtent * 1.9f,
        center = center,
    )

    // Translucent glass faces (front-most faces slightly brighter)
    for (face in cubeFaces) {
        val avgZ = (zDepths[face[0]] + zDepths[face[1]] + zDepths[face[2]] + zDepths[face[3]]) * 0.25f
        if (avgZ > -0.15f) {
            val facePath = Path().apply {
                moveTo(projected[face[0]].x, projected[face[0]].y)
                lineTo(projected[face[1]].x, projected[face[1]].y)
                lineTo(projected[face[2]].x, projected[face[2]].y)
                lineTo(projected[face[3]].x, projected[face[3]].y)
                close()
            }
            drawPath(
                path = facePath,
                color = color.copy(alpha = (alpha * (0.28f + avgZ * 0.16f)).coerceIn(0.05f, 0.35f)),
            )
        }
    }

    // Neon wireframe edges
    for ((a, b) in cubeEdges) {
        drawLine(
            color = color.copy(alpha = (alpha * 1.6f).coerceIn(0.2f, 0.8f)),
            start = projected[a],
            end = projected[b],
            strokeWidth = 2.0f,
            cap = StrokeCap.Round,
        )
    }
}
