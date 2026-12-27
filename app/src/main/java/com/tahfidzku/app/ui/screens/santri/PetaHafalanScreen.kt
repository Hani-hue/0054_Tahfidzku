package com.tahfidzku.app.ui.screens.santri

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.JuzStatus
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.ProgressUiState
import com.tahfidzku.app.ui.viewmodel.ProgressViewModel

@Composable
fun PetaHafalanScreen(
    santriIdParam: Int?,
    progressViewModel: ProgressViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val progressState by progressViewModel.progressState.collectAsState()

    var selectedJuzDetail by remember { mutableStateOf<JuzStatus?>(null) }

    LaunchedEffect(santriIdParam, session) {
        val targetId = santriIdParam ?: (session?.santriId ?: 1)
        progressViewModel.loadSantriProgress(targetId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Peta Hafalan 30 Juz",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            val userRole = session?.role ?: "SANTRI"
            AppBottomNavBar(
                currentRoute = Screen.PetaHafalan.route,
                role = userRole,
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Legend
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = StatusSuccess, label = "Sudah Hafal")
                    LegendItem(color = Color(0xFFF59E0B), label = "Sedang Dihafal")
                    LegendItem(color = Color(0xFFCBD5E1), label = "Belum Dihafal")
                }
            }

            when (val state = progressState) {
                is ProgressUiState.Loading -> LoadingView()
                is ProgressUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = {
                        val targetId = santriIdParam ?: (session?.santriId ?: 1)
                        progressViewModel.loadSantriProgress(targetId)
                    }
                )
                is ProgressUiState.Success -> {
                    Text(
                        text = "Santri: ${state.data.santri.nama} (${state.data.santri.halaqah})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.data.peta30Juz) { juzItem ->
                            JuzGridItem(
                                juz = juzItem,
                                onClick = { selectedJuzDetail = juzItem }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedJuzDetail?.let { j ->
        AlertDialog(
            onDismissRequest = { selectedJuzDetail = null },
            title = { Text("Detail Juz ${j.juz}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status: ${j.status}", fontWeight = FontWeight.Bold)
                    Text("Ayat Terhafal: ${j.ayatTerhafal} dari ${j.totalAyat} ayat")
                    val persen = if (j.totalAyat > 0) (j.ayatTerhafal * 100) / j.totalAyat else 0
                    LinearProgressIndicator(
                        progress = { persen / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = PrimaryGreen
                    )
                    Text("Persentase: $persen%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedJuzDetail = null }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
fun JuzGridItem(
    juz: JuzStatus,
    onClick: () -> Unit
) {
    val (bgColor, textColor) = when (juz.status) {
        "SUDAH" -> Pair(StatusSuccess, SurfaceWhite)
        "SEDANG" -> Pair(Color(0xFFF59E0B), SurfaceWhite)
        else -> Pair(Color(0xFFE2E8F0), MaterialTheme.colorScheme.onSurface)
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${juz.juz}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = textColor
            )
            Text(
                text = "Juz",
                fontSize = 10.sp,
                color = textColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
