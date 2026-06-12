package com.pab.akcell.ui.screen.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    navController: NavHostController
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val success = viewModel.isSuccess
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

    LaunchedEffect(success) {
        if (success) showDialog = true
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

            // ── Brand wordmark ────────────────────────────────────────────────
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
                text = "CREATE ACCOUNT",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = primaryRed.copy(alpha = 0.85f)
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            // thin gradient divider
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

            // ── Register card ─────────────────────────────────────────────────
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
                        text = "Join Us",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Experience the smart digital solution",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 28.dp)
                    )

                    // Username
                    ModernAuthTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        icon = Icons.Default.Person,
                        primaryColor = primaryRed
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Email
                    ModernAuthTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        icon = Icons.Default.Email,
                        primaryColor = primaryRed
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password
                    ModernAuthTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        icon = Icons.Default.Lock,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible },
                        primaryColor = primaryRed
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Confirm Password
                    ModernAuthTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Confirm Password",
                        icon = Icons.Default.GppGood,
                        isPassword = true,
                        passwordVisible = confirmPasswordVisible,
                        onPasswordToggle = { confirmPasswordVisible = !confirmPasswordVisible },
                        primaryColor = primaryRed
                    )

                    // Error message
                    if (error != null) {
                        Text(
                            text = error,
                            color = primaryRed,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .align(Alignment.Start)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Register button
                    Button(
                        onClick = { viewModel.register(username, email, password, confirmPassword) },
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
                                text = "CREATE ACCOUNT",
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Sign in link ──────────────────────────────────────────────────
            TextButton(onClick = { navController.navigate("login") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Already a member? ", color = Color.White.copy(alpha = 0.35f), fontSize = 13.sp)
                    Text("Sign In", color = primaryRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // ── Success dialog ────────────────────────────────────────────────────
        if (showDialog) {
            SuccessDialog(
                message = "Your account has been successfully created.\nPlease login to start your journey.",
                primaryColor = primaryRed,
                onDismiss = {
                    showDialog = false
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
    }
}