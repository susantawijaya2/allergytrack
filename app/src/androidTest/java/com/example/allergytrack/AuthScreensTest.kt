package com.example.allergytrack

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.allergytrack.ui.screens.AccountScreen
import com.example.allergytrack.ui.screens.LoginScreen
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

    @Test fun identityIsSuppliedAndSignOutRequiresConfirmation() {
        var calls = 0
        compose.setContent { AllergyTrackTheme { AccountScreen("Akun Uji", "uji@example.com", {}, { calls++ }) } }
        compose.onNodeWithText("uji@example.com").assertExists()
        compose.onNodeWithText("Keluar dari akun").performScrollTo().performClick()
        compose.onNodeWithText("Batal").performClick()
        compose.runOnIdle { assertEquals(0, calls) }
        compose.onNodeWithText("Keluar dari akun").performScrollTo().performClick()
        compose.onNodeWithText("Keluar").performClick()
        compose.runOnIdle { assertEquals(1, calls) }
    }
}
