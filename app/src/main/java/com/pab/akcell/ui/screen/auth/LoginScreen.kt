package com.pab.akcell.ui.screen.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pab.akcell.R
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

    val bgColor = Color(0xFF0A0A0E)
    val primaryRed = Color(0xFFE53935)
    val surfaceColor = Color(0xFF16161E)

    // Handle Login Result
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
        // --- Ambient Background ---
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(400.dp)
                .alpha(0.15f)
                .blur(100.dp)
                .background(
                    Brush.verticalGradient(colors = listOf(primaryRed, Color.Transparent))
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, 180.dp.toPx())
            drawCircle(
                color = Color.White.copy(alpha = 0.03f),
                radius = 140.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.02f),
                radius = 200.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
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
            Spacer(modifier = Modifier.height(80.dp))

            // --- Brand Logo Section ---
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
                // Subtle Glow
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .blur(30.dp)
                        .alpha(0.3f)
                        .background(primaryRed, CircleShape)
                )
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    // Menggunakan ContentScale.Fit agar logo tidak gepeng (menjaga aspek rasio)
                    // Sambil tetap memaksimalkan ukuran di dalam kotak putih.
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "AK CELL Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "AK CELL",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp,
                    color = Color.White
                )
            )
            
            Text(
                text = "SECURE LOGIN",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = primaryRed.copy(alpha = 0.8f)
                )
            )

            Spacer(modifier = Modifier.height(48.dp))

            // --- Login Form ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = surfaceColor.copy(alpha = 0.6f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Sign in to continue your journey",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray
                        ),
                        modifier = Modifier.align(Alignment.Start).padding(bottom = 24.dp)
                    )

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

                    Spacer(modifier = Modifier.height(16.dp))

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

                    if (error != null) {
                        Text(
                            text = error,
                            color = primaryRed,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 12.dp).align(Alignment.Start)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { viewModel.login(username, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryRed,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("LOGIN ACCOUNT", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            TextButton(onClick = { navController.navigate("register") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("New here? ", color = Color.Gray)
                    Text("Create Account", color = primaryRed, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }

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
