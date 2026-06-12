package com.pab.akcell.ui.screen.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pab.akcell.data.local.entity.UserEntity
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    navController: NavHostController,
    onLoginSuccess: (UserEntity) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var loginMessage by remember { mutableStateOf("") }

    val result = viewModel.loginResult
    val error = viewModel.errorMessage

    val alphaAnim = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        launch { alphaAnim.animateTo(1f, tween(1000, easing = EaseOutQuart)) }
        launch { contentScale.animateTo(1f, tween(1000, easing = EaseOutQuart)) }
    }

    val bgColor      = Color(0xFF0A0A0E)
    val primaryRed   = Color(0xFFE53935)
    val surfaceColor = Color(0xFF16161E)

    LaunchedEffect(result) {
        result?.let {
            loginMessage = "Selamat datang kembali, ${it.username}!"
            showDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {

        // ── Ambient red glow top ──────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(320.dp)
                .alpha(0.18f)
                .blur(90.dp)
                .background(
                    Brush.verticalGradient(listOf(primaryRed, Color.Transparent))
                )
        )

        // ── Decorative concentric rings ───────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, 200.dp.toPx())
            listOf(130.dp, 190.dp, 250.dp).forEach { r ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.025f),
                    radius = r.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .alpha(alphaAnim.value)
                .scale(contentScale.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(88.dp))

            // ── Brand wordmark (no logo icon) ─────────────────────────────────
            Text(
                text = "AK CELL",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 8.sp,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SECURE LOGIN",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = primaryRed.copy(alpha = 0.85f)
                )
            )
            // thin gradient divider
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, primaryRed, Color.Transparent)
                        ),
                        RoundedCornerShape(1.dp)
                    )
            )

            Spacer(modifier = Modifier.height(48.dp))

            // ── Login card ────────────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = surfaceColor.copy(alpha = 0.85f),
                border = androidx.compose.foundation.BorderStroke(
                    0.5.dp, primaryRed.copy(alpha = 0.18f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome back",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Sign in to your account",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 28.dp)
                    )

                    // Username field
                    ModernAuthTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            viewModel.clearError()
                        },
                        label = "Username",
                        icon = Icons.Default.Person,
                        primaryColor = primaryRed
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password field
                    ModernAuthTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearError()
                        },
                        label = "Password",
                        icon = Icons.Default.Lock,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible },
                        primaryColor = primaryRed
                    )
                    // Error message
                    if (error != null) {
                        Text(
                            text = error,
                            color = primaryRed,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .align(Alignment.Start)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Login button
                    Button(
                        onClick = { viewModel.login(username, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryRed,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "LOGIN ACCOUNT",
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Register link ─────────────────────────────────────────────────
            TextButton(onClick = { navController.navigate("register") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("New here? ", color = Color.White.copy(alpha = 0.35f), fontSize = 13.sp)
                    Text(
                        "Create Account",
                        color = primaryRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // ── Success dialog ────────────────────────────────────────────────────
        if (showDialog) {
            SuccessDialog(
                message = loginMessage,
                primaryColor = primaryRed,
                onDismiss = {
                    showDialog = false
                    result?.let { onLoginSuccess(it) }
                }
            )
        }
    }
}