package com.crypto.shop.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crypto.shop.data.models.User
import com.crypto.shop.data.repository.CryptoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class CryptoViewModel(
    private val repository: CryptoRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _cryptocurrencies = MutableStateFlow<List<com.crypto.shop.data.models.Cryptocurrency>>(emptyList())
    val cryptocurrencies: StateFlow<List<com.crypto.shop.data.models.Cryptocurrency>> = _cryptocurrencies.asStateFlow()

    private val _userCryptocurrencies = MutableStateFlow<List<com.crypto.shop.data.models.UserCrypto>>(emptyList())
    val userCryptocurrencies: StateFlow<List<com.crypto.shop.data.models.UserCrypto>> = _userCryptocurrencies.asStateFlow()

    private val _transactions = MutableStateFlow<List<com.crypto.shop.data.models.Transaction>>(emptyList())
    val transactions: StateFlow<List<com.crypto.shop.data.models.Transaction>> = _transactions.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeCryptocurrencies()
            loadCryptocurrencies()
            startMarketSimulation()
        }
    }

    fun register(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.registerUser(username, password)
            if (success) {
                val user = repository.loginUser(username, password)
                _currentUser.value = user
                if (user != null) {
                    loadUserData()
                }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun login(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.loginUser(username, password)
            if (user != null) {
                _currentUser.value = user
                loadUserData()
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _userCryptocurrencies.value = emptyList()
        _transactions.value = emptyList()
    }

    private fun loadCryptocurrencies() {
        viewModelScope.launch {
            repository.getAllCryptocurrencies().collect { cryptos ->
                _cryptocurrencies.value = cryptos
            }
        }
    }

    private fun loadUserData() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.getUserCryptocurrencies(user.username).collect { userCryptos ->
                _userCryptocurrencies.value = userCryptos
            }
        }
        viewModelScope.launch {
            repository.getUserTransactions(user.username).collect { userTransactions ->
                _transactions.value = userTransactions
            }
        }
    }

    fun buyCryptocurrency(cryptoId: String, amount: Double, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val success = repository.buyCryptocurrency(user.username, cryptoId, amount)
            if (success) {
                // Обновляем баланс пользователя и данные
                refreshUserBalance()
                loadCryptocurrencies() // Обновляем цены
                loadUserData() // Обновляем список криптовалют пользователя
            }
            onResult(success)
        }
    }

    fun sellCryptocurrency(cryptoId: String, amount: Double, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val success = repository.sellCryptocurrency(user.username, cryptoId, amount)
            if (success) {
                // Обновляем баланс пользователя и данные
                refreshUserBalance()
                loadCryptocurrencies() // Обновляем цены
                loadUserData() // Обновляем список криптовалют пользователя
            }
            onResult(success)
        }
    }

    fun refreshData() {
        loadCryptocurrencies()
        loadUserData()
        refreshUserBalance()
    }

    // Новый метод для обновления баланса пользователя
    private fun refreshUserBalance() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updatedUser = repository.refreshUserBalance(user.username)
            updatedUser?.let {
                _currentUser.value = it
            }
        }
    }

    // Новая функция: симуляция рыночных колебаний
    private fun startMarketSimulation() {
        viewModelScope.launch {
            while (true) {
                // Каждые 30 секунд случайное изменение цен
                kotlinx.coroutines.delay(30000)
                repository.simulateMarketFluctuations()
            }
        }
    }
}