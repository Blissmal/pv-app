package com.powervault.ui.auth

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.powervault.ui.components.*
import com.powervault.ui.theme.PVColors

@Composable
fun AuthScreen(viewModel: AuthViewModel, onAuthenticated: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var isLoginMode by remember { mutableStateOf(true) }

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) onAuthenticated()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PVColors.Background)
    ) {
        // Background grid pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSize = 40.dp.toPx()
            val lineColor = PVColors.Border.copy(alpha = 0.3f)
            var x = 0f
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.5f)
                x += gridSize
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5f)
                y += gridSize
            }
        }

        // Glow orb top
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-60).dp, y = (-80).dp)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(listOf(PVColors.Primary.copy(alpha = 0.15f), Color.Transparent))
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))

            // Logo area
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(PVColors.Primary.copy(alpha = 0.2f), PVColors.GradientEnd.copy(alpha = 0.2f))
                        )
                    )
                    .border(1.dp, PVColors.BorderAccent, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ElectricBolt, contentDescription = null,
                    tint = PVColors.Primary, modifier = Modifier.size(36.dp))
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "PowerVault",
                style = MaterialTheme.typography.displayMedium,
                color = PVColors.TextPrimary,
                fontWeight = FontWeight.Black
            )
            Text(
                "Virtual Power Token System",
                style = MaterialTheme.typography.bodyMedium,
                color = PVColors.TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(40.dp))

            // Tab switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PVColors.SurfaceVariant)
                    .padding(4.dp)
            ) {
                listOf("Sign In", "Sign Up").forEachIndexed { i, label ->
                    val selected = (i == 0) == isLoginMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) PVColors.Surface else Color.Transparent)
                            .border(
                                if (selected) 1.dp else 0.dp,
                                if (selected) PVColors.BorderAccent else Color.Transparent,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable { isLoginMode = (i == 0) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PVColors.Primary else PVColors.TextSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            AnimatedContent(
                targetState = isLoginMode,
                transitionSpec = {
                    fadeIn(tween(300)) + slideInHorizontally(
                        tween(300), initialOffsetX = { if (targetState) -it else it }
                    ) togetherWith
                    fadeOut(tween(200)) + slideOutHorizontally(
                        tween(200), targetOffsetX = { if (!targetState) -it else it }
                    )
                },
                label = "auth_form"
            ) { isLogin ->
                if (isLogin) LoginForm(viewModel, uiState)
                else RegisterForm(viewModel, uiState)
            }

            Spacer(Modifier.height(24.dp))

            // Disclaimer
            Text(
                "⚡ This is a virtual simulation for demonstration purposes only.\n" +
                "Not affiliated with any real power company.",
                style = MaterialTheme.typography.bodySmall,
                color = PVColors.TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(PVColors.SurfaceVariant)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun LoginForm(viewModel: AuthViewModel, uiState: AuthUiState) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PVTextField(
            value = email, onValueChange = { email = it },
            label = "EMAIL ADDRESS", placeholder = "you@example.com",
            keyboardType = KeyboardType.Email,
            leadingIcon = {
                Icon(Icons.Default.AlternateEmail, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp))
            }
        )
        PVTextField(
            value = password, onValueChange = { password = it },
            label = "PASSWORD", placeholder = "••••••••",
            isPassword = true,
            leadingIcon = {
                Icon(Icons.Default.Lock, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp))
            }
        )

        AnimatedVisibility(uiState.error != null) {
            uiState.error?.let { ErrorBanner(it) { viewModel.clearError() } }
        }

        PVButton(
            text = "SIGN IN",
            onClick = { viewModel.signIn(email, password) },
            isLoading = uiState.isLoading,
            enabled = email.isNotBlank() && password.length >= 6,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RegisterForm(viewModel: AuthViewModel, uiState: AuthUiState) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PVTextField(
            value = name, onValueChange = { name = it },
            label = "FULL NAME", placeholder = "John Kamau",
            leadingIcon = { Icon(Icons.Default.Person, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
        )
        PVTextField(
            value = phone, onValueChange = { phone = it },
            label = "PHONE NUMBER", placeholder = "07XX XXX XXX",
            keyboardType = KeyboardType.Phone,
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
        )
        PVTextField(
            value = email, onValueChange = { email = it },
            label = "EMAIL ADDRESS", placeholder = "you@example.com",
            keyboardType = KeyboardType.Email,
            leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
        )
        PVTextField(
            value = password, onValueChange = { password = it },
            label = "PASSWORD", placeholder = "Min. 6 characters",
            isPassword = true,
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = PVColors.TextTertiary, modifier = Modifier.size(18.dp)) }
        )

        AnimatedVisibility(uiState.error != null) {
            uiState.error?.let { ErrorBanner(it) { viewModel.clearError() } }
        }

        PVButton(
            text = "CREATE ACCOUNT",
            onClick = { viewModel.signUp(email, password, name, phone) },
            isLoading = uiState.isLoading,
            enabled = name.isNotBlank() && email.isNotBlank() && password.length >= 6,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ErrorBanner(message: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PVColors.ErrorContainer)
            .border(1.dp, PVColors.Error.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.ErrorOutline, null, tint = PVColors.Error, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = PVColors.Error, modifier = Modifier.weight(1f))
        IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, null, tint = PVColors.Error, modifier = Modifier.size(14.dp))
        }
    }
}
