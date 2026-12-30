package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.Halaqah
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun KelolaHalaqahScreen(
    viewModel: HalaqahViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (halaqahId: Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<Halaqah?>(null) }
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
                title = "Kelola Halaqah",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KelolaHalaqah.route,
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Halaqah")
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
                placeholder = "Cari berdasarkan nama halaqah..."
            )

            when (val state = listState) {
                is HalaqahListUiState.Loading -> LoadingView()
                is HalaqahListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadHalaqah() }
                )
                is HalaqahListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView(message = "Tidak ada halaqah yang ditemukan.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { halaqah ->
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
                                                text = halaqah.nama,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Pembimbing: ${halaqah.ustadz?.namaLengkap ?: "Belum Ada"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PrimaryGreen
                                            )
                                            Text(
                                                text = "Jadwal: ${halaqah.jadwal ?: "-"} â€¢ Santri: ${halaqah.santri?.size ?: 0} anak",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row {
                                            IconButton(onClick = { onNavigateToForm(halaqah.id) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                                            }
                                            IconButton(onClick = { showDeleteDialog = halaqah }) {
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

    showDeleteDialog?.let { halaqah ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Halaqah") },
            text = { Text("Yakin ingin menghapus ${halaqah.nama}? Santri di dalamnya akan dilepas dari halaqah ini.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteHalaqah(halaqah.id)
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
