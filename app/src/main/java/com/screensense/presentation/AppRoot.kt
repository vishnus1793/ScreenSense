package com.screensense.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.screensense.data.settings.SettingsRepository
import com.screensense.data.usage.UsageAccessChecker
import com.screensense.presentation.calibration.CalibrationScreen
import com.screensense.presentation.types.UsageTypesScreen
import com.screensense.presentation.export.ExportCenterScreen
import com.screensense.presentation.export.ExportHistoryScreen
import com.screensense.presentation.home.HomeScreen
import com.screensense.presentation.onboarding.OnboardingScreen
import com.screensense.presentation.permission.PermissionScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(settings: SettingsRepository, val access: UsageAccessChecker) : ViewModel() {
    val onboardingDone: StateFlow<Boolean?> =
        settings.onboardingDone.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

object Routes { const val ONBOARDING = "onboarding"; const val PERMISSION = "permission"; const val HOME = "home"
    const val EXPORT = "export"; const val EXPORT_HISTORY = "export_history"; const val CALIBRATION = "calibration"; const val TYPES = "types" }

@Composable
fun AppRoot(vm: RootViewModel = hiltViewModel()) {
    val done by vm.onboardingDone.collectAsState()
    val d = done
    if (d == null) { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)); return }
    val start = remember {
        when { !d -> Routes.ONBOARDING; !vm.access.hasAccess() -> Routes.PERMISSION; else -> Routes.HOME }
    }
    val nav = rememberNavController()
    NavHost(nav, startDestination = start) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinished = {
                nav.navigate(Routes.PERMISSION) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Routes.PERMISSION) {
            PermissionScreen(onDone = {
                // Clear the whole stack so Home is never duplicated after a mid-session revoke.
                nav.navigate(Routes.HOME) { popUpTo(nav.graph.findStartDestination().id) { inclusive = true }; launchSingleTop = true }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(onNeedPermission = { nav.navigate(Routes.PERMISSION) { launchSingleTop = true } },
                onOpenExport = { nav.navigate(Routes.EXPORT) }, onOpenCalibration = { nav.navigate(Routes.CALIBRATION) }, onOpenTypes = { nav.navigate(Routes.TYPES) })
        }
        composable(Routes.EXPORT) {
            ExportCenterScreen(onBack = { nav.popBackStack() }, onHistory = { nav.navigate(Routes.EXPORT_HISTORY) })
        }
        composable(Routes.TYPES) { UsageTypesScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.CALIBRATION) { CalibrationScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.EXPORT_HISTORY) { ExportHistoryScreen(onBack = { nav.popBackStack() }) }
    }
}
