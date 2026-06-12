package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val user by viewModel.user.collectAsState(initial = null)
    val error by viewModel.error.collectAsState()
    
    // Fintech Dark Theme Colors
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val borderStroke = BorderStroke(1.dp, Color(0xFF2D2D3A))

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(user) {
        user?.let {
            username = it.username
            email = it.email
        }
    }

    LaunchedEffect(error) {
        if (error == "Profil berhasil diperbarui!") {
            navController.popBackStack()
            viewModel.clearError()
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { navController.popBackStack() },
                    shape = CircleShape,
                    color = cardBg,
                    border = borderStroke
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Ubah Profil",
                    color = textWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // SECTION: USERNAME
            Text(
                text = "USERNAME",
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 12.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = LocalTextStyle.current.copy(color = textWhite, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryRed,
                    unfocusedBorderColor = Color(0xFF2D2D3A),
                    cursorColor = primaryRed,
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // SECTION: EMAIL
            Text(
                text = "ALAMAT EMAIL",
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 12.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = LocalTextStyle.current.copy(color = textWhite, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryRed,
                    unfocusedBorderColor = Color(0xFF2D2D3A),
                    cursorColor = primaryRed,
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg
                )
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { viewModel.updateProfile(username, email) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryRed)
            ) {
                Text(
                    "Simpan Perubahan", 
                    fontWeight = FontWeight.Black, 
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}
