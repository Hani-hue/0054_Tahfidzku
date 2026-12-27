package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProgressHalaqahScreen(
    progressViewModel: ProgressViewModel,
    santriViewModel: SantriViewModel,
    halaqahViewModel: HalaqahViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPeta: (santriId: Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    val halaqahListState by halaqahViewModel.listState.collectAsState()
    val halaqahReportState by progressViewModel.halaqahReportState.collectAsState()
    val perhatianState by progressViewModel.perluPerhatianState.collectAsState()

    var selectedHalaqahId by remember { mutableStateOf<Int?>(null) }
    var halaqahDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        halaqahViewModel.loadHalaqah()
        santriViewModel.loadSantri()
        progressViewModel.loadSantriPerluPerhatian()
    }

    LaunchedEffect(halaqahListState) {
        if (halaqahListState is HalaqahListUiState.Success) {
            val list = (halaqahListState as HalaqahListUiState.Success).list
            if (list.isNotEmpty() && selectedHalaqahId == null) {
                selectedHalaqahId = list.first().id
            }
        }
    }

    LaunchedEffect(selectedHalaqahId) {
        selectedHalaqahId?.let { id ->
            progressViewModel.loadHalaqahReport(id)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Rekap Progress Halaqah",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.ProgressHalaqah.route,
                role = "USTADZ",
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Selector Halaqah (Dropdown)
            if (halaqahListState is HalaqahListUiState.Success) {
                val halaqahs = (halaqahListState as HalaqahListUiState.Success).list
                if (halaqahs.isNotEmpty()) {
                    val currentHalaqah = halaqahs.find { it.id == selectedHalaqahId } ?: halaqahs.first()
                    item {
                        ExposedDropdownMenuBox(
                            expanded = halaqahDropdownExpanded,
                            onExpandedChange = { halaqahDropdownExpanded = !halaqahDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = "${currentHalaqah.nama} (Target Juz ${currentHalaqah.targetJuz ?: "-"})",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Halaqah") },
                                leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, tint = PrimaryGreen) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahDropdownExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = halaqahDropdownExpanded,
                                onDismissRequest = { halaqahDropdownExpanded = false }
                            ) {
                                halaqahs.forEach { h ->
                                    DropdownMenuItem(
                                        text = { Text("${h.nama} (Target Juz ${h.targetJuz ?: "-"})") },
                                        onClick = {
                                            selectedHalaqahId = h.id
                                            halaqahDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Alert Santri Perlu Perhatian (> 7 Hari Belum Setor)
            val perhatianList = if (perhatianState is PerhatianListUiState.Success) {
                (perhatianState as PerhatianListUiState.Success).list
            } else emptyList()

            if (perhatianList.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = StatusError,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Perhatian: ${perhatianList.size} Santri Belum Setor > 7 Hari",
                                    fontWeight = FontWeight.Bold,
                                    color = StatusError,
                                    fontSize = 13.sp
                                )
                            }
                            perhatianList.forEach { p ->
                                Text(
                                    text = "â€¢ ${p.nama} (${p.hariTanpaSetoran})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusError
                                )
                            }
                        }
                    }
                }
            }

            // 3. Rekap Progress Halaqah Content
            when (val state = halaqahReportState) {
                is HalaqahReportUiState.Loading -> {
                    item {
                        LoadingView(modifier = Modifier.height(200.dp))
                    }
                }
                is HalaqahReportUiState.Error -> {
                    item {
                        ErrorRetryView(
                            message = state.message,
                            onRetry = { selectedHalaqahId?.let { progressViewModel.loadHalaqahReport(it) } }
                        )
                    }
                }
                is HalaqahReportUiState.Success -> {
                    val report = state.report
                    val header = report.halaqah
                    val agregat = report.agregat

                    // --- Kartu Indikator Agregat ---
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = MaterialTheme.shapes.large,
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = header.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryGreen
                                        )
                                    }
                                    if (!header.targetDeadline.isNullOrBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Tenggat: ${header.targetDeadline}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Target Hafalan: Juz ${header.targetJuz}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                HorizontalDivider()

                                // Rata-rata Agregat Capaian Seluruh Anggota
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Rata-Rata Capaian Halaqah",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${agregat.rataRataPersen}% Tuntas",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryGreen
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { agregat.rataRataPersen / 100f },
                                        color = PrimaryGreen,
                                        trackColor = MaterialTheme.colorScheme.background,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                    )
                                }

                                // 3 Kotak Indikator Ringkas
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Anggota", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${header.totalSantri}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Khatam Target", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
                                            Text("${agregat.santriKhatamSemua}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryGreen)
                                        }
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Perlu Pendampingan", style = MaterialTheme.typography.labelSmall, color = StatusError)
                                            Text("${agregat.santriPerluPendampingan}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StatusError)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- Progress Bar Per Juz Target ---
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Capaian Per Juz Target Halaqah",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                report.progressPerJuz.forEach { pJuz ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Juz ${pJuz.juz}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${pJuz.persenLulus}% Santri Khatam (${pJuz.santriSelesai}/${header.totalSantri})",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (pJuz.persenLulus >= 70) PrimaryGreen else if (pJuz.persenLulus >= 40) Color(0xFFF59E0B) else StatusError
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { pJuz.persenLulus / 100f },
                                            color = if (pJuz.persenLulus >= 70) PrimaryGreen else if (pJuz.persenLulus >= 40) Color(0xFFF59E0B) else StatusError,
                                            trackColor = MaterialTheme.colorScheme.background,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "â€¢ ${pJuz.santriSelesai} Khatam  â€¢ ${pJuz.santriProses} Proses  â€¢ ${pJuz.santriBelum} Belum Mulai",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- Tabel / Kartu Santri Halaqah ---
                    item {
                        Text(
                            text = "Rincian Capaian Santri Halaqah (${report.santri.size} Santri)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (report.santri.isEmpty()) {
                        item {
                            EmptyView("Belum ada santri terdaftar di halaqah ini.")
                        }
                    } else {
                        items(report.santri) { s ->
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.nama,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "NIS: ${s.nis}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (s.butuhPendampingan) {
                                            AssistChip(
                                                onClick = {},
                                                label = { Text("Butuh Pendampingan", fontSize = 11.sp, color = StatusError) },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.Warning,
                                                        contentDescription = null,
                                                        tint = StatusError,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFFEE2E2))
                                            )
                                        } else if (s.juzSelesaiCount == s.totalTargetJuz) {
                                            AssistChip(
                                                onClick = {},
                                                label = { Text("Khatam Target", fontSize = 11.sp, color = PrimaryGreen) },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = PrimaryGreen,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFDCFCE7))
                                            )
                                        }
                                    }

                                    // Capaian Juz Target
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Target Selesai: ${s.juzSelesaiCount}/${s.totalTargetJuz} Juz",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${s.persenKeseluruhan}% Capaian",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (s.persenKeseluruhan >= 70) PrimaryGreen else if (s.persenKeseluruhan >= 40) Color(0xFFF59E0B) else StatusError
                                        )
                                    }

                                    // Status per Juz Target Chips
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        s.statusPerJuz.forEach { j ->
                                            val badgeBg = when (j.status) {
                                                "KHATAM" -> Color(0xFFDCFCE7)
                                                "SEDANG" -> Color(0xFFFEF3C7)
                                                else -> MaterialTheme.colorScheme.background
                                            }
                                            val badgeTextColor = when (j.status) {
                                                "KHATAM" -> PrimaryGreen
                                                "SEDANG" -> Color(0xFFD97706)
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                            Surface(
                                                color = badgeBg,
                                                shape = MaterialTheme.shapes.extraSmall
                                            ) {
                                                Text(
                                                    text = "J${j.juz}: ${if (j.status == "KHATAM") "LULUS" else "${j.persen}%"}",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = badgeTextColor
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider()

                                    // Tombol Peta 30 Juz Santri
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = { onNavigateToPeta(s.santriId) }
                                        ) {
                                            Icon(
                                                Icons.Default.AutoStories,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = PrimaryGreen
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Lihat Peta 30 Juz",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
