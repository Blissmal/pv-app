package com.powervault.ui.dashboard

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.powervault.domain.*
import com.powervault.ui.auth.AuthViewModel
import com.powervault.ui.components.*
import com.powervault.ui.payment.PaymentViewModel
import com.powervault.ui.theme.PVColors

@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    paymentViewModel: PaymentViewModel,
    onBuyToken: () -> Unit,
    onViewTokens: () -> Unit,
    onSignOut: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val payState  by paymentViewModel.uiState.collectAsState()
    val user = authState.user

    LaunchedEffect(user?.uid) {
        user?.uid?.let { paymentViewModel.loadUserData(it) }
    }

    // Use .tokenStatus() since status is now stored as String
    val activeToken = payState.tokens.firstOrNull { it.tokenStatus() == TokenStatus.ACTIVE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PVColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PVColors.Surface, PVColors.Background)))
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 60.dp, y = (-40).dp)
                    .blur(60.dp)
                    .background(Brush.radialGradient(listOf(PVColors.Primary.copy(alpha = 0.1f), Color.Transparent)))
            )
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                            .background(PVColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ElectricBolt, null, tint = PVColors.Primary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("PowerVault", style = MaterialTheme.typography.titleLarge,
                            color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(user?.accountNumber ?: "Loading...",
                            style = MaterialTheme.typography.labelSmall, color = PVColors.Primary)
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Default.Logout, null, tint = PVColors.TextSecondary)
                    }
                }
                Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                    Text(
                        "Hey, ${user?.displayName?.split(" ")?.firstOrNull() ?: "there"} 👋",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PVColors.TextPrimary, fontWeight = FontWeight.Black
                    )
                    Text("Manage your virtual power tokens",
                        style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary)
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (activeToken != null) {
                ActiveTokenCard(token = activeToken, onRevoke = {
                    paymentViewModel.revokeToken(activeToken.tokenId)
                })
            } else {
                NoTokenCard(onBuyToken = onBuyToken)
            }

            Spacer(Modifier.height(4.dp))
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge,
                color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(Icons.Default.AddCard, "Buy\nTokens", PVColors.Primary, Modifier.weight(1f), onBuyToken)
                QuickAction(Icons.Default.Token, "My\nTokens", PVColors.Secondary, Modifier.weight(1f), onViewTokens)
                QuickAction(Icons.Default.Receipt, "History", PVColors.Success, Modifier.weight(1f), onViewTokens)
            }

            Spacer(Modifier.height(4.dp))
            Text("Overview", style = MaterialTheme.typography.titleLarge,
                color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Tokens", payState.tokens.size.toString(), "total purchased", PVColors.Primary, Modifier.weight(1f))
                StatCard(
                    "Spent",
                    "KSh ${payState.payments.sumOf { it.amount }.let {
                        if (it >= 1000) "%.1fK".format(it / 1000) else it.toInt().toString()
                    }}",
                    "total payments", PVColors.Secondary, Modifier.weight(1f)
                )
            }

            if (payState.payments.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Recent Payments", style = MaterialTheme.typography.titleLarge,
                    color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)
                payState.payments.take(3).forEach { PaymentItem(it) }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ActiveTokenCard(token: PowerToken, onRevoke: () -> Unit) {
    var showRevoke by remember { mutableStateOf(false) }
    val daysLeft = ((token.expiresAt.toDate().time - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0)

    GlowCard(showGlow = true, glowColor = PVColors.Success) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulsingDot(PVColors.Success)
            Spacer(Modifier.width(8.dp))
            Text("ACTIVE TOKEN", style = MaterialTheme.typography.labelMedium,
                color = PVColors.Success, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            StatusBadge("${daysLeft}d left", PVColors.Success)
        }
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(PVColors.Background)
                .border(1.dp, PVColors.Success.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TOKEN CODE", style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary)
                Spacer(Modifier.height(8.dp))
                Text(
                    token.token,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    ),
                    color = PVColors.Success, fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TokenMeta("UNITS", "${token.units} kWh")
            TokenMeta("PLAN", token.planId.replaceFirstChar { it.uppercase() })
            TokenMeta("DEVICE", "This device")
        }
        Spacer(Modifier.height(16.dp))
        if (!showRevoke) {
            TextButton(onClick = { showRevoke = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.DeleteForever, null, tint = PVColors.Error, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Revoke Token", color = PVColors.Error, style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Column {
                Text("Are you sure? This action cannot be undone.",
                    style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PVButton("Cancel", { showRevoke = false }, Modifier.weight(1f), variant = ButtonVariant.GHOST)
                    PVButton("Revoke", onRevoke, Modifier.weight(1f), variant = ButtonVariant.DANGER)
                }
            }
        }
    }
}

@Composable
private fun TokenMeta(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun NoTokenCard(onBuyToken: () -> Unit) {
    GlowCard {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)).background(PVColors.SurfaceElevated),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.PowerOff, null, tint = PVColors.TextTertiary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("No Active Token", style = MaterialTheme.typography.headlineSmall,
                color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Purchase a plan to receive your virtual power token",
                style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            PVButton("BUY TOKEN", onBuyToken, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun QuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String, color: Color, modifier: Modifier, onClick: () -> Unit
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(PVColors.Surface)
            .border(1.dp, PVColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = PVColors.TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 14.sp)
    }
}

@Composable
private fun StatCard(label: String, value: String, sub: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(14.dp)).background(PVColors.Surface)
        .border(1.dp, PVColors.Border, RoundedCornerShape(14.dp)).padding(16.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.Black)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = PVColors.TextTertiary)
    }
}

@Composable
private fun PaymentItem(payment: Payment) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PVColors.Surface)
            .border(1.dp, PVColors.Border, RoundedCornerShape(12.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(PVColors.SuccessContainer),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.CheckCircle, null, tint = PVColors.Success, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(payment.planId.replaceFirstChar { it.uppercase() } + " Plan",
                style = MaterialTheme.typography.titleMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(payment.reference, style = MaterialTheme.typography.bodySmall, color = PVColors.TextTertiary)
        }
        Text("KSh ${payment.amount.toInt()}", style = MaterialTheme.typography.titleMedium,
            color = PVColors.Success, fontWeight = FontWeight.Bold)
    }
}
