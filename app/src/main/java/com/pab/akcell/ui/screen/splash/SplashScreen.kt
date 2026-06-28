package com.pab.akcell.ui.screen.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pab.akcell.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PrimaryRed = Color(0xFFFF3B3B)

@Composable
fun SplashScreen(
    navController: NavHostController
) {

    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {

        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(1200)
            )
        }

        delay(3500)

        navController.navigate("login") {
            popUpTo("splash") {
                inclusive = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF04060D),
                        Color(0xFF070A13),
                        Color(0xFF04060D)
                    )
                )
            )
    ) {

        // Dot decoration kanan atas
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 100.dp, end = 28.dp)
        ) {

            repeat(5) {
                Row {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(6.dp)
                                .background(
                                    PrimaryRed.copy(alpha = 0.8f),
                                    CircleShape
                                )
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(110.dp))

            // Logo
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(scale.value)
                    .alpha(alpha.value),
                contentAlignment = Alignment.Center
            ) {

                // Glow belakang
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .background(
                            PrimaryRed.copy(alpha = 0.12f),
                            CircleShape
                        )
                )

                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(190.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "AK CELL",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                letterSpacing = 8.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(55.dp)
                    .height(4.dp)
                    .background(
                        PrimaryRed,
                        RoundedCornerShape(50)
                    )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "FAST & SMART SOLUTION",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 13.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                FeatureCard(
                    icon = Icons.Default.Security,
                    title = "SECURE",
                    subtitle = "Aman"
                )

                FeatureCard(
                    icon = Icons.Default.Bolt,
                    title = "FAST",
                    subtitle = "Cepat"
                )

                FeatureCard(
                    icon = Icons.Default.Smartphone,
                    title = "SMART",
                    subtitle = "Praktis"
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = PrimaryRed.copy(alpha = 0.08f)
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = PrimaryRed,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "SECURE DIGITAL PAYMENT",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(38.dp))

            Text(
                text = "LOADING...",
                color = PrimaryRed,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { 0.72f },
                modifier = Modifier
                    .width(230.dp)
                    .height(8.dp),
                color = PrimaryRed,
                trackColor = Color.White.copy(alpha = 0.08f)
            )
        }
    }
}

@Composable
fun FeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {

    Card(
        modifier = Modifier
            .width(95.dp)
            .height(120.dp)
            .border(
                width = 1.dp,
                color = PrimaryRed.copy(alpha = 0.25f),
                shape = RoundedCornerShape(26.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.02f)
        ),
        shape = RoundedCornerShape(26.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryRed,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(

                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
    }
}