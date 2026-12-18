package com.example.game.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameHudSnapshot
import com.example.ui.theme.RiftAmber
import com.example.ui.theme.RiftAmberBright
import com.example.ui.theme.RiftCrimson
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftEmber
import com.example.ui.theme.RiftMutedText
import com.example.ui.theme.RiftPanelBorder
import com.example.ui.theme.RiftPanelFill
import com.example.ui.theme.RiftVenom
import com.example.ui.theme.RiftWhite

@Composable
fun MainMenuScreen(
    highScore: Int,
    muted: Boolean,
    onPlay: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "menu_pulse")
    val titleFloat by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "title_float",
    )
    val playPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "play_pulse",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_menu_desert_1797626046209),
            contentDescription = stringResource(R.string.cd_menu_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Atmospheric readability vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xAA160D21),
                            Color(0x33160D21),
                            Color(0xBB160D21),
                        )
                    )
                )
        )

        // Top Bar: Offline badge + Mute button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = RiftCyan,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.label_offline_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = RiftCyan,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (highScore > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RiftPanelFill)
                            .border(1.5.dp, RiftAmber.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = RiftAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${stringResource(R.string.label_best)} $highScore",
                            style = MaterialTheme.typography.labelSmall,
                            color = RiftAmberBright,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(RiftPanelFill)
                        .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(10.dp))
                        .testTag("menu_mute_button"),
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_mute),
                        tint = if (muted) RiftMutedText else RiftCyan,
                    )
                }
            }
        }

        // Center Title + CTA
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.game_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = RiftAmberBright,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x99351821))
                    .border(1.dp, RiftAmber.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                color = RiftWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { translationY = titleFloat },
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RiftCyan,
                    contentColor = RiftDeepPlum,
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 16.dp),
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = playPulse
                        scaleY = playPulse
                    }
                    .border(3.dp, RiftWhite, RoundedCornerShape(12.dp))
                    .testTag("play_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_play),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.controls_hint),
                style = MaterialTheme.typography.labelSmall,
                color = RiftWhite.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun DesertHudOverlay(
    hud: GameHudSnapshot,
    onPause: () -> Unit,
    onToggleMute: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        // Left: Health Bar + Kills
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(2.dp, RiftPanelBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Shield, null, tint = if (hud.hp > 35) RiftVenom else RiftCrimson, modifier = Modifier.size(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.width(112.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.label_hp),
                            style = MaterialTheme.typography.labelSmall,
                            color = RiftWhite,
                        )
                        Text(
                            text = "${hud.hp}/${hud.maxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.hp > 35) RiftAmberBright else RiftCrimson,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(112.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF140D1B))
                            .border(1.dp, RiftWhite.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                    ) {
                        val trailRatio = (hud.displayedHp / hud.maxHp.toFloat()).coerceIn(0f, 1f)
                        val hpRatio = (hud.hp / hud.maxHp.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(trailRatio)
                                .height(12.dp)
                                .background(RiftEmber)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpRatio)
                                .height(12.dp)
                                .background(
                                    when {
                                        hpRatio > 0.55f -> RiftVenom
                                        hpRatio > 0.30f -> RiftAmber
                                        else -> RiftCrimson
                                    }
                                )
                        )
                    }
                }
            }
        }

        // Center: Rift Portal Distance Progress
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(RiftPanelFill)
                .border(1.5.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.width(118.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_distance),
                    style = MaterialTheme.typography.labelSmall,
                    color = RiftCyan,
                )
                Text(
                    text = "${hud.distanceMeters}M",
                    style = MaterialTheme.typography.labelSmall,
                    color = RiftWhite,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(118.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF140D1B))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hud.progress.coerceIn(0f, 1f))
                        .height(8.dp)
                        .background(RiftCyan)
                )
            }
        }

        // Right: Score + Audio + Pause
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(2.dp, RiftAmber.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("score_display"),
            ) {
                Text(
                    text = stringResource(R.string.label_score),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = RiftMutedText,
                )
                Text(
                    text = "%05d".format(hud.score),
                    style = MaterialTheme.typography.labelLarge,
                    color = RiftAmberBright,
                )
            }
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(10.dp))
                    .testTag("hud_mute_button"),
            ) {
                Icon(
                    imageVector = if (hud.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = if (hud.muted) RiftMutedText else RiftCyan,
                )
            }
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(2.dp, RiftCyan.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                    .testTag("pause_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = stringResource(R.string.cd_pause),
                    tint = RiftWhite,
                )
            }
        }
    }
}

@Composable
fun PauseOverlay(
    score: Int,
    kills: Int,
    muted: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
    onToggleMute: () -> Unit,
) {
    OverlayModalCard(title = stringResource(R.string.label_paused), accent = RiftCyan) {
        StatRow(stringResource(R.string.label_score), score.toString(), RiftAmberBright)
        StatRow(stringResource(R.string.label_kills), kills.toString(), RiftCyan)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("resume_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("pause_restart_button"),
            ) {
                Icon(Icons.Filled.Refresh, null, tint = RiftAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.titleMedium, color = RiftAmber)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onToggleMute,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("pause_mute_button"),
            ) {
                Icon(
                    if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    null,
                    tint = RiftWhite,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (muted) "MUTED" else "SOUND ON", style = MaterialTheme.typography.titleMedium, color = RiftWhite)
            }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("pause_menu_button"),
            ) {
                Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium, color = RiftMutedText)
            }
        }
    }
}

@Composable
fun GameOverScreen(
    hud: GameHudSnapshot,
    onRetry: () -> Unit,
    onMenu: () -> Unit,
) {
    OverlayModalCard(title = stringResource(R.string.label_game_over), accent = RiftCrimson) {
        if (hud.isNewRecord) {
            Text(
                text = stringResource(R.string.label_new_record),
                style = MaterialTheme.typography.labelSmall,
                color = RiftAmberBright,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        StatRow(stringResource(R.string.label_score), hud.score.toString(), RiftAmberBright)
        StatRow(stringResource(R.string.label_best), hud.highScore.toString(), RiftWhite)
        StatRow(stringResource(R.string.label_kills), hud.kills.toString(), RiftCyan)
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = RiftAmber, contentColor = RiftDeepPlum),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("retry_button"),
            ) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_retry), style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("gameover_menu_button"),
            ) {
                Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium, color = RiftWhite)
            }
        }
    }
}

@Composable
fun VictoryScreen(
    hud: GameHudSnapshot,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onProfile: () -> Unit,
) {
    OverlayModalCard(title = stringResource(R.string.label_victory), accent = RiftCyan) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftAmber.copy(alpha = 0.2f))
                    .border(2.5.dp, RiftAmber, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = hud.finalRank,
                    style = MaterialTheme.typography.displayMedium,
                    color = RiftAmberBright,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                if (hud.isNewRecord) {
                    Text(
                        text = stringResource(R.string.label_new_record),
                        style = MaterialTheme.typography.labelSmall,
                        color = RiftCyan,
                    )
                }
                StatRow(stringResource(R.string.label_score), hud.score.toString(), RiftAmberBright)
                StatRow(stringResource(R.string.label_hp_bonus), "+${hud.hpBonus}", RiftVenom)
                StatRow(stringResource(R.string.label_kills), hud.kills.toString(), RiftCyan)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
            onClick = onProfile,
            modifier = Modifier.fillMaxWidth().testTag("soldier_profile_button"),
            shape = RoundedCornerShape(10.dp),
        ) {
            Text("SOLDIER DEVELOPMENT", color = RiftAmberBright, style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("play_again_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_play_again), style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("victory_menu_button"),
            ) {
                Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium, color = RiftWhite)
            }
        }
    }
}

@Composable
private fun OverlayModalCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB100916))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = RiftPanelFill,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(min = 300.dp, max = 440.dp)
                .fillMaxWidth()
                .border(3.dp, accent, RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = RiftMutedText)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = valueColor)
    }
}
