package com.powervault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PVDarkColorScheme = darkColorScheme(
    primary           = PVColors.Primary,
    onPrimary         = PVColors.TextOnAccent,
    primaryContainer  = PVColors.PrimaryContainer,
    onPrimaryContainer= PVColors.Primary,
    secondary         = PVColors.Secondary,
    onSecondary       = PVColors.TextOnAccent,
    background        = PVColors.Background,
    onBackground      = PVColors.TextPrimary,
    surface           = PVColors.Surface,
    onSurface         = PVColors.TextPrimary,
    surfaceVariant    = PVColors.SurfaceVariant,
    onSurfaceVariant  = PVColors.TextSecondary,
    error             = PVColors.Error,
    onError           = PVColors.TextPrimary,
    outline           = PVColors.Border,
    outlineVariant    = PVColors.BorderSubtle
)

@Composable
fun PowerVaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PVDarkColorScheme,
        typography  = PVTypography,
        content     = content
    )
}
