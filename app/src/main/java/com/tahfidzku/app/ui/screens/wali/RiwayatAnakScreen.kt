package com.tahfidzku.app.ui.screens.wali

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
import com.tahfidzku.app.ui.viewmodel.SetoranListUiState
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@Composable
fun RiwayatAnakScreen(
    setoranViewModel: SetoranViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by setoranViewModel.listState.collectAsState()

    LaunchedEffect(Unit) {
        setoranViewModel.loadSetoran()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Riwayat Setoran Anak",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.RiwayatAnak.route,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = listState) {
                is SetoranListUiState.Loading -> LoadingView()
                is SetoranListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { setoranViewModel.loadSetoran() }
                )
                is SetoranListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada riwayat setoran anak.")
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
