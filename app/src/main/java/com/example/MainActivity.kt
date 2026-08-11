package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.UserRole
import com.example.ui.components.AppHeader
import com.example.ui.components.DepositModal
import com.example.ui.components.ReceiptDialog
import com.example.ui.screens.*
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.*

class MainActivity : ComponentActivity() {

    private val viewModel: PulsaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ServerPulsaMainApp(viewModel)
            }
        }
    }
}

@Composable
fun ServerPulsaMainApp(viewModel: PulsaViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle(initialValue = null)
    val activeProducts by viewModel.activeProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val userDeposits by viewModel.userDeposits.collectAsStateWithLifecycle()
    val allDeposits by viewModel.allDeposits.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val apiConfig by viewModel.apiConfig.collectAsStateWithLifecycle()
    val totalOmset by viewModel.totalOmset.collectAsStateWithLifecycle()
    val totalProfit by viewModel.totalProfit.collectAsStateWithLifecycle()

    var showDepositModal by remember { mutableStateOf(false) }
    var showUserPicker by remember { mutableStateOf(false) }

    // Display Messages Toast
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppHeader(
                user = currentUser,
                currentViewMode = uiState.currentViewMode,
                onViewModeToggle = { mode -> viewModel.setViewMode(mode) },
                onDepositClick = { showDepositModal = true },
                onUserSwitch = { showUserPicker = true }
            )
        },
        bottomBar = {
            if (uiState.currentViewMode == AppViewMode.MOBILE_CLIENT) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = PrimaryBlue,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = uiState.currentMobileScreen == MobileScreen.HOME,
                        onClick = { viewModel.setMobileScreen(MobileScreen.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                        label = { Text("Beranda", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = uiState.currentMobileScreen == MobileScreen.PURCHASE,
                        onClick = { viewModel.setMobileScreen(MobileScreen.PURCHASE) },
                        icon = { Icon(Icons.Default.FlashOn, contentDescription = "Beli / Topup") },
                        label = { Text("Top-Up", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = uiState.currentMobileScreen == MobileScreen.DEPOSIT,
                        onClick = { viewModel.setMobileScreen(MobileScreen.DEPOSIT) },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Deposit") },
                        label = { Text("Deposit", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    NavigationBarItem(
                        selected = uiState.currentMobileScreen == MobileScreen.HISTORY,
                        onClick = { viewModel.setMobileScreen(MobileScreen.HISTORY) },
                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Riwayat") },
                        label = { Text("Riwayat", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.currentViewMode == AppViewMode.MOBILE_CLIENT) {
                // MOBILE AGENT APP SCREENS
                when (uiState.currentMobileScreen) {
                    MobileScreen.HOME -> HomeScreen(
                        recentTransactions = userTransactions,
                        onSelectCategory = { cat, op ->
                            viewModel.selectCategoryAndOperator(cat, op)
                            viewModel.setMobileScreen(MobileScreen.PURCHASE)
                        },
                        onViewAllHistory = { viewModel.setMobileScreen(MobileScreen.HISTORY) },
                        onOpenDeposit = { showDepositModal = true }
                    )
                    MobileScreen.PURCHASE -> PurchaseScreen(
                        selectedCategory = uiState.selectedCategory,
                        selectedOperator = uiState.selectedOperator,
                        destinationNumber = uiState.destinationNumber,
                        detectedOperator = uiState.detectedOperator,
                        products = activeProducts,
                        selectedSku = uiState.selectedProductSku,
                        isProcessing = uiState.isProcessingTrx,
                        errorMessage = uiState.errorMessage,
                        onCategorySelected = { cat, op -> viewModel.selectCategoryAndOperator(cat, op) },
                        onDestinationNumberChanged = { num -> viewModel.onDestinationNumberChanged(num) },
                        onSelectProduct = { sku -> viewModel.selectProduct(sku) },
                        onExecutePurchase = { sku -> viewModel.executePurchase(sku) }
                    )
                    MobileScreen.DEPOSIT -> DepositScreen(
                        deposits = userDeposits,
                        onOpenDepositModal = { showDepositModal = true }
                    )
                    MobileScreen.HISTORY -> HistoryScreen(
                        transactions = userTransactions
                    )
                    MobileScreen.PROFILE -> HomeScreen(
                        recentTransactions = userTransactions,
                        onSelectCategory = { cat, op ->
                            viewModel.selectCategoryAndOperator(cat, op)
                            viewModel.setMobileScreen(MobileScreen.PURCHASE)
                        },
                        onViewAllHistory = { viewModel.setMobileScreen(MobileScreen.HISTORY) },
                        onOpenDeposit = { showDepositModal = true }
                    )
                }
            } else {
                // WEB ADMIN CONTROL PANEL
                AdminDashboardScreen(
                    currentTab = uiState.currentAdminTab,
                    onTabSelected = { tab -> viewModel.setAdminTab(tab) },
                    totalOmset = totalOmset,
                    totalProfit = totalProfit,
                    products = allProducts,
                    deposits = allDeposits,
                    transactions = allTransactions,
                    users = allUsers,
                    apiConfig = apiConfig,
                    onApproveDeposit = { depId -> viewModel.approveDeposit(depId) },
                    onRejectDeposit = { depId, reason -> viewModel.rejectDeposit(depId, reason) },
                    onSaveProduct = { prod -> viewModel.saveProduct(prod) },
                    onAddProduct = { prod -> viewModel.addNewProduct(prod) },
                    onOverrideTrxStatus = { trxId, status, sn -> viewModel.overrideTransactionStatus(trxId, status, sn) },
                    onSaveApiConfig = { cfg -> viewModel.saveApiConfig(cfg) },
                    onAdjustUserBalance = { uid, amt, add -> viewModel.adjustUserBalance(uid, amt, add) },
                    onUpdateUserLevel = { uid, lvl -> viewModel.updateUserAgentLevel(uid, lvl) }
                )
            }
        }
    }

    // DEPOSIT MODAL DIALOG
    if (showDepositModal) {
        DepositModal(
            activeDeposit = uiState.activeDeposit,
            onDismiss = {
                showDepositModal = false
                viewModel.clearMessages()
            },
            onRequestDeposit = { nominal, method ->
                viewModel.requestDeposit(nominal, method)
            }
        )
    }

    // USER / ROLE SWITCHER DIALOG
    if (showUserPicker) {
        AlertDialog(
            onDismissRequest = { showUserPicker = false },
            title = { Text("Ganti Akun Pengguna / Agen", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    allUsers.forEach { user ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (user.id == uiState.activeUserId) PrimaryBlue.copy(alpha = 0.1f) else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.switchActiveUser(user.id)
                                    showUserPicker = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(user.name, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                                        Text("Role: ${user.role.name} (${user.agentLevel.name})", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Text("Rp ${user.balance}", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUserPicker = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}
