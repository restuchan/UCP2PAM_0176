package com.restu.ternakku.data.repository

import com.restu.ternakku.data.ApiResult
import com.restu.ternakku.data.local.TokenManager
import com.restu.ternakku.data.model.LoginRequest
import com.restu.ternakku.data.model.RegisterRequest
import com.restu.ternakku.data.remote.ApiService
import com.restu.ternakku.data.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val token: Flow<String?> = tokenManager.token
    val username: Flow<String?> = tokenManager.username

    suspend fun login(email: String, password: String): ApiResult<String> {
        return when (val r = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is ApiResult.Success -> {
                val token = r.data.token
                if (token.isNullOrBlank()) {
                    ApiResult.Error("Token tidak diterima dari server")
                } else {
                    tokenManager.save(token, r.data.user?.username.orEmpty())
                    ApiResult.Success(r.data.message ?: "Login berhasil")
                }
            }
            is ApiResult.Error -> r
        }
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<String> {
        return when (val r = safeApiCall { api.register(RegisterRequest(username, email, password)) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.message ?: "Registrasi berhasil")
            is ApiResult.Error -> r
        }
    }

    suspend fun logout() = tokenManager.clear()
}