package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPure

@Composable
fun PauseModalOverlay(
    visible: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
        BackHandler(enabled = visible, onBack = onResume)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8040612))
                .padding(24.dp),
        ) {
            GlassCard(
                cornerRadius = 26.dp,
                borderColor = CyberCyan.copy(alpha = 0.65f),
                glowColor = ElectricBlue.copy(alpha = 0.5f),
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = stringResource(R.string.paused_title),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            brush = Brush.horizontalGradient(listOf(CyberCyan, ElectricBlue)),
                        ),
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    SettingToggleRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = stringResource(R.string.sound_fx),
                        checked = soundEnabled,
                        accent = CyberCyan,
                        onCheckedChange = { onToggleSound() },
                        testTag = "pause_sound_switch",
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        icon = Icons.Rounded.Vibration,
                        label = stringResource(R.string.haptic_fx),
                        checked = hapticsEnabled,
                        accent = NeonPurple,
                        onCheckedChange = { onToggleHaptics() },
                        testTag = "pause_haptics_switch",
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    NeonPrimaryButton(
                        text = stringResource(R.string.resume),
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onResume,
                        testTag = "resume_button",
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SecondaryGlassButton(
                            text = stringResource(R.string.restart),
                            icon = Icons.Rounded.Refresh,
                            accent = SolarGold,
                            onClick = onRestart,
                            testTag = "restart_button",
                            modifier = Modifier.weight(1f),
                        )
                        SecondaryGlassButton(
                            text = stringResource(R.string.home),
                            icon = Icons.Rounded.Home,
                            accent = HotPink,
                            onClick = onHome,
                            testTag = "home_button",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverModalOverlay(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    AnimatedVisibility(
        visible = uiState.isGameOver,
        enter = fadeIn() + scaleIn(initialScale = 0.84f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut() + scaleOut(targetScale = 0.90f),
    ) {
        BackHandler(enabled = uiState.isGameOver, onBack = onHome)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC7040612))
                .padding(24.dp),
        ) {
            GlassCard(
                cornerRadius = 28.dp,
                borderColor = if (uiState.isNewBestInRun) SolarGold else HotPink.copy(alpha = 0.7f),
                glowColor = if (uiState.isNewBestInRun) SolarGold.copy(alpha = 0.6f) else HotPink.copy(alpha = 0.5f),
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp),
                ) {
                    if (uiState.isNewBestInRun) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    brush = Brush.horizontalGradient(listOf(SolarGold, HotPink)),
                                )
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = DeepVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.new_record),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DeepVoid,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text(
                        text = stringResource(
                            if (uiState.gameOverReasonTimeUp) R.string.time_up_title else R.string.game_over_title
                        ),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            brush = Brush.horizontalGradient(listOf(HotPink, SolarGold)),
                        ),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.final_score),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = uiState.score.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 46.sp,
                            brush = Brush.horizontalGradient(listOf(CyberCyan, ElectricBlue, NeonPurple)),
                        ),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SummaryStatTile(
                            label = stringResource(R.string.best_label),
                            value = uiState.highScore.toString(),
                            accent = SolarGold,
                            modifier = Modifier.weight(1f),
                        )
                        SummaryStatTile(
                            label = stringResource(R.string.max_combo),
                            value = "×${uiState.maxComboInRun.coerceAtLeast(1)}",
                            accent = CyberCyan,
                            modifier = Modifier.weight(1f),
                        )
                        SummaryStatTile(
                            label = stringResource(R.string.lines_cleared),
                            value = uiState.linesClearedInRun.toString(),
                            accent = HotPink,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    NeonPrimaryButton(
                        text = stringResource(R.string.play_again),
                        icon = Icons.Rounded.Refresh,
                        onClick = onPlayAgain,
                        gradientColors = listOf(CyberCyan, ElectricBlue, NeonPurple),
                        testTag = "play_again_button",
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SecondaryGlassButton(
                        text = stringResource(R.string.home),
                        icon = Icons.Rounded.Home,
                        accent = HotPink,
                        onClick = onHome,
                        testTag = "game_over_home_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsAndGuideModal(
    visible: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.90f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
        BackHandler(enabled = visible, onBack = onDismiss)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC7040612))
                .padding(20.dp),
        ) {
            GlassCard(
                cornerRadius = 26.dp,
                borderColor = CyberCyan.copy(alpha = 0.55f),
                glowColor = NeonPurple.copy(alpha = 0.45f),
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                brush = Brush.horizontalGradient(listOf(CyberCyan, NeonPurple)),
                            ),
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .testTag("close_settings_button")
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color(0x66FFFFFF).copy(alpha = 0.08f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = TextPure,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SettingToggleRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = stringResource(R.string.sound_fx),
                        checked = soundEnabled,
                        accent = CyberCyan,
                        onCheckedChange = { onToggleSound() },
                        testTag = "settings_sound_switch",
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        icon = Icons.Rounded.Vibration,
                        label = stringResource(R.string.haptic_fx),
                        checked = hapticsEnabled,
                        accent = NeonPurple,
                        onCheckedChange = { onToggleHaptics() },
                        testTag = "settings_haptics_switch",
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = stringResource(R.string.how_to_play),
                        style = MaterialTheme.typography.labelLarge,
                        color = SolarGold,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GuideTipRow(
                        icon = Icons.Rounded.TouchApp,
                        accent = CyberCyan,
                        title = "Drag & Snap 3D Cubes",
                        body = "Drag pieces from the dock onto the 8×8 neon grid. Watch the preview beams light up lines ready to clear.",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GuideTipRow(
                        icon = Icons.Rounded.Bolt,
                        accent = HotPink,
                        title = "Chain Combos & Overdrive",
                        body = "Clear lines on consecutive turns to stack COMBO multipliers. Fill the Pulse bar or clear 3+ lines for a MEGA BLAST!",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GuideTipRow(
                        icon = Icons.Rounded.AutoAwesome,
                        accent = SolarGold,
                        title = "Perfect Clear Bonus",
                        body = "Empty the entire 8×8 board on a line clear to trigger a massive +1000 PRISM BONUS.",
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    NeonPrimaryButton(
                        text = stringResource(R.string.close),
                        onClick = onDismiss,
                        testTag = "settings_done_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x660B1028))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = TextPure,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepVoid,
                checkedTrackColor = accent,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color(0xFF1A224D),
            ),
        )
    }
}

@Composable
private fun GuideTipRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x550B1028))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPure)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x660B1028))
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
        )
    }
}

@Composable
private fun SecondaryGlassButton(
    text: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .testTag(testTag)
            .height(54.dp)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(Color(0x99141B3D))
            .border(1.3.dp, accent.copy(alpha = 0.65f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accent),
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPure,
        )
    }
}
