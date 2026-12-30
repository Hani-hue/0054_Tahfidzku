package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.LaporanSantri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLaporanScreen(
    viewModel: LaporanViewModel,
    halaqahViewModel: HalaqahViewModel? = null,
    progressViewModel: ProgressViewModel? = null,
    kehadiranViewModel: KehadiranViewModel? = null,
    santriViewModel: SantriViewModel? = null,
    onNavigateBack: () -> Unit,
    onNavigateToBerkas: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val exportState by viewModel.exportState.collectAsState()
    val halaqahListState = halaqahViewModel?.listState?.collectAsState()?.value
    val halaqahReportState = progressViewModel?.halaqahReportState?.collectAsState()?.value
    val rekapKehadiranState = kehadiranViewModel?.rekapListState?.collectAsState()?.value
    val selectedTanggal = kehadiranViewModel?.selectedTanggal?.collectAsState()?.value
        ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val selectedPeriode = kehadiranViewModel?.selectedPeriode?.collectAsState()?.value ?: "HARIAN"
    val santriListState = santriViewModel?.listState?.collectAsState()?.value

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Rapor Santri, 1: Progress Halaqah, 2: Rekap Kehadiran
    var selectedHalaqahId by remember { mutableStateOf<Int?>(null) } // null = Semua Halaqah
    var halaqahDropdownExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val halaqahList = if (halaqahListState is HalaqahListUiState.Success) {
        halaqahListState.list
    } else emptyList()

    val selectedHalaqah = halaqahList.find { it.id == selectedHalaqahId }
    // Untuk tab Progress Halaqah, jika "Semua Halaqah" dipilih, otomatis tampilkan halaqah pertama
    val effectiveProgressHalaqahId = selectedHalaqahId ?: halaqahList.firstOrNull()?.id

    LaunchedEffect(Unit) {
        viewModel.loadLaporan()
        halaqahViewModel?.loadHalaqah()
        santriViewModel?.loadSantri()
    }

    // Muat ulang laporan, progress halaqah, dan rekap kehadiran saat filter halaqah atau tab berubah
    LaunchedEffect(selectedHalaqahId, effectiveProgressHalaqahId, selectedTab, selectedTanggal, selectedPeriode) {
        when (selectedTab) {
            0 -> viewModel.loadLaporan(halaqahId = selectedHalaqahId)
            1 -> effectiveProgressHalaqahId?.let { progressViewModel?.loadHalaqahReport(it) }
            2 -> kehadiranViewModel?.loadRekapPeriode(halaqahId = selectedHalaqahId)
        }
    }

    LaunchedEffect(exportState) {
        if (exportState is ExportActionState.Success) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Success).message)
            viewModel.resetExportState()
        } else if (exportState is ExportActionState.Error) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Error).message)
            viewModel.resetExportState()
        }
    }

    if (showDatePicker && kehadiranViewModel != null) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = run {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                try { sdf.parse(selectedTanggal)?.time } catch (e: Exception) { null }
                    ?: System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        kehadiranViewModel.setTanggal(sdf.format(Date(millis)), halaqahId = selectedHalaqahId)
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
                title = "Laporan & Rapor Tahfidz",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.AdminLaporan.route,
                role = "ADMIN",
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
        ) {
            // 3 Tab Utama: Rapor Santri | Progress Halaqah | Rekap Kehadiran
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryGreen
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Rapor Santri", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Progress Halaqah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Kehadiran", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header + Tombol Berkas Lokal (1 tombol saja)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (selectedTab) {
                                1 -> "Rekap Progress Halaqah"
                                2 -> "Rekap Kehadiran Halaqah"
                                else -> "Rincian & Rapor Santri"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedHalaqah?.nama ?: "Seluruh Halaqah Pesantren",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = onNavigateToBerkas,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = PrimaryGreen.copy(alpha = 0.12f),
                            contentColor = PrimaryGreen
                        ),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Berkas Lokal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Dropdown Filter Halaqah (Berlaku untuk ketiga tab)
                ExposedDropdownMenuBox(
                    expanded = halaqahDropdownExpanded,
                    onExpandedChange = { halaqahDropdownExpanded = !halaqahDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedHalaqah?.let { "${it.nama} (Target Juz ${it.targetJuz ?: "-"})" }
                            ?: "Semua Halaqah (${halaqahList.size} Halaqah)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Filter Halaqah") },
                        leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, tint = PrimaryGreen) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahDropdownExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = halaqahDropdownExpanded,
                        onDismissRequest = { halaqahDropdownExpanded = false }
                    ) {
                        if (selectedTab != 1) {
                            DropdownMenuItem(
                                text = { Text("Semua Halaqah") },
                                onClick = {
                                    selectedHalaqahId = null
                                    halaqahDropdownExpanded = false
                                }
                            )
                        }
                        halaqahList.forEach { h ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(h.nama, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "Pembimbing: ${h.ustadz?.namaLengkap ?: "-"} â€¢ Target Juz ${h.targetJuz ?: "-"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    selectedHalaqahId = h.id
                                    halaqahDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                when (selectedTab) {
                    // ==========================================
                    // TAB 0: RINCIAN SANTRI & EKSPOR RAPOR PDF/CSV
                    // ==========================================
                    0 -> {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Cari santri (nama / NIS)...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryGreen,
                                focusedLabelColor = PrimaryGreen,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        when (val state = listState) {
                            is LaporanListUiState.Loading -> LoadingView()
                            is LaporanListUiState.Error -> ErrorRetryView(
                                message = state.message,
                                onRetry = { viewModel.loadLaporan(halaqahId = selectedHalaqahId) }
                            )
                            is LaporanListUiState.Success -> {
                                val filteredList = state.list.filter { item ->
                                    item.nama.contains(searchQuery.trim(), ignoreCase = true) ||
                                    item.nis.contains(searchQuery.trim(), ignoreCase = true) ||
                                    item.halaqah.contains(searchQuery.trim(), ignoreCase = true)
                                }

                                if (filteredList.isEmpty()) {
                                    EmptyView("Tidak ada data santri pada halaqah/pencarian ini.")
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(filteredList) { item ->
                                            LaporanItemCard(
                                                item = item,
                                                onExportPdf = { viewModel.exportRaporPdf(item) },
                                                onExportCsv = { viewModel.exportSetoranCsv(item) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // TAB 1: REKAP PROGRESS HALAQAH & RINCIAN SANTRI
                    // ==========================================
                    1 -> {
                        when (val rState = halaqahReportState) {
                            is HalaqahReportUiState.Loading -> LoadingView()
                            is HalaqahReportUiState.Error -> ErrorRetryView(
                                message = rState.message,
                                onRetry = { effectiveProgressHalaqahId?.let { progressViewModel?.loadHalaqahReport(it) } }
                            )
                            is HalaqahReportUiState.Success -> {
                                val report = rState.report
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    // Kartu Ringkasan Halaqah
                                    item {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = report.halaqah.nama,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SurfaceWhite
                                                )
                                                Text(
                                                    text = "Target: Juz ${report.halaqah.targetJuz} â€¢ Tenggat: ${report.halaqah.targetDeadline ?: "-"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SurfaceWhite.copy(alpha = 0.85f)
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column {
                                                        Text("Total Santri", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.8f))
                                                        Text("${report.halaqah.totalSantri} Santri", fontWeight = FontWeight.Bold, color = SurfaceWhite)
                                                    }
                                                    Column {
                                                        Text("Rata-rata Capaian", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.8f))
                                                        Text("${report.agregat.rataRataPersen}%", fontWeight = FontWeight.Bold, color = SurfaceWhite)
                                                    }
                                                    Column {
                                                        Text("Khatam Target", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.8f))
                                                        Text("${report.agregat.santriKhatamSemua} Santri", fontWeight = FontWeight.Bold, color = SurfaceWhite)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Tombol Unduh Rekap Progress (PDF & CSV)
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.exportProgressHalaqahPdf(report) },
                                                enabled = exportState !is ExportActionState.Loading,
                                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                            ) {
                                                Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Unduh PDF", fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.exportProgressHalaqahCsv(report) },
                                                enabled = exportState !is ExportActionState.Loading,
                                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                            ) {
                                                Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Unduh CSV", fontSize = 12.sp)
                                            }
                                        }
                                    }

                                    // Rincian Santri dalam Halaqah
                                    item {
                                        Text(
                                            text = "Rincian Progress Santri (${report.santri.size} Santri)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (report.santri.isEmpty()) {
                                        item { EmptyView("Belum ada santri di halaqah ini.") }
                                    } else {
                                        items(report.santri) { s ->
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
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(s.nama, fontWeight = FontWeight.Bold)
                                                            Text("NIS: ${s.nis} â€¢ ${s.juzSelesaiCount}/${s.totalTargetJuz} Juz Tuntas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                        Text(
                                                            text = "${s.persenKeseluruhan}%",
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (s.butuhPendampingan) StatusError else PrimaryGreen
                                                        )
                                                    }
                                                    LinearProgressIndicator(
                                                        progress = { (s.persenKeseluruhan / 100f).coerceIn(0f, 1f) },
                                                        color = if (s.butuhPendampingan) StatusError else PrimaryGreen,
                                                        trackColor = MaterialTheme.colorScheme.background,
                                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                                    )
                                                    if (s.statusPerJuz.isNotEmpty()) {
                                                        val detailJuz = s.statusPerJuz.joinToString("  â€¢  ") { j ->
                                                            "Juz ${j.juz}: ${j.persen}%"
                                                        }
                                                        Text(
                                                            text = detailJuz,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> EmptyView("Pilih halaqah untuk melihat rekap progress.")
                        }
                    }

                    // ==========================================
                    // TAB 2: REKAP KEHADIRAN (PER HARI / MINGGU / BULAN)
                    // ==========================================
                    2 -> {
                        if (kehadiranViewModel == null) {
                            EmptyView("Data kehadiran belum tersedia.")
                        } else {
                            val (tglAwal, tglAkhir) = kehadiranViewModel.getPeriodeRange(selectedTanggal, selectedPeriode)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "HARIAN" to "Per Hari",
                                    "MINGGUAN" to "Per Minggu",
                                    "BULANAN" to "Per Bulan"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = selectedPeriode == key,
                                        onClick = { kehadiranViewModel.setPeriode(key, halaqahId = selectedHalaqahId) },
                                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (tglAwal == tglAkhir) "Tanggal: $tglAwal" else "Periode: $tglAwal s/d $tglAkhir",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            when (val kState = rekapKehadiranState) {
                                is KehadiranListUiState.Loading -> LoadingView()
                                is KehadiranListUiState.Error -> ErrorRetryView(
                                    message = kState.message,
                                    onRetry = { kehadiranViewModel.loadRekapPeriode(halaqahId = selectedHalaqahId) }
                                )
                                is KehadiranListUiState.Success -> {
                                    val rekap = kState.rekap
                                    val totalSesi = (rekap?.hadir ?: 0) + (rekap?.izin ?: 0) + (rekap?.sakit ?: 0) + (rekap?.alpa ?: 0)
                                    val persenHadir = if (totalSesi > 0) ((rekap?.hadir ?: 0) * 100) / totalSesi else 0

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Akumulasi Kehadiran", fontWeight = FontWeight.Bold)
                                                Text("$persenHadir% Hadir", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                                            }
                                            LinearProgressIndicator(
                                                progress = { persenHadir / 100f },
                                                color = PrimaryGreen,
                                                trackColor = MaterialTheme.colorScheme.background,
                                                modifier = Modifier.fillMaxWidth().height(8.dp)
                                            )
                                            Text(
                                                text = "Total: $totalSesi sesi  â€¢  Hadir: ${rekap?.hadir ?: 0} | Izin: ${rekap?.izin ?: 0} | Sakit: ${rekap?.sakit ?: 0} | Alpa: ${rekap?.alpa ?: 0}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    val allSantri = if (santriListState is SantriListUiState.Success) {
                                        santriListState.list
                                    } else emptyList()
                                    val halaqahSantri = if (selectedHalaqahId == null) allSantri
                                    else allSantri.filter { it.halaqahId == selectedHalaqahId }
                                    val recordsBySantri = kState.list.groupBy { it.santriId }
                                    val periodeLabel = if (tglAwal == tglAkhir) tglAwal else "$tglAwal s/d $tglAkhir"
                                    val judulHalaqah = selectedHalaqah?.nama ?: "Semua Halaqah"

                                    // Tombol Unduh Rekap Kehadiran (PDF & CSV)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.exportRekapKehadiranPdf(
                                                    judulHalaqah = judulHalaqah,
                                                    periodeLabel = periodeLabel,
                                                    rekap = rekap ?: com.tahfidzku.app.data.model.RekapKehadiran(),
                                                    santriList = halaqahSantri,
                                                    records = kState.list
                                                )
                                            },
                                            enabled = exportState !is ExportActionState.Loading,
                                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                        ) {
                                            Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Unduh PDF", fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.exportRekapKehadiranCsv(
                                                    judulHalaqah = judulHalaqah,
                                                    periodeLabel = periodeLabel,
                                                    santriList = halaqahSantri,
                                                    records = kState.list
                                                )
                                            },
                                            enabled = exportState !is ExportActionState.Loading,
                                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                                        ) {
                                            Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Unduh CSV", fontSize = 12.sp)
                                        }
                                    }

                                    Text(
                                        text = "Rincian Kehadiran Santri (${halaqahSantri.size} Santri)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (halaqahSantri.isEmpty()) {
                                        EmptyView("Belum ada santri pada halaqah ini.")
                                    } else {
                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            items(halaqahSantri) { santri ->
                                                val records = recordsBySantri[santri.id].orEmpty()
                                                val hCount = records.count { it.status == "HADIR" }
                                                val iCount = records.count { it.status == "IZIN" }
                                                val sCount = records.count { it.status == "SAKIT" }
                                                val aCount = records.count { it.status == "ALPA" }

                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                                    shape = MaterialTheme.shapes.medium,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(santri.namaLengkap, fontWeight = FontWeight.Bold)
                                                            Text(
                                                                text = "NIS: ${santri.nis} â€¢ ${santri.halaqah?.nama ?: "Belum ada halaqah"}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        if (records.isEmpty()) {
                                                            Text("Belum ada", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        } else {
                                                            Text(
                                                                text = "H:$hCount I:$iCount S:$sCount A:$aCount",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = PrimaryGreen
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> LoadingView()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaporanItemCard(
    item: LaporanSantri,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NIS: ${item.nis} â€¢ Halaqah: ${item.halaqah}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = "${item.rataRataNilai} / 100")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Ziyadah", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.totalAyatZiyadah} Ayat (~${item.estimasiJuz} Juz)", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
                Column {
                    Text("Total Setoran", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.totalSetoran} Kali", fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Presensi Hadir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.kehadiran.hadir} Sesi", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rapor PDF", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rekap CSV", fontSize = 12.sp)
                }
            }
        }
    }
}
