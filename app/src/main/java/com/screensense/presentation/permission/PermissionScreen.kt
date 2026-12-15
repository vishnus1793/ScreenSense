package com.screensense.presentation.permission

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.screensense.core.theme.SsColors
import com.screensense.data.settings.SettingsRepository
import com.screensense.data.usage.NotificationAccess
import com.screensense.data.usage.UsageAccessChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PermissionUiState(
    val usageGranted: Boolean = false,
    val notifApplicable: Boolean = false,   // runtime prompt exists on Android 13+
    val notifGranted: Boolean = false,
    val notifAsked: Boolean = false,        // after one request, send user to system settings instead
)

@HiltViewModel
class PermissionViewModel @Inject constructor(
    val access: UsageAccessChecker, val notif: NotificationAccess, private val settings: SettingsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(PermissionUiState())
    val state = _state.asStateFlow()
    fun refresh() { viewModelScope.launch {
        _state.value = PermissionUiState(access.hasAccess(), Build.VERSION.SDK_INT >= 33, notif.enabled(), settings.notifPromptShown())
    } }
    fun onNotificationDialogClosed() { viewModelScope.launch { settings.setNotifPromptShown(); refresh() } }
}

@Composable
fun PermissionScreen(onDone: () -> Unit, vm: PermissionViewModel = hiltViewModel()) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    // Re-check whenever we return from a system Settings screen (or after it was revoked).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.onNotificationDialogClosed() }

    PermissionContent(
        state = state,
        onOpenUsageSettings = { ctx.startActivity(vm.access.settingsIntent()) },
        onNotifications = {
            if (state.notifAsked || Build.VERSION.SDK_INT < 33) ctx.startActivity(vm.notif.settingsIntent())
            else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
        onContinue = onDone,
    )
}

@Composable
fun PermissionContent(
    state: PermissionUiState,
    onOpenUsageSettings: () -> Unit, onNotifications: () -> Unit, onContinue: () -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(24.dp))
        com.screensense.presentation.components.Wordmark()
        Text("Set up permissions", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text("ScreenSense needs one permission to work. You stay in control and can revoke it any time in Android Settings.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        StepCard(
            tag = "usage_card", title = "Usage access", badge = if (state.usageGranted) "Granted" else "Required",
            badgeColor = if (state.usageGranted) SsColors.Secondary else SsColors.Warning,
            why = "Android only shares per-app screen time with apps you allow under Settings > Usage access. " +
                "Without it ScreenSense cannot show any statistics.",
            actionLabel = if (state.usageGranted) null else "Open Usage Access settings", onAction = onOpenUsageSettings, actionTag = "usage_action",
        )
        if (state.notifApplicable) {
            StepCard(
                tag = "notif_card", title = "Notifications", badge = if (state.notifGranted) "Granted" else "Optional",
                badgeColor = if (state.notifGranted) SsColors.Secondary else SsColors.TextSecondary,
                why = "Used only for goal and break reminders you turn on. ScreenSense works without it.",
                actionLabel = if (state.notifGranted) null else if (state.notifAsked) "Open notification settings" else "Allow notifications",
                onAction = onNotifications, actionTag = "notif_action",
            )
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("What ScreenSense reads", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall)
                Text("App names, how long each app was in the foreground, and how often it was opened.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("What it never reads", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall)
                Text("Messages, passwords, screen content, contacts or location. Nothing is sent off your device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Button(onClick = onContinue, enabled = state.usageGranted, modifier = Modifier.fillMaxWidth().testTag("continue")) { Text("Continue") }
        if (!state.usageGranted) Text("Grant usage access to continue.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StepCard(tag: String, title: String, badge: String, badgeColor: Color, why: String,
                     actionLabel: String?, onAction: () -> Unit, actionTag: String) {
    Card(Modifier.fillMaxWidth().testTag(tag), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(badge, color = badgeColor, style = MaterialTheme.typography.labelLarge)
            }
            Text(why, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null) Button(onClick = onAction, modifier = Modifier.testTag(actionTag)) { Text(actionLabel) }
        }
    }
}
