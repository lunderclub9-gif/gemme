package com.example.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AppScreen
import com.example.game.CampaignLine
import com.example.game.CampaignMission
import com.example.game.GameConstants
import com.example.game.GameHudSnapshot
import com.example.game.GameMode
import com.example.game.MissionOutcome
import com.example.game.RiftCampaign
import com.example.game.UiState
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween

// ---------------------------------------------------------------------------
// Main menu
// ---------------------------------------------------------------------------

@Composable
fun MainMenuScreen(
    state: UiState,
    onContinue: () -> Unit,
    onNewCampaign: () -> Unit,
    onEndless: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onLoadout: () -> Unit,
    onInventory: () -> Unit,
    onEndingGallery: () -> Unit,
    onOpenCinematic: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "menu_pulse")
    val titleFloat by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "title_float",
    )
    val campaign = state.campaign
    val currentMission = RiftCampaign.mission(campaign.chapter.coerceIn(1, RiftCampaign.CHAPTER_COUNT))

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_menu_desert_1797626046209),
            contentDescription = stringResource(R.string.cd_menu_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xE60A0C16), Color(0xB30A0C16), Color(0x99100B1A)),
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Left: title, status, progress
            Column(
                modifier = Modifier.weight(1.15f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RiftPanelFill)
                            .border(1.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.WifiOff, null, tint = RiftCyan, modifier = Modifier.size(13.dp))
                        Text(stringResource(R.string.label_offline_badge), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftCyan)
                    }
                    Text("v${state.version}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftMutedText)
                }
                Text(
                    text = "KESTREL CITY // 2049 // SECTOR 09",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = RiftAmberBright,
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp, lineHeight = 40.sp),
                    color = RiftWhite,
                    modifier = Modifier.graphicsLayer { translationY = titleFloat },
                )
                Text(
                    text = "EXTINCTION",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp),
                    color = RiftCyan,
                )
                Spacer(Modifier.height(2.dp))
                // Status card: campaign progress + soldier level + endless best
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RiftPanelFill)
                        .border(1.dp, RiftPanelBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = if (campaign.started && currentMission != null) {
                            "CAMPAIGN  CH ${campaign.chapter.toString().padStart(2, '0')}/12  —  ${currentMission.title}"
                        } else {
                            "CAMPAIGN  NOT STARTED"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = RiftWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("LV ${campaign.soldier.level}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RiftAmberBright)
                        Text("EVIDENCE ${campaign.evidence.size}/${RiftCampaign.totalEvidenceCount()}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RiftCyan)
                        if (state.endless.highScore > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Filled.EmojiEvents, null, tint = RiftAmber, modifier = Modifier.size(12.dp))
                                Text("${state.endless.highScore}  W${state.endless.bestWave}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RiftAmberBright)
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { campaign.completedCount / 12f },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = RiftCyan,
                        trackColor = Color(0xFF140D1B),
                    )
                }
            }

            // Right: menu buttons
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                MenuButton(
                    text = "CONTINUE CAMPAIGN",
                    tag = "menu_continue_button",
                    primary = true,
                    enabled = campaign.started,
                    hint = if (campaign.started) "CH ${campaign.chapter.toString().padStart(2, '0')}" else "NO SAVE",
                    onClick = onContinue,
                )
                MenuButton(text = "NEW CAMPAIGN", tag = "menu_new_campaign_button", onClick = onNewCampaign)
                MenuButton(text = "ENDLESS SURVIVAL", tag = "menu_endless_button", hint = if (state.endless.highScore > 0) "BEST ${state.endless.highScore}" else null, onClick = onEndless)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                    MenuButton(text = "SOLDIER PROFILE", tag = "menu_profile_button", modifier = Modifier.weight(1f), onClick = onProfile)
                    MenuButton(text = "SETTINGS", tag = "menu_settings_button", modifier = Modifier.weight(1f), onClick = onSettings)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                    MenuButton(text = "LOADOUT", tag = "menu_loadout_button", modifier = Modifier.weight(1f), onClick = onLoadout)
                    MenuButton(text = "INVENTORY", tag = "menu_inventory_button", modifier = Modifier.weight(1f), onClick = onInventory)
                    MenuButton(text = "ENDINGS", tag = "menu_endings_button", modifier = Modifier.weight(1f), onClick = onEndingGallery)
                }
                MenuButton(text = "CINEMATIC INTRO", tag = "menu_intro_button", hint = "REPLAY", onClick = onOpenCinematic)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RiftPanelFill)
                            .border(1.dp, RiftPanelBorder, RoundedCornerShape(8.dp))
                            .testTag("menu_mute_button"),
                    ) {
                        Icon(
                            imageVector = if (state.settings.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_mute),
                            tint = if (state.settings.muted) RiftMutedText else RiftCyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun NewCampaignConfirmDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    ConfirmDialog(
        title = "START A NEW CAMPAIGN?",
        body = "This resets chapter progress, checkpoints, evidence, decisions and soldier upgrades. Achievements stay unlocked.",
        confirmLabel = "RESET AND START",
        cancelLabel = "CANCEL",
        confirmTag = "confirm_new_campaign_button",
        cancelTag = "cancel_new_campaign_button",
        onConfirm = onConfirm,
        onCancel = onCancel,
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    confirmTag: String,
    cancelTag: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC080A12))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = RiftPanelFill,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .border(2.dp, RiftAmber, RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp), color = RiftAmberBright)
                Text(body, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp), color = RiftWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f).height(42.dp).testTag(cancelTag),
                    ) { Text(cancelLabel, style = MaterialTheme.typography.titleMedium, color = RiftWhite) }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(42.dp).testTag(confirmTag),
                        colors = ButtonDefaults.buttonColors(containerColor = RiftAmber, contentColor = RiftDeepPlum),
                    ) { Text(confirmLabel, style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}

@Composable
private fun MenuButton(
    text: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    hint: String? = null,
) {
    val shape = RoundedCornerShape(10.dp)
    val container = when {
        !enabled -> Color(0x88140D1B)
        primary -> RiftCyan
        else -> RiftPanelFill
    }
    val content = when {
        !enabled -> RiftMutedText.copy(alpha = 0.6f)
        primary -> RiftDeepPlum
        else -> RiftWhite
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(shape)
            .background(container)
            .border(if (primary) 2.dp else 1.5.dp, if (primary && enabled) RiftWhite else if (enabled) RiftCyan.copy(alpha = 0.6f) else RiftPanelBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = content, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = content.copy(alpha = 0.8f))
        }
    }
}

// ---------------------------------------------------------------------------
// Chapter select
// ---------------------------------------------------------------------------

@Composable
fun ChapterSelectScreen(
    state: UiState,
    onSelectChapter: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF060910), Color(0xFF141726), Color(0xFF080A12))))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CAMPAIGN ARCHIVE", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp), color = RiftCyan)
                Text(
                    "COMPLETED ${state.campaign.completedCount}/12  •  EVIDENCE ${state.campaign.evidence.size}/${RiftCampaign.totalEvidenceCount()}  •  LEVEL ${state.campaign.soldier.level}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = RiftMutedText,
                )
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.height(32.dp).testTag("chapter_back_button"), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)) {
                Text("BACK", style = MaterialTheme.typography.labelSmall, color = RiftWhite)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (column in 0 until 2) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 6) {
                        val number = column * 6 + i + 1
                        val mission = RiftCampaign.mission(number) ?: continue
                        val completed = number in state.campaign.completedChapters
                        val unlocked = RiftCampaign.isChapterUnlocked(number, state.campaign.completedChapters)
                        ChapterRow(
                            mission = mission,
                            completed = completed,
                            unlocked = unlocked,
                            onClick = { onSelectChapter(number) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterRow(
    mission: CampaignMission,
    completed: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(shape)
            .background(if (unlocked) Color(0xDD141C2A) else Color(0x66140D1B))
            .border(1.dp, if (completed) RiftCyan else if (unlocked) RiftPanelBorder else Color(0xFF2A2433), shape)
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("chapter_button_$mission.number")
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            mission.number.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = if (unlocked) RiftAmberBright else RiftMutedText.copy(alpha = 0.5f),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                mission.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp),
                color = if (unlocked) RiftWhite else RiftMutedText.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${mission.objectiveType.name}  •  ${mission.evidence.size} EVIDENCE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = if (unlocked) RiftMutedText else RiftMutedText.copy(alpha = 0.4f),
            )
        }
        when {
            completed -> Text("CLEAR", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftCyan)
            !unlocked -> Icon(Icons.Filled.Lock, null, tint = RiftMutedText.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
            else -> Text("OPEN", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftVenom)
        }
    }
}

// ---------------------------------------------------------------------------
// Mission briefing (cinematic intro)
// ---------------------------------------------------------------------------

@Composable
fun BriefingScreen(
    chapter: Int,
    lineIndex: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val mission = RiftCampaign.mission(chapter) ?: return
    val palette = mission.palette
    val lastLine = mission.dialogue.lastIndex
    val safeIndex = lineIndex.coerceIn(0, lastLine)
    val line: CampaignLine? = mission.dialogue.getOrNull(safeIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(palette.skyTop), Color(palette.skyMid), Color(palette.skyBottom), Color(0xFF080A12))
                )
            )
    ) {
        // Stylised battlefield silhouette strip along the bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(palette.mid), Color(palette.far))))
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: mission metadata
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xDD0B0E18))
                    .border(1.5.dp, Color(palette.accent).copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("RIFT UNIT // CLASSIFIED BRIEFING", color = RiftCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(mission.subtitle.ifBlank { "CHAPTER ${mission.number.toString().padStart(2, '0')}" }, color = RiftAmberBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(mission.title, color = RiftWhite, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 19.sp, lineHeight = 24.sp))
                Text(mission.location, color = RiftMutedText, fontSize = 9.sp, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    mission.briefing,
                    color = RiftWhite.copy(alpha = 0.94f),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("OBJECTIVE", color = RiftAmberBright, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(mission.objective, color = RiftWhite, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("FIELD INTEL", color = RiftCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(mission.intel, color = RiftMutedText, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }

            // Right: radio transmission panel
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xEE10121C))
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (safeIndex % 2 == 0) RiftCyan else RiftAmber)
                    )
                    Text("INCOMING TRANSMISSION  ${safeIndex + 1}/${mission.dialogue.size}", color = RiftCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Text("${line?.channel ?: "RADIO"} // ${line?.speaker ?: ""}", color = RiftAmberBright, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text(
                        "“${line?.text ?: ""}”",
                        color = RiftWhite,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    mission.dialogue.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .size(width = 16.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (i <= safeIndex) RiftCyan else Color(0xFF2A2433))
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(40.dp).testTag("briefing_back_button"),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    ) { Text("BACK", style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp), color = RiftWhite) }
                    Button(
                        onClick = onNext,
                        modifier = Modifier.weight(1.4f).height(40.dp).testTag("campaign_continue_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(
                            if (safeIndex < lastLine) "NEXT TRANSMISSION" else "DEPLOY",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Mission HUD and overlays
// ---------------------------------------------------------------------------

@Composable
fun MissionHudOverlay(
    hud: GameHudSnapshot,
    onPause: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val isEndless = hud.mode == GameMode.ENDLESS
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        // Left: health, convoy / chapter label
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.width(168.dp)) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Shield, null, tint = if (hud.hp > 35) RiftVenom else RiftCrimson, modifier = Modifier.size(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(modifier = Modifier.width(118.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.label_hp), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftWhite)
                        Text("${hud.hp}/${hud.maxHp}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = if (hud.hp > 35) RiftAmberBright else RiftCrimson)
                    }
                    Box(
                        modifier = Modifier
                            .width(118.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF140D1B))
                            .border(1.dp, RiftWhite.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                    ) {
                        val trailRatio = (hud.displayedHp / hud.maxHp.toFloat()).coerceIn(0f, 1f)
                        val hpRatio = (hud.hp / hud.maxHp.toFloat()).coerceIn(0f, 1f)
                        Box(Modifier.fillMaxWidth(trailRatio).height(11.dp).background(RiftEmber))
                        Box(
                            Modifier.fillMaxWidth(hpRatio).height(11.dp).background(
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
            // ECHO SHIFT meter and Living Rift adaptation pips
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, if (hud.echoActive) RiftCyan else RiftPanelBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("echo_meter"),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.width(118.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("ECHO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (i < hud.echoAdaptStacks) RiftCrimson else Color(0xFF2A2433))
                                    .testTag("echo_adapt_pip_$i")
                            )
                        }
                        Spacer(Modifier.width(3.dp))
                        Text(
                            when {
                                hud.echoActive -> "SHIFT %.1fs".format(hud.echoTimeLeft)
                                hud.echoReady -> "READY"
                                else -> "${hud.echoCharge.toInt()}%"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = if (hud.echoReady || hud.echoActive) RiftCyan else RiftMutedText,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF140D1B))
                ) {
                    val ratio = if (hud.echoActive) {
                        (hud.echoTimeLeft / GameConstants.ECHO_DURATION).coerceIn(0f, 1f)
                    } else {
                        (hud.echoCharge / GameConstants.ECHO_MAX_CHARGE).coerceIn(0f, 1f)
                    }
                    Box(
                        Modifier
                            .fillMaxWidth(ratio)
                            .height(7.dp)
                            .background(
                                if (hud.echoActive) {
                                    Brush.horizontalGradient(listOf(RiftCyan, RiftWhite))
                                } else {
                                    val fill = if (hud.echoReady) RiftCyan else RiftAmber
                                    Brush.horizontalGradient(listOf(fill, fill))
                                }
                            )
                    )
                }
            }
            if (hud.showEscort) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(RiftPanelFill)
                        .border(1.dp, RiftAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("CONVOY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftAmberBright)
                    val ratio = if (hud.escortMaxHp > 0) (hud.escortHp / hud.escortMaxHp.toFloat()).coerceIn(0f, 1f) else 0f
                    Box(Modifier.width(84.dp).height(8.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF140D1B))) {
                        Box(Modifier.fillMaxWidth(ratio).height(8.dp).background(if (ratio > 0.4f) RiftAmber else RiftCrimson))
                    }
                    Text("${hud.escortHp}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftWhite)
                }
            } else {
                Text(
                    text = if (isEndless) "ENDLESS SURVIVAL" else "CH ${hud.chapterNumber.toString().padStart(2, '0')} // ${hud.chapterTitle}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = RiftMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }

        // Center: objective panel + boss bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.width(236.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("objective_panel"),
            ) {
                Row(modifier = Modifier.width(200.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        hud.objectiveLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = RiftCyan,
                    )
                    if (isEndless) {
                        Text(
                            "${hud.wave}W  ${formatTime(hud.survivalSeconds)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = RiftAmberBright,
                        )
                    }
                }
                Text(
                    hud.objectiveDetail,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (hud.objectiveComplete) RiftVenom else RiftWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF140D1B))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(hud.objectiveProgress.coerceIn(0f, 1f))
                            .height(7.dp)
                            .background(if (hud.objectiveComplete) RiftVenom else RiftCyan)
                    )
                }
            }
            if (hud.bossVisible) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("boss_bar"),
                ) {
                    Text(hud.bossName, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftEmber)
                    Box(
                        modifier = Modifier
                            .width(216.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xDD140D1B))
                            .border(1.dp, RiftEmber.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    ) {
                        val ratio = if (hud.bossMaxHp > 0) (hud.bossHp / hud.bossMaxHp.toFloat()).coerceIn(0f, 1f) else 0f
                        Box(Modifier.fillMaxWidth(ratio).height(10.dp).background(Brush.horizontalGradient(listOf(RiftCrimson, RiftEmber, RiftAmber))))
                    }
                }
            }
        }

        // Right: score, mute, pause
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftAmber.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("score_display"),
            ) {
                Text(stringResource(R.string.label_score), style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftMutedText)
                Text("%05d".format(hud.score), style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp), color = RiftAmberBright)
                if (isEndless) {
                    Text("K ${hud.kills}  BEST ${hud.highScore}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftCyan)
                }
            }
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(9.dp))
                    .testTag("hud_mute_button"),
            ) {
                Icon(
                    imageVector = if (hud.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = if (hud.muted) RiftMutedText else RiftCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(RiftPanelFill)
                    .border(2.dp, RiftCyan.copy(alpha = 0.8f), RoundedCornerShape(9.dp))
                    .testTag("pause_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = stringResource(R.string.cd_pause),
                    tint = RiftWhite,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun FieldDialogueOverlay(line: CampaignLine) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 78.dp, start = 150.dp, end = 150.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xEE0B0E18))
                .border(1.5.dp, RiftCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("field_dialogue"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                Text("${line.channel} // ${line.speaker}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftCyan)
                Text(line.text, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 15.sp), color = RiftWhite, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun TutorialOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC080A12))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = RiftPanelFill,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .border(2.dp, RiftCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("FIELD MANUAL // ELIAS VOSS — WRAITH", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 13.sp), color = RiftCyan)
                Text("• MOVE: drag the left joystick. JUMP and DUCK on the right. Hold FIRE to shoot in the facing direction.", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftWhite)
                Text("• DUCK under flying creatures and low shots. JUMP over lunging ground creatures.", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftWhite)
                Text("• ECHO: hits and kills fill the ECHO meter. Tap ECHO to slow the world and replay your last 3 seconds as a ghost. Each shift makes the Rift faster, up to 3 times.", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftWhite)
                Text("• WATCH THE TOP BAR: health, mission objective and progress. Green medkits restore health. Gold chips are evidence.", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftWhite)
                Text("• CHECKPOINTS SAVE AUTOMATICALLY at safe points. Pause or close the app and CONTINUE CAMPAIGN resumes from the last checkpoint.", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftWhite)
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(38.dp).testTag("tutorial_dismiss_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                ) { Text("GOT IT", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    hud: GameHudSnapshot,
    muted: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val isEndless = hud.mode == GameMode.ENDLESS
    OverlayModalCard(title = stringResource(R.string.label_paused), accent = RiftCyan) {
        Text(
            if (isEndless) "ENDLESS SURVIVAL" else "CH ${hud.chapterNumber.toString().padStart(2, '0')} — ${hud.chapterTitle}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = RiftMutedText,
        )
        StatRow(stringResource(R.string.label_score), hud.score.toString(), RiftAmberBright)
        StatRow(stringResource(R.string.label_kills), hud.kills.toString(), RiftCyan)
        if (isEndless) {
            StatRow("WAVE / TIME", "${hud.wave} / ${formatTime(hud.survivalSeconds)}", RiftWhite)
        } else {
            StatRow("OBJECTIVE", hud.objectiveDetail, RiftCyan)
            Text("Saved at last checkpoint", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftMutedText)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(42.dp).testTag("resume_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp))
            }
            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.2f).height(42.dp).testTag("pause_restart_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Icon(Icons.Filled.Refresh, null, tint = RiftAmber, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEndless) "RESTART RUN" else "RESTART CHECKPOINT", style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftAmber)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onToggleMute,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(40.dp).testTag("pause_mute_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Icon(if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, null, tint = RiftWhite, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(if (muted) "MUTED" else "SOUND ON", style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftWhite)
            }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(40.dp).testTag("pause_menu_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftMutedText)
            }
        }
    }
}

@Composable
fun DefeatOverlay(
    outcome: MissionOutcome,
    hud: GameHudSnapshot,
    onRetryCheckpoint: () -> Unit,
    onRestartChapter: () -> Unit,
    onMenu: () -> Unit,
) {
    OverlayModalCard(title = stringResource(R.string.label_game_over), accent = RiftCrimson) {
        Text("CH ${outcome.chapter.toString().padStart(2, '0')} — ${outcome.title}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftMutedText)
        Text(outcome.defeatReason, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp), color = RiftEmber)
        StatRow(stringResource(R.string.label_score), hud.score.toString(), RiftAmberBright)
        StatRow(stringResource(R.string.label_kills), hud.kills.toString(), RiftCyan)
        if (hud.objectiveDetail.isNotBlank()) StatRow("OBJECTIVE", hud.objectiveDetail, RiftWhite)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onRetryCheckpoint,
            colors = ButtonDefaults.buttonColors(containerColor = RiftAmber, contentColor = RiftDeepPlum),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(42.dp).testTag("retry_button"),
        ) {
            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("RETRY FROM CHECKPOINT", style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp))
        }
        Text("Restores the last safe checkpoint.", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftMutedText)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onRestartChapter,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(38.dp).testTag("defeat_restart_button"),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) { Text("RESTART CHAPTER", style = MaterialTheme.typography.titleMedium.copy(fontSize = 10.sp), color = RiftWhite) }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(38.dp).testTag("gameover_menu_button"),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) { Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium.copy(fontSize = 10.sp), color = RiftMutedText) }
        }
    }
}

@Composable
fun EndlessResultOverlay(
    outcome: MissionOutcome,
    state: UiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
) {
    val result = outcome.endlessResult ?: return
    OverlayModalCard(title = "RUN OVER", accent = RiftCrimson) {
        Text("ENDLESS SURVIVAL", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftMutedText)
        if (result.isNewBestScore) {
            Text(stringResource(R.string.label_new_record), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RiftAmberBright)
        }
        StatRow(stringResource(R.string.label_score), "${result.score}  (BEST ${state.endless.highScore})", RiftAmberBright)
        StatRow("WAVE REACHED", "${result.wave}  (BEST ${state.endless.bestWave})", RiftCyan)
        StatRow("TIME SURVIVED", "${formatTime(result.timeSeconds)}  (BEST ${formatTime(state.endless.bestTimeSeconds)})", RiftWhite)
        StatRow(stringResource(R.string.label_kills), "${result.kills}  (BEST ${state.endless.bestKills})", RiftVenom)
        if (outcome.newAchievements.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("ACHIEVEMENT UNLOCKED", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftAmberBright)
            outcome.newAchievements.forEach { a ->
                Text(a.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftWhite)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(containerColor = RiftAmber, contentColor = RiftDeepPlum),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(42.dp).testTag("retry_button"),
            ) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("PLAY AGAIN", style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp))
            }
            OutlinedButton(
                onClick = onMenu,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(42.dp).testTag("gameover_menu_button"),
            ) { Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp), color = RiftWhite) }
        }
    }
}

// ---------------------------------------------------------------------------
// Chapter aftermath, decisions and ending
// ---------------------------------------------------------------------------

@Composable
fun AftermathScreen(
    outcome: MissionOutcome,
    state: UiState,
    onChooseDecision: (String) -> Unit,
    onContinue: () -> Unit,
    onChapterSelect: () -> Unit,
    onProfile: () -> Unit,
) {
    val reward = outcome.reward
    val decision = outcome.decision
    val chosen = outcome.decisionChosen
    val canContinue = decision == null || chosen != null
    val scroll = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF060910), Color(0xFF121A2A), Color(0xFF070912))))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left: results and progression
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("CHAPTER ${outcome.chapter.toString().padStart(2, '0')} COMPLETE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftCyan)
                Text(outcome.title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 17.sp, lineHeight = 22.sp), color = RiftWhite)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(RiftAmber.copy(alpha = 0.2f))
                            .border(2.dp, RiftAmber, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(state.hud.finalRank, style = MaterialTheme.typography.displayMedium.copy(fontSize = 18.sp), color = RiftAmberBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatRow(stringResource(R.string.label_score), state.hud.score.toString(), RiftAmberBright)
                        StatRow(stringResource(R.string.label_kills), state.hud.kills.toString(), RiftCyan)
                        StatRow("HP BONUS", "+${state.hud.hpBonus}", RiftVenom)
                    }
                }
                if (reward != null) {
                    Spacer(Modifier.height(2.dp))
                    Text("SOLDIER REWARD", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftAmberBright)
                    StatRow("XP EARNED", "+${reward.xpAwarded}", RiftAmberBright)
                    StatRow("EVIDENCE FOUND", "${reward.evidenceFound}/${reward.evidenceTotal}", RiftCyan)
                    StatRow("LEVEL / POINTS", "LV ${reward.newLevel}  •  ${reward.pointsAfter} PTS", RiftWhite)
                    if (reward.perfect) {
                        Text("PERFECT EXTRACTION  •  +1 BONUS UPGRADE POINT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftVenom)
                    }
                    if (reward.bonusPoints > 0) {
                        Text("${reward.bonusPoints} upgrade point${if (reward.bonusPoints > 1) "s" else ""} available in SOLDIER PROFILE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftMutedText)
                    }
                }
                if (outcome.newAchievements.isNotEmpty()) {
                    Text("ACHIEVEMENT UNLOCKED", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftAmberBright)
                    outcome.newAchievements.forEach { a ->
                        Text("• ${a.title} — ${a.description}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onContinue,
                    enabled = canContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("aftermath_continue_button"),
                ) {
                    Text(
                        when {
                            !canContinue -> "MAKE YOUR DECISION"
                            outcome.nextChapter != null -> "CONTINUE TO CHAPTER ${outcome.nextChapter.toString().padStart(2, '0')}"
                            else -> "RETURN TO MAIN MENU"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onChapterSelect,
                        modifier = Modifier.weight(1f).height(34.dp).testTag("aftermath_chapters_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) { Text("CHAPTER SELECT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftWhite) }
                    OutlinedButton(
                        onClick = onProfile,
                        modifier = Modifier.weight(1f).height(34.dp).testTag("aftermath_profile_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) { Text("SOLDIER PROFILE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftAmberBright) }
                }
            }

            // Right: dialogue, decision, ending
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xEE0B0E18))
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                    .verticalScroll(scroll)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("AFTER ACTION REPORT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftCyan)
                outcome.aftermath.forEach { line ->
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("${line.channel} // ${line.speaker}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftAmberBright)
                        Text("“${line.text}”", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp), color = RiftWhite)
                    }
                }
                if (decision != null) {
                    Spacer(Modifier.height(2.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xEE181224))
                            .border(1.5.dp, RiftAmber.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("FIELD DECISION", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftAmberBright)
                        Text(decision.prompt, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp), color = RiftWhite)
                        if (chosen == null) {
                            DecisionButton(decision.optionA.label, decision.optionA.description, "decision_option_a") { onChooseDecision(decision.optionA.id) }
                            DecisionButton(decision.optionB.label, decision.optionB.description, "decision_option_b") { onChooseDecision(decision.optionB.id) }
                        } else {
                            val picked = if (chosen == decision.optionA.id) decision.optionA else decision.optionB
                            Text("DECISION: ${picked.label}", style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp), color = RiftCyan)
                            Text(outcome.decisionSummary, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 14.sp), color = RiftMutedText)
                        }
                    }
                }
                val ending = outcome.ending
                if (ending != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xEE0E1A24))
                            .border(2.dp, RiftCyan, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                            .testTag("campaign_ending"),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("CAMPAIGN ENDING  //  ${ending.tone}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftCyan)
                        Text(ending.title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp), color = RiftAmberBright)
                        Text(ending.summary, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp), color = RiftWhite)
                        if (ending.squadFate.isNotBlank()) {
                            Text(ending.squadFate, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftMutedText)
                        }
                    }
                } else if (outcome.isFinale && decision != null && chosen == null) {
                    Text("Make your final decision to reveal the campaign ending.", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RiftMutedText)
                }
            }
        }
    }
}

@Composable
private fun DecisionButton(label: String, description: String, tag: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xDD141C2A))
            .border(1.5.dp, RiftCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp), color = RiftCyan)
        Text(description, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 10.sp, lineHeight = 13.sp), color = RiftMutedText)
    }
}

@Composable
fun OverlayModalCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB100916))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = RiftPanelFill,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .widthIn(min = 280.dp, max = 440.dp)
                .fillMaxWidth()
                .border(2.dp, accent, RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 16.sp), color = accent, textAlign = TextAlign.Center)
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
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RiftMutedText, maxLines = 1)
        Text(text = value, style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp), color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

fun formatTime(seconds: Float): String {
    val total = seconds.coerceAtLeast(0f).toInt()
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}
