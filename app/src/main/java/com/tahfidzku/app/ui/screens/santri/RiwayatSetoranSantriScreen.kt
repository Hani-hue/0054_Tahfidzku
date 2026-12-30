package com.tahfidzku.app.ui.screens.santri

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.screens.ustadz.SetoranCard
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.SetoranListUiState
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@Composable
fun RiwayatSetoranSantriScreen(
    setoranViewModel: SetoranViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val listState by setoranViewModel.listState.collectAsState()

    LaunchedEffect(session) {
        val sId = session?.santriId ?: 1
        setoranViewModel.loadSetoran(santriId = sId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Riwayat Setoran Saya",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.RiwayatSetoranSantri.route,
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
                is SetoranListUiState.Loading -> LoadingView()
                is SetoranListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = {
                        val sId = session?.santriId ?: 1
                        setoranViewModel.loadSetoran(santriId = sId)
                    }
                )
                is SetoranListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada riwayat setoran tercatat.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { item ->
                                SetoranCard(
                                    setoran = item,
                                    canDelete = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
