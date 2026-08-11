package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

class PulsaRepository(
    private val userDao: UserDao,
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val depositDao: DepositDao,
    private val apiConfigDao: ApiConfigDao
) {
    fun getUser(userId: String): Flow<UserEntity?> = userDao.getUserById(userId)
    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()
    
    fun getProductsByCategoryAndOperator(category: ProductCategory, operator: OperatorType): Flow<List<ProductEntity>> =
        productDao.getProductsByCategoryAndOperator(category, operator)
        
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()

    fun getTransactionsByUser(userId: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByUserId(userId)

    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    fun getDepositsByUser(userId: String): Flow<List<DepositEntity>> =
        depositDao.getDepositsByUserId(userId)

    fun getAllDeposits(): Flow<List<DepositEntity>> = depositDao.getAllDeposits()

    fun getApiConfig(): Flow<ApiConfigEntity?> = apiConfigDao.getApiConfig()

    fun getTotalOmset(): Flow<Long?> = transactionDao.getTotalOmset()
    fun getTotalProfit(): Flow<Long?> = transactionDao.getTotalProfit()
    fun getTotalTrxCount(): Flow<Int> = transactionDao.getTotalTrxCount()

    // Process instant topup transaction
    suspend fun processTopUp(
        userId: String,
        destinationNumber: String,
        skuCode: String
    ): Result<TransactionEntity> {
        val user = userDao.getUserOnce(userId) ?: return Result.failure(Exception("User tidak ditemukan"))
        val product = productDao.getProductBySku(skuCode) ?: return Result.failure(Exception("Produk tidak ditemukan"))

        if (!product.isActive) {
            return Result.failure(Exception("Produk sedang gangguan/nonaktif"))
        }

        if (user.balance < product.sellPrice) {
            return Result.failure(Exception("Saldo tidak mencukupi (Sisa Rp ${user.balance}, Harga Rp ${product.sellPrice})"))
        }

        // Deduct user balance
        val deducted = userDao.deductBalance(userId, product.sellPrice)
        if (deducted == 0) {
            return Result.failure(Exception("Gagal potong saldo"))
        }

        val trxId = "TRX-" + System.currentTimeMillis().toString().takeLast(7) + Random.nextInt(10, 99)
        val profit = product.sellPrice - product.modalPrice

        val pendingTrx = TransactionEntity(
            trxId = trxId,
            userId = userId,
            destinationNumber = destinationNumber,
            skuCode = product.skuCode,
            productName = product.productName,
            category = product.category,
            modalPrice = product.modalPrice,
            sellPrice = product.sellPrice,
            profit = profit,
            status = TransactionStatus.PENDING,
            sn = "PROSES H2H API...",
            timestamp = System.currentTimeMillis(),
            providerResponse = "Request sent to ${product.providerName}"
        )

        transactionDao.insertTransaction(pendingTrx)

        // Simulate Operator API Call delay (1.5 seconds)
        delay(1500)

        // Generate Serial Number / Token
        val generatedSn = when (product.category) {
            ProductCategory.PLN -> "${Random.nextInt(1000, 9999)}-${Random.nextInt(1000, 9999)}-${Random.nextInt(1000, 9999)}-${Random.nextInt(1000, 9999)} / ${(product.sellPrice / 1500).coerceAtLeast(10)} kWh"
            else -> "${System.currentTimeMillis().toString().takeLast(10)}${Random.nextInt(100000, 999999)}"
        }

        val successTrx = pendingTrx.copy(
            status = TransactionStatus.SUCCESS,
            sn = generatedSn,
            providerResponse = "SUCCESS 200 OK - SN: $generatedSn"
        )

        transactionDao.updateTransaction(successTrx)
        return Result.success(successTrx)
    }

    // Request new Deposit ticket
    suspend fun createDeposit(
        userId: String,
        userName: String,
        paymentMethod: String,
        nominal: Long
    ): DepositEntity {
        val uniqueCode = Random.nextInt(100, 999)
        val totalAmount = nominal + uniqueCode
        val depId = "DEP-" + System.currentTimeMillis().toString().takeLast(6)

        val bankAccount = when {
            paymentMethod.contains("BCA", ignoreCase = true) -> "8291038190 a/n PT PULSA SERVER NUSANTARA"
            paymentMethod.contains("Mandiri", ignoreCase = true) -> "137000981293 a/n PT PULSA SERVER NUSANTARA"
            paymentMethod.contains("BRI", ignoreCase = true) -> "0192019283120 a/n PT PULSA SERVER NUSANTARA"
            paymentMethod.contains("BNI", ignoreCase = true) -> "08912831920 a/n PT PULSA SERVER NUSANTARA"
            paymentMethod.contains("QRIS", ignoreCase = true) -> "ID102930192301 - ALL PAYMENT"
            else -> "081234567890 (E-Wallet Instant)"
        }

        val deposit = DepositEntity(
            depositId = depId,
            userId = userId,
            userName = userName,
            paymentMethod = paymentMethod,
            accountNumber = bankAccount,
            nominal = nominal,
            uniqueCode = uniqueCode,
            totalAmount = totalAmount,
            status = DepositStatus.PENDING,
            timestamp = System.currentTimeMillis()
        )

        depositDao.insertDeposit(deposit)
        return deposit
    }

    // Admin approves deposit (Auto-adds user balance)
    suspend fun approveDeposit(depositId: String): Boolean {
        val deposit = depositDao.getDepositById(depositId) ?: return false
        if (deposit.status != DepositStatus.PENDING) return false

        // Add user balance
        userDao.addBalance(deposit.userId, deposit.totalAmount)
        depositDao.updateDepositStatus(depositId, DepositStatus.APPROVED)
        return true
    }

    // Admin rejects deposit
    suspend fun rejectDeposit(depositId: String, reason: String): Boolean {
        val deposit = depositDao.getDepositById(depositId) ?: return false
        if (deposit.status != DepositStatus.PENDING) return false

        depositDao.updateDepositStatus(depositId, DepositStatus.REJECTED, reason)
        return true
    }

    // Admin updates product price & status
    suspend fun updateProduct(product: ProductEntity) {
        productDao.updateProduct(product)
    }

    // Admin creates or adds a new product
    suspend fun addProduct(product: ProductEntity) {
        productDao.insertProducts(listOf(product))
    }

    // Admin overrides transaction status
    suspend fun overrideTransactionStatus(trxId: String, status: TransactionStatus, sn: String) {
        val trx = transactionDao.getTransactionById(trxId) ?: return
        if (trx.status != TransactionStatus.FAILED && status == TransactionStatus.FAILED) {
            // Refund balance if changed from pending/success to failed
            userDao.addBalance(trx.userId, trx.sellPrice)
        }
        transactionDao.updateTransactionStatus(trxId, status, sn, "ADMIN OVERRIDE to $status")
    }

    // Admin updates API Config
    suspend fun updateApiConfig(config: ApiConfigEntity) {
        apiConfigDao.insertOrUpdateConfig(config)
    }

    // Admin manual balance adjustment
    suspend fun adjustUserBalance(userId: String, amount: Long, isAddition: Boolean) {
        if (isAddition) {
            userDao.addBalance(userId, amount)
        } else {
            userDao.deductBalance(userId, amount)
        }
    }

    suspend fun updateUserAgentLevel(userId: String, level: AgentLevel) {
        userDao.updateAgentLevel(userId, level)
    }
}
