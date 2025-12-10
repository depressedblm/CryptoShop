package com.crypto.shop.data.repository

import com.crypto.shop.data.database.AppDatabase
import com.crypto.shop.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class CryptoRepository(private val database: AppDatabase) {

    // User operations
    suspend fun registerUser(username: String, password: String): Boolean {
        return try {
            val existingUser = database.userDao().getUser(username)
            if (existingUser != null) {
                false
            } else {
                val user = User(username, password)
                database.userDao().insertUser(user)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun loginUser(username: String, password: String): User? {
        return database.userDao().login(username, password)
    }

    // Cryptocurrency operations
    fun getAllCryptocurrencies(): Flow<List<Cryptocurrency>> {
        return database.cryptocurrencyDao().getAllCryptos()
    }

    suspend fun getCryptocurrency(id: String): Cryptocurrency? {
        return database.cryptocurrencyDao().getCryptoById(id)
    }

    suspend fun updateCryptocurrencyPrice(crypto: Cryptocurrency, newPrice: Double) {
        crypto.price = newPrice
        database.cryptocurrencyDao().updateCrypto(crypto)
    }

    // User cryptocurrency operations
    fun getUserCryptocurrencies(username: String): Flow<List<UserCrypto>> {
        return database.userCryptoDao().getUserCryptos(username)
    }

    suspend fun buyCryptocurrency(username: String, cryptoId: String, amount: Double): Boolean {
        return try {
            val user = database.userDao().getUser(username) ?: return false
            val crypto = database.cryptocurrencyDao().getCryptoById(cryptoId) ?: return false
            val totalCost = crypto.price * amount

            if (user.balance >= totalCost) {
                // Update user balance
                val updatedUser = user.copy(balance = user.balance - totalCost)
                database.userDao().insertUser(updatedUser)

                // Update or create user crypto
                val existingUserCrypto = database.userCryptoDao().getUserCrypto(username, cryptoId)
                if (existingUserCrypto != null) {
                    val updatedCrypto = existingUserCrypto.copy(amount = existingUserCrypto.amount + amount)
                    database.userCryptoDao().updateUserCrypto(updatedCrypto)
                } else {
                    val newUserCrypto = UserCrypto(username, cryptoId, amount)
                    database.userCryptoDao().insertUserCrypto(newUserCrypto)
                }

                // Add transaction
                val transaction = Transaction(
                    username = username,
                    type = "BUY",
                    cryptocurrency = crypto.name,
                    amount = amount,
                    price = crypto.price,
                    total = totalCost
                )
                database.transactionDao().insertTransaction(transaction)

                // ИСПРАВЛЕНИЕ 1: Глобальное изменение цен ВСЕХ криптовалют при покупке
                updateAllCryptocurrencyPrices("BUY")

                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun sellCryptocurrency(username: String, cryptoId: String, amount: Double): Boolean {
        return try {
            val user = database.userDao().getUser(username) ?: return false
            val crypto = database.cryptocurrencyDao().getCryptoById(cryptoId) ?: return false
            val userCrypto = database.userCryptoDao().getUserCrypto(username, cryptoId) ?: return false

            if (userCrypto.amount >= amount) {
                val totalValue = crypto.price * amount

                // Update user balance
                val updatedUser = user.copy(balance = user.balance + totalValue)
                database.userDao().insertUser(updatedUser)

                // Update user crypto
                if (userCrypto.amount == amount) {
                    database.userCryptoDao().deleteUserCrypto(userCrypto)
                } else {
                    val updatedCrypto = userCrypto.copy(amount = userCrypto.amount - amount)
                    database.userCryptoDao().updateUserCrypto(updatedCrypto)
                }

                // Add transaction
                val transaction = Transaction(
                    username = username,
                    type = "SELL",
                    cryptocurrency = crypto.name,
                    amount = amount,
                    price = crypto.price,
                    total = totalValue
                )
                database.transactionDao().insertTransaction(transaction)

                // ИСПРАВЛЕНИЕ 1: Глобальное изменение цен ВСЕХ криптовалют при продаже
                updateAllCryptocurrencyPrices("SELL")

                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    // ИСПРАВЛЕНИЕ 2: Глобальное изменение цен всех криптовалют
    private suspend fun updateAllCryptocurrencyPrices(operationType: String) {
        val allCryptos = database.cryptocurrencyDao().getAllCryptos().first()

        allCryptos.forEach { crypto ->
            val newPrice = when (operationType) {
                "BUY" -> {
                    // При покупке: ВСЕ криптовалюты растут, но купленная - больше
                    val baseIncrease = Random.nextDouble(0.1, 0.5) // 0.1-0.5% для всех
                    crypto.price * (1 + baseIncrease / 100)
                }
                "SELL" -> {
                    // При продаже: ВСЕ криптовалюты падают, но проданная - больше
                    val baseDecrease = Random.nextDouble(0.1, 0.5) // 0.1-0.5% для всех
                    crypto.price * (1 - baseDecrease / 100)
                }
                else -> crypto.price
            }

            // Гарантируем, что цена не уйдет ниже минимального значения
            val minPrice = when (crypto.id) {
                "bitcoin" -> 1000.0
                "ethereum" -> 100.0
                "ripple" -> 0.01
                "litecoin" -> 10.0
                "cardano" -> 0.1
                else -> 0.001
            }

            val finalPrice = newPrice.coerceAtLeast(minPrice)
            updateCryptocurrencyPrice(crypto, finalPrice)
        }
    }

    // Новая функция: случайное изменение цен (имитация рыночных колебаний)
    suspend fun simulateMarketFluctuations() {
        val allCryptos = database.cryptocurrencyDao().getAllCryptos().first()

        allCryptos.forEach { crypto ->
            // Случайное изменение от -2% до +2%
            val randomChange = Random.nextDouble(-2.0, 2.0)
            val newPrice = crypto.price * (1 + randomChange / 100)

            // Гарантируем минимальную цену
            val minPrice = when (crypto.id) {
                "bitcoin" -> 1000.0
                "ethereum" -> 100.0
                "ripple" -> 0.01
                "litecoin" -> 10.0
                "cardano" -> 0.1
                else -> 0.001
            }

            val finalPrice = newPrice.coerceAtLeast(minPrice)
            updateCryptocurrencyPrice(crypto, finalPrice)
        }
    }

    fun getUserTransactions(username: String): Flow<List<Transaction>> {
        return database.transactionDao().getUserTransactions(username)
    }

    suspend fun initializeCryptocurrencies() {
        val existingCryptos = database.cryptocurrencyDao().getAllCryptos().first()
        if (existingCryptos.isNotEmpty()) {
            return // Already initialized
        }

        val cryptos = listOf(
            Cryptocurrency("bitcoin", "Bitcoin", "BTC", 50000.0),
            Cryptocurrency("ethereum", "Ethereum", "ETH", 3500.0),
            Cryptocurrency("ripple", "Ripple", "XRP", 0.5),
            Cryptocurrency("litecoin", "Litecoin", "LTC", 150.0),
            Cryptocurrency("cardano", "Cardano", "ADA", 1.2)
        )

        cryptos.forEach { crypto ->
            database.cryptocurrencyDao().insertCrypto(crypto)
        }
    }

    // Функция для обновления баланса пользователя
    suspend fun refreshUserBalance(username: String): User? {
        return database.userDao().getUser(username)
    }
}