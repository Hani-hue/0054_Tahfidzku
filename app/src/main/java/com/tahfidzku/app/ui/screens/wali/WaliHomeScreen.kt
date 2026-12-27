package com.tahfidzku.app.ui.screens.wali

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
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
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel

@Composable
fun WaliHomeScreen(
    santriViewModel: SantriViewModel,
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Beranda Wali Santri",
                actions = {
                    IconButton(onClick = { onNavigate(Screen.Profil.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.WaliHome.route,
                role = "WALI",
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                        text = "Selamat Datang, ${session?.namaTampil ?: "Wali Santri"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite
                    )
                    Text(
                        text = "Pantau perkembangan hafalan Al-Qur'an putra/putri Anda secara langsung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Santri yang Ditautkan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = { onNavigate(Screen.TambahAnak.route) }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryGreen)
                    Spacer(Modifier.width(4.dp))
                    Text("Tautkan Anak Lain", color = PrimaryGreen, fontSize = 12.sp)
                }
            }

            when (val state = santriListState) {
                is SantriListUiState.Loading -> LoadingView()
                is SantriListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { santriViewModel.loadSantri() }
                )
                is SantriListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada santri tertaut ke akun wali ini.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { santri ->
                                WaliChildCard(
                                    santri = santri,
                                    onViewPeta = { onNavigate(Screen.PetaHafalan.createRoute(santri.id)) },
                                    onViewRiwayat = { onNavigate(Screen.RiwayatAnak.route) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WaliChildCard(
    santri: Santri,
    onViewPeta: () -> Unit,
    onViewRiwayat: () -> Unit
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
                Column {
                    Text(santri.namaLengkap, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("NIS: ${santri.nis} â€¢ Halaqah: ${santri.halaqah?.nama ?: "-"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onViewPeta,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Peta 30 Juz", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onViewRiwayat,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Text("Riwayat Setoran", fontSize = 12.sp)
                }
            }
        }
    }
}
