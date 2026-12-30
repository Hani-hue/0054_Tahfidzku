package com.tahfidzku.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.SurfaceWhite

data class NavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun AppBottomNavBar(
    currentRoute: String?,
    role: String,
    onNavigate: (String) -> Unit
) {
    val items = when (role.uppercase()) {
        "ADMIN" -> listOf(
            NavItem("Dashboard", Screen.AdminDashboard.route, Icons.Default.Dashboard),
            NavItem("Santri", Screen.KelolaSantri.route, Icons.Default.School),
            NavItem("Ustadz", Screen.KelolaUstadz.route, Icons.Default.People),
            NavItem("Halaqah", Screen.KelolaHalaqah.route, Icons.Default.Groups),
            NavItem("Laporan", Screen.AdminLaporan.route, Icons.Default.Assessment)
        )
        "USTADZ" -> listOf(
            NavItem("Beranda", Screen.UstadzHome.route, Icons.Default.Home),
            NavItem("Setoran", Screen.InputSetoran.route, Icons.Default.MenuBook),
            NavItem("Riwayat", Screen.RiwayatSetoran.route, Icons.Default.History),
            NavItem("Kehadiran", Screen.KehadiranHalaqah.route, Icons.Default.HowToReg),
            NavItem("Progress", Screen.ProgressHalaqah.route, Icons.Default.ShowChart)
        )
        "SANTRI" -> listOf(
            NavItem("Beranda", Screen.SantriHome.route, Icons.Default.Home),
            NavItem("Peta 30 Juz", Screen.PetaHafalan.route, Icons.Default.AutoStories),
            NavItem("Riwayat", Screen.RiwayatSetoranSantri.route, Icons.Default.History),
            NavItem("Target", Screen.TargetSantri.route, Icons.Default.Flag),
            NavItem("Berkas", Screen.BerkasLaporan.route, Icons.Default.Folder)
        )
        "WALI" -> listOf(
            NavItem("Anak", Screen.WaliHome.route, Icons.Default.FamilyRestroom),
            NavItem("Riwayat", Screen.RiwayatAnak.route, Icons.Default.History),
            NavItem("Berkas", Screen.BerkasLaporan.route, Icons.Default.Folder)
        )
        else -> emptyList()
    }

    if (items.isNotEmpty()) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                    icon = { Icon(item.icon, contentDescription = item.title) },
                    label = { Text(item.title) },
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            onNavigate(item.route)
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    )
                )
            }
        }
    }
}
