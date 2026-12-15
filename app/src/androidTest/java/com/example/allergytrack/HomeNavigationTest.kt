package com.example.allergytrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.allergytrack.auth.AuthUser
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.AllergyRecordEntity
import com.example.allergytrack.data.ProfilePreferences
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeNavigationTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    @Before fun openDiary() {
        ProfilePreferences(context, "test-only").save("Test", emptySet())
        val dao = object : AllergyRecordDao {
            override fun observeAll() = flowOf(emptyList<AllergyRecordEntity>())
            override suspend fun pending() = emptyList<AllergyRecordEntity>()
            override fun observePendingCount() = flowOf(0)
            override suspend fun findById(id: Long): AllergyRecordEntity? = error("Unused by navigation fake")
            override suspend fun findByCloudId(cloudId: String): AllergyRecordEntity? = error("Unused by navigation fake")
            override suspend fun writeEntity(record: AllergyRecordEntity): Int = error("Unused by navigation fake")
            override suspend fun insert(record: AllergyRecordEntity) = 1L
            override suspend fun update(record: AllergyRecordEntity) = 1
            override suspend fun deleteById(id: Long) = 1
        }
        compose.setContent {
            AllergyTrackTheme { AllergyTrackApp(dao, AuthUser("test-only", "Test", "test@example.com"), {}) }
        }
    }

    @Test fun addOpensExistingFormAndSystemBackReturnsHome() {
        compose.onNodeWithText(context.getString(R.string.home_add)).performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.diary_form_food_name)).assertExists()
        pressBack()
        compose.onNodeWithText(context.getString(R.string.home_ready)).assertIsDisplayed()
    }

    @Test fun formInputSurvivesLeavingAndReopeningDraft() {
        compose.onNodeWithText(context.getString(R.string.home_add)).performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.diary_form_food_name)).performTextInput("Roti telur")
        pressBack()
        compose.onNodeWithText(context.getString(R.string.home_add)).performScrollTo().performClick()
        compose.onNodeWithText("Roti telur").assertExists()
    }
}
