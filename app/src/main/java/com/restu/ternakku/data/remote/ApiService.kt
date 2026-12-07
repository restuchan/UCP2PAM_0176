package com.restu.ternakku.data.remote

import com.restu.ternakku.data.model.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // ---- Auth (publik)
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    // ---- Katalog hewan (wajib JWT, header Authorization ditambahkan AuthInterceptor)
    @GET("hewan")
    suspend fun getHewan(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanResponse

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): HewanResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}