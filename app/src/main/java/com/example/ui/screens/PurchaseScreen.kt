package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.*
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.PrimaryBlue
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PurchaseScreen(
    selectedCategory: ProductCategory,
    selectedOperator: OperatorType,
    destinationNumber: String,
    detectedOperator: OperatorType?,
    products: List<ProductEntity>,
    selectedSku: String?,
    isProcessing: Boolean,
    errorMessage: String?,
    onCategorySelected: (ProductCategory, OperatorType) -> Unit,
    onDestinationNumberChanged: (String) -> Unit,
    onSelectProduct: (String) -> Unit,
    onExecutePurchase: (String) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    val operatorsForCategory = when (selectedCategory) {
        ProductCategory.PULSA, ProductCategory.PAKET_DATA -> listOf(
            OperatorType.TELKOMSEL, OperatorType.INDOSAT, OperatorType.XL_AXIS, OperatorType.TRI, OperatorType.SMARTFREN
        )
        ProductCategory.PLN -> listOf(OperatorType.PLN)
        ProductCategory.E_MONEY -> listOf(OperatorType.DANA, OperatorType.GOPAY, OperatorType.OVO, OperatorType.SHOPEEPAY)
        ProductCategory.VOUCHER_GAME -> listOf(OperatorType.DANA, OperatorType.GOPAY)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // CATEGORY SWITCHER TABS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ProductCategory.values().take(4).forEach { cat ->
                val isSelected = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) PrimaryBlue else Color(0xFFE2E8F0),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val defaultOp = when (cat) {
                                ProductCategory.PULSA, ProductCategory.PAKET_DATA -> OperatorType.TELKOMSEL
                                ProductCategory.PLN -> OperatorType.PLN
                                ProductCategory.E_MONEY -> OperatorType.DANA
                                ProductCategory.VOUCHER_GAME -> OperatorType.DANA
                            }
                            onCategorySelected(cat, defaultOp)
                        }
                ) {
                    Text(
                        text = when (cat) {
                            ProductCategory.PULSA -> "Pulsa"
                            ProductCategory.PAKET_DATA -> "Data"
                            ProductCategory.PLN -> "PLN"
                            ProductCategory.E_MONEY -> "E-Money"
                            ProductCategory.VOUCHER_GAME -> "Game"
                        },
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else DarkNavy,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // INPUT DESTINATION NUMBER WITH OPERATOR BADGE
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selectedCategory == ProductCategory.PLN) "Nomor Meteran / ID Pelanggan PLN" else "Nomor HP / Akun Tujuan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkNavy
                    )

                    // Auto-detected Operator Badge
                    detectedOperator?.let { op ->
                        Surface(
                            color = PrimaryBlue.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Operator: ${op.name}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = destinationNumber,
                    onValueChange = onDestinationNumberChanged,
                    placeholder = { Text(if (selectedCategory == ProductCategory.PLN) "Contoh: 54109823101" else "Contoh: 081234567890") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = if (selectedCategory == ProductCategory.PLN) Icons.Default.Bolt else Icons.Default.ContactPhone,
                            contentDescription = "Contact",
                            tint = PrimaryBlue
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // OPERATOR SELECTION CHIPS
        if (operatorsForCategory.size > 1) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(operatorsForCategory) { op ->
                    val isSelected = op == selectedOperator
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected(selectedCategory, op) },
                        label = { Text(op.name, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // ERROR MESSAGE DISPLAY
        errorMessage?.let { err ->
            Surface(
                color = Color(0xFFFEE2E2),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Error, contentDescription = "Error", tint = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(err, fontSize = 11.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.Medium)
                }
            }
        }

        Text(
            text = "Pilih Produk Top-Up (${products.size} Tersedia)",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = DarkNavy,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // PRODUCT SKU GRID / LIST
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Tidak ada produk untuk operator ini.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(products) { prod ->
                    val isSelected = prod.skuCode == selectedSku
                    val profit = prod.sellPrice - prod.modalPrice

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.08f) else Color.White
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, PrimaryBlue) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.clickable { onSelectProduct(prod.skuCode) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prod.skuCode,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = PrimaryBlue
                                )
                                Surface(
                                    color = Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "+Rp $profit",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = prod.productName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = DarkNavy,
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Harga Modal: ${currencyFormat.format(prod.modalPrice).replace(",00", "")}",
                                fontSize = 9.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = currencyFormat.format(prod.sellPrice).replace(",00", ""),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = PrimaryBlue
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // PURCHASE ACTION BUTTON
        Button(
            onClick = {
                selectedSku?.let { sku -> onExecutePurchase(sku) }
            },
            enabled = selectedSku != null && destinationNumber.length >= 4 && !isProcessing,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Memproses Transaksi H2H...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.FlashOn, contentDescription = "Beli")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Beli Sekarang (Proses Otomatis)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
