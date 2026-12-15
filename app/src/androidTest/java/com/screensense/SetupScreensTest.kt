package com.screensense

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.screensense.core.theme.ScreenSenseTheme
import com.screensense.presentation.onboarding.OnboardingContent
import com.screensense.presentation.permission.PermissionContent
import com.screensense.presentation.permission.PermissionUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SetupScreensTest {
    @get:Rule val rule = createComposeRule()

    private fun permission(state: PermissionUiState, onUsage: () -> Unit = {}, onNotif: () -> Unit = {}, onContinue: () -> Unit = {}) =
        rule.setContent { ScreenSenseTheme(dark = true) { PermissionContent(state, onUsage, onNotif, onContinue) } }

    @Test fun onboarding_nextThroughPagesThenFinish() {
        var finished = 0
        rule.setContent { ScreenSenseTheme(dark = true) { OnboardingContent { finished++ } } }
        rule.onNodeWithText("Understand your screen time").assertIsDisplayed()
        rule.onNodeWithTag("next").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Private by design").assertIsDisplayed()
        rule.onNodeWithTag("next").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Get started").performClick()
        assertEquals(1, finished)
    }

    @Test fun onboarding_skipFinishes() {
        var finished = 0
        rule.setContent { ScreenSenseTheme(dark = true) { OnboardingContent { finished++ } } }
        rule.onNodeWithTag("skip").performClick()
        assertEquals(1, finished)
    }

    @Test fun permission_continueDisabledUntilUsageGranted() {
        permission(PermissionUiState(usageGranted = false))
        rule.onNodeWithTag("continue").assertIsNotEnabled()
        rule.onNodeWithText("Required").assertIsDisplayed()
    }

    @Test fun permission_continueEnabledWhenGranted() {
        var continued = 0
        permission(PermissionUiState(usageGranted = true), onContinue = { continued++ })
        rule.onNodeWithTag("continue").assertIsEnabled().performClick()
        assertEquals(1, continued)
        rule.onNodeWithTag("usage_action").assertDoesNotExist()
    }

    @Test fun permission_usageButtonOpensSettingsCallback() {
        var opened = 0
        permission(PermissionUiState(), onUsage = { opened++ })
        rule.onNodeWithTag("usage_action").performClick()
        assertEquals(1, opened)
    }

    @Test fun permission_notificationCardHiddenBeforeAndroid13() {
        permission(PermissionUiState(notifApplicable = false))
        rule.onNodeWithTag("notif_card").assertDoesNotExist()
    }

    @Test fun permission_notificationLabelSwitchesToSettingsAfterDenial() {
        permission(PermissionUiState(usageGranted = true, notifApplicable = true, notifAsked = false))
        rule.onNodeWithText("Allow notifications").assertIsDisplayed()
    }

    @Test fun permission_notificationLabelAfterDenial() {
        permission(PermissionUiState(usageGranted = true, notifApplicable = true, notifAsked = true))
        rule.onNodeWithText("Open notification settings").assertIsDisplayed()
    }
}
