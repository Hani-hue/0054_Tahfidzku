package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.ui.components.AppBottomNavBar
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.LoadingView
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun AdminDashboardScreen(
    santriViewModel: SantriViewModel,
    ustadzViewModel: UstadzViewModel,
    halaqahViewModel: HalaqahViewModel,
    progressViewModel: ProgressViewModel,
    onNavigate: (String) -> Unit
) {
    val santriState by santriViewModel.listState.collectAsState()
    val ustadzState by ustadzViewModel.listState.collectAsState()
    val halaqahState by halaqahViewModel.listState.collectAsState()
    val perhatianState by progressViewModel.perluPerhatianState.collectAsState()

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
        ustadzViewModel.loadUstadz()
        halaqahViewModel.loadHalaqah()
        progressViewModel.loadSantriPerluPerhatian()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Dashboard Pesantren",
                actions = {
                    IconButton(onClick = { onNavigate(Screen.Profil.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.AdminDashboard.route,
                role = "ADMIN",
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Card
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Selamat Datang, Pengelola Tahfidz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite
                    )
                    Text(
                        text = "Pantau dan kelola seluruh perkembangan hafalan santri dengan mudah dan terintegrasi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SurfaceWhite.copy(alpha = 0.85f)
                    )
                }
            }

            // Stat Cards Grid
            Text(
                text = "Ringkasan Data Pesantren",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val totalSantri = if (santriState is SantriListUiState.Success) {
                    (santriState as SantriListUiState.Success).list.size
                } else 0
                StatCard(
                    title = "Santri",
                    count = totalSantri.toString(),
                    icon = Icons.Default.School,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.KelolaSantri.route) }
                )

                val totalUstadz = if (ustadzState is UstadzListUiState.Success) {
                    (ustadzState as UstadzListUiState.Success).list.size
                } else 0
                StatCard(
                    title = "Ustadz",
                    count = totalUstadz.toString(),
                    icon = Icons.Default.People,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.KelolaUstadz.route) }
                )

                val totalHalaqah = if (halaqahState is HalaqahListUiState.Success) {
                    (halaqahState as HalaqahListUiState.Success).list.size
                } else 0
                StatCard(
                    title = "Halaqah",
                    count = totalHalaqah.toString(),
                    icon = Icons.Default.Groups,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.KelolaHalaqah.route) }
                )
            }

            // Santri Perlu Perhatian (FR-25, FR-33)
            val perhatianList = if (perhatianState is PerhatianListUiState.Success) {
                (perhatianState as PerhatianListUiState.Success).list
            } else emptyList()

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Perlu Perhatian (Belum Setor > 7 Hari)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusError
                        )
                        Text(
                            text = "${perhatianList.size} Santri",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusError
                        )
                    }

                    if (perhatianList.isEmpty()) {
                        Text(
                            text = "Alhamdulillah, seluruh santri aktif menyetorkan hafalan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        perhatianList.take(3).forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(s.nama, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(s.halaqah, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    s.hariTanpaSetoran,
                                    color = StatusError,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Quick Menu Actions
            Text(
                text = "Akses Cepat Pengelolaan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionItem(
                    title = "Kode Undangan",
                    icon = Icons.Default.VpnKey,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.KodeUndangan.route) }
                )
                QuickActionItem(
                    title = "Berkas Laporan",
                    icon = Icons.Default.Folder,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.BerkasLaporan.route) }
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    count: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(28.dp))
            Text(count, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun QuickActionItem(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryGreen)
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}
