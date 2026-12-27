package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.BatchPresensiItem
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KehadiranHalaqahScreen(
    kehadiranViewModel: KehadiranViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val santriListState by santriViewModel.listState.collectAsState()
    val kehadiranState by kehadiranViewModel.listState.collectAsState()
    val rekapListState by kehadiranViewModel.rekapListState.collectAsState()
    val selectedTanggal by kehadiranViewModel.selectedTanggal.collectAsState()
    val selectedSesi by kehadiranViewModel.selectedSesi.collectAsState()
    val selectedPeriode by kehadiranViewModel.selectedPeriode.collectAsState()
    val actionState by kehadiranViewModel.actionState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Input Presensi Sesi, 1: Rekap Kehadiran
    var searchQuery by remember { mutableStateOf("") }
    var sesiDropdownExpanded by remember { mutableStateOf(false) }

    // Map santriId -> status ('HADIR', 'IZIN', 'SAKIT', 'ALPA') untuk sesi aktif
    val presensiStatusMap = remember { mutableStateMapOf<Int, String>() }

    // DatePickerDialog state
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
        kehadiranViewModel.loadKehadiran()
        kehadiranViewModel.loadRekapPeriode()
    }

    // DatePickerDialog untuk memilih tanggal sesi / acuan rekap
    if (showDatePicker) {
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
                        val tgl = sdf.format(Date(millis))
                        kehadiranViewModel.setTanggal(tgl)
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

    // Sinkronkan map status tiap kali sesi atau tanggal berubah
    LaunchedEffect(kehadiranState, selectedSesi, selectedTanggal) {
        presensiStatusMap.clear()
        if (kehadiranState is KehadiranListUiState.Success) {
            val list = (kehadiranState as KehadiranListUiState.Success).list
            list.forEach { k ->
                presensiStatusMap[k.santriId] = k.status
            }
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            kehadiranViewModel.resetActionState()
        } else if (actionState is FormActionUiState.Error) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Error).message)
            kehadiranViewModel.resetActionState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Presensi & Rekap Kehadiran",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KehadiranHalaqah.route,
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
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryGreen
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Input Presensi Sesi", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        kehadiranViewModel.loadRekapPeriode()
                    },
                    text = { Text("Rekap Kehadiran", fontWeight = FontWeight.SemiBold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val santriList = if (santriListState is SantriListUiState.Success) {
                    (santriListState as SantriListUiState.Success).list
                } else emptyList()

                if (selectedTab == 0) {
                    // ==========================================
                    // TAB 0: INPUT PRESENSI PER SESI SHOLAT WAJIB
                    // ==========================================

                    // Pemilih Tanggal & Dropdown Sesi Sholat Wajib
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tanggal: $selectedTanggal (Ubah)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = sesiDropdownExpanded,
                        onExpandedChange = { sesiDropdownExpanded = !sesiDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSesi,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sesi Halaqah (Setelah Sholat Wajib)") },
                            leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimaryGreen) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sesiDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = sesiDropdownExpanded,
                            onDismissRequest = { sesiDropdownExpanded = false }
                        ) {
                            KehadiranViewModel.SESI_SHOLAT_WAJIB.forEach { sesiOption ->
                                DropdownMenuItem(
                                    text = { Text(sesiOption) },
                                    onClick = {
                                        kehadiranViewModel.setSesi(sesiOption)
                                        sesiDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Ringkasan Sesi Aktif
                    if (kehadiranState is KehadiranListUiState.Success) {
                        val rekap = (kehadiranState as KehadiranListUiState.Success).rekap
                        if (rekap != null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Hadir", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                        Text("${rekap.hadir}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Izin", style = MaterialTheme.typography.labelSmall, color = StatusWarning)
                                        Text("${rekap.izin}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Sakit", style = MaterialTheme.typography.labelSmall, color = StatusInfo)
                                        Text("${rekap.sakit}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Alpa", style = MaterialTheme.typography.labelSmall, color = StatusError)
                                        Text("${rekap.alpa}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (santriList.isEmpty()) {
                        EmptyView("Belum ada santri terdaftar di halaqah.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(santriList) { santri ->
                                val currentStatus = presensiStatusMap[santri.id] ?: "HADIR"
                                PresensiSantriCard(
                                    santri = santri,
                                    currentStatus = currentStatus,
                                    onStatusSelected = { status ->
                                        presensiStatusMap[santri.id] = status
                                    }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val halaqahId = santriList.firstOrNull()?.halaqahId ?: 1
                                val items = santriList.map { s ->
                                    BatchPresensiItem(
                                        santriId = s.id,
                                        status = presensiStatusMap[s.id] ?: "HADIR"
                                    )
                                }
                                kehadiranViewModel.recordBatchPresensi(halaqahId, items)
                            },
                            enabled = actionState !is FormActionUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            if (actionState is FormActionUiState.Loading) {
                                CircularProgressIndicator(
                                    color = SurfaceWhite,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Simpan Presensi ($selectedSesi)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // ==================================================
                    // TAB 1: REKAP KEHADIRAN PER HARI / MINGGU / BULAN
                    // ==================================================
                    val (tglAwal, tglAkhir) = kehadiranViewModel.getPeriodeRange(selectedTanggal, selectedPeriode)

                    // Filter Periode: Per Hari, Per Minggu, Per Bulan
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
                                onClick = { kehadiranViewModel.setPeriode(key) },
                                label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Info rentang tanggal + tombol ubah tanggal acuan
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

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Cari santri di rekap kehadiran...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )

                    when (val state = rekapListState) {
                        is KehadiranListUiState.Loading -> LoadingView()
                        is KehadiranListUiState.Error -> ErrorRetryView(
                            message = state.message,
                            onRetry = { kehadiranViewModel.loadRekapPeriode() }
                        )
                        is KehadiranListUiState.Success -> {
                            val rekap = state.rekap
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
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = when (selectedPeriode) {
                                                "MINGGUAN" -> "Akumulasi Mingguan"
                                                "BULANAN" -> "Akumulasi Bulanan"
                                                else -> "Akumulasi Harian"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("$persenHadir% Hadir", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { persenHadir / 100f },
                                        color = PrimaryGreen,
                                        trackColor = MaterialTheme.colorScheme.background,
                                        modifier = Modifier.fillMaxWidth().height(8.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total Catatan: $totalSesi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "H:${rekap?.hadir ?: 0}  I:${rekap?.izin ?: 0}  S:${rekap?.sakit ?: 0}  A:${rekap?.alpa ?: 0}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Rekap per santri dari catatan periode terpilih
                            val filteredSantri = santriList.filter {
                                it.namaLengkap.contains(searchQuery.trim(), ignoreCase = true) ||
                                it.nis.contains(searchQuery.trim(), ignoreCase = true)
                            }
                            val recordsBySantri = state.list.groupBy { it.santriId }

                            Text(
                                text = "Rekap Per Santri (${filteredSantri.size} Santri)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            if (filteredSantri.isEmpty()) {
                                EmptyView("Tidak ada santri ditemukan.")
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(filteredSantri) { santri ->
                                        val records = recordsBySantri[santri.id].orEmpty()
                                        val hCount = records.count { it.status == "HADIR" }
                                        val iCount = records.count { it.status == "IZIN" }
                                        val sCount = records.count { it.status == "SAKIT" }
                                        val aCount = records.count { it.status == "ALPA" }
                                        val sesiSummary = records.joinToString(", ") { "${it.sesi} (${it.status})" }

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(santri.namaLengkap, fontWeight = FontWeight.Bold)
                                                        Text(
                                                            "NIS: ${santri.nis} â€¢ Total: ${records.size} sesi",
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
                                                if (selectedPeriode == "HARIAN" && sesiSummary.isNotBlank()) {
                                                    Text(
                                                        text = "Sesi: $sesiSummary",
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
                    }
                }
            }
        }
    }
}

@Composable
fun PresensiSantriCard(
    santri: Santri,
    currentStatus: String,
    onStatusSelected: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = santri.namaLengkap,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("HADIR", "IZIN", "SAKIT", "ALPA").forEach { status ->
                    FilterChip(
                        selected = currentStatus == status,
                        onClick = { onStatusSelected(status) },
                        label = { Text(status, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
