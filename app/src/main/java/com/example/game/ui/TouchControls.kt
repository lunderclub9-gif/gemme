package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.RiftAmber
import com.example.ui.theme.RiftCyan
import com.example.ui.theme.RiftDeepPlum
import com.example.ui.theme.RiftEmber
import com.example.ui.theme.RiftVenom
import com.example.ui.theme.RiftWhite
import kotlin.math.hypot

@Composable
fun TouchControlsOverlay(
    onMoveX: (Float) -> Unit,
    onJumpChanged: (Boolean) -> Unit,
    onCrouchChanged: (Boolean) -> Unit,
    onShootChanged: (Boolean) -> Unit,
    onEchoChanged: (Boolean) -> Unit,
    onWeaponSwitch: () -> Unit = {},
    onMedkit: () -> Unit = {},
    onMine: () -> Unit = {},
    onDrone: () -> Unit = {},
    onShield: () -> Unit = {},
    modifier: Modifier = Modifier,
    controlScale: Float = 1f,
    controlAlpha: Float = 0.75f,
) {
    val scale = controlScale.coerceIn(0.75f, 1.3f)
    val alpha = controlAlpha.coerceIn(0.3f, 1f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SmallEquipmentButton("WPN", RiftCyan, controlScale, controlAlpha, onWeaponSwitch)
            SmallEquipmentButton("MED", RiftVenom, controlScale, controlAlpha, onMedkit)
            SmallEquipmentButton("MINE", RiftAmber, controlScale, controlAlpha, onMine)
            SmallEquipmentButton("DRONE", RiftCyan, controlScale, controlAlpha, onDrone)
            SmallEquipmentButton("SHIELD", RiftWhite, controlScale, controlAlpha, onShield)
        }
        // Left-side Virtual Joystick
        VirtualJoystick(
            onMoveX = onMoveX,
            scale = scale,
            alpha = alpha,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .testTag("joystick_control"),
        )

        // Right-side Ergonomic Action Cluster (Crouch, Jump, Fire)
        Row(
            modifier = Modifier.align(Alignment.BottomEnd),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ActionTouchButton(
                    label = stringResource(R.string.btn_echo),
                    icon = Icons.Filled.Bolt,
                    accent = RiftCyan,
                    sizeDp = 56.dp,
                    scale = scale,
                    alpha = alpha,
                    contentDesc = stringResource(R.string.cd_echo),
                    testTag = "echo_button",
                    onPressedChange = onEchoChanged,
                )
                ActionTouchButton(
                    label = stringResource(R.string.btn_jump),
                    icon = Icons.Filled.ArrowUpward,
                    accent = RiftCyan,
                    sizeDp = 64.dp,
                    scale = scale,
                    alpha = alpha,
                    contentDesc = stringResource(R.string.cd_jump),
                    testTag = "jump_button",
                    onPressedChange = onJumpChanged,
                )
                ActionTouchButton(
                    label = stringResource(R.string.btn_crouch),
                    icon = Icons.Filled.ArrowDownward,
                    accent = RiftAmber,
                    sizeDp = 58.dp,
                    scale = scale,
                    alpha = alpha,
                    contentDesc = stringResource(R.string.cd_crouch),
                    testTag = "crouch_button",
                    onPressedChange = onCrouchChanged,
                )
            }
            ActionTouchButton(
                label = stringResource(R.string.btn_shoot),
                icon = Icons.Filled.GpsFixed,
                accent = RiftEmber,
                sizeDp = 82.dp,
                scale = scale,
                alpha = alpha,
                contentDesc = stringResource(R.string.cd_shoot),
                testTag = "shoot_button",
                onPressedChange = onShootChanged,
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMoveX: (Float) -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    alpha: Float = 0.75f,
) {
    val outerSize = 128.dp * scale
    val maxRadiusPx = with(LocalDensity.current) { 42.dp.toPx() * scale }
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    var active by remember { mutableStateOf(false) }
    val cd = stringResource(R.string.cd_joystick)

    Box(
        modifier = modifier
            .size(outerSize)
            .semantics { contentDescription = cd }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    active = true
                    fun applyOffset(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clamped = if (dist > maxRadiusPx) maxRadiusPx / dist else 1f
                        knobX = dx * clamped
                        knobY = dy * clamped
                        onMoveX((knobX / maxRadiusPx).coerceIn(-1f, 1f))
                    }
                    applyOffset(down.position)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            break
                        }
                        change.consume()
                        applyOffset(change.position)
                    }
                    active = false
                    knobX = 0f
                    knobY = 0f
                    onMoveX(0f)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            // Base plate
            drawCircle(
                color = RiftDeepPlum.copy(alpha = (if (active) 0.72f else 0.50f) * alpha.coerceAtLeast(0.35f)),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = if (active) RiftCyan.copy(alpha = 0.85f) else RiftWhite.copy(alpha = 0.35f),
                radius = radius - 2f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()),
            )
            // Left / Right directional ticks
            drawCircle(RiftWhite.copy(alpha = 0.45f), 4.dp.toPx(), Offset(center.x - radius * 0.68f, center.y))
            drawCircle(RiftWhite.copy(alpha = 0.45f), 4.dp.toPx(), Offset(center.x + radius * 0.68f, center.y))
            // Thumb knob
            val knobCenter = Offset(center.x + knobX, center.y + knobY)
            drawCircle(
                color = if (active) RiftCyan.copy(alpha = 0.9f * alpha) else RiftAmber.copy(alpha = 0.78f * alpha),
                radius = 25.dp.toPx() * scale,
                center = knobCenter,
            )
            drawCircle(
                color = RiftDeepPlum.copy(alpha = 0.7f),
                radius = 11.dp.toPx(),
                center = knobCenter,
            )
        }
    }
}

@Composable
private fun ActionTouchButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    sizeDp: Dp,
    contentDesc: String,
    testTag: String,
    onPressedChange: (Boolean) -> Unit,
    scale: Float = 1f,
    alpha: Float = 0.75f,
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(sizeDp * scale)
            .clip(CircleShape)
            .background(
                color = if (pressed) accent.copy(alpha = 0.88f) else RiftDeepPlum.copy(alpha = 0.62f * alpha.coerceAtLeast(0.4f)),
            )
            .border(
                width = if (pressed) 3.dp else 2.5.dp,
                color = if (pressed) RiftWhite else accent.copy(alpha = 0.9f),
                shape = CircleShape,
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressedChange(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (pressed) RiftDeepPlum else accent,
                modifier = Modifier.size(if (sizeDp >= 78.dp) 30.dp else 22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (pressed) RiftDeepPlum else RiftWhite,
            )
        }
    }
}

@Composable
private fun SmallEquipmentButton(
    label: String,
    accent: Color,
    scale: Float,
    alpha: Float,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(28.dp * scale)
            .clip(RoundedCornerShape(8.dp))
            .background(RiftDeepPlum.copy(alpha = 0.62f * alpha.coerceAtLeast(0.4f)))
            .border(1.5.dp, accent.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = accent,
        )
    }
}
