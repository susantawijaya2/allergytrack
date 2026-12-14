package com.example.allergytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.util.JournalCalendarCell
import com.example.allergytrack.util.JournalCalendarMonth

private val weekdays = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
fun JournalCalendarSection(
    month: JournalCalendarMonth,
    selectedDateKey: String?,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    AllergyCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(month.title, style = MaterialTheme.typography.titleMedium,
                    color = AllergyColors.Ink, modifier = Modifier.weight(1f))
                CalendarArrow(
                    onClick = onPrevious,
                    description = stringResource(R.string.journal_calendar_previous)
                )
                CalendarArrow(
                    onClick = onNext,
                    enabled = month.canGoNext,
                    turnRight = true,
                    description = stringResource(R.string.journal_calendar_next)
                )
            }
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach { weekday ->
                    Box(Modifier.weight(1f).height(20.dp), contentAlignment = Alignment.Center) {
                        Text(weekday, style = MaterialTheme.typography.labelSmall, color = AllergyColors.Muted)
                    }
                }
            }
            month.weeks.forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { cell ->
                        Box(Modifier.weight(1f).height(46.dp), contentAlignment = Alignment.Center) {
                            if (cell.dateKey != null) {
                                CalendarDay(cell, month.title, selectedDateKey == cell.dateKey) {
                                    onSelectDate(cell.dateKey)
                                }
                            } else {
                                Box(Modifier.fillMaxSize().padding(1.dp)
                                    .clip(RoundedCornerShape(12.dp)).background(Color.White)
                                    .border(1.dp, AllergyColors.ControlBorder, RoundedCornerShape(12.dp)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarArrow(
    onClick: () -> Unit,
    description: String,
    enabled: Boolean = true,
    turnRight: Boolean = false
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(32.dp).clip(CircleShape)
    ) {
        Icon(
            painterResource(R.drawable.ic_journal_back),
            contentDescription = description,
            modifier = Modifier.size(20.dp).then(if (turnRight) Modifier.rotate(180f) else Modifier),
            tint = if (enabled) AllergyColors.Muted else AllergyColors.Muted.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun CalendarDay(
    cell: JournalCalendarCell,
    monthTitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val day = cell.dayOfMonth ?: return
    val dateKey = cell.dateKey ?: return
    val background = when {
        cell.isFuture -> AllergyColors.Border
        selected -> AllergyColors.Primary
        cell.isToday -> AllergyColors.PrimaryContainer
        else -> Color.White
    }
    val foreground = when {
        cell.isFuture -> AllergyColors.Muted
        selected -> Color.White
        else -> AllergyColors.Ink
    }
    val description = stringResource(
        if (cell.isFuture) R.string.journal_calendar_future_day else R.string.journal_calendar_available_day,
        day, monthTitle
    )
    Box(
        Modifier.fillMaxWidth().height(46.dp)
            .clickable(enabled = !cell.isFuture, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag("journal-calendar-day-$dateKey"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxSize().padding(1.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(background)
                .border(1.dp, if (selected || cell.isToday) AllergyColors.Primary else AllergyColors.ControlBorder,
                    RoundedCornerShape(12.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(day.toString(), style = MaterialTheme.typography.labelLarge, color = foreground)
            if (cell.recordCount > 0) {
                Box(
                    Modifier.size(4.dp).clip(CircleShape).background(
                        when {
                            cell.isFuture -> Color(0xFFA3A1AD)
                            selected -> Color.White
                            else -> AllergyColors.Primary
                        }
                    )
                )
            }
        }
    }
}
