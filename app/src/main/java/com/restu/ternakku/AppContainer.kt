package com.restu.ternakku

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.restu.ternakku.data.local.TokenManager
import com.restu.ternakku.data.remote.RetrofitClient
import com.restu.ternakku.data.repository.AuthRepository
import com.restu.ternakku.data.repository.HewanRepository
import com.restu.ternakku.ui.viewmodel.AuthViewModel
import com.restu.ternakku.ui.viewmodel.HewanViewModel

/** Container dependency manual (tanpa Hilt) agar project tetap sederhana. */
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = RetrofitClient.create(tokenManager)
    val authRepository = AuthRepository(api, tokenManager)
    val hewanRepository = HewanRepository(api)
}

class TernakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(container.authRepository) as T
        modelClass.isAssignableFrom(HewanViewModel::class.java) ->
            HewanViewModel(container.hewanRepository, container.authRepository) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}