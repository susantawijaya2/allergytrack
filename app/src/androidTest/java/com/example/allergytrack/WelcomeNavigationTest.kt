package com.example.allergytrack

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<WelcomeActivity>()

    @Test
    fun startOpensLoginActivityAndRemovesWelcomeFromBackStack() {
        val welcome = compose.activity
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentation.addMonitor(LoginActivity::class.java.name, null, false)
        try {
            compose.onNodeWithText(welcome.getString(R.string.welcome_start))
                .performScrollTo()
                .performClick()
            val destination = instrumentation.waitForMonitorWithTimeout(monitor, 5_000)
            try {
                assertNotNull("Tombol harus membuka LoginActivity", destination)
                instrumentation.waitForIdleSync()
                assertTrue("Back tidak boleh membuka welcome lagi", welcome.isFinishing || welcome.isDestroyed)
            } finally {
                destination?.let { activity -> instrumentation.runOnMainSync { activity.finish() } }
            }
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }
}
