package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.StatusBadge
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.HalaqahListUiState
import com.tahfidzku.app.ui.viewmodel.HalaqahViewModel
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSetoranScreen(
    initialSantriId: Int?,
    setoranViewModel: SetoranViewModel,
    santriViewModel: SantriViewModel,
    halaqahViewModel: HalaqahViewModel? = null,
    onNavigateBack: () -> Unit
) {
    val formState by setoranViewModel.formState.collectAsState()
    val actionState by setoranViewModel.actionState.collectAsState()
    val surahList by setoranViewModel.surahList.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()
    val halaqahListState = halaqahViewModel?.listState?.collectAsState()?.value

    var showSantriPickerDialog by remember { mutableStateOf(false) }
    var surahDropdownExpanded by remember { mutableStateOf(false) }

    // State teks lokal agar pengguna bisa menghapus angka bebas tanpa dipaksa balik ke "1"
    var ayatAwalText by remember { mutableStateOf(formState.ayatAwal.toString()) }
    var ayatAkhirText by remember { mutableStateOf(formState.ayatAkhir.toString()) }

    // State teks penilaian diawali dengan "0"
    var kelancaranText by remember { mutableStateOf(formState.nilaiKelancaran.toString()) }
    var tajwidText by remember { mutableStateOf(formState.nilaiTajwid.toString()) }
    var makhrajText by remember { mutableStateOf(formState.nilaiMakhraj.toString()) }
    var kesalahanText by remember { mutableStateOf(formState.jumlahKesalahan.toString()) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        if (surahList.isEmpty()) {
            setoranViewModel.loadSurah()
        }
        santriViewModel.loadSantri()
        halaqahViewModel?.loadHalaqah()
    }

    LaunchedEffect(initialSantriId) {
        if (initialSantriId != null && initialSantriId != 0) {
            setoranViewModel.updateForm(santriId = initialSantriId)
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            setoranViewModel.resetActionState()
            onNavigateBack()
        }
    }

    val santriList = if (santriListState is SantriListUiState.Success) {
        (santriListState as SantriListUiState.Success).list
    } else emptyList()

    val halaqahList = if (halaqahListState is HalaqahListUiState.Success) {
        halaqahListState.list
    } else emptyList()

    val selectedSantri = santriList.find { it.id == formState.santriId }
    val selectedHalaqah = halaqahList.find { it.id == selectedSantri?.halaqahId }

    // Parse target juz dari halaqah santri (contoh: "30" atau "28,29,30")
    val targetJuzSet = remember(selectedHalaqah?.targetJuz) {
        selectedHalaqah?.targetJuz
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.filter { it in 1..30 }
            ?.toSet()
            ?: emptySet()
    }

    // Filter daftar surah sesuai target juz halaqah (jika target juz ditetapkan)
    val filteredSurahList = remember(surahList, targetJuzSet) {
        if (targetJuzSet.isEmpty() || surahList.isEmpty()) {
            surahList
        } else {
            val matched = surahList.filter { it.juzAwal in targetJuzSet }.toMutableList()
            targetJuzSet.forEach { targetJuz ->
                if (matched.none { it.juzAwal == targetJuz }) {
                    val spanningSurah = surahList.lastOrNull { it.juzAwal < targetJuz }
                    if (spanningSurah != null && matched.none { it.nomor == spanningSurah.nomor }) {
                        matched.add(spanningSurah)
                    }
                }
            }
            matched.sortedBy { it.nomor }
        }
    }

    // Jika surah yang sedang terpilih tidak ada di daftar target juz halaqah, otomatis pilih surah pertama dari target juz
    LaunchedEffect(filteredSurahList, selectedSantri?.id) {
        if (filteredSurahList.isNotEmpty() && filteredSurahList.none { it.nomor == formState.surahAwal }) {
            val firstSurah = filteredSurahList.first()
            val defaultAkhir = minOf(10, firstSurah.jumlahAyat)
            setoranViewModel.updateForm(
                surahAwal = firstSurah.nomor,
                surahAkhir = firstSurah.nomor,
                ayatAwal = 1,
                ayatAkhir = defaultAkhir
            )
            ayatAwalText = "1"
            ayatAkhirText = defaultAkhir.toString()
        }
    }

    val selectedSurah = filteredSurahList.find { it.nomor == formState.surahAwal }
        ?: surahList.find { it.nomor == formState.surahAwal }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Input Setoran Cepat (4 Langkah)",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LANGKAH 1: PILIH SANTRI (SEARCHABLE PICKER, BUKAN DROPDOWN) & JENIS SETORAN
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 1: Santri & Jenis Setoran",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    // Selector Santri interaktif (buka dialog pencarian)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = if (selectedSantri != null) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(if (selectedSantri != null) PrimaryGreen.copy(alpha = 0.06f) else MaterialTheme.colorScheme.background)
                            .clickable { showSantriPickerDialog = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = PrimaryGreen
                            )
                            Column {
                                Text(
                                    text = selectedSantri?.namaLengkap ?: "Ketuk untuk Cari & Pilih Santri *",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selectedSantri != null) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedSantri != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (selectedSantri != null) {
                                    Text(
                                        text = "NIS: ${selectedSantri.nis} â€¢ ${selectedSantri.halaqah?.nama ?: "Belum ada halaqah"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Cari Santri",
                            tint = PrimaryGreen
                        )
                    }

                    // Pilihan Jenis Setoran: ZIYADAH / SABQI / MANZIL
                    Text("Jenis Setoran:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ZIYADAH" to "Ziyadah (Baru)", "SABQI" to "Sabqi (Dekat)", "MANZIL" to "Manzil (Lama)").forEach { (key, label) ->
                            FilterChip(
                                selected = formState.jenis == key,
                                onClick = { setoranViewModel.updateForm(jenis = key) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // LANGKAH 2: SURAH & RENTANG AYAT (VALIDASI OTOMATIS)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 2: Surah & Rentang Ayat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    if (targetJuzSet.isNotEmpty() && selectedHalaqah != null) {
                        Text(
                            text = "Filter Target ${selectedHalaqah.nama}: Juz ${targetJuzSet.sorted().joinToString(", ")} (${filteredSurahList.size} surah)",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Pilihan Surah
                    ExposedDropdownMenuBox(
                        expanded = surahDropdownExpanded,
                        onExpandedChange = {
                            if (surahList.isEmpty()) {
                                setoranViewModel.loadSurah()
                            }
                            surahDropdownExpanded = !surahDropdownExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedSurah?.let { "${it.nomor}. ${it.namaLatin} (${it.namaArab}) - ${it.jumlahAyat} ayat" } ?: "Pilih Surah",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Surah Al-Qur'an") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = surahDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = surahDropdownExpanded,
                            onDismissRequest = { surahDropdownExpanded = false }
                        ) {
                            if (filteredSurahList.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Memuat daftar surah... (ketuk untuk muat ulang)") },
                                    onClick = {
                                        setoranViewModel.loadSurah()
                                    }
                                )
                            } else {
                                filteredSurahList.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("${s.nomor}. ${s.namaLatin} (${s.namaArab}) - ${s.jumlahAyat} ayat") },
                                        onClick = {
                                            val defaultAkhir = minOf(10, s.jumlahAyat)
                                            setoranViewModel.updateForm(
                                                surahAwal = s.nomor,
                                                surahAkhir = s.nomor,
                                                ayatAwal = 1,
                                                ayatAkhir = defaultAkhir
                                            )
                                            ayatAwalText = "1"
                                            ayatAkhirText = defaultAkhir.toString()
                                            surahDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Input Ayat Awal dan Ayat Akhir (bisa dikosongkan bebas; placeholder "1" muncul saat kosong)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = ayatAwalText,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit)
                                ayatAwalText = digits
                                val parsed = digits.toIntOrNull()
                                if (parsed != null) {
                                    setoranViewModel.updateForm(ayatAwal = parsed)
                                }
                            },
                            label = { Text("Ayat Awal") },
                            placeholder = { Text("1") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = ayatAkhirText,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit)
                                ayatAkhirText = digits
                                val parsed = digits.toIntOrNull()
                                if (parsed != null) {
                                    setoranViewModel.updateForm(ayatAkhir = parsed)
                                }
                            },
                            label = { Text("Ayat Akhir") },
                            placeholder = { Text("1") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val effectiveAyatAwal = ayatAwalText.toIntOrNull() ?: 1
                    val effectiveAyatAkhir = ayatAkhirText.toIntOrNull() ?: 1

                    if (formState.errorAyat != null) {
                        Text(
                            text = formState.errorAyat!!,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        val jmlAyat = maxOf(0, effectiveAyatAkhir - effectiveAyatAwal + 1)
                        Text(
                            text = "Total hafalan yang disetor: $jmlAyat ayat",
                            color = PrimaryGreen,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // LANGKAH 3: PENILAIAN (DIAWALI ANGKA 0)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Langkah 3: Penilaian Setoran",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        StatusBadge(status = formState.predikat)
                    }

                    Text(
                        text = "Nilai Rata-rata: ${formState.nilaiRataRata} â€¢ Status: ${formState.statusOtomatis}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = kelancaranText,
                            onValueChange = { raw ->
                                val cleaned = normalizeScoreInput(kelancaranText, raw)
                                kelancaranText = cleaned
                                setoranViewModel.updateForm(nilaiKelancaran = (cleaned.toIntOrNull() ?: 0).coerceIn(0, 100))
                            },
                            label = { Text("Kelancaran") },
                            placeholder = { Text("0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tajwidText,
                            onValueChange = { raw ->
                                val cleaned = normalizeScoreInput(tajwidText, raw)
                                tajwidText = cleaned
                                setoranViewModel.updateForm(nilaiTajwid = (cleaned.toIntOrNull() ?: 0).coerceIn(0, 100))
                            },
                            label = { Text("Tajwid") },
                            placeholder = { Text("0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = makhrajText,
                            onValueChange = { raw ->
                                val cleaned = normalizeScoreInput(makhrajText, raw)
                                makhrajText = cleaned
                                setoranViewModel.updateForm(nilaiMakhraj = (cleaned.toIntOrNull() ?: 0).coerceIn(0, 100))
                            },
                            label = { Text("Makhraj") },
                            placeholder = { Text("0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = kesalahanText,
                        onValueChange = { raw ->
                            val cleaned = normalizeScoreInput(kesalahanText, raw, maxVal = 999)
                            kesalahanText = cleaned
                            setoranViewModel.updateForm(jumlahKesalahan = cleaned.toIntOrNull() ?: 0)
                        },
                        label = { Text("Jumlah Kesalahan Bacaan") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // LANGKAH 4: CATATAN & SIMPAN
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 4: Catatan & Simpan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = formState.catatan,
                        onValueChange = { setoranViewModel.updateForm(catatan = it) },
                        label = "Catatan Koreksi (misal: bagian yang perlu diperbaiki)",
                        singleLine = false
                    )

                    if (actionState is FormActionUiState.Error) {
                        Text(
                            text = (actionState as FormActionUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            val finalAyatAwal = ayatAwalText.toIntOrNull() ?: 1
                            val finalAyatAkhir = ayatAkhirText.toIntOrNull() ?: 1
                            setoranViewModel.updateForm(
                                ayatAwal = finalAyatAwal,
                                ayatAkhir = finalAyatAkhir
                            )
                            setoranViewModel.submitSetoran {
                                // Handled in LaunchedEffect
                            }
                        },
                        enabled = actionState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (actionState is FormActionUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Simpan Setoran", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showSantriPickerDialog) {
        SantriPickerDialog(
            santriList = santriList,
            selectedSantriId = formState.santriId,
            onDismiss = { showSantriPickerDialog = false },
            onSelect = { santri ->
                setoranViewModel.updateForm(santriId = santri.id)
                showSantriPickerDialog = false
            }
        )
    }
}

private fun normalizeScoreInput(previous: String, raw: String, maxVal: Int = 100): String {
    val digits = raw.filter(Char::isDigit)
    if (digits.isEmpty()) return ""
    val normalized = if (previous == "0" && digits.length > 1 && digits.startsWith("0")) {
        digits.dropWhile { it == '0' }.ifEmpty { "0" }
    } else {
        digits
    }
    val num = normalized.toIntOrNull() ?: 0
    return num.coerceIn(0, maxVal).toString()
}

@Composable
private fun SantriPickerDialog(
    santriList: List<Santri>,
    selectedSantriId: Int,
    onDismiss: () -> Unit,
    onSelect: (Santri) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(santriList, query) {
        if (query.isBlank()) santriList
        else santriList.filter {
            it.namaLengkap.contains(query.trim(), ignoreCase = true) ||
            it.nis.contains(query.trim(), ignoreCase = true) ||
            (it.halaqah?.nama?.contains(query.trim(), ignoreCase = true) == true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Pilih Santri", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari nama, NIS, atau halaqah...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = "Santri tidak ditemukan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filtered) { santri ->
                            val isSelected = santri.id == selectedSantriId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) PrimaryGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.background)
                                    .clickable { onSelect(santri) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = santri.namaLengkap,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "NIS: ${santri.nis} â€¢ ${santri.halaqah?.nama ?: "-"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = PrimaryGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
