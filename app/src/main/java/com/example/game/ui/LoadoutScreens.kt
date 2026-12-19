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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameEngine
import com.example.game.RiftCampaign
import com.example.game.UiState
import com.example.ui.theme.RiftAmber
import com.example.ui.theme.RiftAmberBright
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftMutedText
import com.example.ui.theme.RiftPanelBorder
import com.example.ui.theme.RiftPanelFill
import com.example.ui.theme.RiftWhite

private val LoadoutBackground = androidx.compose.ui.graphics.Brush.verticalGradient(
    listOf(Color(0xFF060910), Color(0xFF121826), Color(0xFF070912)),
)

@Composable
fun LoadoutScreen(
    state: UiState,
    engine: GameEngine,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoadoutBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("LOADOUT", color = RiftCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("WEAPONS, ATTACHMENTS AND COSMETICS", color = RiftMutedText, fontSize = 9.sp)
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.height(32.dp).testTag("loadout_back_button")) {
                    Text("BACK", color = RiftWhite)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("WEAPONS", color = RiftAmberBright, fontWeight = FontWeight.Bold)
                Text("RIFLE // PISTOL // SHOTGUN // SMG", color = RiftWhite, fontSize = 11.sp)
                Text("Attachments: ${engine.attachments.size}", color = RiftMutedText, fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                Text("COSMETICS", color = RiftAmberBright, fontWeight = FontWeight.Bold)
                if (engine.cosmetics.isEmpty()) {
                    Text("No cosmetics unlocked.", color = RiftMutedText, fontSize = 9.sp)
                } else {
                    engine.cosmetics.forEach { cosmetic ->
                        Text("- ${cosmetic.id} (${cosmetic.slot})", color = RiftWhite, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryScreen(
    state: UiState,
    engine: GameEngine,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoadoutBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("INVENTORY", color = RiftCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("ITEMS AND SUPPLIES", color = RiftMutedText, fontSize = 9.sp)
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.height(32.dp).testTag("inventory_back_button")) {
                    Text("BACK", color = RiftWhite)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (engine.inventory.isEmpty()) {
                    Text("Inventory is empty.", color = RiftMutedText, fontSize = 10.sp)
                } else {
                    engine.inventory.forEach { item ->
                        Text("${item.id}: ${item.count}/${item.max}", color = RiftWhite, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EndingGalleryScreen(
    state: UiState,
    engine: GameEngine,
    onBack: () -> Unit,
) {
    val campaign = state.campaign
    val ending = RiftCampaign.resolveEnding(
        decisions = campaign.decisions,
        evidenceCount = campaign.evidence.size,
        rescued = campaign.rescued,
        allChaptersComplete = campaign.allComplete,
        corruption = engine.corruption,
        aftertraceCount = campaign.aftertraceEvents.size,
        relationshipTrust = campaign.relationshipStates.size,
        worldState = campaign.livingWorldChanges,
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoadoutBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ENDING GALLERY", color = RiftCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("CURRENT ENDING: ${ending.title}", color = RiftMutedText, fontSize = 9.sp)
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.height(32.dp).testTag("ending_gallery_back_button")) {
                    Text("BACK", color = RiftWhite)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RiftPanelFill)
                    .border(1.5.dp, RiftPanelBorder, RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(ending.title, color = RiftAmberBright, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("TONE: ${ending.tone}", color = RiftCyan, fontSize = 10.sp)
                Text(ending.summary, color = RiftWhite, fontSize = 11.sp)
                Text(ending.squadFate, color = RiftMutedText, fontSize = 9.sp)
            }
        }
    }
}