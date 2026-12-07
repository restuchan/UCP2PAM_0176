package com.restu.ternakku.data.repository

import com.restu.ternakku.data.ApiResult
import com.restu.ternakku.data.model.Hewan
import com.restu.ternakku.data.model.HewanRequest
import com.restu.ternakku.data.remote.ApiService
import com.restu.ternakku.data.safeApiCall

/** Operasi CRUD katalog hewan. Search dilakukan di ViewModel dari data yang sudah dimuat. */
class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): ApiResult<List<Hewan>> =
        when (val r = safeApiCall { api.getHewan() }) {
            is ApiResult.Success -> ApiResult.Success(r.data.data.orEmpty())
            is ApiResult.Error -> r
        }

    suspend fun getById(id: Int): ApiResult<Hewan> =
        when (val r = safeApiCall { api.getHewanById(id) }) {
            is ApiResult.Success -> r.data.data?.let { ApiResult.Success(it) }
                ?: ApiResult.Error("Data hewan tidak ditemukan")
            is ApiResult.Error -> r
        }

    suspend fun create(body: HewanRequest): ApiResult<String> =
        when (val r = safeApiCall { api.createHewan(body) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.message ?: "Data berhasil ditambahkan")
            is ApiResult.Error -> r
        }

    suspend fun update(id: Int, body: HewanRequest): ApiResult<String> =
        when (val r = safeApiCall { api.updateHewan(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.message ?: "Data berhasil diperbarui")
            is ApiResult.Error -> r
        }

    suspend fun delete(id: Int): ApiResult<String> =
        when (val r = safeApiCall { api.deleteHewan(id) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.message ?: "Data berhasil dihapus")
            is ApiResult.Error -> r
        }
}