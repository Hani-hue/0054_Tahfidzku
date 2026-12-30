package com.tahfidzku.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tahfidzku.app.ui.screens.admin.*
import com.tahfidzku.app.ui.screens.auth.*
import com.tahfidzku.app.ui.screens.berkas.BerkasLaporanScreen
import com.tahfidzku.app.ui.screens.santri.*
import com.tahfidzku.app.ui.screens.ustadz.*
import com.tahfidzku.app.ui.screens.wali.*
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun TahfidzkuNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val santriViewModel: SantriViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val ustadzViewModel: UstadzViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val halaqahViewModel: HalaqahViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val setoranViewModel: SetoranViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val kehadiranViewModel: KehadiranViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val targetViewModel: TargetViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val progressViewModel: ProgressViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val laporanViewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val berkasViewModel: BerkasViewModel = viewModel(factory = PenyediaViewModel.Factory)

    // Isolasi folder berkas lokal per akun pengguna (Admin / Ustadz / Santri / Wali tidak saling bercampur)
    val currentSession by authViewModel.userSession.collectAsState()
    LaunchedEffect(currentSession) {
        val ownerKey = currentSession?.let { "${it.role.lowercase()}_${it.userId}" } ?: "default"
        berkasViewModel.setActiveOwner(ownerKey)
        laporanViewModel.setActiveOwner(ownerKey)
    }

    // Routing berbasis role di sisi Android (RBAC UI):
    // Nilai `role` berasal dari respons login backend dan disimpan di TokenDataStore (UserSession).
    fun navigateByRole(role: String) {
        val destination = when (role.uppercase()) {
            "ADMIN" -> Screen.AdminDashboard.route
            "USTADZ" -> Screen.UstadzHome.route
            "SANTRI" -> Screen.SantriHome.route
            "WALI" -> Screen.WaliHome.route
            else -> Screen.Login.route
        }
        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // --- AUTH & PROFIL ---
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = { role -> navigateByRole(role) },
                onNavigateToChangePassword = {
                    navController.navigate(Screen.GantiPassword.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { role, wajibGantiSandi ->
                    if (wajibGantiSandi) {
                        navController.navigate(Screen.GantiPassword.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navigateByRole(role)
                    }
                },
                onNavigateToRegisterWali = {
                    navController.navigate(Screen.RegisterWali.route)
                }
            )
        }

        composable(Screen.RegisterWali.route) {
            RegisterWaliScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = { role -> navigateByRole(role) }
            )
        }

        composable(Screen.GantiPassword.route) {
            GantiPasswordScreen(
                viewModel = authViewModel,
                isMandatoryFirstTime = false,
                onSuccessChanged = {
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profil.route) {
            ProfilScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToChangePassword = { navController.navigate(Screen.GantiPassword.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // --- ADMIN ---
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                santriViewModel = santriViewModel,
                ustadzViewModel = ustadzViewModel,
                halaqahViewModel = halaqahViewModel,
                progressViewModel = progressViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.KelolaSantri.route) {
            KelolaSantriScreen(
                viewModel = santriViewModel,
                onResetSandi = { userId, onDone ->
                    laporanViewModel.resetPasswordUser(userId, onDone)
                },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { santriId ->
                    navController.navigate(Screen.FormSantri.createRoute(santriId))
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.FormSantri.route,
            arguments = listOf(navArgument("santriId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val santriId = backStackEntry.arguments?.getString("santriId")?.toIntOrNull()
            FormSantriScreen(
                santriId = santriId,
                santriViewModel = santriViewModel,
                halaqahViewModel = halaqahViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.KelolaUstadz.route) {
            KelolaUstadzScreen(
                viewModel = ustadzViewModel,
                onResetSandi = { userId, onDone ->
                    laporanViewModel.resetPasswordUser(userId, onDone)
                },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { ustadzId ->
                    navController.navigate(Screen.FormUstadz.createRoute(ustadzId))
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.FormUstadz.route,
            arguments = listOf(navArgument("ustadzId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val ustadzId = backStackEntry.arguments?.getString("ustadzId")?.toIntOrNull()
            FormUstadzScreen(
                ustadzId = ustadzId,
                viewModel = ustadzViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.KelolaHalaqah.route) {
            KelolaHalaqahScreen(
                viewModel = halaqahViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { halaqahId ->
                    navController.navigate(Screen.FormHalaqah.createRoute(halaqahId))
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.FormHalaqah.route,
            arguments = listOf(navArgument("halaqahId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val halaqahId = backStackEntry.arguments?.getString("halaqahId")?.toIntOrNull()
            FormHalaqahScreen(
                halaqahId = halaqahId,
                halaqahViewModel = halaqahViewModel,
                ustadzViewModel = ustadzViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.KodeUndangan.route) {
            KodeUndanganScreen(
                laporanViewModel = laporanViewModel,
                santriViewModel = santriViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminLaporan.route) {
            AdminLaporanScreen(
                viewModel = laporanViewModel,
                halaqahViewModel = halaqahViewModel,
                progressViewModel = progressViewModel,
                kehadiranViewModel = kehadiranViewModel,
                santriViewModel = santriViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToBerkas = { navController.navigate(Screen.BerkasLaporan.route) },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // --- USTADZ ---
        composable(Screen.UstadzHome.route) {
            UstadzHomeScreen(
                santriViewModel = santriViewModel,
                halaqahViewModel = halaqahViewModel,
                progressViewModel = progressViewModel,
                authViewModel = authViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.InputSetoran.route,
            arguments = listOf(navArgument("santriId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val santriId = backStackEntry.arguments?.getString("santriId")?.toIntOrNull()
            InputSetoranScreen(
                initialSantriId = santriId,
                setoranViewModel = setoranViewModel,
                santriViewModel = santriViewModel,
                halaqahViewModel = halaqahViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RiwayatSetoran.route) {
            RiwayatSetoranScreen(
                viewModel = setoranViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.KehadiranHalaqah.route) {
            KehadiranHalaqahScreen(
                kehadiranViewModel = kehadiranViewModel,
                santriViewModel = santriViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.ProgressHalaqah.route) {
            ProgressHalaqahScreen(
                progressViewModel = progressViewModel,
                santriViewModel = santriViewModel,
                halaqahViewModel = halaqahViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPeta = { santriId ->
                    navController.navigate(Screen.PetaHafalan.createRoute(santriId))
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // --- SANTRI ---
        composable(Screen.SantriHome.route) {
            SantriHomeScreen(
                progressViewModel = progressViewModel,
                authViewModel = authViewModel,
                laporanViewModel = laporanViewModel,
                santriViewModel = santriViewModel,
                kehadiranViewModel = kehadiranViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.PetaHafalan.route,
            arguments = listOf(navArgument("santriId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val santriId = backStackEntry.arguments?.getString("santriId")?.toIntOrNull()
            PetaHafalanScreen(
                santriIdParam = santriId,
                progressViewModel = progressViewModel,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.RiwayatSetoranSantri.route) {
            RiwayatSetoranSantriScreen(
                setoranViewModel = setoranViewModel,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.TargetSantri.route) {
            TargetSantriScreen(
                targetViewModel = targetViewModel,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // --- WALI ---
        composable(Screen.WaliHome.route) {
            WaliHomeScreen(
                santriViewModel = santriViewModel,
                authViewModel = authViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.RiwayatAnak.route) {
            RiwayatAnakScreen(
                setoranViewModel = setoranViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.TambahAnak.route) {
            TambahAnakScreen(
                laporanViewModel = laporanViewModel,
                santriViewModel = santriViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- BERKAS LOKAL ---
        composable(Screen.BerkasLaporan.route) {
            BerkasLaporanScreen(
                viewModel = berkasViewModel,
                authViewModel = authViewModel,
                laporanViewModel = laporanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
    }
}
