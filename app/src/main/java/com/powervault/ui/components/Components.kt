package com.powervault.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import com.powervault.ui.theme.PVColors

// ─── PV Button ───────────────────────────────────────────────────────────────

@Composable
fun PVButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) {
    val bg = when (variant) {
        ButtonVariant.PRIMARY   -> Brush.horizontalGradient(listOf(PVColors.Primary, PVColors.GradientEnd))
        ButtonVariant.SECONDARY -> Brush.horizontalGradient(listOf(PVColors.Secondary, PVColors.SecondaryDim))
        ButtonVariant.GHOST     -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
        ButtonVariant.DANGER    -> Brush.horizontalGradient(listOf(PVColors.Error, Color(0xFFCC2030)))
    }
    val textColor = if (variant == ButtonVariant.GHOST) PVColors.Primary else PVColors.TextOnAccent

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) bg else Brush.horizontalGradient(listOf(PVColors.Overlay, PVColors.Overlay)))
            .border(
                width = if (variant == ButtonVariant.GHOST) 1.dp else 0.dp,
                color = if (variant == ButtonVariant.GHOST) PVColors.Primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = PVColors.TextOnAccent,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                color = if (enabled) textColor else PVColors.TextTertiary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

enum class ButtonVariant { PRIMARY, SECONDARY, GHOST, DANGER }

// ─── PV Text Field ────────────────────────────────────────────────────────────

@Composable
fun PVTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isPassword: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorText: String = ""
) {
    var showPassword by remember { mutableStateOf(false) }
    val visualTransformation = if (isPassword && !showPassword)
        PasswordVisualTransformation()
    else
        VisualTransformation.None

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isError) PVColors.Error else PVColors.TextSecondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PVColors.SurfaceElevated)
                .border(
                    width = 1.dp,
                    color = if (isError) PVColors.Error else PVColors.Border,
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = PVColors.TextPrimary),
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (leadingIcon != null) 48.dp else 16.dp,
                        end = if (isPassword) 48.dp else 16.dp,
                        top = 16.dp,
                        bottom = 16.dp
                    )
            ) { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PVColors.TextTertiary
                    )
                }
                innerTextField()
            }

            leadingIcon?.let {
                Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp)) {
                    it()
                }
            }

            if (isPassword) {
                IconButton(
                    onClick = { showPassword = !showPassword },
                    modifier = Modifier.align(Alignment.CenterEnd).size(40.dp)
                ) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = PVColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (isError && errorText.isNotEmpty()) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = PVColors.Error,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

// ─── Status Badge ─────────────────────────────────────────────────────────────

@Composable
fun StatusBadge(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─── Pulsing Glow Dot ─────────────────────────────────────────────────────────

@Composable
fun PulsingDot(color: Color, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Canvas(modifier = modifier.size(10.dp)) {
        drawCircle(color = color.copy(alpha = alpha * 0.4f), radius = size.minDimension / 2 * scale)
        drawCircle(color = color, radius = size.minDimension / 3)
    }
}

// ─── Glowing Card ─────────────────────────────────────────────────────────────

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    glowColor: Color = PVColors.Primary,
    showGlow: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier) {
        if (showGlow) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(4.dp)
                    .blur(12.dp)
                    .background(glowColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PVColors.Surface)
                .border(
                    width = 1.dp,
                    color = if (showGlow) glowColor.copy(alpha = 0.4f) else PVColors.Border,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(20.dp),
            content = content
        )
    }
}

// ─── Screen Header ────────────────────────────────────────────────────────────

@Composable
fun PVTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = PVColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = PVColors.TextPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary)
            }
        }
        Row(content = actions)
    }
}
