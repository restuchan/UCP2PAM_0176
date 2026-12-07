package com.restu.ternakku.data.model

import com.google.gson.annotations.SerializedName

/** Satu baris data pada tabel Katalog (model Hewan di backend). */
data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

/** Body untuk POST /hewan dan PUT /hewan/:id */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val username: String, val email: String, val password: String)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan>? = null
)

data class HewanResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null
)