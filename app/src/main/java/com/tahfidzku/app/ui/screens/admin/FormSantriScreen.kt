package com.tahfidzku.app.ui.screens.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.CreateSantriRequest
import com.tahfidzku.app.data.model.UpdateSantriRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.*
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSantriScreen(
    santriId: Int?,
    santriViewModel: SantriViewModel,
    halaqahViewModel: HalaqahViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEdit = santriId != null
    val santriListState by santriViewModel.listState.collectAsState()
    val halaqahListState by halaqahViewModel.listState.collectAsState()
    val formState by santriViewModel.formState.collectAsState()

    var nis by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var angkatan by remember { mutableStateOf("2026") }
    var tanggalLahir by remember { mutableStateOf("") }
    var halaqahId by remember { mutableStateOf<Int?>(null) }
    var namaWali by remember { mutableStateOf("") }
    var kontakWali by remember { mutableStateOf("") }

    var errorNis by remember { mutableStateOf<String?>(null) }
    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorAngkatan by remember { mutableStateOf<String?>(null) }
    var errorTanggalLahir by remember { mutableStateOf<String?>(null) }
    var errorHalaqah by remember { mutableStateOf<String?>(null) }
    var errorNamaWali by remember { mutableStateOf<String?>(null) }
    var errorKontakWali by remember { mutableStateOf<String?>(null) }

    var halaqahExpanded by remember { mutableStateOf(false) }

    // DatePickerDialog Interaktif
    val calendar = Calendar.getInstance()
    val datePickerDialog = remember {
        val initialYear = if (tanggalLahir.length >= 4) tanggalLahir.substring(0, 4).toIntOrNull() ?: 2012 else 2012
        val initialMonth = if (tanggalLahir.length >= 7) (tanggalLahir.substring(5, 7).toIntOrNull() ?: 1) - 1 else 0
        val initialDay = if (tanggalLahir.length >= 10) tanggalLahir.substring(8, 10).toIntOrNull() ?: 1 else 1

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                tanggalLahir = formatted
                errorTanggalLahir = null
            },
            initialYear,
            initialMonth,
            initialDay
        )
    }

    LaunchedEffect(santriId, santriListState) {
        if (isEdit && santriListState is SantriListUiState.Success) {
            val s = (santriListState as SantriListUiState.Success).list.find { it.id == santriId }
            if (s != null) {
                nis = s.nis
                nama = s.namaLengkap
                angkatan = s.angkatan ?: "2026"
                tanggalLahir = s.tanggalLahir ?: ""
                halaqahId = s.halaqahId
                namaWali = s.namaWali ?: ""
                kontakWali = s.kontakWali ?: ""
            }
        }
    }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Ubah Data Santri" else "Tambah Santri Baru",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Data Pokok Santri (Wajib Terisi Semua)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = nis,
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit).take(15)
                            nis = digits
                            errorNis = when {
                                digits.isBlank() -> "NIS tidak boleh kosong *"
                                digits.length < 4 -> "NIS minimal 4 digit angka"
                                else -> null
                            }
                        },
                        label = "NIS (Nomor Induk Santri - Angka) *",
                        error = errorNis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama lengkap wajib diisi *" else null
                        },
                        label = "Nama Lengkap Santri *",
                        error = errorNama
                    )

                    AppTextField(
                        value = angkatan,
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit).take(4)
                            angkatan = digits
                            errorAngkatan = when {
                                digits.isBlank() -> "Angkatan wajib diisi *"
                                digits.length != 4 -> "Angkatan harus 4 digit tahun (cth: 2026)"
                                else -> null
                            }
                        },
                        label = "Angkatan (4 Digit Tahun) *",
                        placeholder = "2026",
                        error = errorAngkatan,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Kolom Pemilih Tanggal Lahir dengan Dialog Kalender
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AppTextField(
                            value = tanggalLahir,
                            onValueChange = { tanggalLahir = it },
                            label = "Tanggal Lahir (Pilih dari Kalender) *",
                            placeholder = "Klik ikon kalender untuk memilih",
                            error = errorTanggalLahir,
                            trailingIcon = {
                                IconButton(onClick = { datePickerDialog.show() }) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = "Pilih Tanggal Lahir",
                                        tint = PrimaryGreen
                                    )
                                }
                            }
                        )
                        // Klik overlay pada field agar langsung membuka kalender
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { datePickerDialog.show() }
                        )
                    }

                    // Dropdown Pilihan Halaqah (Wajib Dipilih)
                    val halaqahList = if (halaqahListState is HalaqahListUiState.Success) {
                        (halaqahListState as HalaqahListUiState.Success).list
                    } else emptyList()

                    val selectedHalaqahNama = halaqahList.find { it.id == halaqahId }?.nama ?: "Pilih Halaqah Pembimbing *"

                    Column {
                        ExposedDropdownMenuBox(
                            expanded = halaqahExpanded,
                            onExpandedChange = { halaqahExpanded = !halaqahExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedHalaqahNama,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Penempatan Halaqah *") },
                                isError = errorHalaqah != null,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = halaqahExpanded,
                                onDismissRequest = { halaqahExpanded = false }
                            ) {
                                halaqahList.forEach { h ->
                                    DropdownMenuItem(
                                        text = { Text(h.nama) },
                                        onClick = {
                                            halaqahId = h.id
                                            errorHalaqah = null
                                            halaqahExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (errorHalaqah != null) {
                            Text(
                                text = errorHalaqah!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Data Kontak Wali (Wajib Terisi Semua)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = namaWali,
                        onValueChange = {
                            namaWali = it
                            errorNamaWali = if (it.isBlank()) "Nama orang tua / wali wajib diisi *" else null
                        },
                        label = "Nama Orang Tua / Wali *",
                        error = errorNamaWali
                    )

                    AppTextField(
                        value = kontakWali,
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit).take(15)
                            kontakWali = digits
                            errorKontakWali = when {
                                digits.isBlank() -> "Nomor kontak / WhatsApp wali wajib diisi *"
                                digits.length < 10 -> "Nomor HP minimal 10 digit angka"
                                else -> null
                            }
                        },
                        label = "Nomor Kontak / WhatsApp Wali *",
                        placeholder = "081234567890",
                        error = errorKontakWali,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    if (!isEdit) {
                        Text(
                            text = "Info Akun Otomatis: Username = NIS, Kata sandi awal = Tanggal Lahir (DDMMYYYY, misal 12042010).",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryGreen
                        )
                    }

                    if (formState is FormActionUiState.Error) {
                        Text(
                            text = (formState as FormActionUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            var valid = true

                            if (nis.isBlank() || nis.length < 4) {
                                errorNis = "NIS wajib diisi minimal 4 digit angka"
                                valid = false
                            }
                            if (nama.isBlank()) {
                                errorNama = "Nama lengkap wajib diisi"
                                valid = false
                            }
                            if (angkatan.length != 4) {
                                errorAngkatan = "Angkatan harus 4 digit tahun (cth: 2026)"
                                valid = false
                            }
                            if (tanggalLahir.isBlank()) {
                                errorTanggalLahir = "Tanggal lahir wajib dipilih"
                                valid = false
                            }
                            if (halaqahId == null) {
                                errorHalaqah = "Halaqah pembimbing wajib dipilih"
                                valid = false
                            }
                            if (namaWali.isBlank()) {
                                errorNamaWali = "Nama orang tua / wali wajib diisi"
                                valid = false
                            }
                            if (kontakWali.length < 10) {
                                errorKontakWali = "Nomor kontak wali minimal 10 digit angka"
                                valid = false
                            }

                            if (!valid) return@Button

                            if (isEdit) {
                                santriViewModel.updateSantri(
                                    id = santriId!!,
                                    request = UpdateSantriRequest(
                                        nis = nis.trim(),
                                        namaLengkap = nama.trim(),
                                        tanggalLahir = tanggalLahir.trim(),
                                        angkatan = angkatan.trim(),
                                        halaqahId = halaqahId,
                                        namaWali = namaWali.trim(),
                                        kontakWali = kontakWali.trim()
                                    )
                                )
                            } else {
                                santriViewModel.createSantri(
                                    CreateSantriRequest(
                                        nis = nis.trim(),
                                        namaLengkap = nama.trim(),
                                        tanggalLahir = tanggalLahir.trim(),
                                        angkatan = angkatan.trim(),
                                        halaqahId = halaqahId,
                                        namaWali = namaWali.trim(),
                                        kontakWali = kontakWali.trim()
                                    )
                                )
                            }
                        },
                        enabled = formState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (formState is FormActionUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text(if (isEdit) "Simpan Perubahan" else "Tambah Santri", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
