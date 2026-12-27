package com.tahfidzku.app.ui.screens.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.User
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.EmptyView
import com.tahfidzku.app.ui.components.StatusBadge
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KodeUndanganScreen(
    laporanViewModel: LaporanViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val kodeList by laporanViewModel.kodeUndanganList.collectAsState()
    val waliAccounts by laporanViewModel.waliAccountsList.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Kode Undangan, 1: Akun Wali (Reset Sandi)
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedSantriId by remember { mutableStateOf<Int?>(null) }
    var santriDropdownExpanded by remember { mutableStateOf(false) }
    var showResetWaliDialog by remember { mutableStateOf<User?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        laporanViewModel.loadKodeUndangan()
        laporanViewModel.loadWaliAccounts()
        santriViewModel.loadSantri()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Kelola Wali & Kode Undangan",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = PrimaryGreen,
                    contentColor = SurfaceWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Buat Kode")
                }
            }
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
                    text = { Text("Kode Undangan", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        laporanViewModel.loadWaliAccounts()
                    },
                    text = { Text("Akun Wali (${waliAccounts.size})", fontWeight = FontWeight.SemiBold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    Text(
                        text = "Kelola Kode Pendaftaran Wali",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kode ini dibagikan ke orang tua/wali santri untuk mendaftarkan akun wali mereka.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (kodeList.isEmpty()) {
                        EmptyView("Belum ada kode undangan yang dibuat.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(kodeList) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.kode,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = PrimaryGreen
                                            )
                                            Text(
                                                text = "Untuk: ${item.santri?.namaLengkap ?: item.santriNama ?: "Santri ID ${item.santriId}"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Berlaku hingga: ${item.berlakuHingga.take(10)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            StatusBadge(status = item.status)

                                            if (item.status == "AKTIF") {
                                                IconButton(onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    val clip = ClipData.newPlainText("Kode Undangan", item.kode)
                                                    clipboard.setPrimaryClip(clip)
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Kode ${item.kode} disalin")
                                                    }
                                                }) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = PrimaryGreen)
                                                }

                                                IconButton(onClick = {
                                                    laporanViewModel.revokeKodeUndangan(item.id)
                                                }) {
                                                    Icon(Icons.Default.Block, contentDescription = "Cabut", tint = StatusError)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // TAB 1: DAFTAR AKUN WALI & RESET PASSWORD
                    Text(
                        text = "Daftar Akun Wali Terdaftar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Jika wali santri lupa kata sandi, ketuk ikon kunci untuk mereset ke sandi sementara 'password1234'.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (waliAccounts.isEmpty()) {
                        EmptyView("Belum ada akun wali santri yang terdaftar.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(waliAccounts) { wali ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                                text = wali.namaTampil,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Username: @${wali.username}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            StatusBadge(status = wali.status)
                                            IconButton(onClick = { showResetWaliDialog = wali }) {
                                                Icon(
                                                    Icons.Default.LockReset,
                                                    contentDescription = "Reset Sandi Wali",
                                                    tint = AccentGold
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

    showResetWaliDialog?.let { wali ->
        AlertDialog(
            onDismissRequest = { showResetWaliDialog = null },
            title = { Text("Reset Kata Sandi Wali") },
            text = {
                Text("Reset kata sandi akun @${wali.username} (${wali.namaTampil}) ke sandi sementara 'password1234'? Akun juga akan dibuka jika terkunci.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetWaliDialog = null
                        laporanViewModel.resetPasswordUser(wali.id) { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Reset Sandi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWaliDialog = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showCreateDialog) {
        val santriList = if (santriListState is SantriListUiState.Success) {
            (santriListState as SantriListUiState.Success).list
        } else emptyList()

        val selectedSantri = santriList.find { it.id == selectedSantriId }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat Kode Undangan Wali") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pilih santri yang akan dihubungkan dengan akun wali baru:", style = MaterialTheme.typography.bodyMedium)

                    ExposedDropdownMenuBox(
                        expanded = santriDropdownExpanded,
                        onExpandedChange = { santriDropdownExpanded = !santriDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSantri?.namaLengkap ?: "Pilih Santri",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = santriDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = santriDropdownExpanded,
                            onDismissRequest = { santriDropdownExpanded = false }
                        ) {
                            santriList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.namaLengkap} (${s.nis})") },
                                    onClick = {
                                        selectedSantriId = s.id
                                        santriDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedSantriId != null) {
                            laporanViewModel.createKodeUndangan(selectedSantriId!!) { msg ->
                                showCreateDialog = false
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Generate Kode")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
