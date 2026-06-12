package com.pab.akcell.ui.screen.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pab.akcell.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavHostController) {
    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }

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
                animationSpec = tween(1200, easing = EaseOutQuart)
            )
        }
        launch {
            delay(400)
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(1000)
            )
        }

        delay(4000)
        navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
        }
    }

    val bgColor = Color(0xFF0A0A0E)
    val primaryRed = Color(0xFFE53935)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        // --- Ambient Background Effects ---
        
        // 1. Top Glow
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(450.dp)
                .alpha(0.15f)
                .blur(100.dp)
                .background(
                    Brush.verticalGradient(colors = listOf(primaryRed, Color.Transparent))
                )
        )

        // 2. Decorative Rings & Circuit Lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2 - 100.dp.toPx())
            
            // Rings around logo
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 120.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.03f),
                radius = 160.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Circuit Lines
            val lineAlpha = 0.15f
            val dotRadius = 4f
            
            // Left circuit
            drawLine(
                color = primaryRed.copy(alpha = lineAlpha),
                start = Offset(0f, center.y - 40.dp.toPx()),
                end = Offset(center.x - 80.dp.toPx(), center.y - 40.dp.toPx()),
                strokeWidth = 2f
            )
            drawCircle(primaryRed.copy(alpha = 0.8f), radius = dotRadius, center = Offset(center.x - 85.dp.toPx(), center.y - 40.dp.toPx()))

            drawLine(
                color = primaryRed.copy(alpha = lineAlpha),
                start = Offset(0f, center.y + 20.dp.toPx()),
                end = Offset(center.x - 100.dp.toPx(), center.y + 20.dp.toPx()),
                strokeWidth = 2f
            )
            drawCircle(primaryRed.copy(alpha = 0.8f), radius = dotRadius, center = Offset(center.x - 105.dp.toPx(), center.y + 20.dp.toPx()))

            // Right circuit
            drawLine(
                color = primaryRed.copy(alpha = lineAlpha),
                start = Offset(size.width, center.y),
                end = Offset(center.x + 90.dp.toPx(), center.y),
                strokeWidth = 2f
            )
            drawCircle(primaryRed.copy(alpha = 0.8f), radius = dotRadius, center = Offset(center.x + 95.dp.toPx(), center.y))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // --- Logo Section ---
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .scale(scale.value)
                    .alpha(alpha.value)
            ) {
                // Outer Soft Glow
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .blur(45.dp)
                        .alpha(0.5f)
                        .background(primaryRed, CircleShape)
                )
                
                // Rounded Logo Square (Squircle)
                Surface(
                    modifier = Modifier.size(115.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = primaryRed,
                    shadowElevation = 15.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "AK CELL Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            // --- Branding & Features ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(contentAlpha.value)
            ) {
                Text(
                    text = "AK CELL",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 12.sp,
                        color = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                // Red Divider
                Box(
                    modifier = Modifier
                        .width(45.dp)
                        .height(3.dp)
                        .background(primaryRed, RoundedCornerShape(50))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "FAST & SMART SOLUTION",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp,
                        color = primaryRed
                    )
                )

                Spacer(modifier = Modifier.height(64.dp))

                // Feature Icons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SplashFeatureItem(Icons.Default.Security, "SECURE", primaryRed)
                    SplashFeatureItem(Icons.Default.Bolt, "FAST", primaryRed)
                    SplashFeatureItem(Icons.Default.Smartphone, "SMART", primaryRed)
                }
            }
        }

        // --- Bottom Planet & Info ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(300.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Planet Arc Glow
            Box(
                modifier = Modifier
                    .size(600.dp)
                    .offset(y = 480.dp)
                    .alpha(0.35f)
                    .blur(50.dp)
                    .background(
                        Brush.radialGradient(colors = listOf(primaryRed, Color.Transparent)),
                        CircleShape
                    )
            )
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 50.dp).alpha(contentAlpha.value)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
                
                Spacer(modifier = Modifier.height(14.dp))
                
                Text(
                    text = "SECURE DIGITAL PAYMENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Pagination Dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(20.dp, 4.dp).background(primaryRed, RoundedCornerShape(50)))
                    Box(modifier = Modifier.size(20.dp, 4.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)))
                    Box(modifier = Modifier.size(20.dp, 4.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)))
                }
            }
        }
    }
}

@Composable
fun SplashFeatureItem(icon: ImageVector, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.5f),
            letterSpacing = 1.sp
        )
    }
}
