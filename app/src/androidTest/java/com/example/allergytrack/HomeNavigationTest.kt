package com.example.allergytrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun addOpensExistingFormAndSystemBackReturnsHome() {
        compose.onNodeWithText(compose.activity.getString(R.string.home_add)).performScrollTo().performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.diary_form_food_name)).assertExists()
        pressBack()
        compose.onNodeWithText(compose.activity.getString(R.string.home_ready)).assertIsDisplayed()
    }

    @Test fun formInputSurvivesActivityRecreation() {
        compose.onNodeWithText(compose.activity.getString(R.string.home_add)).performScrollTo().performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.diary_form_food_name)).performTextInput("Roti telur")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Roti telur").assertExists()
    }
}
