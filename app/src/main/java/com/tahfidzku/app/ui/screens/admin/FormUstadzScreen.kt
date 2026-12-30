package com.tahfidzku.app.ui.screens.admin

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
import com.tahfidzku.app.data.model.CreateUstadzRequest
import com.tahfidzku.app.data.model.UpdateUstadzRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.UstadzListUiState
import com.tahfidzku.app.ui.viewmodel.UstadzViewModel

@Composable
fun FormUstadzScreen(
    ustadzId: Int?,
    viewModel: UstadzViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = ustadzId != null
    val ustadzListState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var kontak by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorKontak by remember { mutableStateOf<String?>(null) }
    var errorUsername by remember { mutableStateOf<String?>(null) }
    var errorPassword by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ustadzId, ustadzListState) {
        if (isEdit && ustadzListState is UstadzListUiState.Success) {
            val u = (ustadzListState as UstadzListUiState.Success).list.find { it.id == ustadzId }
            if (u != null) {
                nama = u.namaLengkap
                kontak = u.kontak ?: ""
                username = u.user?.username ?: ""
            }
        }
    }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Ubah Data Ustadz" else "Tambah Ustadz Baru",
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
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama lengkap wajib diisi" else null
                        },
                        label = "Nama Lengkap Ustadz *",
                        error = errorNama
                    )

                    AppTextField(
                        value = kontak,
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit).take(15)
                            kontak = digits
                            errorKontak = when {
                                digits.isBlank() -> "Nomor kontak / WhatsApp wajib diisi *"
                                digits.length < 10 -> "Nomor HP minimal 10 digit angka"
                                else -> null
                            }
                        },
                        label = "Nomor Telepon / WhatsApp *",
                        placeholder = "081234567890",
                        error = errorKontak,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    AppTextField(
                        value = username,
                        onValueChange = { raw ->
                            val clean = raw.replace(" ", "")
                            username = clean
                            errorUsername = when {
                                clean.isBlank() -> "Username / nama akun wajib diisi *"
                                clean.removePrefix("@").length < 4 -> "Username minimal 4 karakter tanpa spasi"
                                else -> null
                            }
                        },
                        label = "Username / Nama Akun Login *",
                        placeholder = "Contoh: ustadz_ahmad",
                        error = errorUsername
                    )

                    if (!isEdit) {
                        AppTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorPassword = when {
                                    it.isBlank() -> "Kata sandi wajib diisi *"
                                    it.length < 8 -> "Kata sandi minimal 8 karakter"
                                    else -> null
                                }
                            },
                            label = "Kata Sandi Akun *",
                            placeholder = "Minimal 8 karakter",
                            error = errorPassword,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }

                    if (formState is FormActionUiState.Error) {
                        Text(
                            text = (formState as FormActionUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            var valid = true
                            if (nama.isBlank()) {
                                errorNama = "Nama lengkap wajib diisi"
                                valid = false
                            }
                            if (kontak.isBlank() || kontak.length < 10) {
                                errorKontak = "Nomor kontak wajib diisi (10-15 digit angka)"
                                valid = false
                            }
                            if (username.isBlank() || username.removePrefix("@").length < 4) {
                                errorUsername = "Username minimal 4 karakter tanpa spasi"
                                valid = false
                            }
                            if (!isEdit && password.length < 8) {
                                errorPassword = "Kata sandi minimal 8 karakter"
                                valid = false
                            }

                            if (!valid) return@Button

                            val cleanUsername = username.trim().removePrefix("@")

                            if (isEdit) {
                                viewModel.updateUstadz(
                                    id = ustadzId!!,
                                    request = UpdateUstadzRequest(
                                        namaLengkap = nama.trim(),
                                        kontak = kontak.trim(),
                                        username = cleanUsername
                                    )
                                )
                            } else {
                                viewModel.createUstadz(
                                    CreateUstadzRequest(
                                        namaLengkap = nama.trim(),
                                        kontak = kontak.trim(),
                                        username = cleanUsername,
                                        password = password.ifBlank { null }
                                    )
                                )
                            }
                        },
                        enabled = formState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (formState is FormActionUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text(if (isEdit) "Simpan Perubahan" else "Tambah Ustadz", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
