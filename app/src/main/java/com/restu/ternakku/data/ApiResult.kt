package com.restu.ternakku.data

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Pembungkus hasil pemanggilan API agar ViewModel tidak perlu try/catch. */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

/** Menjalankan request dan memetakan semua jenis error (HTTP, jaringan, lainnya) ke [ApiResult.Error]. */
suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.Error(parseHttpError(e), e.code())
} catch (e: IOException) {
    ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet atau alamat server.")
} catch (e: Exception) {
    ApiResult.Error(e.message ?: "Terjadi kesalahan tak terduga")
}

/**
 * Backend mengirim error dalam dua bentuk:
 *  - { "message": "..." }
 *  - { "success": false, "errors": [ { "msg": "..." } ] }  (express-validator)
 */
private fun parseHttpError(e: HttpException): String {
    val raw = try {
        e.response()?.errorBody()?.string()
    } catch (ex: Exception) {
        null
    }
    if (!raw.isNullOrBlank()) {
        try {
            val obj = JsonParser.parseString(raw).asJsonObject
            if (obj.has("errors") && obj.get("errors").isJsonArray) {
                val msgs = obj.getAsJsonArray("errors").mapNotNull {
                    it.asJsonObject.get("msg")?.asString
                }
                if (msgs.isNotEmpty()) return msgs.joinToString("\n")
            }
            if (obj.has("message")) return obj.get("message").asString
        } catch (ex: Exception) {
            // body bukan JSON, gunakan pesan default di bawah
        }
    }
    return when (e.code()) {
        401 -> "Akses ditolak, silakan login kembali"
        403 -> "Token tidak valid atau kadaluarsa"
        404 -> "Data tidak ditemukan"
        in 500..599 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (${e.code()})"
    }
}