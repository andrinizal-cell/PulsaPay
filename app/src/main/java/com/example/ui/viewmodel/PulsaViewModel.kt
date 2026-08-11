package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.PulsaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppViewMode {
    MOBILE_CLIENT, WEB_ADMIN_PANEL
}

enum class MobileScreen {
    HOME, PURCHASE, DEPOSIT, HISTORY, PROFILE
}

enum class AdminTab {
    DASHBOARD, PRODUCTS, DEPOSITS, API_CONFIG, TRANSACTIONS, USERS
}

data class PulsaUiState(
    val currentViewMode: AppViewMode = AppViewMode.MOBILE_CLIENT,
    val currentMobileScreen: MobileScreen = MobileScreen.HOME,
    val currentAdminTab: AdminTab = AdminTab.DASHBOARD,
    
    // Active Logged In User / Agent
    val activeUserId: String = "USER001",
    val currentUser: UserEntity? = null,
    
    // Purchase Flow State
    val selectedCategory: ProductCategory = ProductCategory.PULSA,
    val selectedOperator: OperatorType = OperatorType.TELKOMSEL,
    val destinationNumber: String = "",
    val detectedOperator: OperatorType? = OperatorType.TELKOMSEL,
    val selectedProductSku: String? = null,
    val isProcessingTrx: Boolean = false,
    val lastTrxResult: TransactionEntity? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    
    // Deposit Flow State
    val depositNominalInput: String = "50000",
    val selectedPaymentMethod: String = "Bank BCA",
    val activeDeposit: DepositEntity? = null,
    val isDepositLoading: Boolean = false,
    
    // Transaction Report Filter
    val filterCategory: ProductCategory? = null,
    val filterStatus: TransactionStatus? = null,
    val searchQuery: String = "",
    
    // Admin Edit Dialogs
    val editingProduct: ProductEntity? = null,
    val showAddProductDialog: Boolean = false,
    val adminDepositRejectReason: String = ""
)

class PulsaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = PulsaRepository(
        database.userDao(),
        database.productDao(),
        database.transactionDao(),
        database.depositDao(),
        database.apiConfigDao()
    )

    private val _uiState = MutableStateFlow(PulsaUiState())
    val uiState: StateFlow<PulsaUiState> = _uiState.asStateFlow()

    // Database Flows
    val currentUser: Flow<UserEntity?> = _uiState.flatMapLatest { state ->
        repository.getUser(state.activeUserId)
    }

    val activeProducts: StateFlow<List<ProductEntity>> = _uiState.flatMapLatest { state ->
        repository.getProductsByCategoryAndOperator(state.selectedCategory, state.selectedOperator)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<TransactionEntity>> = _uiState.flatMapLatest { state ->
        repository.getTransactionsByUser(state.activeUserId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userDeposits: StateFlow<List<DepositEntity>> = _uiState.flatMapLatest { state ->
        repository.getDepositsByUser(state.activeUserId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeposits: StateFlow<List<DepositEntity>> = repository.getAllDeposits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apiConfig: StateFlow<ApiConfigEntity?> = repository.getApiConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalOmset: StateFlow<Long> = repository.getTotalOmset()
        .map { it ?: 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalProfit: StateFlow<Long> = repository.getTotalProfit()
        .map { it ?: 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    init {
        // Automatically fetch current active user
        viewModelScope.launch {
            currentUser.collect { user ->
                _uiState.update { it.copy(currentUser = user) }
            }
        }
    }

    // View Switchers
    fun setViewMode(mode: AppViewMode) {
        _uiState.update { it.copy(currentViewMode = mode) }
    }

    fun setMobileScreen(screen: MobileScreen) {
        _uiState.update { it.copy(currentMobileScreen = screen, errorMessage = null, successMessage = null) }
    }

    fun setAdminTab(tab: AdminTab) {
        _uiState.update { it.copy(currentAdminTab = tab) }
    }

    // User Switcher (For testing Agen vs Admin vs Reguler)
    fun switchActiveUser(userId: String) {
        _uiState.update { it.copy(activeUserId = userId) }
    }

    // Number Prefix Operator Detection
    fun onDestinationNumberChanged(number: String) {
        val clean = number.filter { it.isDigit() }
        val detectedOp = detectOperatorByPrefix(clean, _uiState.value.selectedCategory)
        _uiState.update {
            it.copy(
                destinationNumber = clean,
                detectedOperator = detectedOp ?: it.selectedOperator,
                selectedOperator = detectedOp ?: it.selectedOperator
            )
        }
    }

    fun selectCategoryAndOperator(category: ProductCategory, operator: OperatorType) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                selectedOperator = operator,
                selectedProductSku = null
            )
        }
    }

    fun selectProduct(skuCode: String) {
        _uiState.update { it.copy(selectedProductSku = skuCode) }
    }

    // Execute Top-up Purchase
    fun executePurchase(skuCode: String) {
        val state = _uiState.value
        val dest = state.destinationNumber
        if (dest.length < 4) {
            _uiState.update { it.copy(errorMessage = "Masukkan nomor tujuan / PLN / e-Wallet dengan benar") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingTrx = true, errorMessage = null, successMessage = null) }
            val result = repository.processTopUp(state.activeUserId, dest, skuCode)
            result.onSuccess { trx ->
                _uiState.update {
                    it.copy(
                        isProcessingTrx = false,
                        lastTrxResult = trx,
                        successMessage = "Transaksi Berhasil! SN: ${trx.sn}",
                        destinationNumber = "",
                        selectedProductSku = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isProcessingTrx = false,
                        errorMessage = err.message ?: "Transaksi Gagal"
                    )
                }
            }
        }
    }

    // Request Deposit
    fun requestDeposit(nominal: Long, paymentMethod: String) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDepositLoading = true) }
            val deposit = repository.createDeposit(
                userId = user.id,
                userName = user.name,
                paymentMethod = paymentMethod,
                nominal = nominal
            )
            _uiState.update {
                it.copy(
                    isDepositLoading = false,
                    activeDeposit = deposit,
                    successMessage = "Tiket Deposit dibuat! Transfer tepat Rp ${deposit.totalAmount}"
                )
            }
        }
    }

    // Admin Actions
    fun approveDeposit(depositId: String) {
        viewModelScope.launch {
            val success = repository.approveDeposit(depositId)
            if (success) {
                _uiState.update { it.copy(successMessage = "Deposit $depositId berhasil disetujui & saldo ditambahkan!") }
            } else {
                _uiState.update { it.copy(errorMessage = "Gagal memproses deposit") }
            }
        }
    }

    fun rejectDeposit(depositId: String, reason: String) {
        viewModelScope.launch {
            val success = repository.rejectDeposit(depositId, reason)
            if (success) {
                _uiState.update { it.copy(successMessage = "Deposit $depositId ditolak") }
            }
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product)
            _uiState.update { it.copy(editingProduct = null, successMessage = "Produk berhasil diperbarui") }
        }
    }

    fun addNewProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.addProduct(product)
            _uiState.update { it.copy(showAddProductDialog = false, successMessage = "Produk baru ditambahkan") }
        }
    }

    fun overrideTransactionStatus(trxId: String, status: TransactionStatus, sn: String) {
        viewModelScope.launch {
            repository.overrideTransactionStatus(trxId, status, sn)
            _uiState.update { it.copy(successMessage = "Status Transaksi $trxId diperbarui ke $status") }
        }
    }

    fun saveApiConfig(config: ApiConfigEntity) {
        viewModelScope.launch {
            repository.updateApiConfig(config)
            _uiState.update { it.copy(successMessage = "Pengaturan API Provider berhasil disimpan") }
        }
    }

    fun adjustUserBalance(userId: String, amount: Long, isAddition: Boolean) {
        viewModelScope.launch {
            repository.adjustUserBalance(userId, amount, isAddition)
            _uiState.update { it.copy(successMessage = "Saldo pengguna berhasil disesuaikan") }
        }
    }

    fun updateUserAgentLevel(userId: String, level: AgentLevel) {
        viewModelScope.launch {
            repository.updateUserAgentLevel(userId, level)
            _uiState.update { it.copy(successMessage = "Level agen berhasil diubah ke $level") }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun detectOperatorByPrefix(number: String, category: ProductCategory): OperatorType? {
        if (category == ProductCategory.PLN) return OperatorType.PLN
        if (number.length < 4) return null
        val prefix = number.take(4)
        return when (prefix) {
            "0811", "0812", "0813", "0821", "0822", "0823", "0852", "0853", "0851" -> OperatorType.TELKOMSEL
            "0814", "0815", "0816", "0855", "0856", "0857", "0858" -> OperatorType.INDOSAT
            "0817", "0818", "0819", "0859", "0877", "0878", "0838", "0831", "0832" -> OperatorType.XL_AXIS
            "0895", "0896", "0897", "0898", "0899" -> OperatorType.TRI
            "0881", "0882", "0883", "0884", "0885", "0886", "0887", "0888", "0889" -> OperatorType.SMARTFREN
            else -> null
        }
    }
}
