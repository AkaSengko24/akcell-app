package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.pab.akcell.utils.formatPrice
import java.text.SimpleDateFormat
import java.util.*

private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val successGreen = Color(0xFF00BFA5)
private val borderStrokeColor = Color(0xFF2D2D3A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpDetailScreen(
    topUpId: Int,
    navController: NavHostController,
    viewModel: AdminViewModel = viewModel()
) {
    val topUp by viewModel.selectedTopUp.collectAsState()
    val context = LocalContext.current
    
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
                            fontWeight = FontWeight.Black,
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
                    containerColor = bgColor,
                    titleContentColor = textWhite,
                    navigationIconContentColor = textWhite
                )
            )
        },
        containerColor = bgColor
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Efek Ambient Light
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-50).dp, y = (-50).dp)
                    .alpha(0.08f)
                    .blur(60.dp)
                    .background(Brush.radialGradient(listOf(primaryRed, Color.Transparent)), CircleShape)
            )

            topUp?.let { data ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val statusColor = when(data.status) {
                        "APPROVED" -> successGreen
                        "REJECTED" -> primaryRed
                        else -> Color(0xFFFFD600)
                    }

                    // Status Badge
                    Surface(
                        color = statusColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(bottom = 24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = data.status,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = statusColor,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }

                    // Information Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = cardBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            DetailRow("Pelanggan", data.username)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = borderStrokeColor)
                            DetailRow("Metode", data.method)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = borderStrokeColor)
                            DetailRow("Jumlah", "Rp ${formatPrice(data.amount)}", isAmount = true, accentColor = textWhite)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = borderStrokeColor)
                            DetailRow("Waktu", SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(data.date)))
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "BUKTI PEMBAYARAN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = textGray,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Black
                        ),
                        modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, bottom = 12.dp)
                    )

                    // Proof Image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 250.dp, max = 500.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(cardBg)
                            .border(1.dp, borderStrokeColor, RoundedCornerShape(24.dp)),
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
                            Text("Tidak ada bukti pembayaran", color = textGray)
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
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryRed),
                                border = androidx.compose.foundation.BorderStroke(1.dp, primaryRed)
                            ) {
                                Text("REJECT", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                            
                            Button(
                                onClick = { 
                                    viewModel.approveTopUp(data)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = successGreen),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("APPROVE", fontWeight = FontWeight.Black, letterSpacing = 1.sp, color = bgColor)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryRed)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, isAmount: Boolean = false, accentColor: Color = textWhite) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = textGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(
            text = value,
            color = accentColor,
            fontWeight = if (isAmount) FontWeight.Black else FontWeight.Bold,
            fontSize = if (isAmount) 20.sp else 15.sp
        )
    }
}
