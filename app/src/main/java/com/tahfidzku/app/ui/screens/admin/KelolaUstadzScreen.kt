package com.tahfidzku.app.ui.screens.admin

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.CsvUstadzItem
import com.tahfidzku.app.data.model.Ustadz
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*
import kotlinx.coroutines.launch

@Composable
fun KelolaUstadzScreen(
    viewModel: UstadzViewModel,
    onResetSandi: ((userId: Int, onDone: (String) -> Unit) -> Unit)? = null,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (ustadzId: Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val formState by viewModel.formState.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf<Ustadz?>(null) }
    var showResetDialog by remember { mutableStateOf<Ustadz?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var selectedCsvFileName by remember { mutableStateOf<String?>(null) }
    var parsedCsvUstadz by remember { mutableStateOf<List<CsvUstadzItem>>(emptyList()) }
    var csvParseError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val csvFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var fileName = "ustadz.csv"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) {
                        fileName = cursor.getString(nameIdx)
                    }
                }
                if (!fileName.endsWith(".csv", ignoreCase = true)) {
                    selectedCsvFileName = fileName
                    parsedCsvUstadz = emptyList()
                    csvParseError = "Format berkas harus .csv (dipilih: $fileName)"
                    return@rememberLauncherForActivityResult
                }
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val items = lines.mapIndexedNotNull { idx, line ->
                    val delimiter = if (line.contains(";")) ";" else ","
                    val parts = line.split(delimiter).map { it.trim().trim('"') }
                    // Lewati baris header jika kolom pertama bertuliskan "nama" / "nama_lengkap"
                    if (idx == 0 && (parts.firstOrNull().equals("nama", ignoreCase = true) ||
                                parts.firstOrNull().equals("nama_lengkap", ignoreCase = true))) {
                        return@mapIndexedNotNull null
                    }
                    // Format: Nama Lengkap, Kontak, Username, Password(opsional)
                    if (parts.size >= 3 && parts[0].isNotEmpty() && parts[2].isNotEmpty()) {
                        CsvUstadzItem(
                            namaLengkap = parts[0],
                            kontak = parts[1].ifBlank { null },
                            username = parts[2].removePrefix("@"),
                            password = parts.getOrNull(3)?.ifBlank { null }
                        )
                    } else null
                }
                selectedCsvFileName = fileName
                parsedCsvUstadz = items
                csvParseError = if (items.isEmpty()) "Tidak ditemukan baris data ustadz valid. Format: Nama Lengkap, Kontak, Username, Password(opsional)" else null
            } catch (e: Exception) {
                csvParseError = "Gagal membaca berkas CSV: ${e.message}"
                parsedCsvUstadz = emptyList()
            }
        }
    }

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
                title = "Kelola Ustadz Penyimak",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
                actions = {
                    IconButton(onClick = { showCsvDialog = true }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Impor CSV Ustadz", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KelolaUstadz.route,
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Ustadz")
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
                placeholder = "Cari berdasarkan nama ustadz..."
            )

            when (val state = listState) {
                is UstadzListUiState.Loading -> LoadingView()
                is UstadzListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadUstadz() }
                )
                is UstadzListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView(message = "Tidak ada data ustadz yang ditemukan.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { ustadz ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ustadz.namaLengkap,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Kontak: ${ustadz.kontak ?: "-"} â€¢ Akun: @${ustadz.user?.username ?: "-"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            val halaqahNames = ustadz.halaqah?.joinToString { it.nama } ?: "-"
                                            Text(
                                                text = "Membimbing: $halaqahNames",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PrimaryGreen
                                            )
                                        }

                                        Row {
                                            if (ustadz.penggunaId != null && onResetSandi != null) {
                                                IconButton(onClick = { showResetDialog = ustadz }) {
                                                    Icon(Icons.Default.LockReset, contentDescription = "Reset Sandi", tint = AccentGold)
                                                }
                                            }
                                            IconButton(onClick = { onNavigateToForm(ustadz.id) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                                            }
                                            IconButton(onClick = { showDeleteDialog = ustadz }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusError)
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

    showResetDialog?.let { ustadz ->
        AlertDialog(
            onDismissRequest = { showResetDialog = null },
            title = { Text("Reset Kata Sandi Ustadz") },
            text = {
                Text("Reset kata sandi akun @${ustadz.user?.username ?: "-"} (${ustadz.namaLengkap}) ke sandi sementara 'password1234'? Akun juga akan dibuka jika sedang terkunci.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uId = ustadz.penggunaId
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

    showDeleteDialog?.let { ustadz ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Ustadz") },
            text = { Text("Yakin ingin menghapus ${ustadz.namaLengkap}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUstadz(ustadz.id)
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

    // Dialog Impor Data Ustadz via File .CSV
    if (showCsvDialog) {
        AlertDialog(
            onDismissRequest = { showCsvDialog = false },
            title = { Text("Impor Data Ustadz (.CSV)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih berkas berformat .csv dari penyimpanan perangkat.\nKolom: Nama Lengkap, Kontak, Username, Password (opsional)",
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
                    } else if (parsedCsvUstadz.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Siap diimpor: ${parsedCsvUstadz.size} data ustadz",
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                parsedCsvUstadz.take(3).forEach { u ->
                                    Text(
                                        text = "â€¢ ${u.namaLengkap} (@${u.username})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (parsedCsvUstadz.size > 3) {
                                    Text(
                                        text = "... dan ${parsedCsvUstadz.size - 3} ustadz lainnya",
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
                        if (parsedCsvUstadz.isNotEmpty()) {
                            viewModel.importCsv(parsedCsvUstadz)
                            showCsvDialog = false
                            selectedCsvFileName = null
                            parsedCsvUstadz = emptyList()
                            csvParseError = null
                        }
                    },
                    enabled = parsedCsvUstadz.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Impor (${parsedCsvUstadz.size})")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCsvDialog = false
                    selectedCsvFileName = null
                    parsedCsvUstadz = emptyList()
                    csvParseError = null
                }) {
                    Text("Batal")
                }
            }
        )
    }
}
