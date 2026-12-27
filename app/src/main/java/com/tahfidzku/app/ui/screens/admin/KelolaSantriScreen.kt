package com.tahfidzku.app.ui.screens.admin

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.CsvSantriItem
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel
import kotlinx.coroutines.launch

@Composable
fun KelolaSantriScreen(
    viewModel: SantriViewModel,
    onResetSandi: ((userId: Int, onDone: (String) -> Unit) -> Unit)? = null,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (santriId: Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val formState by viewModel.formState.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf<Santri?>(null) }
    var showResetDialog by remember { mutableStateOf<Santri?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var selectedCsvFileName by remember { mutableStateOf<String?>(null) }
    var parsedCsvSantri by remember { mutableStateOf<List<CsvSantriItem>>(emptyList()) }
    var csvParseError by remember { mutableStateOf<String?>(null) }

    val csvFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var fileName = "file.csv"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) {
                        fileName = cursor.getString(nameIdx)
                    }
                }
                if (!fileName.endsWith(".csv", ignoreCase = true)) {
                    selectedCsvFileName = fileName
                    parsedCsvSantri = emptyList()
                    csvParseError = "Format berkas harus .csv (dipilih: $fileName)"
                    return@rememberLauncherForActivityResult
                }
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val items = lines.mapIndexedNotNull { idx, line ->
                    val delimiter = if (line.contains(";")) ";" else ","
                    val parts = line.split(delimiter).map { it.trim().trim('"') }
                    // Lewati baris header jika kolom pertama bertuliskan "nis"
                    if (idx == 0 && parts.firstOrNull().equals("nis", ignoreCase = true)) {
                        return@mapIndexedNotNull null
                    }
                    if (parts.size >= 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
                        CsvSantriItem(
                            nis = parts[0],
                            namaLengkap = parts[1],
                            angkatan = parts.getOrNull(2)?.ifBlank { "2026" } ?: "2026",
                            namaWali = parts.getOrNull(3)?.ifBlank { null },
                            kontakWali = parts.getOrNull(4)?.ifBlank { null }
                        )
                    } else null
                }
                selectedCsvFileName = fileName
                parsedCsvSantri = items
                csvParseError = if (items.isEmpty()) "Tidak ditemukan baris data santri yang valid di dalam berkas CSV." else null
            } catch (e: Exception) {
                csvParseError = "Gagal membaca berkas CSV: ${e.message}"
                parsedCsvSantri = emptyList()
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((formState as FormActionUiState.Success).message)
            viewModel.resetFormState()
        } else if (formState is FormActionUiState.Error) {
            snackbarHostState.showSnackbar((formState as FormActionUiState.Error).message)
            viewModel.resetFormState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Kelola Santri (CRUDS)",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
                actions = {
                    IconButton(onClick = { showCsvDialog = true }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Impor CSV", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KelolaSantri.route,
                role = "ADMIN",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToForm(null) },
                containerColor = PrimaryGreen,
                contentColor = SurfaceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Santri")
            }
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
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                placeholder = "Cari berdasarkan NIS atau Nama Santri..."
            )

            when (val state = listState) {
                is SantriListUiState.Loading -> LoadingView()
                is SantriListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadSantri() }
                )
                is SantriListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView(message = "Tidak ada data santri yang ditemukan.")
                    } else {
                        Text(
                            text = "Menampilkan ${state.list.size} santri",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { santri ->
                                SantriItemCard(
                                    santri = santri,
                                    canResetSandi = santri.penggunaId != null && onResetSandi != null,
                                    onResetSandi = { showResetDialog = santri },
                                    onEdit = { onNavigateToForm(santri.id) },
                                    onDelete = { showDeleteDialog = santri }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Reset Sandi Santri
    showResetDialog?.let { santri ->
        AlertDialog(
            onDismissRequest = { showResetDialog = null },
            title = { Text("Reset Kata Sandi Santri") },
            text = {
                Text("Reset kata sandi akun santri ${santri.namaLengkap} (Username: ${santri.nis}) ke sandi sementara 'password1234'? Akun juga akan dibuka jika terkunci.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uId = santri.penggunaId
                        showResetDialog = null
                        if (uId != null && onResetSandi != null) {
                            onResetSandi(uId) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Reset Sandi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus
    showDeleteDialog?.let { santri ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Konfirmasi Hapus Santri") },
            text = { Text("Apakah Anda yakin ingin menghapus santri ${santri.namaLengkap} (NIS: ${santri.nis})?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSantri(santri.id)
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

    // Dialog Impor CSV via Berkas .csv (FR-21)
    if (showCsvDialog) {
        AlertDialog(
            onDismissRequest = { showCsvDialog = false },
            title = { Text("Impor Data Santri (.CSV)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih berkas berformat .csv dari penyimpanan perangkat.\nKolom: NIS, Nama Lengkap, Angkatan, Nama Wali, Kontak Wali",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = {
                            csvFileLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv", "text/plain", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(selectedCsvFileName ?: "Pilih Berkas CSV dari HP")
                    }

                    if (csvParseError != null) {
                        Text(
                            text = csvParseError!!,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (parsedCsvSantri.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Siap diimpor: ${parsedCsvSantri.size} data santri",
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                parsedCsvSantri.take(3).forEach { s ->
                                    Text(
                                        text = "â€¢ ${s.nis} - ${s.namaLengkap}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (parsedCsvSantri.size > 3) {
                                    Text(
                                        text = "... dan ${parsedCsvSantri.size - 3} santri lainnya",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (parsedCsvSantri.isNotEmpty()) {
                            viewModel.importCsv(parsedCsvSantri)
                            showCsvDialog = false
                            selectedCsvFileName = null
                            parsedCsvSantri = emptyList()
                            csvParseError = null
                        }
                    },
                    enabled = parsedCsvSantri.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Impor (${parsedCsvSantri.size})")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCsvDialog = false
                    selectedCsvFileName = null
                    parsedCsvSantri = emptyList()
                    csvParseError = null
                }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun SantriItemCard(
    santri: Santri,
    canResetSandi: Boolean = false,
    onResetSandi: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = santri.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "NIS: ${santri.nis} â€¢ Angkatan: ${santri.angkatan ?: "2026"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Halaqah: ${santri.halaqah?.nama ?: "Belum Ditentukan"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            Row {
                if (canResetSandi) {
                    IconButton(onClick = onResetSandi) {
                        Icon(Icons.Default.LockReset, contentDescription = "Reset Sandi", tint = AccentGold)
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusError)
                }
            }
        }
    }
}
