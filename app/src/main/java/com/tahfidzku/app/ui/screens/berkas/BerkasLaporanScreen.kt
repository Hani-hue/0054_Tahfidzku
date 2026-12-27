package com.tahfidzku.app.ui.screens.berkas

import androidx.compose.foundation.background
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
import com.tahfidzku.app.data.local.LocalReportFile
import com.tahfidzku.app.ui.components.AppBottomNavBar
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.EmptyView
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.BerkasViewModel
import com.tahfidzku.app.ui.viewmodel.ExportActionState
import com.tahfidzku.app.ui.viewmodel.LaporanListUiState
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel

@Composable
fun BerkasLaporanScreen(
    viewModel: BerkasViewModel,
    authViewModel: AuthViewModel? = null,
    laporanViewModel: LaporanViewModel? = null,
    onNavigateBack: () -> Unit,
    onNavigate: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val files by viewModel.filesList.collectAsState()
    val message by viewModel.message.collectAsState()
    val session by authViewModel?.userSession?.collectAsState() ?: remember { mutableStateOf(null) }
    val exportState by laporanViewModel?.exportState?.collectAsState() ?: remember { mutableStateOf(ExportActionState.Idle) }
    val laporanListState by laporanViewModel?.listState?.collectAsState() ?: remember { mutableStateOf(LaporanListUiState.Loading) }

    var showDeleteDialog by remember { mutableStateOf<LocalReportFile?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val userRole = session?.role?.uppercase() ?: "ADMIN"
    val isSantri = userRole == "SANTRI"
    val isWali = userRole == "WALI"
    val ownerKey = session?.let { "${it.role.lowercase()}_${it.userId}" } ?: "default"

    LaunchedEffect(ownerKey) {
        viewModel.setActiveOwner(ownerKey)
        laporanViewModel?.setActiveOwner(ownerKey)
        if (isSantri && laporanViewModel != null) {
            val sId = session?.santriId
            laporanViewModel.loadLaporan(santriId = sId)
        } else if (isWali && laporanViewModel != null) {
            laporanViewModel.loadLaporan()
        }
    }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message!!)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(exportState) {
        if (exportState is ExportActionState.Success) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Success).message)
            viewModel.loadFiles() // Refresh list setelah ekspor baru
            laporanViewModel?.resetExportState()
        } else if (exportState is ExportActionState.Error) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Error).message)
            laporanViewModel?.resetExportState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Berkas Laporan Lokal",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            if (onNavigate != null) {
                AppBottomNavBar(
                    currentRoute = Screen.BerkasLaporan.route,
                    role = userRole,
                    onNavigate = onNavigate
                )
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
            Text(
                text = "Penyimpanan Berkas Rapor & Rekap (FR-40)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Seluruh rapor PDF dan rekap CSV tersimpan di memori perangkat ini dan dapat dibuka atau dibagikan langsung.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Tombol Ekspor Rapor PDF Anak (untuk Wali Santri - mendukung Multi-Anak)
            if (isWali && laporanViewModel != null) {
                val daftarAnak = if (laporanListState is LaporanListUiState.Success) {
                    (laporanListState as LaporanListUiState.Success).list
                } else emptyList()

                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ekspor Rapor PDF Anak",
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Text(
                            text = "Unduh dokumen resmi rapor capaian hafalan anak Anda ke penyimpanan lokal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (daftarAnak.isEmpty()) {
                            OutlinedButton(
                                onClick = { laporanViewModel.loadLaporan() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Muat Data Anak", fontSize = 12.sp)
                            }
                        } else {
                            daftarAnak.forEach { anak ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(anak.nama, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("${anak.totalAyatZiyadah} Ayat â€¢ Nilai ${anak.rataRataNilai}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Button(
                                        onClick = { laporanViewModel.exportRaporPdf(anak) },
                                        enabled = exportState !is ExportActionState.Loading,
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Unduh PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tombol Ekspor Rapor Mandiri (untuk Santri)
            if (isSantri && laporanViewModel != null) {
                val dataSantri = if (laporanListState is LaporanListUiState.Success) {
                    (laporanListState as LaporanListUiState.Success).list.firstOrNull()
                } else null

                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ekspor Rapor Anda Sekarang",
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Text(
                            text = "Cetak dokumen resmi rapor capaian hafalan dan riwayat setoran Anda ke format PDF.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (dataSantri != null) {
                                        laporanViewModel.exportRaporPdf(dataSantri)
                                    } else {
                                        val sId = session?.santriId
                                        laporanViewModel.loadLaporan(santriId = sId)
                                    }
                                },
                                enabled = exportState !is ExportActionState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ekspor Rapor PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (dataSantri != null) {
                                        laporanViewModel.exportSetoranCsv(dataSantri)
                                    }
                                },
                                enabled = dataSantri != null && exportState !is ExportActionState.Loading,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Rekap CSV", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
                            }
                        }
                    }
                }
            }

            if (files.isEmpty()) {
                EmptyView("Belum ada berkas PDF/CSV yang diekspor.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(files) { fileItem ->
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
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (fileItem.isPdf) Icons.Default.Description else Icons.Default.TableChart,
                                        contentDescription = null,
                                        tint = if (fileItem.isPdf) StatusError else PrimaryGreen,
                                        modifier = Modifier.size(36.dp)
                                    )

                                    Column {
                                        Text(
                                            text = fileItem.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${fileItem.sizeFormatted} \u2022 ${fileItem.dateFormatted}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row {
                                    // Buka Berkas
                                    IconButton(onClick = { viewModel.openFile(context, fileItem.path) }) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Buka", tint = PrimaryGreen)
                                    }

                                    // Bagikan Berkas (Android Share Sheet)
                                    IconButton(onClick = { viewModel.shareFile(context, fileItem.path) }) {
                                        Icon(Icons.Default.Share, contentDescription = "Bagikan", tint = PrimaryGreen)
                                    }

                                    // Hapus Berkas
                                    IconButton(onClick = { showDeleteDialog = fileItem }) {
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

    showDeleteDialog?.let { f ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Berkas") },
            text = { Text("Yakin ingin menghapus ${f.name} dari memori lokal?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFile(f.path)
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
