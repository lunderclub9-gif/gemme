package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RiftColorScheme = darkColorScheme(
    primary = RiftCyan,
    onPrimary = RiftDeepPlum,
    primaryContainer = RiftCyanDark,
    onPrimaryContainer = RiftWhite,
    secondary = RiftAmber,
    onSecondary = RiftDeepPlum,
    secondaryContainer = RiftTerracotta,
    onSecondaryContainer = RiftWhite,
    tertiary = RiftEmber,
    onTertiary = RiftWhite,
    background = RiftDeepPlum,
    onBackground = RiftWhite,
    surface = RiftNightSurface,
    onSurface = RiftWhite,
    surfaceVariant = RiftRust,
    onSurfaceVariant = RiftMutedText,
    error = RiftCrimson,
    onError = RiftWhite,
    outline = RiftPanelBorder,
)

@Composable
fun RiftRunnerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RiftColorScheme,
        typography = Typography,
        content = content,
    )
}
