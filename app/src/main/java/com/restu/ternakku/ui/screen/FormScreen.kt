package com.restu.ternakku.ui.screen

import java.util.Calendar
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.DateRange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restu.ternakku.ui.viewmodel.HewanViewModel

/** Dipakai untuk Create (id == null) dan Update (id != null). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(id: Int?, vm: HewanViewModel, onBack: () -> Unit) {
    val form by vm.form.collectAsStateWithLifecycle()
    val detail by vm.detail.collectAsStateWithLifecycle()

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var prefilled by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(id) {
        vm.resetForm()
        if (id != null) vm.loadDetail(id) else vm.clearDetail()
    }
    LaunchedEffect(detail.hewan) {
        val h = detail.hewan
        if (id != null && h != null && h.id == id && !prefilled) {
            nama = h.nama
            jenis = h.jenis
            tanggal = h.tanggalLahir.orEmpty().take(10)
            harga = h.harga.toString()
            status = h.status
            prefilled = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Hewan" else "Edit Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        if (id != null && detail.isLoading && !prefilled) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        if (id != null && detail.error != null && !prefilled) {
            Box(Modifier.padding(padding)) {
                CenterMessage(detail.error ?: "", "Coba lagi") { vm.loadDetail(id) }
            }
            return@Scaffold
        }

        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama, onValueChange = { nama = it.filter { c -> c.isLetter() || c == ' ' } },
                label = { Text("Nama hewan") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis, onValueChange = { jenis = it.filter { c -> c.isLetter() || c == ' ' } },
                label = { Text("Jenis (mis. Sapi, Kambing)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Box(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal lahir (opsional)") },
                    placeholder = { Text("Pilih tanggal") },
                    trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal") },
                    modifier = Modifier.fillMaxWidth()
                )
                // Lapisan transparan agar seluruh kolom bisa diklik
                Box(Modifier.matchParentSize().clickable { showDatePicker = true })
            }

            if (showDatePicker) {
                val pickerState = rememberDatePickerState(
                    initialSelectedDateMillis = tanggalToMillis(tanggal),
                    selectableDates = object : SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                            utcTimeMillis <= hariIniMillis()
                    }
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            pickerState.selectedDateMillis?.let { tanggal = millisToTanggal(it) }
                            showDatePicker = false
                        }) { Text("Pilih") }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = { tanggal = ""; showDatePicker = false }) { Text("Hapus") }
                            TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
                        }
                    }
                ) {
                    DatePicker(state = pickerState)
                }
            }
            OutlinedTextField(
                value = harga, onValueChange = { harga = it.filter(Char::isDigit) },
                label = { Text("Harga (Rp)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text("Terjual") }
                )
            }

            form.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = { vm.save(id, nama, jenis, tanggal, harga, status, onBack) },
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (form.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (id == null) "Simpan" else "Perbarui")
                }
            }
        }
    }
}

// DatePicker menghasilkan milidetik pada tengah malam UTC, jadi formatnya juga pakai UTC.
private val tanggalFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

private fun millisToTanggal(millis: Long): String = tanggalFormat.format(Date(millis))

private fun tanggalToMillis(text: String): Long? = try {
    if (text.isBlank()) null else tanggalFormat.parse(text)?.time
} catch (e: Exception) {
    null
}

// Tengah malam UTC untuk tanggal hari ini (menurut jam HP), agar cocok dengan nilai DatePicker.
private fun hariIniMillis(): Long {
    val lokal = Calendar.getInstance()
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(lokal.get(Calendar.YEAR), lokal.get(Calendar.MONTH), lokal.get(Calendar.DAY_OF_MONTH))
    }
    return utc.timeInMillis
}