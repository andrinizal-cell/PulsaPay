package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.*
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.PrimaryBlue
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

data class ServiceCategoryItem(
    val category: ProductCategory,
    val title: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun HomeScreen(
    recentTransactions: List<TransactionEntity>,
    onSelectCategory: (ProductCategory, OperatorType) -> Unit,
    onViewAllHistory: () -> Unit,
    onOpenDeposit: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))

    val categories = listOf(
        ServiceCategoryItem(ProductCategory.PULSA, "Pulsa Reguler", Icons.Default.PhoneAndroid, Color(0xFF1E40AF)),
        ServiceCategoryItem(ProductCategory.PAKET_DATA, "Paket Data", Icons.Default.Wifi, Color(0xFF0D9488)),
        ServiceCategoryItem(ProductCategory.PLN, "Token PLN", Icons.Default.Bolt, Color(0xFFF59E0B)),
        ServiceCategoryItem(ProductCategory.E_MONEY, "E-Wallet", Icons.Default.AccountBalanceWallet, Color(0xFF10B981)),
        ServiceCategoryItem(ProductCategory.VOUCHER_GAME, "Voucher Game", Icons.Default.SportsEsports, Color(0xFF8B5CF6))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // PROMO BANNER / RUNNING TEXT
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Promo",
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "📢 INFO SERVER PULSA 24 JAM",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = "Jalur Telkomsel & Indosat Lancar Jaya! Deposit Bank Otomatis 24 Jam via Unique Code.",
                            fontSize = 10.sp,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }
        }

        // SERVICE CATEGORIES GRID
        item {
            Column {
                Text(
                    text = "Layanan PPOB & Server Pulsa",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkNavy
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(180.dp)
                ) {
                    items(categories) { item ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.clickable {
                                val defaultOperator = when (item.category) {
                                    ProductCategory.PULSA -> OperatorType.TELKOMSEL
                                    ProductCategory.PAKET_DATA -> OperatorType.TELKOMSEL
                                    ProductCategory.PLN -> OperatorType.PLN
                                    ProductCategory.E_MONEY -> OperatorType.DANA
                                    ProductCategory.VOUCHER_GAME -> OperatorType.DANA
                                }
                                onSelectCategory(item.category, defaultOperator)
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(item.color.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = item.color,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkNavy
                                )
                            }
                        }
                    }
                }
            }
        }

        // RECENT TRANSACTIONS HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaksi Terakhir",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkNavy
                )
                TextButton(onClick = onViewAllHistory) {
                    Text("Lihat Semua", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }
        }

        // RECENT TRANSACTIONS LIST
        if (recentTransactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi. Silakan pilih layanan di atas.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(recentTransactions.take(5)) { trx ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (trx.status) {
                                            TransactionStatus.SUCCESS -> Color(0xFF10B981).copy(alpha = 0.1f)
                                            TransactionStatus.PENDING -> Color(0xFFF59E0B).copy(alpha = 0.1f)
                                            TransactionStatus.FAILED -> Color(0xFFEF4444).copy(alpha = 0.1f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (trx.status) {
                                        TransactionStatus.SUCCESS -> Icons.Default.CheckCircle
                                        TransactionStatus.PENDING -> Icons.Default.HourglassTop
                                        TransactionStatus.FAILED -> Icons.Default.Error
                                    },
                                    contentDescription = trx.status.name,
                                    tint = when (trx.status) {
                                        TransactionStatus.SUCCESS -> Color(0xFF10B981)
                                        TransactionStatus.PENDING -> Color(0xFFF59E0B)
                                        TransactionStatus.FAILED -> Color(0xFFEF4444)
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = trx.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = DarkNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${trx.destinationNumber} • ${dateFormat.format(Date(trx.timestamp))}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currencyFormat.format(trx.sellPrice).replace(",00", ""),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = trx.status.name,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when (trx.status) {
                                    TransactionStatus.SUCCESS -> Color(0xFF10B981)
                                    TransactionStatus.PENDING -> Color(0xFFF59E0B)
                                    TransactionStatus.FAILED -> Color(0xFFEF4444)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
