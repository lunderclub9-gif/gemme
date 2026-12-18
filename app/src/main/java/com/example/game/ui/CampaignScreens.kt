package com.example.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CampaignLine
import com.example.game.RiftCampaign
import com.example.game.SoldierProgress
import com.example.ui.theme.RiftAmberBright
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftMutedText
import com.example.ui.theme.RiftPanelFill
import com.example.ui.theme.RiftWhite

@Composable
fun CampaignIntroScreen(onDeploy: () -> Unit, onBack: () -> Unit) {
    var lineIndex by remember { mutableIntStateOf(-1) }
    val mission = RiftCampaign.mission(1)!!
    val lastLine = mission.dialogue.lastIndex
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF05070D), Color(0xFF171322), Color(0xFF080A12)))
        ).padding(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().border(1.dp, RiftCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .background(RiftPanelFill.copy(alpha = 0.94f), RoundedCornerShape(14.dp)).padding(22.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("RIFT UNIT // CLASSIFIED", color = RiftCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("2049 — THE FIRST 36 HOURS", color = RiftAmberBright, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("THE LAST SIGNAL", color = RiftWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("KESTREL CITY  /  SECTOR 09  /  QUARANTINE ZONE", color = RiftMutedText, fontSize = 10.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "Thirty-six hours after the breach, Kestrel City has gone silent. A military distress beacon is still transmitting from inside the quarantine zone.",
                color = RiftWhite, fontSize = 15.sp, lineHeight = 22.sp,
            )
            Spacer(Modifier.height(6.dp))
            if (lineIndex >= 0) {
                val line: CampaignLine = mission.dialogue[lineIndex]
                Text("INCOMING RADIO // ${line.speaker}", color = RiftCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("“${line.text}”", color = RiftWhite, fontSize = 16.sp, lineHeight = 23.sp)
            } else {
                Text("RADIO CHANNEL OPENING…", color = RiftMutedText, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text("OBJECTIVE", color = RiftAmberBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(mission.objective, color = RiftWhite, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("BACK TO MENU") }
                Button(
                    onClick = { if (lineIndex < lastLine) lineIndex++ else onDeploy() },
                    modifier = Modifier.weight(1f).testTag("campaign_continue_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RiftCyan, contentColor = RiftDeepPlum),
                ) {
                    Text(if (lineIndex < lastLine) "NEXT TRANSMISSION" else "DEPLOY")
                }
            }
        }
    }
}

@Composable
fun SoldierGrowthScreen(
    progress: SoldierProgress,
    onUpgrade: (String) -> Unit,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xF2090B12)).padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().border(1.dp, RiftAmberBright.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .background(RiftPanelFill, RoundedCornerShape(14.dp)).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("RIFT UNIT // PERSONNEL FILE", color = RiftCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("ELIAS VOSS  —  WRAITH", color = RiftWhite, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("LEVEL ${progress.level}     XP ${progress.xp}     UPGRADE POINTS ${progress.points}", color = RiftAmberBright, fontSize = 12.sp)
            Text("FIELD DEVELOPMENT", color = RiftMutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            UpgradeRow("VITALITY", "Increase maximum survivability", progress.vitality, progress.points, onUpgrade)
            UpgradeRow("WEAPON", "Improve weapon damage", progress.weapon, progress.points, onUpgrade)
            UpgradeRow("TACTICS", "Improve combat readiness", progress.tactics, progress.points, onUpgrade)
            Text("Upgrades are saved locally. Earn more points by completing campaign missions.", color = RiftMutedText, fontSize = 11.sp)
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().testTag("growth_continue_button")) { Text("RETURN TO MISSION") }
        }
    }
}

@Composable
private fun UpgradeRow(
    id: String,
    description: String,
    level: Int,
    points: Int,
    onUpgrade: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF171C29), RoundedCornerShape(9.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("$id  //  $level / 3", color = RiftWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(description, color = RiftMutedText, fontSize = 10.sp)
            }
            Button(
                onClick = { onUpgrade(id) },
                enabled = points > 0 && level < 3,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 5.dp),
            ) { Text("UPGRADE") }
        }
        LinearProgressIndicator(progress = { level / 3f }, modifier = Modifier.fillMaxWidth(), color = RiftCyan)
    }
}
