package com.example.allergytrack

import com.example.allergytrack.reminder.ReminderSettings
import com.example.allergytrack.reminder.nextReminderAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class ReminderScheduleTest {
    private val jakarta = TimeZone.getTimeZone("Asia/Jakarta")
    private fun time(value: String) = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
        .apply { timeZone = jakarta }.parse(value)!!.time

    @Test fun firesOnTheNextSelectedDayAtLocalTime() {
        val mondayAndFriday = (1 shl 2) or (1 shl 6)
        val settings = ReminderSettings(true, 20, 0, mondayAndFriday)
        assertEquals(time("2026-12-14 20:00"), nextReminderAt(time("2026-12-13 19:00"), settings, jakarta))
        assertEquals(time("2026-12-18 20:00"), nextReminderAt(time("2026-12-14 21:00"), settings, jakarta))
    }

    @Test fun doesNotRepeatAtTheSameInstantOrWhenDisabled() {
        val monday = ReminderSettings(true, 20, 0, 1 shl 2)
        assertEquals(time("2026-12-21 20:00"), nextReminderAt(time("2026-12-14 20:00"), monday, jakarta))
        assertNull(nextReminderAt(time("2026-12-14 18:00"), monday.copy(enabled = false), jakarta))
        assertNull(nextReminderAt(time("2026-12-14 18:00"), monday.copy(daysMask = 0), jakarta))
    }
}
