package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.CreateHalaqahRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormHalaqahScreen(
    halaqahId: Int?,
    halaqahViewModel: HalaqahViewModel,
    ustadzViewModel: UstadzViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = halaqahId != null
    val halaqahListState by halaqahViewModel.listState.collectAsState()
    val ustadzListState by ustadzViewModel.listState.collectAsState()
    val formState by halaqahViewModel.formState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var ustadzId by remember { mutableStateOf<Int?>(null) }
    var jadwal by remember { mutableStateOf("") }
    var tahunAjaran by remember { mutableStateOf("2026/2027") }

    // Target Juz Halaqah (Multi-Chip) & Tenggat Periode (DatePicker)
    val selectedJuzSet = remember { mutableStateListOf<Int>() }
    var targetDeadline by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorUstadz by remember { mutableStateOf<String?>(null) }
    var errorJadwal by remember { mutableStateOf<String?>(null) }
    var errorTahunAjaran by remember { mutableStateOf<String?>(null) }
    var errorTargetJuz by remember { mutableStateOf<String?>(null) }
    var errorTargetDeadline by remember { mutableStateOf<String?>(null) }

    var ustadzExpanded by remember { mutableStateOf(false) }
    var jadwalExpanded by remember { mutableStateOf(false) }

    val kategoriJadwalOptions = listOf(
        "Ba'da Subuh",
        "Ba'da Dzuhur",
        "Ba'da Ashar",
        "Ba'da Maghrib",
        "Ba'da Isya",
        "Ba'da Subuh & Ba'da Ashar",
        "Ba'da Maghrib & Ba'da Isya",
        "Ba'da Subuh & Ba'da Maghrib",
        "Setiap Setelah Sholat Wajib (5 Waktu)"
    )

    LaunchedEffect(halaqahId, halaqahListState) {
        if (isEdit && halaqahListState is HalaqahListUiState.Success) {
            val h = (halaqahListState as HalaqahListUiState.Success).list.find { it.id == halaqahId }
            if (h != null) {
                nama = h.nama
                ustadzId = h.ustadzId
                jadwal = h.jadwal ?: ""
                tahunAjaran = h.tahunAjaran
                targetDeadline = h.targetDeadline ?: ""
                selectedJuzSet.clear()
                if (!h.targetJuz.isNullOrBlank()) {
                    val juzArr = h.targetJuz.split(",").mapNotNull { it.trim().toIntOrNull() }
                    selectedJuzSet.addAll(juzArr)
                }
            }
        }
    }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            onNavigateBack()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = run {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                try { sdf.parse(targetDeadline)?.time } catch (e: Exception) { null }
                    ?: System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        targetDeadline = sdf.format(Date(millis))
                        errorTargetDeadline = null
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Ubah Data Halaqah" else "Tambah Halaqah Baru",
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
                        text = "Data Halaqah (Wajib Terisi Semua)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama halaqah wajib diisi *" else null
                        },
                        label = "Nama Halaqah *",
                        placeholder = "Contoh: Halaqah Abu Bakar",
                        error = errorNama
                    )

                    // Dropdown Pilihan Ustadz (Wajib Dipilih)
                    val ustadzList = if (ustadzListState is UstadzListUiState.Success) {
                        (ustadzListState as UstadzListUiState.Success).list
                    } else emptyList()

                    val selectedUstadzNama = ustadzList.find { it.id == ustadzId }?.namaLengkap ?: "Pilih Ustadz Pembimbing *"

                    Column {
                        ExposedDropdownMenuBox(
                            expanded = ustadzExpanded,
                            onExpandedChange = { ustadzExpanded = !ustadzExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedUstadzNama,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ustadz Pembimbing *") },
                                isError = errorUstadz != null,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ustadzExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = ustadzExpanded,
                                onDismissRequest = { ustadzExpanded = false }
                            ) {
                                ustadzList.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u.namaLengkap) },
                                        onClick = {
                                            ustadzId = u.id
                                            errorUstadz = null
                                            ustadzExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (errorUstadz != null) {
                            Text(
                                text = errorUstadz!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                            )
                        }
                    }

                    // Dropdown Kategori Jadwal Setoran Halaqah
                    Column {
                        ExposedDropdownMenuBox(
                            expanded = jadwalExpanded,
                            onExpandedChange = { jadwalExpanded = !jadwalExpanded }
                        ) {
                            OutlinedTextField(
                                value = jadwal.ifBlank { "Pilih Kategori Jadwal Setoran *" },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jadwal Setoran Halaqah *") },
                                isError = errorJadwal != null,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jadwalExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = jadwalExpanded,
                                onDismissRequest = { jadwalExpanded = false }
                            ) {
                                kategoriJadwalOptions.forEach { opsiJadwal ->
                                    DropdownMenuItem(
                                        text = { Text(opsiJadwal) },
                                        onClick = {
                                            jadwal = opsiJadwal
                                            errorJadwal = null
                                            jadwalExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (errorJadwal != null) {
                            Text(
                                text = errorJadwal!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                            )
                        }
                    }

                    AppTextField(
                        value = tahunAjaran,
                        onValueChange = {
                            tahunAjaran = it
                            errorTahunAjaran = if (it.isBlank()) "Tahun ajaran wajib diisi *" else null
                        },
                        label = "Tahun Ajaran *",
                        placeholder = "2026/2027",
                        error = errorTahunAjaran
                    )

                    HorizontalDivider()

                    // --- Target Juz Halaqah (Multi-Chip) ---
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Target Juz Halaqah *",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Text(
                                text = if (selectedJuzSet.isEmpty()) "Pilih minimal 1" else "${selectedJuzSet.size} Juz dipilih",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selectedJuzSet.isEmpty()) StatusError else PrimaryGreen
                            )
                        }

                        // Presets shortcut
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = selectedJuzSet.containsAll(listOf(28, 29, 30)),
                                onClick = {
                                    if (selectedJuzSet.containsAll(listOf(28, 29, 30))) {
                                        selectedJuzSet.removeAll(listOf(28, 29, 30))
                                    } else {
                                        listOf(28, 29, 30).forEach { if (!selectedJuzSet.contains(it)) selectedJuzSet.add(it) }
                                        errorTargetJuz = null
                                    }
                                },
                                label = { Text("Juz 28-30", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = selectedJuzSet.contains(30),
                                onClick = {
                                    if (selectedJuzSet.contains(30)) selectedJuzSet.remove(30)
                                    else { selectedJuzSet.add(30); errorTargetJuz = null }
                                },
                                label = { Text("Juz 30 Saja", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = selectedJuzSet.containsAll((1..5).toList()),
                                onClick = {
                                    if (selectedJuzSet.containsAll((1..5).toList())) {
                                        selectedJuzSet.removeAll((1..5).toList())
                                    } else {
                                        (1..5).forEach { if (!selectedJuzSet.contains(it)) selectedJuzSet.add(it) }
                                        errorTargetJuz = null
                                    }
                                },
                                label = { Text("Juz 1-5", fontSize = 11.sp) }
                            )
                        }

                        // FlowRow 30 Juz Chips
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            (1..30).forEach { juz ->
                                val isSelected = selectedJuzSet.contains(juz)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) selectedJuzSet.remove(juz)
                                        else {
                                            selectedJuzSet.add(juz)
                                            errorTargetJuz = null
                                        }
                                    },
                                    label = { Text("J$juz", fontSize = 10.sp) },
                                    modifier = Modifier.height(30.dp)
                                )
                            }
                        }

                        if (errorTargetJuz != null) {
                            Text(
                                text = errorTargetJuz!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
                    }

                    // --- Target Tenggat Periode (DatePicker) ---
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Target Tenggat Periode *",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (targetDeadline.isNotBlank()) PrimaryGreen else StatusError
                            )
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (targetDeadline.isNotBlank()) "Tenggat: $targetDeadline" else "Pilih Tanggal Tenggat Periode *",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (errorTargetDeadline != null) {
                            Text(
                                text = errorTargetDeadline!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }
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
                            if (nama.isBlank()) {
                                errorNama = "Nama halaqah wajib diisi *"
                                valid = false
                            }
                            if (ustadzId == null) {
                                errorUstadz = "Ustadz pembimbing wajib dipilih *"
                                valid = false
                            }
                            if (jadwal.isBlank()) {
                                errorJadwal = "Jadwal halaqah wajib diisi *"
                                valid = false
                            }
                            if (tahunAjaran.isBlank()) {
                                errorTahunAjaran = "Tahun ajaran wajib diisi *"
                                valid = false
                            }
                            if (selectedJuzSet.isEmpty()) {
                                errorTargetJuz = "Pilih minimal 1 target juz untuk halaqah *"
                                valid = false
                            }
                            if (targetDeadline.isBlank()) {
                                errorTargetDeadline = "Target tenggat periode wajib ditentukan *"
                                valid = false
                            }

                            if (!valid) return@Button

                            val req = CreateHalaqahRequest(
                                nama = nama.trim(),
                                ustadzId = ustadzId,
                                jadwal = jadwal.trim(),
                                tahunAjaran = tahunAjaran.trim(),
                                targetJuz = selectedJuzSet.sorted().joinToString(","),
                                targetDeadline = targetDeadline.trim()
                            )
                            if (isEdit) {
                                halaqahViewModel.updateHalaqah(halaqahId!!, req)
                            } else {
                                halaqahViewModel.createHalaqah(req)
                            }
                        },
                        enabled = formState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (formState is FormActionUiState.Loading) {
                            CircularProgressIndicator(
                                color = SurfaceWhite,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isEdit) "Simpan Perubahan" else "Simpan Halaqah Baru",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
