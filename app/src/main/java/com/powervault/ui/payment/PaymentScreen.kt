package com.powervault.ui.payment

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.powervault.domain.*
import com.powervault.ui.auth.AuthViewModel
import com.powervault.ui.components.*
import com.powervault.ui.theme.PVColors

@Composable
fun PaymentScreen(
    authViewModel: AuthViewModel,
    paymentViewModel: PaymentViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val payState by paymentViewModel.uiState.collectAsState()
    val userId = authState.user?.uid ?: return

    LaunchedEffect(payState.tokenState) {
        if (payState.tokenState is Result.Success) {
            kotlinx.coroutines.delay(1500)
            onSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PVColors.Background)
    ) {
        PVTopBar(
            title = "Buy Power Tokens",
            subtitle = "Select a plan to get started",
            onBack = onBack
        )

        AnimatedContent(
            targetState = payState.paymentState is Result.Loading || payState.tokenState is Result.Loading,
            label = "payment_content"
        ) { isProcessing ->
            if (isProcessing) {
                ProcessingScreen(payState)
            } else if (payState.tokenState is Result.Success) {
                SuccessScreen(payState.tokenState as Result.Success<PowerToken>)
            } else {
                PaymentForm(payState, paymentViewModel, userId)
            }
        }
    }
}

@Composable
private fun PaymentForm(
    state: PaymentUiState,
    vm: PaymentViewModel,
    userId: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Error banner
        (state.paymentState as? Result.Error)?.let { err ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PVColors.ErrorContainer)
                    .border(1.dp, PVColors.Error.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Warning, null, tint = PVColors.Error, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(err.message, style = MaterialTheme.typography.bodySmall, color = PVColors.Error)
            }
        }

        (state.tokenState as? Result.Error)?.let { err ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PVColors.ErrorContainer)
                    .border(1.dp, PVColors.Error.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, null, tint = PVColors.Error, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(err.message, style = MaterialTheme.typography.bodySmall, color = PVColors.Error)
            }
        }

        // ── Plan Selection ─────────────────────────────────────────────────
        Text("Choose Plan", style = MaterialTheme.typography.headlineSmall,
            color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PowerPlan.entries.forEach { plan ->
                PlanCard(
                    plan = plan,
                    isSelected = state.selectedPlan == plan,
                    onSelect = { vm.selectPlan(plan) }
                )
            }
        }

        // ── Payment Method ─────────────────────────────────────────────────
        Text("Payment Method", style = MaterialTheme.typography.headlineSmall,
            color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(PaymentMethod.MPESA, PaymentMethod.CARD, PaymentMethod.VOUCHER).forEach { method ->
                val selected = state.selectedMethod == method
                MethodChip(method, selected) { vm.selectMethod(method) }
            }
        }

        // Dynamic input based on payment method
        when (state.selectedMethod) {
            PaymentMethod.MPESA -> PVTextField(
                value = state.phoneOrCard,
                onValueChange = vm::updatePhoneOrCard,
                label = "M-PESA PHONE NUMBER",
                placeholder = "e.g. 0712345678",
                keyboardType = KeyboardType.Phone,
                leadingIcon = { Icon(Icons.Default.PhoneAndroid, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
            )
            PaymentMethod.CARD -> PVTextField(
                value = state.phoneOrCard,
                onValueChange = vm::updatePhoneOrCard,
                label = "CARD NUMBER",
                placeholder = "XXXX XXXX XXXX XXXX",
                keyboardType = KeyboardType.Number,
                leadingIcon = { Icon(Icons.Default.CreditCard, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
            )
            PaymentMethod.VOUCHER -> PVTextField(
                value = state.phoneOrCard,
                onValueChange = vm::updatePhoneOrCard,
                label = "VOUCHER CODE",
                placeholder = "Enter your voucher code",
                leadingIcon = { Icon(Icons.Default.ConfirmationNumber, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
            )
        }

        // ── Summary + CTA ──────────────────────────────────────────────────
        state.selectedPlan?.let { plan ->
            Spacer(Modifier.height(4.dp))
            GlowCard(showGlow = true) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Plan", style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary)
                    Text(plan.label, style = MaterialTheme.typography.bodyMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Units", style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary)
                    Text("${plan.units} kWh", style = MaterialTheme.typography.bodyMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Valid for", style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary)
                    Text("${plan.validityDays} days", style = MaterialTheme.typography.bodyMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = PVColors.Border)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleMedium, color = PVColors.TextPrimary, fontWeight = FontWeight.Bold)
                    Text("KSh ${plan.price.toInt()}", style = MaterialTheme.typography.titleMedium, color = PVColors.Primary, fontWeight = FontWeight.Black)
                }
            }
        }

        PVButton(
            text = state.selectedPlan?.let { "PAY KSh ${it.price.toInt()}" } ?: "SELECT A PLAN",
            onClick = { vm.pay(userId) },
            enabled = state.selectedPlan != null && state.phoneOrCard.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )

        // Device lock info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PVColors.SurfaceVariant)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.PhonelinkLock, null, tint = PVColors.Secondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Tokens are locked to your device. A single token can only be active on one device at a time.",
                style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary
            )
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun PlanCard(plan: PowerPlan, isSelected: Boolean, onSelect: () -> Unit) {
    val isPopular = plan == PowerPlan.HOME

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) PVColors.PrimaryContainer else PVColors.Surface)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) PVColors.Primary else PVColors.Border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onSelect)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Units circle
            Box(
                modifier = Modifier.size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) PVColors.Primary.copy(alpha = 0.2f) else PVColors.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        plan.units.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isSelected) PVColors.Primary else PVColors.TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                    Text("kWh", style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) PVColors.PrimaryDim else PVColors.TextTertiary)
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(plan.label, style = MaterialTheme.typography.titleLarge,
                        color = if (isSelected) PVColors.Primary else PVColors.TextPrimary,
                        fontWeight = FontWeight.Bold)
                    if (isPopular) {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge("Popular", PVColors.Secondary)
                    }
                }
                Text(plan.description, style = MaterialTheme.typography.bodySmall,
                    color = PVColors.TextSecondary, modifier = Modifier.padding(top = 2.dp))
                Text("Valid ${plan.validityDays} days",
                    style = MaterialTheme.typography.labelSmall, color = PVColors.TextTertiary,
                    modifier = Modifier.padding(top = 4.dp))
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("KSh ${plan.price.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isSelected) PVColors.Primary else PVColors.TextPrimary,
                    fontWeight = FontWeight.Black)
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, null, tint = PVColors.Primary,
                        modifier = Modifier.size(20.dp).padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun RowScope.MethodChip(method: PaymentMethod, selected: Boolean, onClick: () -> Unit) {
    val (label, icon) = when (method) {
        PaymentMethod.MPESA   -> "M-PESA" to Icons.Default.PhoneAndroid
        PaymentMethod.CARD    -> "Card" to Icons.Default.CreditCard
        PaymentMethod.VOUCHER -> "Voucher" to Icons.Default.ConfirmationNumber
    }
    Row(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PVColors.PrimaryContainer else PVColors.Surface)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) PVColors.Primary else PVColors.Border,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) PVColors.Primary else PVColors.TextSecondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = if (selected) PVColors.Primary else PVColors.TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun ProcessingScreen(state: PaymentUiState) {
    val isPayment = state.paymentState is Result.Loading
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Spinning glow ring
            val angle by rememberInfiniteTransition(label = "spin").animateFloat(
                initialValue = 0f, targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
                label = "angle"
            )
            Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 60f), angle * 3)
                    )
                    drawArc(
                        color = PVColors.Primary,
                        startAngle = angle,
                        sweepAngle = 280f,
                        useCenter = false,
                        style = stroke
                    )
                }
                Icon(Icons.Default.ElectricBolt, null, tint = PVColors.Primary, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                if (isPayment) "Processing Payment..." else "Generating Token...",
                style = MaterialTheme.typography.headlineSmall,
                color = PVColors.TextPrimary, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isPayment) "Please wait while we verify your payment"
                else "Binding token to your device securely",
                style = MaterialTheme.typography.bodyMedium,
                color = PVColors.TextSecondary
            )
        }
    }
}

@Composable
private fun SuccessScreen(result: Result.Success<PowerToken>) {
    val token = result.data
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PVColors.SuccessContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = PVColors.Success, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Token Generated!", style = MaterialTheme.typography.headlineLarge,
                color = PVColors.TextPrimary, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Text("Your power token is now active and locked to this device",
                style = MaterialTheme.typography.bodyMedium, color = PVColors.TextSecondary,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))

            // Token box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PVColors.Surface)
                    .border(2.dp, PVColors.Success.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("YOUR TOKEN", style = MaterialTheme.typography.labelMedium, color = PVColors.TextTertiary)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        token.token,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = PVColors.Success,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("${token.units} kWh", style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary)
                        Text("•", color = PVColors.TextTertiary)
                        Text("Device locked", style = MaterialTheme.typography.bodySmall, color = PVColors.TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Redirecting to dashboard...",
                style = MaterialTheme.typography.bodySmall, color = PVColors.TextTertiary)
        }
    }
}
