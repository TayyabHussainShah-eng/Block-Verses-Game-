package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.ui.components.AnimatedNeonBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.PulseBlocksHeroLogo
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPure

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onStartGame: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompactHeight = maxHeight < 640.dp
        AnimatedNeonBackground(intensity = 1.05f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center),
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x66141B3D))
                        .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .testTag("settings_button")
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(Color(0x88141B3D))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = TextPure,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Animated 3D Logo
                PulseBlocksHeroLogo(compact = isCompactHeight)

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 20.dp))

                // Career Stats Pill
                GlassCard(
                    cornerRadius = 20.dp,
                    borderColor = CyberCyan.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                    ) {
                        StatColumn(
                            icon = Icons.Rounded.EmojiEvents,
                            label = stringResource(R.string.best_label),
                            value = uiState.highScore.toString(),
                            accent = SolarGold,
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(Color.White.copy(alpha = 0.14f)),
                        )
                        StatColumn(
                            icon = Icons.Rounded.Bolt,
                            label = stringResource(R.string.max_combo),
                            value = if (uiState.bestComboRecord > 0) "×${uiState.bestComboRecord}" else "—",
                            accent = CyberCyan,
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(Color.White.copy(alpha = 0.14f)),
                        )
                        StatColumn(
                            icon = Icons.Rounded.ViewModule,
                            label = stringResource(R.string.lines_cleared),
                            value = uiState.totalLinesRecord.toString(),
                            accent = HotPink,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 16.dp))

                // Mode Selection Cards
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ModeSelectorCard(
                        title = stringResource(R.string.mode_arcade),
                        subtitle = stringResource(R.string.mode_arcade_desc),
                        bestScore = uiState.arcadeHighScore,
                        icon = Icons.Rounded.AutoAwesome,
                        accent = CyberCyan,
                        selected = uiState.selectedMode == GameMode.ARCADE_PULSE,
                        testTag = "mode_arcade_card",
                        onClick = { onSelectMode(GameMode.ARCADE_PULSE) },
                    )
                    ModeSelectorCard(
                        title = stringResource(R.string.mode_blitz),
                        subtitle = stringResource(R.string.mode_blitz_desc),
                        bestScore = uiState.blitzHighScore,
                        icon = Icons.Rounded.Timer,
                        accent = HotPink,
                        selected = uiState.selectedMode == GameMode.BLITZ_90,
                        testTag = "mode_blitz_card",
                        onClick = { onSelectMode(GameMode.BLITZ_90) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Play CTA
            val playGradient = if (uiState.selectedMode == GameMode.BLITZ_90) {
                listOf(SolarGold, HotPink, NeonPurple)
            } else {
                listOf(CyberCyan, ElectricBlue, NeonPurple)
            }
            NeonPrimaryButton(
                text = stringResource(R.string.play_now),
                icon = Icons.Rounded.PlayArrow,
                onClick = onStartGame,
                gradientColors = playGradient,
                testTag = "play_button",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatColumn(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
            ),
            color = TextPure,
        )
    }
}

@Composable
private fun ModeSelectorCard(
    title: String,
    subtitle: String,
    bestScore: Int,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "mode_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color(0xD916204A) else Color(0x990D122C),
        animationSpec = tween(220),
        label = "mode_bg",
    )
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = shape,
                        ambientColor = accent.copy(alpha = 0.6f),
                        spotColor = accent.copy(alpha = 0.6f),
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(bgColor)
            .border(width = if (selected) 1.8.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accent),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.08f)),
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                ),
                color = if (selected) TextPure else TextPure.copy(alpha = 0.82f),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.best_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Text(
                text = bestScore.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextPure,
            )
        }
    }
}
