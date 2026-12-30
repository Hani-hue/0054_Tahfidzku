package com.tahfidzku.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.AuthUiState
import com.tahfidzku.app.ui.viewmodel.AuthViewModel

@Composable
fun GantiPasswordScreen(
    viewModel: AuthViewModel,
    isMandatoryFirstTime: Boolean = false,
    onSuccessChanged: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var passLama by remember { mutableStateOf("") }
    var passBaru by remember { mutableStateOf("") }
    var konfirmasi by remember { mutableStateOf("") }

    val state by viewModel.changePassState.collectAsState()

    LaunchedEffect(state) {
        if (state is AuthUiState.Success) {
            onSuccessChanged()
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isMandatoryFirstTime) "Wajib Ganti Kata Sandi" else "Ganti Kata Sandi",
                canNavigateBack = !isMandatoryFirstTime,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isMandatoryFirstTime) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Akun Anda baru pertama kali login dengan kata sandi sementara. Demi keamanan, Anda diwajibkan mengganti kata sandi baru (minimal 8 karakter) sebelum melanjutkan.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppTextField(
                        value = passLama,
                        onValueChange = { passLama = it },
                        label = "Kata Sandi Lama / Sementara",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    AppTextField(
                        value = passBaru,
                        onValueChange = { passBaru = it },
                        label = "Kata Sandi Baru (min. 8 karakter)",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    AppTextField(
                        value = konfirmasi,
                        onValueChange = { konfirmasi = it },
                        label = "Ulangi Kata Sandi Baru",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (state is AuthUiState.Error) {
                        Text(
                            text = (state as AuthUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.changePassword(passLama, passBaru, konfirmasi) },
                        enabled = state !is AuthUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (state is AuthUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Simpan Kata Sandi", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
