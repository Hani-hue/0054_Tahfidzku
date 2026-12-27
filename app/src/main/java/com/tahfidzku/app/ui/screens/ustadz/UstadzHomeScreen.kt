package com.tahfidzku.app.ui.screens.ustadz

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UstadzHomeScreen(
    santriViewModel: SantriViewModel,
    halaqahViewModel: HalaqahViewModel? = null,
    progressViewModel: ProgressViewModel? = null,
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()
    val searchQuery by santriViewModel.searchQuery.collectAsState()
    val halaqahListState = halaqahViewModel?.listState?.collectAsState()?.value
    val perhatianState = progressViewModel?.perluPerhatianState?.collectAsState()?.value

    var selectedHalaqahId by remember { mutableStateOf<Int?>(null) } // null = Semua Halaqah
    var halaqahDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
        halaqahViewModel?.loadHalaqah()
        progressViewModel?.loadSantriPerluPerhatian()
    }

    val halaqahList = if (halaqahListState is HalaqahListUiState.Success) {
        halaqahListState.list
    } else emptyList()

    val selectedHalaqah = halaqahList.find { it.id == selectedHalaqahId }

    val allSantriList = if (santriListState is SantriListUiState.Success) {
        (santriListState as SantriListUiState.Success).list
    } else emptyList()

    val filteredSantriList = remember(allSantriList, selectedHalaqahId) {
        if (selectedHalaqahId == null) allSantriList
        else allSantriList.filter { it.halaqahId == selectedHalaqahId }
    }

    val allPerhatian = if (perhatianState is PerhatianListUiState.Success) {
        perhatianState.list
    } else emptyList()

    val filteredPerhatian = remember(allPerhatian, selectedHalaqah) {
        if (selectedHalaqah == null) allPerhatian
        else allPerhatian.filter { it.halaqah.equals(selectedHalaqah.nama, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Dashboard Ustadz",
                actions = {
                    IconButton(onClick = { onNavigate(Screen.Profil.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.UstadzHome.route,
                role = "USTADZ",
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header Sambutan Dashboard
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Ahlan wa Sahlan, ${session?.namaTampil ?: "Ustadz"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "Dashboard Pemantauan Hafalan Santri Halaqah",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // 2. Dropdown Pilih Halaqah
            item {
                ExposedDropdownMenuBox(
                    expanded = halaqahDropdownExpanded,
                    onExpandedChange = { halaqahDropdownExpanded = !halaqahDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedHalaqah?.let { "${it.nama} (Target Juz ${it.targetJuz ?: "-"})" }
                            ?: "Semua Halaqah Binaan (${halaqahList.size} Halaqah)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Halaqah") },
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
                        DropdownMenuItem(
                            text = { Text("Semua Halaqah Binaan") },
                            onClick = {
                                selectedHalaqahId = null
                                halaqahDropdownExpanded = false
                            }
                        )
                        halaqahList.forEach { h ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(h.nama, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "Target: Juz ${h.targetJuz ?: "-"} â€¢ ${h.jadwal ?: "-"}",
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
            }

            // 3. Kartu Ringkasan Pemantauan Santri (3 Metrik Utama)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMiniStat(
                        title = "Santri",
                        value = "${filteredSantriList.size}",
                        accentColor = PrimaryGreen,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMiniStat(
                        title = "Target Juz",
                        value = selectedHalaqah?.targetJuz?.ifBlank { "-" } ?: "${halaqahList.size} Hlq",
                        accentColor = AccentGold,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMiniStat(
                        title = "Perhatian",
                        value = "${filteredPerhatian.size}",
                        accentColor = if (filteredPerhatian.isNotEmpty()) StatusError else StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Kartu Peringatan Santri Belum Setor > 7 Hari
            if (filteredPerhatian.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusError.copy(alpha = 0.08f)),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Perlu Perhatian (${filteredPerhatian.size} Santri Belum Setor >7 Hari)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusError
                                )
                            }
                            filteredPerhatian.take(3).forEach { s ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(s.nama, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text(s.hariTanpaSetoran, style = MaterialTheme.typography.labelSmall, color = StatusError)
                                }
                            }
                        }
                    }
                }
            }

            // 5. Pencarian Santri
            item {
                SearchFilterBar(
                    query = searchQuery,
                    onQueryChange = { santriViewModel.onSearchQueryChange(it) },
                    placeholder = "Cari nama atau NIS santri..."
                )
            }

            item {
                Text(
                    text = "Daftar Santri (${filteredSantriList.size} Santri)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // 6. Daftar Kartu Santri
            when (val state = santriListState) {
                is SantriListUiState.Loading -> item { LoadingView() }
                is SantriListUiState.Error -> item {
                    ErrorRetryView(
                        message = state.message,
                        onRetry = { santriViewModel.loadSantri() }
                    )
                }
                is SantriListUiState.Success -> {
                    if (filteredSantriList.isEmpty()) {
                        item { EmptyView("Belum ada santri di halaqah ini.") }
                    } else {
                        items(filteredSantriList) { santri ->
                            UstadzSantriCard(
                                santri = santri,
                                onInputSetoran = {
                                    onNavigate(Screen.InputSetoran.createRoute(santri.id))
                                },
                                onViewPeta = {
                                    onNavigate(Screen.PetaHafalan.createRoute(santri.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardMiniStat(
    title: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun UstadzSantriCard(
    santri: Santri,
    onInputSetoran: () -> Unit,
    onViewPeta: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = santri.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NIS: ${santri.nis} â€¢ Halaqah: ${santri.halaqah?.nama ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onInputSetoran,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Input Setoran", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onViewPeta,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Peta 30 Juz", fontSize = 12.sp)
                }
            }
        }
    }
}
