package com.tahfidzku.app.ui.screens.wali

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel
import com.tahfidzku.app.ui.viewmodel.SantriViewModel

@Composable
fun TambahAnakScreen(
    laporanViewModel: LaporanViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit
) {
    var kodeUndangan by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Tautkan Santri Baru",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tautkan Anak Lain ke Akun Anda",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Masukkan kode undangan santri (diperoleh dari admin pesantren) untuk menautkan saudara kandung ke dalam akun ini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppTextField(
                        value = kodeUndangan,
                        onValueChange = {
                            kodeUndangan = it.uppercase()
                            errorMessage = null
                        },
                        label = "Kode Undangan (cth: WALI-002B3C)"
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage!!,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            if (kodeUndangan.isBlank()) {
                                errorMessage = "Kode undangan tidak boleh kosong"
                                return@Button
                            }
                            isLoading = true
                            laporanViewModel.tambahAnakWali(kodeUndangan.trim()) { success, msg ->
                                isLoading = false
                                if (success) {
                                    santriViewModel.loadSantri()
                                    onNavigateBack()
                                } else {
                                    errorMessage = msg
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Tautkan Santri", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
