package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.utils.formatPrice

private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val borderStrokeColor = Color(0xFF2D2D3A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProductScreen(
    viewModel: AdminViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var originalPrice by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pulsa") }
    var provider by remember { mutableStateOf("") }
    
    val categories = listOf("Pulsa", "Data", "PLN", "E-wallet")
    val providersMap = mapOf(
        "Pulsa" to listOf("Telkomsel", "Indosat", "XL", "Axis", "Three", "Smartfren"),
        "Data" to listOf("Telkomsel", "Indosat", "XL", "Axis", "Three", "Smartfren"),
        "E-wallet" to listOf("Dana", "Ovo", "GoPay", "ShopeePay", "LinkAja"),
        "PLN" to listOf("PLN")
    )

    var expandedCat by remember { mutableStateOf(false) }
    var expandedProv by remember { mutableStateOf(false) }
    var editProduct by remember { mutableStateOf<ProductEntity?>(null) }
    val products by viewModel.products.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Text(
            "TAMBAH PRODUK",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = textGray,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Nama Produk", color = textGray.copy(alpha = 0.4f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryRed,
                        unfocusedBorderColor = borderStrokeColor,
                        focusedTextColor = textWhite,
                        unfocusedTextColor = textWhite
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = originalPrice,
                        onValueChange = { originalPrice = it },
                        label = { Text("Harga Modal", color = textGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        prefix = { Text("Rp ", color = textWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Harga Jual", color = textGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        prefix = { Text("Rp ", color = textWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(
                        expanded = expandedCat,
                        onExpandedChange = { expandedCat = !expandedCat },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori", color = textGray) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryRed,
                                unfocusedBorderColor = borderStrokeColor,
                                focusedTextColor = textWhite,
                                unfocusedTextColor = textWhite
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false },
                            modifier = Modifier.background(cardBg)
                        ) {
                            categories.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption, color = textWhite) },
                                    onClick = {
                                        category = selectionOption
                                        provider = providersMap[category]?.firstOrNull() ?: ""
                                        expandedCat = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedProv,
                        onExpandedChange = { expandedProv = !expandedProv },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = provider,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Provider", color = textGray) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProv) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryRed,
                                unfocusedBorderColor = borderStrokeColor,
                                focusedTextColor = textWhite,
                                unfocusedTextColor = textWhite
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expandedProv,
                            onDismissRequest = { expandedProv = false },
                            modifier = Modifier.background(cardBg)
                        ) {
                            providersMap[category]?.forEach { provOption ->
                                DropdownMenuItem(
                                    text = { Text(provOption, color = textWhite) },
                                    onClick = {
                                        provider = provOption
                                        expandedProv = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && price.isNotBlank()) {
                            viewModel.insertProduct(
                                name = name, 
                                price = price.toIntOrNull() ?: 0, 
                                originalPrice = originalPrice.toIntOrNull() ?: 0,
                                category = category, 
                                provider = provider
                            )
                            name = ""
                            price = ""
                            originalPrice = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Produk", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "DAFTAR PRODUK (${products.size})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = textGray,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Black, fontSize = 16.sp, color = textWhite)
                            Row {
                                Text("Jual: Rp ${formatPrice(product.price)}", color = primaryRed, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Spacer(Modifier.width(12.dp))
                                Text("Modal: Rp ${formatPrice(product.originalPrice)}", color = textGray, fontSize = 13.sp)
                            }
                            Row(modifier = Modifier.padding(top = 8.dp)) {
                                Surface(
                                    color = Color(0xFF1E1E2A),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
                                ) {
                                    Text(
                                        product.category,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        color = textGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = primaryRed.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        product.provider,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        color = primaryRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { editProduct = product }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = textGray)
                        }
                        IconButton(onClick = { viewModel.deleteProduct(product.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = primaryRed)
                        }
                    }
                }
            }
        }
    }

    if (editProduct != null) {
        EditProductDialog(
            product = editProduct!!,
            onDismiss = { editProduct = null },
            onConfirm = { id, name, price, originalPrice, cat, prov ->
                viewModel.updateProduct(id, name, price, originalPrice, cat, prov)
                editProduct = null
            },
            categories = categories,
            providersMap = providersMap
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, Int, Int, String, String) -> Unit,
    categories: List<String>,
    providersMap: Map<String, List<String>>
) {
    var editName by remember { mutableStateOf(product.name) }
    var editPrice by remember { mutableStateOf(product.price.toString()) }
    var editOriginalPrice by remember { mutableStateOf(product.originalPrice.toString()) }
    var editCategory by remember { mutableStateOf(product.category) }
    var editProvider by remember { mutableStateOf(product.provider) }
    var editExpCat by remember { mutableStateOf(false) }
    var editExpProv by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Produk", fontWeight = FontWeight.Black, color = textWhite) },
        text = {
            Column {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nama Produk", color = textGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryRed,
                        unfocusedBorderColor = borderStrokeColor,
                        focusedTextColor = textWhite,
                        unfocusedTextColor = textWhite
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    OutlinedTextField(
                        value = editOriginalPrice,
                        onValueChange = { editOriginalPrice = it },
                        label = { Text("Modal", color = textGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        prefix = { Text("Rp ", color = textWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it },
                        label = { Text("Jual", color = textGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        prefix = { Text("Rp ", color = textWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(
                    expanded = editExpCat,
                    onExpandedChange = { editExpCat = !editExpCat }
                ) {
                    OutlinedTextField(
                        value = editCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori", color = textGray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editExpCat) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = editExpCat, 
                        onDismissRequest = { editExpCat = false },
                        modifier = Modifier.background(cardBg)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = textWhite) },
                                onClick = {
                                    editCategory = cat
                                    editProvider = providersMap[editCategory]?.firstOrNull() ?: ""
                                    editExpCat = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = editExpProv,
                    onExpandedChange = { editExpProv = !editExpProv }
                ) {
                    OutlinedTextField(
                        value = editProvider,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Provider", color = textGray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editExpProv) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = editExpProv, 
                        onDismissRequest = { editExpProv = false },
                        modifier = Modifier.background(cardBg)
                    ) {
                        providersMap[editCategory]?.forEach { prov ->
                            DropdownMenuItem(
                                text = { Text(prov, color = textWhite) },
                                onClick = {
                                    editProvider = prov
                                    editExpProv = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    onConfirm(
                        product.id, 
                        editName, 
                        editPrice.toIntOrNull() ?: 0, 
                        editOriginalPrice.toIntOrNull() ?: 0,
                        editCategory, 
                        editProvider
                    ) 
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = textGray)
            }
        },
        containerColor = cardBg,
        shape = RoundedCornerShape(28.dp)
    )
}
