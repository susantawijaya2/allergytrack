package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyRecord
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class HomeStatistics(
    val total: Int,
    val categoryCount: Int,
    val frequentFood: String?,
    val frequentFoodCount: Int,
    val latest: AllergyRecord?
)

data class HomeWeekDay(
    val date: String,
    val label: String,
    val number: String,
    val isToday: Boolean,
    val hasRecords: Boolean
)

private val Indonesian = Locale.forLanguageTag("id-ID")
private val RepeatedWhitespace = Regex("\\s+")

private fun formatter(pattern: String, zone: TimeZone) = SimpleDateFormat(pattern, Indonesian).apply {
    isLenient = false
    timeZone = zone
}

private fun SimpleDateFormat.parseWhole(value: String): Date? {
    val position = ParsePosition(0)
    return parse(value, position)?.takeIf { position.index == value.length }
}

fun calculateHomeStatistics(records: List<AllergyRecord>, zone: TimeZone = TimeZone.getDefault()): HomeStatistics {
    val foods = records.map { it.namaMakanan.trim().replace(RepeatedWhitespace, " ") }
        .filter { it.isNotEmpty() }.groupBy { it.lowercase(Indonesian) }
    val mostFrequent = foods.maxByOrNull { it.value.size }?.value
    val exposureFormat = formatter("dd MMM yyyy HH:mm", zone)
    return HomeStatistics(
        total = records.size,
        categoryCount = records.map { it.kategoriKeluhan.substringBefore('(').trim().lowercase(Indonesian) }
            .filter { it.isNotEmpty() }.distinct().size,
        frequentFood = mostFrequent?.firstOrNull(),
        frequentFoodCount = mostFrequent?.size ?: 0,
        latest = records.maxByOrNull {
            exposureFormat.parseWhole("${it.tanggalPaparan.trim()} ${it.jamMakan.trim()}")?.time ?: Long.MIN_VALUE
        }
    )
}

fun homeWeekDays(now: Long, records: List<AllergyRecord>, zone: TimeZone = TimeZone.getDefault()): List<HomeWeekDay> {
    val dateFormat = formatter("dd MMM yyyy", zone)
    val labelFormat = formatter("EEE", zone)
    val numberFormat = formatter("d", zone)
    val today = dateFormat.format(Date(now))
    val recordedDays = records.mapNotNull { dateFormat.parseWhole(it.tanggalPaparan.trim()) }
        .map { dateFormat.format(it) }.toSet()
    val calendar = Calendar.getInstance(zone, Indonesian).apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_MONTH, -((get(Calendar.DAY_OF_WEEK) + 5) % 7))
    }
    return List(7) {
        val date = dateFormat.format(calendar.time)
        HomeWeekDay(date, labelFormat.format(calendar.time), numberFormat.format(calendar.time), date == today, date in recordedDays)
            .also { calendar.add(Calendar.DAY_OF_MONTH, 1) }
    }
}
