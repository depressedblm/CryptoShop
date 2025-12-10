package com.crypto.shop

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.crypto.shop.data.database.AppDatabase
import com.crypto.shop.data.repository.CryptoRepository
import com.crypto.shop.ui.viewmodels.CryptoViewModel
import com.crypto.shop.ui.viewmodels.CryptoViewModelFactory

class App : Application(), ViewModelStoreOwner {

    private val appViewModelStore: ViewModelStore by lazy { ViewModelStore() }

    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { CryptoRepository(database) }

    // Единая фабрика для всего приложения
    val viewModelFactory by lazy { CryptoViewModelFactory(repository) }

    // Единый ViewModel для всего приложения
    val sharedViewModel: CryptoViewModel by lazy {
        ViewModelProvider(this, viewModelFactory)[CryptoViewModel::class.java]
    }

    override val viewModelStore: ViewModelStore
        get() = appViewModelStore

    override fun onCreate() {
        super.onCreate()
        // Инициализируем базу данных
        database
    }
}