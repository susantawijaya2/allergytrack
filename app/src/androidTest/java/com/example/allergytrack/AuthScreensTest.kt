package com.example.allergytrack

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.allergytrack.ui.screens.AccountScreen
import com.example.allergytrack.ui.screens.LoginScreen
import com.example.allergytrack.ui.screens.SettingsScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreensTest {
    @get:Rule val compose = createComposeRule()

    @Test fun missingConfigCannotStartSignIn() {
        compose.setContent { AllergyTrackTheme { LoginScreen(false, {}, {}, isConfigured = false) } }
        compose.onNodeWithText("Lanjut dengan Google").assertIsNotEnabled()
    }

    @Test fun identityIsShownInProfile() {
        compose.setContent {
            AllergyTrackTheme {
                AccountScreen(
                    displayName = "Akun Uji", email = "uji@example.com",
                    syncStatus = null, isSyncing = false, onSync = null,
                    onBack = {}, onWatchedFoods = {}, onSavedFoods = {},
                    onSettings = {}, onSummary = {}
                )
            }
        }
        compose.onNodeWithText("uji@example.com").assertExists()
    }

    @Test fun signOutRequiresConfirmation() {
        var calls = 0
        compose.setContent {
            AllergyTrackTheme {
                SettingsScreen(onBack = {}, onReminder = {}, onPrivacy = {}, onSignOut = { calls++ })
            }
        }
        compose.onNodeWithText("Keluar dari akun").performScrollTo().performClick()
        compose.onNodeWithText("Batal").performClick()
        compose.runOnIdle { assertEquals(0, calls) }
        compose.onNodeWithText("Keluar dari akun").performScrollTo().performClick()
        compose.onNodeWithText("Keluar").performClick()
        compose.runOnIdle { assertEquals(1, calls) }
    }
}
