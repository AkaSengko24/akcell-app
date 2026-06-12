package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpDetailScreen(
    topUpId: Int,
    navController: NavHostController,
    viewModel: AdminViewModel = viewModel()
) {
    val topUp by viewModel.selectedTopUp.collectAsState()
    val context = LocalContext.current
    
    val primaryColor = Color(0xFFE53935)
    val darkBg = Color(0xFF1A1A1A)

    LaunchedEffect(topUpId) {
        viewModel.getTopUpById(topUpId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "DETAIL TOP UP", 
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = darkBg,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = darkBg
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Efek Ambient Light (Atas Kiri)
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-50).dp, y = (-50).dp)
                    .alpha(0.08f)
                    .blur(60.dp)
                    .background(Brush.radialGradient(listOf(primaryColor, Color.Transparent)), CircleShape)
            )

            topUp?.let { data ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status Badge
                    Surface(
                        color = when(data.status) {
                            "APPROVED" -> Color(0xFF2E7D32).copy(alpha = 0.2f)
                            "REJECTED" -> primaryColor.copy(alpha = 0.2f)
                            else -> Color.White.copy(alpha = 0.1f)
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        Text(
                            text = data.status,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = when(data.status) {
                                "APPROVED" -> Color(0xFF4CAF50)
                                "REJECTED" -> primaryColor
                                else -> Color.LightGray
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    // Information Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(24.dp)
                    ) {
                        DetailRow("Username", data.username)
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))
                        DetailRow("Metode", data.method)
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))
                        DetailRow("Jumlah", "Rp ${data.amount}", isAmount = true, accentColor = primaryColor)
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))
                        DetailRow("Waktu", SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(data.date)))
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "BUKTI PEMBAYARAN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White.copy(alpha = 0.5f),
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, bottom = 12.dp)
                    )

                    // Proof Image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 250.dp, max = 500.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.03f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (data.proof != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(data.proof)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Bukti Pembayaran",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text("Tidak ada bukti pembayaran", color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Action Buttons
                    if (data.status == "PENDING") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = { 
                                    viewModel.rejectTopUp(data)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.6f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text("REJECT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                            
                            Button(
                                onClick = { 
                                    viewModel.approveTopUp(data)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("APPROVE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                }
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryColor)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, isAmount: Boolean = false, accentColor: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
        Text(
            text = value,
            color = if (isAmount) accentColor else Color.White,
            fontWeight = if (isAmount) FontWeight.ExtraBold else FontWeight.Medium,
            fontSize = if (isAmount) 18.sp else 16.sp
        )
    }
}
