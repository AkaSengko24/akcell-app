package com.pab.akcell.ui.screen.customer

import android.app.Application
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    var topUpAmount by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("BCA") }
    var proofUri by remember { mutableStateOf<String?>(null) }
    
    // Fintech Dark Theme Colors
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val successGreen = Color(0xFF00BFA5)
    val borderStroke = BorderStroke(1.dp, Color(0xFF2D2D3A))
    
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                proofUri = it.toString()
            } catch (e: Exception) {
                proofUri = it.toString()
            }
        }
    }

    val bankList = listOf("BCA", "BRI", "BNI", "Mandiri")
    val bankAccounts = mapOf(
        "BCA" to "1234567890 (BCA a.n AKCELL)",
        "BRI" to "9876543210 (BRI a.n AKCELL)",
        "BNI" to "1122334455 (BNI a.n AKCELL)",
        "Mandiri" to "5566778899 (Mandiri a.n AKCELL)"
    )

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
                    text = "Top Up Saldo",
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "NOMINAL TOP UP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = topUpAmount,
                onValueChange = { if (it.length <= 10) topUpAmount = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                placeholder = { Text("0", color = textGray.copy(alpha = 0.3f)) },
                prefix = { Text("Rp ", color = textWhite, fontWeight = FontWeight.Black, fontSize = 22.sp) },
                textStyle = LocalTextStyle.current.copy(
                    color = textWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                ),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryRed,
                    unfocusedBorderColor = Color(0xFF2D2D3A),
                    cursorColor = primaryRed,
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "PILIH BANK TRANSFER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            bankList.forEach { bank ->
                val isSelected = selectedBank == bank
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { selectedBank = bank },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) primaryRed.copy(alpha = 0.1f) else cardBg
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) primaryRed else Color(0xFF2D2D3A)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = (if (isSelected) primaryRed else textGray).copy(alpha = 0.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = if (isSelected) primaryRed else textGray,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = bank,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = textWhite
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedBank = bank },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = primaryRed,
                                unselectedColor = textGray
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            val selectedAccount = bankAccounts[selectedBank] ?: ""
            Surface(
                color = Color(0xFF1E1E2A),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                border = borderStroke
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "SALIN NOMOR REKENING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = textGray,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = selectedAccount,
                        fontWeight = FontWeight.Black,
                        color = textWhite,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { clipboardManager.setText(AnnotatedString(selectedAccount)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D3A)),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp), tint = textWhite)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Salin Rekening", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "UPLOAD BUKTI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { launcher.launch(arrayOf("image/*")) },
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = if (proofUri != null) BorderStroke(2.dp, successGreen) else borderStroke
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        if (proofUri != null) Icons.Default.Check else Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = if (proofUri != null) successGreen else primaryRed,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (proofUri != null) "Bukti Terpilih" else "Pilih Gambar Bukti Transfer",
                        color = if (proofUri != null) successGreen else textWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    val amount = topUpAmount.toIntOrNull()
                    if (amount != null) {
                        viewModel.requestTopUp(amount, "Transfer Bank - $selectedBank", proofUri)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryRed,
                    disabledContainerColor = Color(0xFF2D2D3A)
                ),
                shape = RoundedCornerShape(18.dp),
                enabled = topUpAmount.isNotEmpty() && proofUri != null
            ) {
                Text(
                    "KONFIRMASI TOP UP",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = textWhite
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

private fun formatPriceLocal(price: Int): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
    symbols.groupingSeparator = '.'
    val decimalFormat = java.text.DecimalFormat("#,###", symbols)
    return decimalFormat.format(price)
}
