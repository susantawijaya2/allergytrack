package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyCategories
import com.example.allergytrack.model.AllergyRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class InsightDay(val label: String, val count: Int)
data class InsightCategory(val name: String, val count: Int)
data class InsightsStatistics(
    val total: Int,
    val lastSevenDays: Int,
    val days: List<InsightDay>,
    val categories: List<InsightCategory>,
    val frequentFood: String?,
    val frequentFoodCount: Int
)

fun calculateInsights(
    records: List<AllergyRecord>,
    now: Long = System.currentTimeMillis(),
    zone: TimeZone = TimeZone.getDefault()
): InsightsStatistics {
    val locale = Locale.forLanguageTag("id-ID")
    val today = Calendar.getInstance(zone, locale).apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_MONTH, -6)
    }
    val weekday = SimpleDateFormat("EEE", locale).apply { timeZone = zone }
    val keys = List(7) {
        (calendarDayKey(today.timeInMillis, zone) to weekday.format(today.time))
            .also { today.add(Calendar.DAY_OF_MONTH, 1) }
    }
    val countByDate = records.mapNotNull { journalRecordDayKey(it.tanggalPaparan, zone) }
        .groupingBy { it }.eachCount()
    val days = keys.map { (key, label) -> InsightDay(label, countByDate[key] ?: 0) }
    val categoryNames = listOf(
        AllergyCategories.KULIT,
        AllergyCategories.PENCERNAAN,
        AllergyCategories.PERNAPASAN,
        AllergyCategories.LAINNYA
    )
    val categories = categoryNames.map { name ->
        InsightCategory(name, records.count {
            it.kategoriKeluhan.substringBefore('(').trim().equals(name, ignoreCase = true)
        })
    }
    val normalizedFood = records.mapNotNull { record ->
        record.namaMakanan.trim().replace(Regex("\\s+"), " ").takeIf { it.isNotBlank() }
    }.groupBy { it.lowercase(locale) }
    val frequent = normalizedFood.maxWithOrNull(compareBy<Map.Entry<String, List<String>>> { it.value.size }
        .thenByDescending { it.key })
    return InsightsStatistics(
        total = records.size,
        lastSevenDays = days.sumOf { it.count },
        days = days,
        categories = categories,
        frequentFood = frequent?.value?.firstOrNull(),
        frequentFoodCount = frequent?.value?.size ?: 0
    )
}
