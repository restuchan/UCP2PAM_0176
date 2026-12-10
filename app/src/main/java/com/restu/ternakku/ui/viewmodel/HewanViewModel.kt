package com.restu.ternakku.ui.viewmodel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restu.ternakku.data.ApiResult
import com.restu.ternakku.data.model.Hewan
import com.restu.ternakku.data.model.HewanRequest
import com.restu.ternakku.data.repository.AuthRepository
import com.restu.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val error: String? = null
)

data class HewanDetailState(
    val isLoading: Boolean = false,
    val hewan: Hewan? = null,
    val error: String? = null
)

data class FormState(
    val isSaving: Boolean = false,
    val error: String? = null
)

class HewanViewModel(
    private val repo: HewanRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val dateRegex = Regex("""\d{4}-\d{2}-\d{2}""")
    private val hurufRegex = Regex("""^[\p{L} ]+$""")

    // ---------- READ (list) + SEARCH
    private val _list = MutableStateFlow(HewanListState())
    val list: StateFlow<HewanListState> = _list.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Hasil pencarian: cocok dengan nama atau jenis (tidak case-sensitive). */
    val filtered: StateFlow<List<Hewan>> = combine(_list, _query) { state, q ->
        val key = q.trim()
        if (key.isEmpty()) state.items
        else state.items.filter {
            it.nama.contains(key, ignoreCase = true) || it.jenis.contains(key, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _detail = MutableStateFlow(HewanDetailState())
    val detail: StateFlow<HewanDetailState> = _detail.asStateFlow()

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    /** Pesan sekali tampil (Snackbar). */
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun onQueryChange(value: String) {
        _query.value = value
    }

    /** 401/403 dari API berarti token hilang/kadaluarsa -> hapus sesi, NavGraph kembali ke Login. */
    private fun handleSessionError(r: ApiResult.Error): Boolean {
        if (r.code == 401 || r.code == 403) {
            viewModelScope.launch { authRepo.logout() }
            return true
        }
        return false
    }

    fun loadAll() {
        viewModelScope.launch {
            _list.update { it.copy(isLoading = true, error = null) }
            when (val r = repo.getAll()) {
                is ApiResult.Success -> _list.value = HewanListState(items = r.data)
                is ApiResult.Error -> {
                    _list.update { it.copy(isLoading = false, error = r.message) }
                    handleSessionError(r)
                }
            }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detail.value = HewanDetailState(isLoading = true)
            when (val r = repo.getById(id)) {
                is ApiResult.Success -> _detail.value = HewanDetailState(hewan = r.data)
                is ApiResult.Error -> {
                    _detail.value = HewanDetailState(error = r.message)
                    handleSessionError(r)
                }
            }
        }
    }

    fun clearDetail() {
        _detail.value = HewanDetailState()
    }

    fun resetForm() {
        _form.value = FormState()
    }

    private fun tanggalValid(t: String): Boolean = try {
        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        f.parse(t) != null
    } catch (e: Exception) {
        false
    }

    private fun tanggalDiMasaDepan(t: String): Boolean {
        val tgl = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(t) ?: return false
        return tgl.after(Date())
    }

    // ---------- CREATE & UPDATE
    fun save(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val n = nama.trim()
        val j = jenis.trim()
        val t = tanggalLahir.trim()
        val h = harga.trim().toIntOrNull()
        val err = when {
            n.isEmpty() -> "Nama hewan wajib diisi"
            j.isEmpty() -> "Jenis hewan wajib diisi"
            !hurufRegex.matches(n) -> "Nama hewan hanya boleh berisi huruf"
            !hurufRegex.matches(j) -> "Jenis hewan hanya boleh berisi huruf"
            h == null || h <= 0 -> "Harga harus berupa angka lebih dari 0"
            t.isNotEmpty() && !dateRegex.matches(t) -> "Format tanggal lahir harus YYYY-MM-DD"
            t.isNotEmpty() && !tanggalValid(t) -> "Tanggal lahir tidak valid"
            t.isNotEmpty() && tanggalDiMasaDepan(t) -> "Tanggal lahir tidak boleh melebihi hari ini"
            else -> null
        }
        if (err != null) {
            _form.value = FormState(error = err)
            return
        }
        val body = HewanRequest(n, j, t.ifEmpty { null }, h!!, status)

        viewModelScope.launch {
            _form.value = FormState(isSaving = true)
            val result = if (id == null) repo.create(body) else repo.update(id, body)
            when (result) {
                is ApiResult.Success -> {
                    _form.value = FormState()
                    _events.tryEmit(result.data)
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _form.value = FormState(error = result.message)
                    handleSessionError(result)
                }
            }
        }
    }

    // ---------- DELETE
    fun delete(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is ApiResult.Success -> {
                    _events.tryEmit(r.data)
                    onSuccess()
                }
                is ApiResult.Error -> {
                    if (!handleSessionError(r)) _events.tryEmit(r.message)
                }
            }
        }
    }
}