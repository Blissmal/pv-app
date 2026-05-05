package com.powervault.ui.token

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.powervault.domain.*
import com.powervault.ui.auth.AuthViewModel
import com.powervault.ui.components.*
import com.powervault.ui.payment.PaymentViewModel
import com.powervault.ui.theme.PVColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TokensScreen(
    authViewModel: AuthViewModel,
    paymentViewModel: PaymentViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val payState  by paymentViewModel.uiState.collectAsState()

    LaunchedEffect(authState.user?.uid) {
        authState.user?.uid?.let { paymentViewModel.loadUserData(it) }
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().background(PVColors.Background)) {
        PVTopBar(title = "My Tokens", subtitle = "${payState.tokens.size} token(s) total", onBack = onBack)

        if (payState.tokens.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Token, null, tint = PVColors.TextTertiary, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("No tokens yet", style = MaterialTheme.typography.headlineSmall, color = PVColors.TextSecondary)
                    Text("Purchase a plan to get your first token",
                        style = MaterialTheme.typography.bodyMedium, color = PVColors.TextTertiary)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                payState.tokens.forEach { token ->
                    TokenCard(token, dateFormat, onRevoke = { paymentViewModel.revokeToken(token.tokenId) })
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun TokenCard(token: PowerToken, dateFormat: SimpleDateFormat, onRevoke: () -> Unit) {
    var expanded   by remember { mutableStateOf(false) }
    var showRevoke by remember { mutableStateOf(false) }

    // Use .tokenStatus() — status field is String in Firestore model
    val ts = token.tokenStatus()

    val statusColor = when (ts) {
        TokenStatus.ACTIVE  -> PVColors.TokenActive
        TokenStatus.USED    -> PVColors.Secondary
        TokenStatus.EXPIRED -> PVColors.TokenExpired
        TokenStatus.REVOKED -> PVColors.TokenRevoked
    }
    val statusLabel = when (ts) {
        TokenStatus.ACTIVE  -> "Active"
        TokenStatus.USED    -> "Used"
        TokenStatus.EXPIRED -> "Expired"
        TokenStatus.REVOKED -> "Revoked"
    }

    GlowCard(showGlow = ts == TokenStatus.ACTIVE, glowColor = statusColor) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(statusColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (ts == TokenStatus.ACTIVE) Icons.Default.ElectricBolt else Icons.Default.Receipt,
                    null, tint = statusColor, modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(token.planId.replaceFirstChar { it.uppercase() } + " Plan",
                    style = MaterialTheme.typography.titleMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Text("${token.units} kWh • Expires ${dateFormat.format(token.expiresAt.toDate())}",
                    style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary)
            }
            StatusBadge(statusLabel, statusColor)
            Spacer(Modifier.width(8.dp))
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                null, tint = PVColors.TextTertiary, modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                HorizontalDivider(color = PVColors.Border)
                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(PVColors.Background)
                        .border(1.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOKEN CODE", style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (ts == TokenStatus.ACTIVE) token.token else "●●●● ●●●● ●●●● ●●●●",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
                            color = if (ts == TokenStatus.ACTIVE) statusColor else PVColors.TextTertiary,
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                        )
                        if (ts != TokenStatus.ACTIVE) {
                            Spacer(Modifier.height(6.dp))
                            Text("Token unavailable — ${statusLabel.lowercase()}",
                                style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    MetaItem("Created", dateFormat.format(token.createdAt.toDate()), Modifier.weight(1f))
                    MetaItem("Expires", dateFormat.format(token.expiresAt.toDate()), Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    MetaItem("Plan", token.planId.replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                    MetaItem("Units", "${token.units} kWh", Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(PVColors.SurfaceVariant).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PhonelinkLock, null, tint = PVColors.Secondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Device ID: ${token.deviceId.take(16)}...",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = PVColors.TextTertiary)
                }

                if (ts == TokenStatus.ACTIVE) {
                    Spacer(Modifier.height(12.dp))
                    if (!showRevoke) {
                        TextButton(onClick = { showRevoke = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Block, null, tint = PVColors.Error, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Revoke Token", color = PVColors.Error, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Text("Revoking removes this token permanently.",
                            style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PVButton("Cancel", { showRevoke = false }, Modifier.weight(1f), variant = ButtonVariant.GHOST)
                            PVButton("Revoke", { onRevoke(); showRevoke = false }, Modifier.weight(1f), variant = ButtonVariant.DANGER)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
