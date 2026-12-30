package com.tahfidzku.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun RegisterWaliScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (role: String) -> Unit
) {
    var kodeUndangan by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var kontak by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val registerState by viewModel.registerState.collectAsState()

    LaunchedEffect(registerState) {
        if (registerState is AuthUiState.Success) {
            val user = (registerState as AuthUiState.Success).user
            onRegisterSuccess(user.role)
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Daftar Akun Wali Santri",
                canNavigateBack = true,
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
            Text(
                text = "Pendaftaran Wali dengan Kode Undangan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kode undangan didapatkan dari pihak pengurus pesantren/Admin untuk menautkan akun dengan santri.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                    var errKode by remember { mutableStateOf<String?>(null) }
                    var errNama by remember { mutableStateOf<String?>(null) }
                    var errKontak by remember { mutableStateOf<String?>(null) }
                    var errUsername by remember { mutableStateOf<String?>(null) }
                    var errPassword by remember { mutableStateOf<String?>(null) }

                    AppTextField(
                        value = kodeUndangan,
                        onValueChange = {
                            kodeUndangan = it.uppercase().replace(" ", "")
                            errKode = if (kodeUndangan.isBlank()) "Kode undangan wajib diisi" else null
                        },
                        label = "Kode Undangan (cth: WALI-RZK2026)",
                        error = errKode
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errNama = if (it.isBlank()) "Nama lengkap wajib diisi" else null
                        },
                        label = "Nama Lengkap Wali",
                        error = errNama
                    )

                    AppTextField(
                        value = kontak,
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit).take(15)
                            kontak = digits
                            errKontak = when {
                                digits.isBlank() -> "Nomor WhatsApp wajib diisi"
                                digits.length < 10 -> "Nomor HP minimal 10 digit angka"
                                else -> null
                            }
                        },
                        label = "Nomor WhatsApp / Kontak",
                        error = errKontak,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    AppTextField(
                        value = username,
                        onValueChange = { raw ->
                            val clean = raw.replace(" ", "")
                            username = clean
                            errUsername = when {
                                clean.isBlank() -> "Username wajib diisi"
                                clean.length < 4 -> "Username minimal 4 karakter tanpa spasi"
                                else -> null
                            }
                        },
                        label = "Username Pilihan",
                        error = errUsername
                    )

                    AppTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errPassword = if (it.length < 8) "Kata sandi minimal 8 karakter" else null
                        },
                        label = "Kata Sandi (min. 8 karakter)",
                        error = errPassword,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (registerState is AuthUiState.Error) {
                        Text(
                            text = (registerState as AuthUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            var valid = true
                            if (kodeUndangan.isBlank()) { errKode = "Kode undangan wajib diisi"; valid = false }
                            if (nama.isBlank()) { errNama = "Nama lengkap wajib diisi"; valid = false }
                            if (kontak.length < 10) { errKontak = "Nomor HP minimal 10 digit angka"; valid = false }
                            if (username.length < 4) { errUsername = "Username minimal 4 karakter tanpa spasi"; valid = false }
                            if (password.length < 8) { errPassword = "Kata sandi minimal 8 karakter"; valid = false }
                            if (valid) {
                                viewModel.registerWali(kodeUndangan, nama.trim(), kontak.trim(), username.trim(), password)
                            }
                        },
                        enabled = registerState !is AuthUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (registerState is AuthUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Daftar & Hubungkan Santri", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
