package com.example.allergytrack

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.screens.JournalScreen
import com.example.allergytrack.ui.screens.RecordDetailScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class JournalScreensTest {
    @get:Rule val compose = createComposeRule()

    private val records = listOf(
        AllergyRecord(1, "06 Des 2026", "08:00", "Roti telur", "Kulit", "09:00", "Istirahat", "Kulit gatal"),
        AllergyRecord(2, "06 Des 2026", "12:00", "Mi udang", "Pencernaan", "13:00")
    )

    @Test fun searchAndCategoryFilterUseRealRecordsAndCardOpensSelectedId() {
        var selectedId: Long? = null
        compose.setContent {
            AllergyTrackTheme {
                JournalScreen(records, onHome = {}, onAdd = {}, onOpenDetail = { selectedId = it })
            }
        }
        compose.onNodeWithTag("journal-search").performTextInput("Mi")
        compose.onNodeWithText("Roti telur").assertDoesNotExist()
        compose.onNodeWithText("Mi udang").assertExists()
        compose.onNodeWithContentDescription("Buka filter").performClick()
        compose.onNodeWithTag("journal-filter-category-Pencernaan").performClick()
        compose.onNodeWithText("Terapkan").performClick()
        compose.onNodeWithText("Mi udang").performClick()
        compose.runOnIdle { assertEquals(2L, selectedId) }
    }

    @Test fun calendarDisablesFutureDatesAndOpensRecordedDay() {
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 13, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        compose.setContent {
            AllergyTrackTheme {
                JournalScreen(records, onHome = {}, onAdd = {}, onOpenDetail = {}, todayMillis = today)
            }
        }
        compose.onNodeWithTag("journal-tab-calendar").performClick()
        compose.onNodeWithTag("journal-calendar-day-2026-12-14").assertIsNotEnabled()
        compose.onNodeWithTag("journal-calendar-day-2026-12-06").performClick()
        compose.onNodeWithTag("journal-list").performScrollToNode(hasText("Roti telur"))
        compose.onNodeWithText("Roti telur").assertExists()
    }

    @Test fun detailRendersStoredFields() {
        compose.setContent { AllergyTrackTheme { RecordDetailScreen(records.first(), onBack = {}) } }
        compose.onNodeWithText("Roti telur").assertExists()
        compose.onNodeWithText("Istirahat").assertExists()
        compose.onNodeWithText("Kulit gatal").assertExists()
    }

    @Test fun missingRecordHasRecoveryAction() {
        compose.setContent { AllergyTrackTheme { RecordDetailScreen(null, onBack = {}) } }
        compose.onNodeWithText("Catatan tidak ditemukan").assertExists()
    }

    @Test fun deleteRequiresConfirmationAndCancelKeepsTheRecord() {
        var deleteCalls = 0
        compose.setContent {
            AllergyTrackTheme {
                RecordDetailScreen(records.first(), onBack = {}, onEdit = {}, onDelete = { deleteCalls++ })
            }
        }
        compose.onNodeWithText("Hapus catatan").performScrollTo().performClick()
        compose.onNodeWithText("Hapus catatan ini?").assertExists()
        compose.onNodeWithText("Batal").performClick()
        compose.runOnIdle { assertEquals(0, deleteCalls) }
        compose.onNodeWithText("Hapus catatan").performScrollTo().performClick()
        compose.onNodeWithTag("detail-confirm-delete").performClick()
        compose.runOnIdle { assertEquals(1, deleteCalls) }
    }
}
