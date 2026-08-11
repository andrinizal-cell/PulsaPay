package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        TransactionEntity::class,
        DepositEntity::class,
        ApiConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun depositDao(): DepositDao
    abstract fun apiConfigDao(): ApiConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "server_pulsa_db"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            // Seed Users
            val defaultUsers = listOf(
                UserEntity(
                    id = "USER001",
                    name = "Budi Santoso (Agen Utama)",
                    phoneNumber = "081234567890",
                    pin = "1234",
                    balance = 2500000L,
                    role = UserRole.AGENT,
                    agentLevel = AgentLevel.DISTRIBUTOR
                ),
                UserEntity(
                    id = "USER002",
                    name = "Siti Rahma (Konter Cell)",
                    phoneNumber = "085712345678",
                    pin = "1234",
                    balance = 750000L,
                    role = UserRole.USER,
                    agentLevel = AgentLevel.PREMIUM
                ),
                UserEntity(
                    id = "ADMIN001",
                    name = "Admin Master Server",
                    phoneNumber = "088899990000",
                    pin = "9999",
                    balance = 100000000L,
                    role = UserRole.ADMIN,
                    agentLevel = AgentLevel.DISTRIBUTOR
                )
            )
            db.userDao().insertUsers(defaultUsers)

            // Seed Initial API Config
            val defaultConfig = ApiConfigEntity(
                id = 1,
                providerName = "Digiflazz H2H (Official Gateway)",
                apiKey = "df_prod_982319283120",
                apiSecret = "sk_live_9812301231",
                baseUrl = "https://api.digiflazz.com/v1",
                webhookUrl = "https://pulsaserver.co.id/api/v1/webhook",
                isAutoDepositActive = true,
                globalMarkupPercent = 3
            )
            db.apiConfigDao().insertOrUpdateConfig(defaultConfig)

            // Seed Initial Products
            val defaultProducts = listOf(
                // PULSA TELKOMSEL
                ProductEntity("S5", "Telkomsel Reguler 5.000", ProductCategory.PULSA, OperatorType.TELKOMSEL, 5150, 5600, true),
                ProductEntity("S10", "Telkomsel Reguler 10.000", ProductCategory.PULSA, OperatorType.TELKOMSEL, 10150, 10700, true),
                ProductEntity("S25", "Telkomsel Reguler 25.000", ProductCategory.PULSA, OperatorType.TELKOMSEL, 24900, 25500, true),
                ProductEntity("S50", "Telkomsel Reguler 50.000", ProductCategory.PULSA, OperatorType.TELKOMSEL, 49200, 50200, true),
                ProductEntity("S100", "Telkomsel Reguler 100.000", ProductCategory.PULSA, OperatorType.TELKOMSEL, 97500, 99000, true),

                // PULSA INDOSAT
                ProductEntity("I5", "Indosat Ooredoo 5.000", ProductCategory.PULSA, OperatorType.INDOSAT, 5200, 5700, true),
                ProductEntity("I10", "Indosat Ooredoo 10.000", ProductCategory.PULSA, OperatorType.INDOSAT, 10200, 10750, true),
                ProductEntity("I25", "Indosat Ooredoo 25.000", ProductCategory.PULSA, OperatorType.INDOSAT, 24850, 25500, true),
                ProductEntity("I50", "Indosat Ooredoo 50.000", ProductCategory.PULSA, OperatorType.INDOSAT, 49100, 50100, true),
                ProductEntity("I100", "Indosat Ooredoo 100.000", ProductCategory.PULSA, OperatorType.INDOSAT, 97200, 98800, true),

                // PULSA XL & AXIS
                ProductEntity("X5", "XL / Axis Reguler 5.000", ProductCategory.PULSA, OperatorType.XL_AXIS, 5100, 5600, true),
                ProductEntity("X10", "XL / Axis Reguler 10.000", ProductCategory.PULSA, OperatorType.XL_AXIS, 10100, 10600, true),
                ProductEntity("X25", "XL / Axis Reguler 25.000", ProductCategory.PULSA, OperatorType.XL_AXIS, 24800, 25400, true),
                ProductEntity("X50", "XL / Axis Reguler 50.000", ProductCategory.PULSA, OperatorType.XL_AXIS, 49000, 50000, true),

                // PULSA TRI & SMARTFREN
                ProductEntity("T5", "Tri Reguler 5.000", ProductCategory.PULSA, OperatorType.TRI, 5050, 5500, true),
                ProductEntity("T10", "Tri Reguler 10.000", ProductCategory.PULSA, OperatorType.TRI, 10050, 10500, true),
                ProductEntity("SM5", "Smartfren 5.000", ProductCategory.PULSA, OperatorType.SMARTFREN, 5100, 5600, true),
                ProductEntity("SM10", "Smartfren 10.000", ProductCategory.PULSA, OperatorType.SMARTFREN, 10100, 10600, true),

                // PAKET DATA
                ProductEntity("TD1", "Telkomsel Data OMG 4GB 30 Hari", ProductCategory.PAKET_DATA, OperatorType.TELKOMSEL, 24500, 27000, true),
                ProductEntity("TD2", "Telkomsel Data Combo 10GB + Call", ProductCategory.PAKET_DATA, OperatorType.TELKOMSEL, 48000, 52000, true),
                ProductEntity("ID1", "Indosat Freedom Internet 7GB 30 Hari", ProductCategory.PAKET_DATA, OperatorType.INDOSAT, 22000, 25000, true),
                ProductEntity("ID2", "Indosat Freedom Unlimited 20GB", ProductCategory.PAKET_DATA, OperatorType.INDOSAT, 55000, 60000, true),
                ProductEntity("XD1", "XL Extra Combo Flex 12GB", ProductCategory.PAKET_DATA, OperatorType.XL_AXIS, 34000, 38000, true),

                // PLN TOKEN
                ProductEntity("PLN20", "PLN Token Rp 20.000", ProductCategory.PLN, OperatorType.PLN, 20100, 21500, true),
                ProductEntity("PLN50", "PLN Token Rp 50.000", ProductCategory.PLN, OperatorType.PLN, 50100, 51500, true),
                ProductEntity("PLN100", "PLN Token Rp 100.000", ProductCategory.PLN, OperatorType.PLN, 100100, 101500, true),
                ProductEntity("PLN200", "PLN Token Rp 200.000", ProductCategory.PLN, OperatorType.PLN, 200100, 201500, true),

                // E-MONEY
                ProductEntity("DANA20", "Topup DANA Saldo Rp 20.000", ProductCategory.E_MONEY, OperatorType.DANA, 20300, 21000, true),
                ProductEntity("DANA50", "Topup DANA Saldo Rp 50.000", ProductCategory.E_MONEY, OperatorType.DANA, 50300, 51000, true),
                ProductEntity("GOPAY50", "Topup GoPay Customer Rp 50.000", ProductCategory.E_MONEY, OperatorType.GOPAY, 50300, 51000, true),
                ProductEntity("OVO50", "Topup OVO Saldo Rp 50.000", ProductCategory.E_MONEY, OperatorType.OVO, 50350, 51000, true),
                ProductEntity("SHOPEE50", "Topup ShopeePay Rp 50.000", ProductCategory.E_MONEY, OperatorType.SHOPEEPAY, 50250, 51000, true)
            )
            db.productDao().insertProducts(defaultProducts)

            // Seed Sample Initial Transactions & Deposits
            val now = System.currentTimeMillis()
            val hour = 3600000L
            val sampleTrx = listOf(
                TransactionEntity(
                    trxId = "TRX-981203",
                    userId = "USER001",
                    destinationNumber = "081298765432",
                    skuCode = "S10",
                    productName = "Telkomsel Reguler 10.000",
                    category = ProductCategory.PULSA,
                    modalPrice = 10150,
                    sellPrice = 10700,
                    profit = 550,
                    status = TransactionStatus.SUCCESS,
                    sn = "202608110915129812",
                    timestamp = now - 2 * hour,
                    providerResponse = "SUCCESS: SN 202608110915129812"
                ),
                TransactionEntity(
                    trxId = "TRX-981204",
                    userId = "USER001",
                    destinationNumber = "54109823101",
                    skuCode = "PLN50",
                    productName = "PLN Token Rp 50.000",
                    category = ProductCategory.PLN,
                    modalPrice = 50100,
                    sellPrice = 51500,
                    profit = 1400,
                    status = TransactionStatus.SUCCESS,
                    sn = "1423-8910-2391-4819 / 32.5 kWh",
                    timestamp = now - hour,
                    providerResponse = "SUCCESS: SN 1423-8910-2391-4819"
                )
            )
            for (trx in sampleTrx) {
                db.transactionDao().insertTransaction(trx)
            }

            val sampleDeposit = DepositEntity(
                depositId = "DEP-90182",
                userId = "USER001",
                userName = "Budi Santoso",
                paymentMethod = "Bank BCA",
                accountNumber = "8910-2391-01 a/n PT PULSA SERVER INDONESIA",
                nominal = 500000,
                uniqueCode = 241,
                totalAmount = 500241,
                status = DepositStatus.APPROVED,
                timestamp = now - 5 * hour
            )
            db.depositDao().insertDeposit(sampleDeposit)
        }
    }
}
