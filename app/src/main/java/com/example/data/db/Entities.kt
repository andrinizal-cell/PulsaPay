package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    USER, AGENT, ADMIN
}

enum class AgentLevel {
    BASIC, PREMIUM, DISTRIBUTOR
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String,
    val pin: String = "1234",
    val balance: Long = 0L,
    val role: UserRole = UserRole.USER,
    val agentLevel: AgentLevel = AgentLevel.BASIC
)

enum class ProductCategory {
    PULSA, PAKET_DATA, PLN, E_MONEY, VOUCHER_GAME
}

enum class OperatorType {
    TELKOMSEL, INDOSAT, XL_AXIS, TRI, SMARTFREN, PLN, DANA, GOPAY, OVO, SHOPEEPAY
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val skuCode: String,
    val productName: String,
    val category: ProductCategory,
    val operator: OperatorType,
    val modalPrice: Long,
    val sellPrice: Long,
    val isActive: Boolean = true,
    val providerName: String = "Digiflazz H2H"
)

enum class TransactionStatus {
    PENDING, SUCCESS, FAILED
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val trxId: String,
    val userId: String,
    val destinationNumber: String,
    val skuCode: String,
    val productName: String,
    val category: ProductCategory,
    val modalPrice: Long,
    val sellPrice: Long,
    val profit: Long,
    val status: TransactionStatus,
    val sn: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val providerResponse: String = "OK"
)

enum class DepositStatus {
    PENDING, APPROVED, REJECTED
}

@Entity(tableName = "deposits")
data class DepositEntity(
    @PrimaryKey val depositId: String,
    val userId: String,
    val userName: String,
    val paymentMethod: String, // BCA, Mandiri, BRI, BNI, QRIS, Dana, GoPay
    val accountNumber: String = "",
    val nominal: Long,
    val uniqueCode: Int,
    val totalAmount: Long,
    val status: DepositStatus = DepositStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis(),
    val rejectReason: String = ""
)

@Entity(tableName = "api_configs")
data class ApiConfigEntity(
    @PrimaryKey val id: Int = 1,
    val providerName: String = "Digiflazz H2H",
    val apiKey: String = "df_live_891230192381293",
    val apiSecret: String = "sec_98123891283",
    val baseUrl: String = "https://api.digiflazz.com/v1",
    val webhookUrl: String = "https://serverpulsa.app/api/webhook",
    val isAutoDepositActive: Boolean = true,
    val globalMarkupPercent: Int = 5
)
