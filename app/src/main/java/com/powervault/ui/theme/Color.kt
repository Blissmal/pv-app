package com.powervault.ui.theme

import androidx.compose.ui.graphics.Color

// PowerVault Design System — Dark Industrial / Utility Aesthetic
object PVColors {
    // Backgrounds
    val Background       = Color(0xFF0A0C10)
    val Surface          = Color(0xFF111318)
    val SurfaceVariant   = Color(0xFF181C23)
    val SurfaceElevated  = Color(0xFF1E222C)
    val Overlay          = Color(0xFF252B38)

    // Accent — Electric Cyan
    val Primary          = Color(0xFF00D4FF)
    val PrimaryDim       = Color(0xFF00A8CC)
    val PrimaryGlow      = Color(0x2600D4FF)
    val PrimaryContainer = Color(0xFF003D4D)

    // Secondary — Amber Warning
    val Secondary        = Color(0xFFFFB020)
    val SecondaryDim     = Color(0xFFCC8C1A)
    val SecondaryGlow    = Color(0x26FFB020)

    // Status
    val Success          = Color(0xFF00E676)
    val SuccessGlow      = Color(0x2600E676)
    val SuccessContainer = Color(0xFF003920)
    val Error            = Color(0xFFFF4F5E)
    val ErrorGlow        = Color(0x26FF4F5E)
    val ErrorContainer   = Color(0xFF4D0010)
    val Warning          = Color(0xFFFFB020)

    // Text
    val TextPrimary      = Color(0xFFF0F4FF)
    val TextSecondary    = Color(0xFF8B95A8)
    val TextTertiary     = Color(0xFF4A5568)
    val TextOnAccent     = Color(0xFF000D12)

    // Border / Divider
    val Border           = Color(0xFF262D3A)
    val BorderSubtle     = Color(0xFF1A1F2B)
    val BorderAccent     = Color(0x5500D4FF)

    // Token specific
    val TokenActive      = Color(0xFF00E676)
    val TokenExpired     = Color(0xFF4A5568)
    val TokenRevoked     = Color(0xFFFF4F5E)

    // Gradient stops
    val GradientStart    = Color(0xFF00D4FF)
    val GradientEnd      = Color(0xFF0066FF)
}
