package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.*
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.AdminTab
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminDashboardScreen(
    currentTab: AdminTab,
    onTabSelected: (AdminTab) -> Unit,
    totalOmset: Long,
    totalProfit: Long,
    products: List<ProductEntity>,
    deposits: List<DepositEntity>,
    transactions: List<TransactionEntity>,
    users: List<UserEntity>,
    apiConfig: ApiConfigEntity?,
    onApproveDeposit: (String) -> Unit,
    onRejectDeposit: (depositId: String, reason: String) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onAddProduct: (ProductEntity) -> Unit,
    onOverrideTrxStatus: (trxId: String, status: TransactionStatus, sn: String) -> Unit,
    onSaveApiConfig: (ApiConfigEntity) -> Unit,
    onAdjustUserBalance: (userId: String, amount: Long, isAddition: Boolean) -> Unit,
    onUpdateUserLevel: (userId: String, level: AgentLevel) -> Unit
) {
    val context = LocalContext.current
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(12.dp)
    ) {
        // ADMIN TOP BAR TABS
        ScrollableTabRow(
            selectedTabIndex = currentTab.ordinal,
            edgePadding = 0.dp,
            containerColor = Color.White,
            contentColor = PrimaryBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
        ) {
            AdminTab.values().forEach { tab ->
                Tab(
                    selected = currentTab == tab,
                    onClick = { onTabSelected(tab) },
                    text = {
                        Text(
                            text = when (tab) {
                                AdminTab.DASHBOARD -> "Dashboard"
                                AdminTab.PRODUCTS -> "Harga Produk"
                                AdminTab.DEPOSITS -> "Deposit (${deposits.count { it.status == DepositStatus.PENDING }})"
                                AdminTab.API_CONFIG -> "API Gateway"
                                AdminTab.TRANSACTIONS -> "Transaksi"
                                AdminTab.USERS -> "Pengguna"
                            },
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // TAB CONTENT ROUTER
        when (currentTab) {
            AdminTab.DASHBOARD -> AdminDashboardTab(totalOmset, totalProfit, deposits, transactions, users)
            AdminTab.PRODUCTS -> AdminProductsTab(products, onSaveProduct, onAddProduct)
            AdminTab.DEPOSITS -> AdminDepositsTab(deposits, onApproveDeposit, onRejectDeposit)
            AdminTab.API_CONFIG -> AdminApiConfigTab(apiConfig, onSaveApiConfig)
            AdminTab.TRANSACTIONS -> AdminTransactionsTab(transactions, onOverrideTrxStatus)
            AdminTab.USERS -> AdminUsersTab(users, onAdjustUserBalance, onUpdateUserLevel)
        }
    }
}

// 1. DASHBOARD TAB
@Composable
fun AdminDashboardTab(
    totalOmset: Long,
    totalProfit: Long,
    deposits: List<DepositEntity>,
    transactions: List<TransactionEntity>,
    users: List<UserEntity>
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val pendingDepositsCount = deposits.count { it.status == DepositStatus.PENDING }
    val totalUserCapital = users.sumOf { it.balance }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Ringkasan Performa Server Pulsa", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Total Omset", currencyFormat.format(totalOmset).replace(",00", ""), Icons.Default.TrendingUp, Color(0xFF1E40AF), Modifier.weight(1f))
                AdminStatCard("Total Keuntungan", currencyFormat.format(totalProfit).replace(",00", ""), Icons.Default.MonetizationOn, Color(0xFF10B981), Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Antrean Deposit", "$pendingDepositsCount Pending", Icons.Default.HourglassTop, Color(0xFFF59E0B), Modifier.weight(1f))
                AdminStatCard("Saldo Saldo Agen", currencyFormat.format(totalUserCapital).replace(",00", ""), Icons.Default.Group, Color(0xFF8B5CF6), Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Live Status Server API Operator", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                    Spacer(modifier = Modifier.height(8.dp))

                    OperatorStatusRow("Digiflazz H2H Main Gateway", "NORMAL (99.8% Success)", Color(0xFF10B981))
                    OperatorStatusRow("Telkomsel Data & Pulsa", "LANCAR", Color(0xFF10B981))
                    OperatorStatusRow("Indosat Freedom", "LANCAR", Color(0xFF10B981))
                    OperatorStatusRow("PLN Token Automatic", "LANCAR", Color(0xFF10B981))
                    OperatorStatusRow("Bank BCA Mutasi Check", "AUTO RUNNING", Color(0xFF10B981))
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = DarkNavy)
        }
    }
}

@Composable
fun OperatorStatusRow(name: String, status: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, fontSize = 11.sp, color = DarkNavy, fontWeight = FontWeight.Medium)
        Surface(color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
            Text(status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
        }
    }
}

// 2. PRODUCTS & MARKUP MANAGEMENT TAB
@Composable
fun AdminProductsTab(
    products: List<ProductEntity>,
    onSaveProduct: (ProductEntity) -> Unit,
    onAddProduct: (ProductEntity) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    var editingProd by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Manajemen Produk & Harga Modal", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Tambah SKU", fontSize = 11.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(products) { prod ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(prod.skuCode, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = PrimaryBlue)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(prod.productName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkNavy)
                            }
                            Text("Modal: ${currencyFormat.format(prod.modalPrice).replace(",00", "")} | Jual: ${currencyFormat.format(prod.sellPrice).replace(",00", "")} | Margin: +Rp ${prod.sellPrice - prod.modalPrice}", fontSize = 10.sp, color = Color.Gray)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = prod.isActive,
                                onCheckedChange = { active ->
                                    onSaveProduct(prod.copy(isActive = active))
                                },
                                modifier = Modifier.scale(0.8f)
                            )
                            IconButton(onClick = { editingProd = prod }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // EDIT PRODUCT MODAL
    editingProd?.let { prod ->
        var sellPriceInput by remember { mutableStateOf(prod.sellPrice.toString()) }
        var modalPriceInput by remember { mutableStateOf(prod.modalPrice.toString()) }

        AlertDialog(
            onDismissRequest = { editingProd = null },
            title = { Text("Edit Produk SKU ${prod.skuCode}", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = modalPriceInput,
                        onValueChange = { modalPriceInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Harga Modal H2H (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sellPriceInput,
                        onValueChange = { sellPriceInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Harga Jual Agen (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val m = modalPriceInput.toLongOrNull() ?: prod.modalPrice
                    val s = sellPriceInput.toLongOrNull() ?: prod.sellPrice
                    onSaveProduct(prod.copy(modalPrice = m, sellPrice = s))
                    editingProd = null
                }) {
                    Text("Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProd = null }) { Text("Batal") }
            }
        )
    }

    // ADD PRODUCT MODAL
    if (showAddDialog) {
        var sku by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var modal by remember { mutableStateOf("") }
        var sell by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Produk SKU Baru", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = sku, onValueChange = { sku = it.uppercase() }, label = { Text("Kode SKU (misal: S15)") })
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Produk") })
                    OutlinedTextField(value = modal, onValueChange = { modal = it }, label = { Text("Harga Modal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = sell, onValueChange = { sell = it }, label = { Text("Harga Jual (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (sku.isNotEmpty() && name.isNotEmpty()) {
                        val newP = ProductEntity(
                            skuCode = sku,
                            productName = name,
                            category = ProductCategory.PULSA,
                            operator = OperatorType.TELKOMSEL,
                            modalPrice = modal.toLongOrNull() ?: 5000,
                            sellPrice = sell.toLongOrNull() ?: 5500
                        )
                        onAddProduct(newP)
                        showAddDialog = false
                    }
                }) { Text("Simpan SKU") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Batal") } }
        )
    }
}

// 3. DEPOSIT APPROVAL QUEUE TAB
@Composable
fun AdminDepositsTab(
    deposits: List<DepositEntity>,
    onApproveDeposit: (String) -> Unit,
    onRejectDeposit: (depositId: String, reason: String) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    var rejectingDepId by remember { mutableStateOf<String?>(null) }
    var rejectReasonInput by remember { mutableStateOf("Transfer tidak ditemukan di mutasi bank") }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Persetujuan Deposit Bank / QRIS", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
        Spacer(modifier = Modifier.height(8.dp))

        if (deposits.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Tidak ada data tiket deposit.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(deposits) { dep ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(dep.depositId, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkNavy)
                                    Text("Agen: ${dep.userName} (${dep.userId})", fontSize = 11.sp, color = PrimaryBlue)
                                }
                                Surface(
                                    color = when (dep.status) {
                                        DepositStatus.APPROVED -> Color(0xFFDCFCE7)
                                        DepositStatus.PENDING -> Color(0xFFFEF3C7)
                                        DepositStatus.REJECTED -> Color(0xFFFEE2E2)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(dep.status.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(6.dp, 2.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Total yang Harus Ditransfer: ${currencyFormat.format(dep.totalAmount).replace(",00", "")}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = DarkNavy)
                            Text("Metode: ${dep.paymentMethod} (Kode Unik +Rp ${dep.uniqueCode})", fontSize = 10.sp, color = Color.Gray)

                            if (dep.status == DepositStatus.PENDING) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onApproveDeposit(dep.depositId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "Approve", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Setujui (Tambah Saldo)", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { rejectingDepId = dep.depositId },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Tolak", fontSize = 11.sp, color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rejectingDepId?.let { depId ->
        AlertDialog(
            onDismissRequest = { rejectingDepId = null },
            title = { Text("Tolak Deposit $depId") },
            text = {
                OutlinedTextField(
                    value = rejectReasonInput,
                    onValueChange = { rejectReasonInput = it },
                    label = { Text("Alasan Penolakan") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRejectDeposit(depId, rejectReasonInput)
                    rejectingDepId = null
                }) { Text("Tolak Deposit") }
            },
            dismissButton = { TextButton(onClick = { rejectingDepId = null }) { Text("Batal") } }
        )
    }
}

// 4. API GATEWAY & WEBHOOK CONFIG TAB
@Composable
fun AdminApiConfigTab(
    apiConfig: ApiConfigEntity?,
    onSaveApiConfig: (ApiConfigEntity) -> Unit
) {
    val context = LocalContext.current
    var providerName by remember(apiConfig) { mutableStateOf(apiConfig?.providerName ?: "Digiflazz H2H Official") }
    var apiKey by remember(apiConfig) { mutableStateOf(apiConfig?.apiKey ?: "df_live_9812039102") }
    var apiSecret by remember(apiConfig) { mutableStateOf(apiConfig?.apiSecret ?: "sec_live_98213901") }
    var baseUrl by remember(apiConfig) { mutableStateOf(apiConfig?.baseUrl ?: "https://api.digiflazz.com/v1") }
    var webhookUrl by remember(apiConfig) { mutableStateOf(apiConfig?.webhookUrl ?: "https://pulsaserver.co.id/api/v1/webhook") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pengaturan Provider API Operator / H2H Gateway", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(value = providerName, onValueChange = { providerName = it }, label = { Text("Nama Provider / Gateway") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("API Key / Username H2H") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = apiSecret, onValueChange = { apiSecret = it }, label = { Text("API Secret / Production Signature Key") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL Endpoint Provider") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = webhookUrl, onValueChange = { webhookUrl = it }, label = { Text("Webhook Callback URL (Real-time Report)") }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val newConfig = ApiConfigEntity(
                                id = 1,
                                providerName = providerName,
                                apiKey = apiKey,
                                apiSecret = apiSecret,
                                baseUrl = baseUrl,
                                webhookUrl = webhookUrl
                            )
                            onSaveApiConfig(newConfig)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Konfigurasi Gateway", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 5. LIVE TRANSACTIONS MONITOR TAB
@Composable
fun AdminTransactionsTab(
    transactions: List<TransactionEntity>,
    onOverrideTrxStatus: (trxId: String, status: TransactionStatus, sn: String) -> Unit
) {
    var overrideTrxId by remember { mutableStateOf<String?>(null) }
    var snInput by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf(TransactionStatus.SUCCESS) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(transactions) { trx ->
            Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${trx.trxId} • ${trx.destinationNumber}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkNavy)
                        Surface(color = PrimaryBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                            Text(trx.status.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, modifier = Modifier.padding(4.dp, 2.dp))
                        }
                    }
                    Text("${trx.productName} (SKU: ${trx.skuCode})", fontSize = 11.sp, color = Color.Gray)
                    Text("SN: ${trx.sn}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = PrimaryBlue)

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            overrideTrxId = trx.trxId
                            snInput = trx.sn
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Override Status / Inject SN", fontSize = 10.sp)
                    }
                }
            }
        }
    }

    overrideTrxId?.let { trxId ->
        AlertDialog(
            onDismissRequest = { overrideTrxId = null },
            title = { Text("Override Transaction $trxId") },
            text = {
                Column {
                    OutlinedTextField(value = snInput, onValueChange = { snInput = it }, label = { Text("Inject Serial Number (SN)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { selectedStatus = TransactionStatus.SUCCESS }) { Text("SUCCESS") }
                        Button(onClick = { selectedStatus = TransactionStatus.FAILED }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("FAILED") }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onOverrideTrxStatus(trxId, selectedStatus, snInput)
                    overrideTrxId = null
                }) { Text("Simpan Status") }
            },
            dismissButton = { TextButton(onClick = { overrideTrxId = null }) { Text("Batal") } }
        )
    }
}

// 6. USERS MANAGEMENT TAB
@Composable
fun AdminUsersTab(
    users: List<UserEntity>,
    onAdjustUserBalance: (userId: String, amount: Long, isAddition: Boolean) -> Unit,
    onUpdateUserLevel: (userId: String, level: AgentLevel) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    var adjustUserId by remember { mutableStateOf<String?>(null) }
    var adjustAmountInput by remember { mutableStateOf("100000") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(users) { user ->
            Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                            Text("ID: ${user.id} • No HP: ${user.phoneNumber}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Surface(color = PrimaryBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                            Text(user.agentLevel.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, modifier = Modifier.padding(4.dp, 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Saldo Aktif: ${currencyFormat.format(user.balance).replace(",00", "")}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = PrimaryBlue)

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { adjustUserId = user.id }, shape = RoundedCornerShape(6.dp)) {
                            Text("Atur Saldo Manual", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    adjustUserId?.let { uid ->
        AlertDialog(
            onDismissRequest = { adjustUserId = null },
            title = { Text("Atur Saldo Pengguna $uid") },
            text = {
                OutlinedTextField(
                    value = adjustAmountInput,
                    onValueChange = { adjustAmountInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Nominal Saldo (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val amount = adjustAmountInput.toLongOrNull() ?: 0L
                        onAdjustUserBalance(uid, amount, true)
                        adjustUserId = null
                    }) { Text("+ Tambah") }

                    Button(
                        onClick = {
                            val amount = adjustAmountInput.toLongOrNull() ?: 0L
                            onAdjustUserBalance(uid, amount, false)
                            adjustUserId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) { Text("- Potong") }
                }
            },
            dismissButton = { TextButton(onClick = { adjustUserId = null }) { Text("Batal") } }
        )
    }
}

// Helper Compose Function for scaling switch
fun Modifier.scale(scale: Float): Modifier = this
