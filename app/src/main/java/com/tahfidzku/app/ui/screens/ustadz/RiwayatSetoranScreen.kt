package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.Setoran
import com.tahfidzku.app.data.model.Surah
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.SetoranListUiState
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@Composable
fun RiwayatSetoranScreen(
    viewModel: SetoranViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val surahList by viewModel.surahList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterJenis by viewModel.filterJenis.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    var showEditDialog by remember { mutableStateOf<Setoran?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Setoran?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadSetoran()
        if (surahList.isEmpty()) {
            viewModel.loadSurah()
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            viewModel.resetActionState()
        } else if (actionState is FormActionUiState.Error) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Error).message)
            viewModel.resetActionState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Riwayat Setoran Hafalan",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.RiwayatSetoran.route,
                role = "USTADZ",
                onNavigate = onNavigate
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchFilterBar(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchChange(it) },
                placeholder = "Cari berdasarkan nama santri..."
            )

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to "Semua",
                    "ZIYADAH" to "Ziyadah",
                    "SABQI" to "Sabqi",
                    "MANZIL" to "Manzil"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterJenis == key,
                        onClick = { viewModel.onFilterJenisChange(key) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            when (val state = listState) {
                is SetoranListUiState.Loading -> LoadingView()
                is SetoranListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadSetoran() }
                )
                is SetoranListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada riwayat setoran.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { item ->
                                SetoranCard(
                                    setoran = item,
                                    canEdit = true,
                                    canDelete = true,
                                    onEdit = { showEditDialog = item },
                                    onDelete = { showDeleteDialog = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    showEditDialog?.let { setoran ->
        EditSetoranDialog(
            setoran = setoran,
            surahList = surahList,
            onDismiss = { showEditDialog = null },
            onSave = { jenis, surahNomor, ayatAwal, ayatAkhir, kelancaran, tajwid, makhraj, kesalahan, catatan ->
                viewModel.updateSetoran(
                    id = setoran.id,
                    jenis = jenis,
                    surahAwal = surahNomor,
                    ayatAwal = ayatAwal,
                    surahAkhir = surahNomor,
                    ayatAkhir = ayatAkhir,
                    nilaiKelancaran = kelancaran,
                    nilaiTajwid = tajwid,
                    nilaiMakhraj = makhraj,
                    jumlahKesalahan = kesalahan,
                    catatan = catatan
                )
                showEditDialog = null
            }
        )
    }

    showDeleteDialog?.let { setoran ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Catatan Setoran") },
            text = { Text("Yakin ingin menghapus setoran ${setoran.jenis} santri ${setoran.santri?.namaLengkap ?: ""}? Data ini akan dihapus secara soft-delete.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSetoran(setoran.id)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun SetoranCard(
    setoran: Setoran,
    canEdit: Boolean = false,
    canDelete: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = setoran.santri?.namaLengkap ?: "Santri ID ${setoran.santriId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${setoran.tanggal} â€¢ ${setoran.jenis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = setoran.predikat)
            }

            val surahNama = setoran.surahAwalRef?.namaLatin ?: "Surah ${setoran.surahAwal}"
            Text(
                text = "$surahNama (Ayat ${setoran.ayatAwal} - ${setoran.ayatAkhir})",
                fontWeight = FontWeight.SemiBold,
                color = PrimaryGreen
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Kelancaran: ${setoran.nilaiKelancaran}", style = MaterialTheme.typography.labelSmall)
                Text("Tajwid: ${setoran.nilaiTajwid}", style = MaterialTheme.typography.labelSmall)
                Text("Makhraj: ${setoran.nilaiMakhraj}", style = MaterialTheme.typography.labelSmall)
                Text("Rata-rata: ${setoran.nilaiRataRata}", fontWeight = FontWeight.Bold, color = PrimaryGreen, style = MaterialTheme.typography.labelSmall)
            }

            if (!setoran.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan: \"${setoran.catatan}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (canEdit || canDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canEdit) {
                        TextButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Setoran",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Edit", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (canDelete) {
                        TextButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Setoran",
                                tint = StatusError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Hapus", color = StatusError, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditSetoranDialog(
    setoran: Setoran,
    surahList: List<Surah>,
    onDismiss: () -> Unit,
    onSave: (
        jenis: String,
        surahNomor: Int,
        ayatAwal: Int,
        ayatAkhir: Int,
        kelancaran: Int,
        tajwid: Int,
        makhraj: Int,
        kesalahan: Int,
        catatan: String
    ) -> Unit
) {
    var jenis by remember { mutableStateOf(setoran.jenis) }
    var selectedSurahNomor by remember { mutableStateOf(setoran.surahAwal) }
    var surahExpanded by remember { mutableStateOf(false) }
    var ayatAwalText by remember { mutableStateOf(setoran.ayatAwal.toString()) }
    var ayatAkhirText by remember { mutableStateOf(setoran.ayatAkhir.toString()) }
    var kelancaranText by remember { mutableStateOf(setoran.nilaiKelancaran.toString()) }
    var tajwidText by remember { mutableStateOf(setoran.nilaiTajwid.toString()) }
    var makhrajText by remember { mutableStateOf(setoran.nilaiMakhraj.toString()) }
    var kesalahanText by remember { mutableStateOf(setoran.jumlahKesalahan.toString()) }
    var catatanText by remember { mutableStateOf(setoran.catatan ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectedSurah = surahList.find { it.nomor == selectedSurahNomor }

    val kVal = kelancaranText.toIntOrNull()?.coerceIn(0, 100) ?: 0
    val tVal = tajwidText.toIntOrNull()?.coerceIn(0, 100) ?: 0
    val mVal = makhrajText.toIntOrNull()?.coerceIn(0, 100) ?: 0
    val rataRata = Math.round(((kVal + tVal + mVal) / 3f) * 10f) / 10f
    val predikatPreview = when {
        rataRata >= 90f -> "Mumtaz"
        rataRata >= 80f -> "Jayyid Jiddan"
        rataRata >= 70f -> "Jayyid"
        rataRata >= 60f -> "Maqbul"
        else -> "Perlu Diulang"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Edit Data Setoran", fontWeight = FontWeight.Bold)
                Text(
                    text = "${setoran.santri?.namaLengkap ?: "Santri"} â€¢ ${setoran.tanggal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Jenis Setoran
                Text("Jenis Setoran", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ZIYADAH", "SABQI", "MANZIL").forEach { j ->
                        FilterChip(
                            selected = jenis == j,
                            onClick = { jenis = j },
                            label = { Text(j, fontSize = 11.sp) }
                        )
                    }
                }

                // Pilih Surah
                ExposedDropdownMenuBox(
                    expanded = surahExpanded,
                    onExpandedChange = { surahExpanded = !surahExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSurah?.let { "${it.nomor}. ${it.namaLatin} (${it.jumlahAyat} ayat)" }
                            ?: "Surah #$selectedSurahNomor",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Surah") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = surahExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = surahExpanded,
                        onDismissRequest = { surahExpanded = false }
                    ) {
                        surahList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.nomor}. ${s.namaLatin} (${s.jumlahAyat} ayat)") },
                                onClick = {
                                    selectedSurahNomor = s.nomor
                                    surahExpanded = false
                                }
                            )
                        }
                    }
                }

                // Ayat Awal & Akhir
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ayatAwalText,
                        onValueChange = { ayatAwalText = it.filter(Char::isDigit) },
                        label = { Text("Ayat Awal") },
                        placeholder = { Text("1") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ayatAkhirText,
                        onValueChange = { ayatAkhirText = it.filter(Char::isDigit) },
                        label = { Text("Ayat Akhir") },
                        placeholder = { Text("1") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Nilai Kelancaran, Tajwid, Makhraj
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kelancaranText,
                        onValueChange = { kelancaranText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Lancar") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tajwidText,
                        onValueChange = { tajwidText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Tajwid") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = makhrajText,
                        onValueChange = { makhrajText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Makhraj") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = kesalahanText,
                    onValueChange = { kesalahanText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Jumlah Kesalahan") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = catatanText,
                    onValueChange = { catatanText = it },
                    label = { Text("Catatan Ustadz") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rata-rata: $rataRata",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    StatusBadge(status = predikatPreview)
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = StatusError,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val aAwal = ayatAwalText.toIntOrNull() ?: 1
                    val aAkhir = ayatAkhirText.toIntOrNull() ?: 1
                    val k = kelancaranText.toIntOrNull()
                    val t = tajwidText.toIntOrNull()
                    val m = makhrajText.toIntOrNull()
                    val err = kesalahanText.toIntOrNull() ?: 0
                    val maxAyat = selectedSurah?.jumlahAyat ?: 286

                    when {
                        aAwal < 1 || aAwal > maxAyat -> errorMsg = "Ayat awal harus antara 1 - $maxAyat"
                        aAkhir < 1 || aAkhir > maxAyat -> errorMsg = "Ayat akhir harus antara 1 - $maxAyat"
                        aAwal > aAkhir -> errorMsg = "Ayat awal tidak boleh lebih besar dari ayat akhir"
                        k == null || t == null || m == null || k !in 0..100 || t !in 0..100 || m !in 0..100 ->
                            errorMsg = "Nilai kelancaran, tajwid, dan makhraj harus antara 0 - 100"
                        else -> onSave(jenis, selectedSurahNomor, aAwal, aAkhir, k, t, m, err, catatanText)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
