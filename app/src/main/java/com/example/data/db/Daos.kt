package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserOnce(userId: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY role DESC, name ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("UPDATE users SET balance = balance + :amount WHERE id = :userId")
    suspend fun addBalance(userId: String, amount: Long)

    @Query("UPDATE users SET balance = balance - :amount WHERE id = :userId AND balance >= :amount")
    suspend fun deductBalance(userId: String, amount: Long): Int

    @Query("UPDATE users SET agentLevel = :level WHERE id = :userId")
    suspend fun updateAgentLevel(userId: String, level: AgentLevel)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY category ASC, operator ASC, modalPrice ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY modalPrice ASC")
    fun getActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE category = :category AND operator = :operator AND isActive = 1 ORDER BY modalPrice ASC")
    fun getProductsByCategoryAndOperator(category: ProductCategory, operator: OperatorType): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE skuCode = :skuCode LIMIT 1")
    suspend fun getProductBySku(skuCode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("UPDATE products SET sellPrice = :sellPrice, isActive = :isActive WHERE skuCode = :skuCode")
    suspend fun updatePriceAndStatus(skuCode: String, sellPrice: Long, isActive: Boolean)

    @Query("DELETE FROM products WHERE skuCode = :skuCode")
    suspend fun deleteProduct(skuCode: String)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactionsByUserId(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE trxId = :trxId LIMIT 1")
    suspend fun getTransactionById(trxId: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(trx: TransactionEntity)

    @Update
    suspend fun updateTransaction(trx: TransactionEntity)

    @Query("UPDATE transactions SET status = :status, sn = :sn, providerResponse = :response WHERE trxId = :trxId")
    suspend fun updateTransactionStatus(trxId: String, status: TransactionStatus, sn: String, response: String)

    @Query("SELECT SUM(sellPrice) FROM transactions WHERE status = 'SUCCESS'")
    fun getTotalOmset(): Flow<Long?>

    @Query("SELECT SUM(profit) FROM transactions WHERE status = 'SUCCESS'")
    fun getTotalProfit(): Flow<Long?>

    @Query("SELECT COUNT(*) FROM transactions")
    fun getTotalTrxCount(): Flow<Int>
}

@Dao
interface DepositDao {
    @Query("SELECT * FROM deposits ORDER BY timestamp DESC")
    fun getAllDeposits(): Flow<List<DepositEntity>>

    @Query("SELECT * FROM deposits WHERE userId = :userId ORDER BY timestamp DESC")
    fun getDepositsByUserId(userId: String): Flow<List<DepositEntity>>

    @Query("SELECT * FROM deposits WHERE depositId = :depositId LIMIT 1")
    suspend fun getDepositById(depositId: String): DepositEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeposit(deposit: DepositEntity)

    @Query("UPDATE deposits SET status = :status, rejectReason = :reason WHERE depositId = :depositId")
    suspend fun updateDepositStatus(depositId: String, status: DepositStatus, reason: String = "")
}

@Dao
interface ApiConfigDao {
    @Query("SELECT * FROM api_configs WHERE id = 1 LIMIT 1")
    fun getApiConfig(): Flow<ApiConfigEntity?>

    @Query("SELECT * FROM api_configs WHERE id = 1 LIMIT 1")
    suspend fun getApiConfigOnce(): ApiConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateConfig(config: ApiConfigEntity)
}
