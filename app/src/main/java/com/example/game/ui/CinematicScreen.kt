package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CinematicCue
import com.example.game.CinematicCueStyle
import com.example.game.CinematicScript
import com.example.game.PixelSprites
import com.example.ui.theme.HudFont
import com.example.ui.theme.PixelDisplayFont
import com.example.ui.theme.RiftAmber
import com.example.ui.theme.RiftAmberBright
import com.example.ui.theme.RiftCrimson
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftEmber
import com.example.ui.theme.RiftMutedText
import com.example.ui.theme.RiftPanelFill
import com.example.ui.theme.RiftPanelBorder
import com.example.ui.theme.RiftWhite

private fun cueColor(style: CinematicCueStyle): Color = when (style) {
    CinematicCueStyle.NARRATION -> RiftAmberBright
    CinematicCueStyle.RADIO -> RiftCyan
    CinematicCueStyle.ELIAS -> RiftWhite
    CinematicCueStyle.EMERGENCY -> RiftCrimson
    CinematicCueStyle.SYSTEM -> RiftEmber
}

/**
 * Full-screen opening film. The canvas redraws from [time] without recomposing the screen,
 * while subtitles and timed plates update only when their own text changes.
 */
@Composable
fun CinematicScreen(
    time: () -> Float,
    cue: CinematicCue?,
    paused: Boolean,
    muted: Boolean,
    onSkip: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val sprites = remember { PixelSprites() }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("cinematic_screen"),
    ) {
        val barH = maxHeight * CINEMATIC_BAR_FRACTION
        val widthDp = maxWidth
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCinematicFrame(time(), sprites)
        }

        CinematicPlates(time = time, widthDp = widthDp, barH = barH)

        // Subtitles
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = barH + 8.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (cue != null) {
                val color = cueColor(cue.style)
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xE605070D))
                        .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                        .semantics(mergeDescendants = true) {}
                        .testTag("cinematic_subtitle"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = cue.speaker,
                        color = color,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = cue.text,
                        color = RiftWhite,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // Playback controls
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = barH + 8.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(RiftPanelFill)
                    .border(1.dp, RiftPanelBorder, RoundedCornerShape(8.dp))
                    .testTag("cinematic_mute_button"),
            ) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (muted) "Unmute" else "Mute",
                    tint = if (muted) RiftMutedText else RiftCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
            OutlinedButton(
                onClick = onTogglePause,
                modifier = Modifier.height(34.dp).testTag("cinematic_pause_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Icon(Icons.Filled.Pause, null, tint = RiftWhite, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text("PAUSE", fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RiftWhite)
            }
            Button(
                onClick = onSkip,
                modifier = Modifier.height(34.dp).testTag("cinematic_skip_button"),
                colors = ButtonDefaults.buttonColors(containerColor = RiftAmber, contentColor = RiftDeepPlum),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            ) {
                Text("SKIP INTRO", fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        if (paused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD905070D))
                    .testTag("cinematic_paused_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("PAUSED", color = RiftCyan, fontFamily = PixelDisplayFont, fontSize = 22.sp, letterSpacing = 2.sp)
                    Text(
                        "RIFT RUNNER // OPENING CINEMATIC",
                        color = RiftMutedText,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onTogglePause,
                            modifier = Modifier.height(38.dp).testTag("cinematic_resume_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("RESUME", fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onSkip,
                            modifier = Modifier.height(38.dp).testTag("cinematic_skip_paused_button"),
                        ) {
                            Text("SKIP INTRO", fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RiftWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimedBox(
    time: () -> Float,
    start: Float,
    end: Float,
    fadeIn: Float = 0.35f,
    fadeOut: Float = 0.35f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val a = plateAlpha(time(), start, end, fadeIn, fadeOut)
    if (a > 0.002f) {
        Box(modifier = modifier.graphicsLayer { alpha = a }) { content() }
    }
}

@Composable
private fun BoxScope.CinematicPlates(time: () -> Float, widthDp: Dp, barH: Dp) {
    for (plate in CinematicScript.plates) {
        when (plate.id) {
            "year" -> TimedBox(time, plate.start, plate.end, 0.5f, 0.4f, Modifier.align(Alignment.Center)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "RIFT UNIT // ARCHIVE PLAYBACK",
                        color = RiftMutedText,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        plate.title,
                        color = RiftWhite,
                        fontFamily = PixelDisplayFont,
                        fontSize = 30.sp,
                        letterSpacing = 4.sp,
                        style = TextStyle(shadow = Shadow(color = RiftCyan, blurRadius = 16f)),
                        modifier = Modifier.testTag("cinematic_plate_year"),
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.width(120.dp).height(1.dp).background(RiftCyan.copy(alpha = 0.6f)))
                }
            }
            "location" -> TimedBox(time, plate.start, plate.end, 0.4f, 0.4f, Modifier.align(Alignment.Center)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        plate.title,
                        color = RiftCyan,
                        fontFamily = PixelDisplayFont,
                        fontSize = 22.sp,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center,
                        style = TextStyle(shadow = Shadow(color = Color(0xFF04141C), blurRadius = 10f)),
                        modifier = Modifier.testTag("cinematic_plate_location"),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "QUARANTINE ZONE // 2049",
                        color = RiftAmberBright,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 2.4.sp,
                    )
                }
            }
            "name" -> TimedBox(
                time, plate.start, plate.end, 0.3f, 0.35f,
                Modifier.align(Alignment.BottomStart).padding(start = 34.dp, bottom = barH + 44.dp),
            ) {
                Column {
                    Text(
                        plate.title,
                        color = RiftWhite,
                        fontFamily = PixelDisplayFont,
                        fontSize = (widthDp.value / 22f).coerceIn(20f, 34f).sp,
                        letterSpacing = 2.sp,
                        style = TextStyle(shadow = Shadow(color = RiftCyan, blurRadius = 14f)),
                        modifier = Modifier.testTag("cinematic_plate_name"),
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.width(96.dp).height(2.dp).background(RiftCyan))
                }
            }
            "callsign" -> TimedBox(
                time, plate.start, plate.end, 0.3f, 0.35f,
                Modifier.align(Alignment.BottomStart).padding(start = 34.dp, bottom = barH + 8.dp),
            ) {
                Column {
                    Text(
                        plate.title,
                        color = RiftAmberBright,
                        fontFamily = PixelDisplayFont,
                        fontSize = 13.sp,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.testTag("cinematic_plate_callsign"),
                    )
                    Text(
                        plate.subtitle,
                        color = RiftMutedText,
                        fontFamily = HudFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 1.8.sp,
                    )
                }
            }
        }
    }

    // Signal identification readout in scene 5
    TimedBox(
        time,
        CinematicScript.SIGNAL_MATCH_START,
        CinematicScript.SIGNAL_MATCH_END,
        0.15f,
        0.3f,
        Modifier.align(Alignment.TopStart).padding(start = widthDp * 0.13f, top = barH + 18.dp),
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xE614060A))
                .border(1.5.dp, RiftCrimson, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("cinematic_signal_match"),
        ) {
            Text("SIGNAL IDENTIFIED", color = RiftCrimson, fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 2.sp)
            Text("LENA VOSS", color = RiftWhite, fontFamily = PixelDisplayFont, fontSize = 18.sp, letterSpacing = 1.5.sp)
            Text("MATCH 97.46% // SOURCE: SECTOR 09", color = RiftAmberBright, fontFamily = HudFont, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.2.sp)
        }
    }

    TitleLogo(time = time, widthDp = widthDp, barH = barH)
    TitleTaglines(time = time, barH = barH)
}

@Composable
private fun BoxScope.TitleLogo(time: () -> Float, widthDp: Dp, barH: Dp) {
    val t = time()
    val logoStart = CinematicScript.LOGO_START
    val end = CinematicScript.TITLE_FADE_START + 0.4f
    if (t < logoStart || t > end) return
    val fadeIn = ((t - logoStart) / 0.45f).coerceIn(0f, 1f)
    val fadeOut = ((end - t) / 0.45f).coerceIn(0f, 1f)
    val flicker = if (t < logoStart + 0.55f && hash01((t * 24f).toInt(), 91) > 0.55f) 0.35f else 1f
    val alpha = fadeIn * fadeOut * flicker
    val scale = 1.06f - 0.06f * fadeIn
    Column(
        modifier = Modifier
            .align(Alignment.Center)
            .padding(bottom = barH * 0.6f)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "RIFT RUNNER",
            color = RiftWhite,
            fontFamily = PixelDisplayFont,
            fontSize = (widthDp.value / 14f).coerceIn(22f, 54f).sp,
            letterSpacing = 2.sp,
            style = TextStyle(shadow = Shadow(color = RiftCyan, blurRadius = 22f)),
            modifier = Modifier.testTag("cinematic_logo"),
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(40.dp).height(2.dp).background(RiftCyan))
            Text(
                "EXTINCTION",
                color = RiftCyan,
                fontFamily = PixelDisplayFont,
                fontSize = (widthDp.value / 42f).coerceIn(11f, 18f).sp,
                letterSpacing = 5.sp,
            )
            Box(Modifier.width(40.dp).height(2.dp).background(RiftCyan))
        }
    }
}

@Composable
private fun BoxScope.TitleTaglines(time: () -> Float, barH: Dp) {
    val end = CinematicScript.TITLE_FADE_START + 0.4f
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = barH + 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        CinematicScript.taglines.forEachIndexed { idx, (start, text) ->
            val a = plateAlpha(time(), start, end, 0.35f, 0.4f)
            if (a > 0.002f) {
                Text(
                    text = text,
                    color = if (idx == 2) RiftAmberBright else RiftWhite,
                    fontFamily = HudFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 4.sp,
                    style = TextStyle(shadow = Shadow(color = Color.Black, blurRadius = 6f)),
                    modifier = Modifier.graphicsLayer { alpha = a }.testTag("cinematic_tagline_${idx + 1}"),
                )
            }
        }
    }
}
