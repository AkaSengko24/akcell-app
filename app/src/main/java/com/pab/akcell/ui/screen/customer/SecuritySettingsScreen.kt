package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val error by viewModel.error.collectAsState()
    val user by viewModel.user.collectAsState(initial = null)
    
    // Warna Fintech
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val borderStrokeColor = Color(0xFF2D2D3A)

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            if (it == "Kata sandi berhasil diubah!") {
                oldPassword = ""
                newPassword = ""
                confirmPassword = ""
            }
            viewModel.clearError()
        }
    }

    Scaffold(
        containerColor = bgColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { navController.popBackStack() },
                    shape = CircleShape,
                    color = cardBg,
                    border = BorderStroke(1.dp, borderStrokeColor)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(20.dp))
                Text(
                    text = "Keamanan Akun",
                    color = textWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Section: Kata Sandi
            Text(
                "UBAH KATA SANDI",
                color = textGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            FintechPasswordField(
                value = oldPassword,
                onValueChange = { oldPassword = it },
                label = "Kata Sandi Lama",
                cardBg = cardBg,
                textWhite = textWhite,
                primaryRed = primaryRed,
                borderStrokeColor = borderStrokeColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            FintechPasswordField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "Kata Sandi Baru",
                cardBg = cardBg,
                textWhite = textWhite,
                primaryRed = primaryRed,
                borderStrokeColor = borderStrokeColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            FintechPasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Konfirmasi Kata Sandi Baru",
                cardBg = cardBg,
                textWhite = textWhite,
                primaryRed = primaryRed,
                borderStrokeColor = borderStrokeColor
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (newPassword.isNotEmpty() && newPassword == confirmPassword) {
                        viewModel.updatePassword(oldPassword, newPassword)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryRed,
                    contentColor = textWhite,
                    disabledContainerColor = primaryRed.copy(alpha = 0.4f)
                ),
                enabled = oldPassword.isNotEmpty() && newPassword.isNotEmpty() && confirmPassword.isNotEmpty()
            ) {
                Text("Simpan Kata Sandi", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(48.dp))
            HorizontalDivider(color = borderStrokeColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(40.dp))

            // Section: PIN
            Text(
                "PIN TRANSAKSI",
                color = textGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "PIN digunakan untuk mengonfirmasi setiap transaksi yang Anda lakukan di AKCELL.",
                fontSize = 14.sp,
                color = textGray.copy(alpha = 0.8f),
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = { navController.navigate("create_pin") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, borderStrokeColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textWhite)
            ) {
                Icon(
                    Icons.Default.Lock, 
                    contentDescription = null, 
                    modifier = Modifier.size(18.dp), 
                    tint = primaryRed
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    if (user?.pin != null) "Ganti PIN Transaksi" else "Buat PIN Transaksi", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 15.sp
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun FintechPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    cardBg: Color,
    textWhite: Color,
    primaryRed: Color,
    borderStrokeColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontWeight = FontWeight.Medium) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = cardBg,
            unfocusedContainerColor = cardBg,
            focusedBorderColor = primaryRed,
            unfocusedBorderColor = borderStrokeColor,
            focusedLabelColor = primaryRed,
            unfocusedLabelColor = Color(0xFF626270),
            focusedTextColor = textWhite,
            unfocusedTextColor = textWhite
        )
    )
}
