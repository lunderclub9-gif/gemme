package com.example.game.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameConstants
import com.example.game.GameSettings
import com.example.game.RiftCampaign
import com.example.game.SoldierProgress
import com.example.game.UiState
import com.example.ui.theme.RiftAmber
import com.example.ui.theme.RiftAmberBright
import com.example.ui.theme.RiftCrimson
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftMutedText
import com.example.ui.theme.RiftPanelBorder
import com.example.ui.theme.RiftPanelFill
import com.example.ui.theme.RiftVenom
import com.example.ui.theme.RiftWhite

private val ScreenBackground = Brush.verticalGradient(listOf(Color(0xFF060910), Color(0xFF121826), Color(0xFF070912)))

@Composable
private fun ScreenScaffold(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) { content() }
}

// ---------------------------------------------------------------------------
// Soldier profile and upgrades
// ---------------------------------------------------------------------------

@Composable
fun SoldierProfileScreen(
    state: UiState,
    onUpgrade: (String) -> Unit,
    onAchievements: () -> Unit,
    onBack: () -> Unit,
) {
    val campaign = state.campaign
    val soldier = campaign.soldier
    ScreenScaffold {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Left: personnel file and tracked statistics
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text("RIFT UNIT // PERSONNEL FILE", color = RiftCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(RiftCampaign.protagonist.name.uppercase() + " — " + RiftCampaign.protagonist.callsign, color = RiftWhite, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp))
                Text(RiftCampaign.protagonist.role.uppercase() + " // 2049", color = RiftMutedText, fontSize = 8.sp)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RiftAmber.copy(alpha = 0.18f))
                            .border(1.dp, RiftAmber, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("LEVEL ${soldier.level}", color = RiftAmberBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("XP ${soldier.xpIntoLevel()}/${soldier.xpForNextLevel()}", color = RiftWhite, fontSize = 9.sp)
                    Text("UPGRADE POINTS: ${soldier.points}", color = if (soldier.points > 0) RiftVenom else RiftMutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { soldier.levelProgress() },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = RiftAmber,
                    trackColor = Color(0xFF140D1B),
                )
                Spacer(Modifier.height(2.dp))
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("SERVICE RECORD", color = RiftCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    ProfileStat("CAMPAIGN PROGRESS", "${campaign.completedCount}/${RiftCampaign.CHAPTER_COUNT} CHAPTERS")
                    ProfileStat("MISSIONS COMPLETED", "${campaign.missionsCompleted}")
                    ProfileStat("ENEMIES DEFEATED", "${campaign.enemiesDefeated}")
                    ProfileStat("EVIDENCE COLLECTED", "${campaign.evidence.size}/${RiftCampaign.totalEvidenceCount()}")
                    ProfileStat("PERFECT EXTRACTIONS", "${campaign.perfectExtractions}")
                    ProfileStat("DEATHS", "${campaign.campaignDeaths}")
                    ProfileStat("ENDLESS BEST", "${state.endless.highScore}  •  WAVE ${state.endless.bestWave}  •  ${formatTime(state.endless.bestTimeSeconds)}")
                    ProfileStat("ENDLESS RUNS", "${state.endless.totalRuns}  •  KILLS ${state.endless.totalKills}")
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onAchievements,
                        modifier = Modifier.weight(1f).height(34.dp).testTag("profile_achievements_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) { Text("ACHIEVEMENTS", style = MaterialTheme.typography.titleMedium.copy(fontSize = 10.sp), color = RiftDeepPlum) }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(34.dp).testTag("profile_back_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) { Text("BACK", style = MaterialTheme.typography.titleMedium.copy(fontSize = 10.sp), color = RiftWhite) }
                }
            }

            // Right: upgrades that change real combat values
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xEE0B0E18))
                    .border(1.5.dp, RiftAmber.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("FIELD DEVELOPMENT", color = RiftAmberBright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                UpgradeCard(
                    id = "VITALITY",
                    tag = "upgrade_vitality",
                    rank = soldier.vitality,
                    points = soldier.points,
                    effect = "Maximum health: ${GameConstants.PLAYER_MAX_HP + soldier.vitalityBonusHp} HP  (+15 HP per rank)",
                    description = "Reinforced armour plating. Raises maximum health for every campaign chapter and Endless run.",
                    onUpgrade = onUpgrade,
                )
                UpgradeCard(
                    id = "WEAPON",
                    tag = "upgrade_weapon",
                    rank = soldier.weapon,
                    points = soldier.points,
                    effect = "Rifle damage: ${GameConstants.BULLET_DAMAGE + soldier.weaponDamageBonus} per shot  (+1 per rank)",
                    description = "Tuned rifle coils. Each bullet deals one extra point of damage. Armoured enemies reduce each hit by 1 (minimum 1).",
                    onUpgrade = onUpgrade,
                )
                UpgradeCard(
                    id = "TACTICS",
                    tag = "upgrade_tactics",
                    rank = soldier.tactics,
                    points = soldier.points,
                    effect = "Fire cooldown: %.3fs  (-8%% per rank)".format(GameConstants.SHOOT_COOLDOWN * soldier.cooldownMultiplier),
                    description = "Faster trigger discipline. Reduces the time between shots in every mode.",
                    onUpgrade = onUpgrade,
                )
                Text(
                    "Earn XP and upgrade points by completing campaign chapters. Endless Survival never grants campaign rewards.",
                    color = RiftMutedText,
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = RiftMutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, maxLines = 1)
        Text(value, color = RiftWhite, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun UpgradeCard(
    id: String,
    tag: String,
    rank: Int,
    points: Int,
    effect: String,
    description: String,
    onUpgrade: (String) -> Unit,
) {
    val maxRank = SoldierProgress.MAX_RANK
    val canUpgrade = points > 0 && rank < maxRank
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFF141C2A))
            .border(1.dp, if (rank >= maxRank) RiftCyan else RiftPanelBorder, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("$id  //  RANK $rank / $maxRank", color = RiftWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(effect, color = RiftCyan, fontSize = 9.sp)
                Text(description, color = RiftMutedText, fontSize = 8.sp, lineHeight = 11.sp)
            }
            Button(
                onClick = { onUpgrade(id) },
                enabled = canUpgrade,
                modifier = Modifier.height(32.dp).testTag(tag),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RiftAmber,
                    contentColor = RiftDeepPlum,
                    disabledContainerColor = Color(0xFF262232),
                    disabledContentColor = RiftMutedText,
                ),
            ) {
                Text(if (rank >= maxRank) "MAX" else "UPGRADE 1 PT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp))
            }
        }
        LinearProgressIndicator(
            progress = { rank / maxRank.toFloat() },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = RiftCyan,
            trackColor = Color(0xFF0B0E18),
        )
    }
}

// ---------------------------------------------------------------------------
// Settings
// ---------------------------------------------------------------------------

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onChange: (GameSettings) -> Unit,
    onBack: () -> Unit,
) {
    ScreenScaffold {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SETTINGS", color = RiftCyan, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp))
                    Text("RIFT RUNNER // OFFLINE CONFIGURATION", color = RiftMutedText, fontSize = 8.sp, letterSpacing = 0.8.sp)
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.height(32.dp).testTag("settings_back_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) { Text("BACK", style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftWhite) }
            }
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left: audio
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RiftPanelFill)
                        .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("AUDIO", color = RiftAmberBright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    SliderRow(
                        label = "MUSIC VOLUME",
                        value = settings.musicVolume.toFloat(),
                        valueRange = 0f..100f,
                        valueLabel = "${settings.musicVolume}%",
                        tag = "settings_music_slider",
                    ) { onChange(settings.copy(musicVolume = it.toInt())) }
                    SliderRow(
                        label = "SOUND EFFECTS VOLUME",
                        value = settings.sfxVolume.toFloat(),
                        valueRange = 0f..100f,
                        valueLabel = "${settings.sfxVolume}%",
                        tag = "settings_sfx_slider",
                    ) { onChange(settings.copy(sfxVolume = it.toInt())) }
                    ToggleRow("MUTE ALL AUDIO", settings.muted, "settings_mute_switch") { onChange(settings.copy(muted = it)) }
                    ToggleRow("HAPTIC FEEDBACK ON DAMAGE", settings.haptics, "settings_haptics_switch") { onChange(settings.copy(haptics = it)) }
                    Text(
                        "Audio is synthesised on the device. No music or sound file is downloaded. Gameplay works with sound off.",
                        color = RiftMutedText,
                        fontSize = 8.sp,
                        lineHeight = 11.sp,
                    )
                }
                // Right: graphics and controls
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RiftPanelFill)
                        .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("GRAPHICS AND CONTROLS", color = RiftAmberBright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    ToggleRow("HIGH QUALITY EFFECTS", settings.highQuality, "settings_graphics_switch") { onChange(settings.copy(highQuality = it)) }
                    ToggleRow("SCREEN SHAKE", settings.screenShake, "settings_shake_switch") { onChange(settings.copy(screenShake = it)) }
                    SliderRow(
                        label = "CONTROL SIZE",
                        value = settings.controlScalePercent.toFloat(),
                        valueRange = 75f..130f,
                        valueLabel = "${settings.controlScalePercent}%",
                        tag = "settings_control_size_slider",
                    ) { onChange(settings.copy(controlScalePercent = it.toInt())) }
                    SliderRow(
                        label = "CONTROL TRANSPARENCY",
                        value = settings.controlAlphaPercent.toFloat(),
                        valueRange = 30f..100f,
                        valueLabel = "${settings.controlAlphaPercent}%",
                        tag = "settings_control_alpha_slider",
                    ) { onChange(settings.copy(controlAlphaPercent = it.toInt())) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("FIELD MANUAL TUTORIAL", color = RiftWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        OutlinedButton(
                            onClick = { onChange(settings.copy(tutorialSeen = false)) },
                            modifier = Modifier.height(28.dp).testTag("settings_tutorial_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) { Text(if (settings.tutorialSeen) "SHOW AGAIN" else "SHOWN NEXT RUN", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = RiftCyan) }
                    }
                    Text("Settings save automatically and apply immediately.", color = RiftMutedText, fontSize = 8.sp, lineHeight = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    tag: String,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = RiftWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(valueLabel, color = RiftCyan, fontSize = 9.sp)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth().height(26.dp).testTag(tag),
            colors = SliderDefaults.colors(
                thumbColor = RiftCyan,
                activeTrackColor = RiftCyan,
                inactiveTrackColor = Color(0xFF2A2433),
            ),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = RiftWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            modifier = Modifier.height(24.dp).testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = RiftDeepPlum,
                checkedTrackColor = RiftCyan,
                uncheckedThumbColor = RiftMutedText,
                uncheckedTrackColor = Color(0xFF2A2433),
            ),
        )
    }
}

// ---------------------------------------------------------------------------
// Achievements
// ---------------------------------------------------------------------------

@Composable
fun AchievementsScreen(state: UiState, onBack: () -> Unit) {
    val unlockedCount = state.achievements.count { it.unlocked }
    ScreenScaffold {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ACHIEVEMENTS", color = RiftAmberBright, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 15.sp))
                    Text(
                        "UNLOCKED $unlockedCount / ${state.achievements.size}  •  LEVEL ${state.campaign.soldier.level}  •  CAMPAIGN ${state.campaign.completedCount}/12",
                        color = RiftMutedText,
                        fontSize = 8.sp,
                    )
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.height(32.dp).testTag("achievements_back_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) { Text("BACK", style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp), color = RiftWhite) }
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (column in 0 until 2) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RiftPanelFill)
                            .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        state.achievements.forEachIndexed { index, achievement ->
                            if (index % 2 == column) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (achievement.unlocked) Color(0xEE142232) else Color(0xAA0B0E18))
                                        .border(1.dp, if (achievement.unlocked) RiftCyan.copy(alpha = 0.7f) else Color(0xFF2A2433), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 6.dp)
                                        .testTag("achievement_${achievement.id}"),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            achievement.title,
                                            color = if (achievement.unlocked) RiftAmberBright else RiftMutedText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            if (achievement.unlocked) "UNLOCKED" else "LOCKED",
                                            color = if (achievement.unlocked) RiftVenom else RiftCrimson.copy(alpha = 0.8f),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(achievement.description, color = RiftWhite.copy(alpha = 0.85f), fontSize = 9.sp, lineHeight = 12.sp)
                                    Text(achievement.progressText, color = RiftCyan, fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
