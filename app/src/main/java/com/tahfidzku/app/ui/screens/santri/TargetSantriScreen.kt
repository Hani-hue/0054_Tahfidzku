package com.tahfidzku.app.ui.screens.santri

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.TargetHafalan
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.TargetListUiState
import com.tahfidzku.app.ui.viewmodel.TargetViewModel

@Composable
fun TargetSantriScreen(
    targetViewModel: TargetViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val listState by targetViewModel.listState.collectAsState()

    LaunchedEffect(session) {
        val sId = session?.santriId
        targetViewModel.loadTarget(tipe = "SANTRI", subjekId = sId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Target Hafalan",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.TargetSantri.route,
                role = "SANTRI",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = listState) {
                is TargetListUiState.Loading -> LoadingView()
                is TargetListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = {
                        val sId = session?.santriId
                        targetViewModel.loadTarget(tipe = "SANTRI", subjekId = sId)
                    }
                )
                is TargetListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada target hafalan yang ditetapkan untuk Anda.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { item ->
                                TargetCard(target = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TargetCard(target: TargetHafalan) {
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
                Column {
                    Text(
                        text = "Target: ${target.target_ayat} Ayat (${target.target_juz} Juz)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Text(
                        text = "Periode: ${target.periode_mulai} s/d ${target.periode_akhir}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = target.status_capaian)
            }

            LinearProgressIndicator(
                progress = { target.persentase_capaian / 100f },
                color = PrimaryGreen,
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tercapai: ${target.capaian_ayat} Ayat", style = MaterialTheme.typography.bodySmall)
                Text("Progress: ${target.persentase_capaian}%", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
