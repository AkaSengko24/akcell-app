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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProductScreen(
    viewModel: AdminViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pulsa") }
    var provider by remember { mutableStateOf("") }
    
    val akcellRed = Color(0xFFD32F2F)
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
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Text(
            "Tambah Produk Baru",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Harga") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    prefix = { Text("Rp ") }
                )

                Spacer(modifier = Modifier.height(8.dp))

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
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false }
                        ) {
                            categories.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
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
                            label = { Text("Provider") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProv) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedProv,
                            onDismissRequest = { expandedProv = false }
                        ) {
                            providersMap[category]?.forEach { provOption ->
                                DropdownMenuItem(
                                    text = { Text(provOption) },
                                    onClick = {
                                        provider = provOption
                                        expandedProv = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && price.isNotBlank()) {
                            viewModel.insertProduct(name, price.toIntOrNull() ?: 0, category, provider)
                            name = ""
                            price = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = akcellRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Produk", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Daftar Produk (${products.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(products) { product ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Rp ${product.price}", color = akcellRed, fontWeight = FontWeight.ExtraBold)
                            Row(modifier = Modifier.padding(top = 4.dp)) {
                                Badge(containerColor = Color(0xFFE3F2FD), contentColor = Color(0xFF1976D2)) {
                                    Text(product.category, modifier = Modifier.padding(2.dp))
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Badge(containerColor = Color(0xFFF5F5F5), contentColor = Color.DarkGray) {
                                    Text(product.provider, modifier = Modifier.padding(2.dp))
                                }
                            }
                        }

                        IconButton(onClick = { editProduct = product }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray)
                        }
                        IconButton(onClick = { viewModel.deleteProduct(product.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = akcellRed)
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
            onConfirm = { id, name, price, cat, prov ->
                viewModel.updateProduct(id, name, price, cat, prov)
                editProduct = null
            },
            categories = categories,
            providersMap = providersMap,
            akcellRed = akcellRed
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, Int, String, String) -> Unit,
    categories: List<String>,
    providersMap: Map<String, List<String>>,
    akcellRed: Color
) {
    var editName by remember { mutableStateOf(product.name) }
    var editPrice by remember { mutableStateOf(product.price.toString()) }
    var editCategory by remember { mutableStateOf(product.category) }
    var editProvider by remember { mutableStateOf(product.provider) }
    var editExpCat by remember { mutableStateOf(false) }
    var editExpProv by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Produk", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nama Produk") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = editPrice,
                    onValueChange = { editPrice = it },
                    label = { Text("Harga") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    prefix = { Text("Rp ") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                ExposedDropdownMenuBox(
                    expanded = editExpCat,
                    onExpandedChange = { editExpCat = !editExpCat }
                ) {
                    OutlinedTextField(
                        value = editCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editExpCat) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = editExpCat, onDismissRequest = { editExpCat = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    editCategory = cat
                                    editProvider = providersMap[editCategory]?.firstOrNull() ?: ""
                                    editExpCat = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = editExpProv,
                    onExpandedChange = { editExpProv = !editExpProv }
                ) {
                    OutlinedTextField(
                        value = editProvider,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Provider") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editExpProv) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = editExpProv, onDismissRequest = { editExpProv = false }) {
                        providersMap[editCategory]?.forEach { prov ->
                            DropdownMenuItem(
                                text = { Text(prov) },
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
                onClick = { onConfirm(product.id, editName, editPrice.toIntOrNull() ?: 0, editCategory, editProvider) },
                colors = ButtonDefaults.buttonColors(containerColor = akcellRed)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
