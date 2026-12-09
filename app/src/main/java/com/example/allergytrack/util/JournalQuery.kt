package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyRecord
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class JournalPeriod { ALL, LAST_SEVEN_DAYS, THIS_MONTH }
enum class JournalSort { NEWEST, OLDEST }

data class JournalCriteria(
    val search: String = "",
    val category: String? = null,
    val period: JournalPeriod = JournalPeriod.ALL,
    val sort: JournalSort = JournalSort.NEWEST
)

private val Indonesian = Locale.forLanguageTag("id-ID")
private val Spaces = Regex("\\s+")

private fun SimpleDateFormat.parseWhole(value: String): Date? {
    val position = ParsePosition(0)
    return parse(value, position)?.takeIf { position.index == value.length }
}

fun queryJournalRecords(
    records: List<AllergyRecord>,
    criteria: JournalCriteria = JournalCriteria(),
    now: Long = System.currentTimeMillis(),
    zone: TimeZone = TimeZone.getDefault()
): List<AllergyRecord> {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Indonesian).apply {
        isLenient = false
        timeZone = zone
    }
    val dateTimeFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Indonesian).apply {
        isLenient = false
        timeZone = zone
    }
    val today = Calendar.getInstance(zone, Indonesian).apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = (today.clone() as Calendar).apply {
        when (criteria.period) {
            JournalPeriod.ALL -> Unit
            JournalPeriod.LAST_SEVEN_DAYS -> add(Calendar.DAY_OF_MONTH, -6)
            JournalPeriod.THIS_MONTH -> set(Calendar.DAY_OF_MONTH, 1)
        }
    }.timeInMillis
    val end = (today.clone() as Calendar).apply {
        when (criteria.period) {
            JournalPeriod.ALL -> Unit
            JournalPeriod.LAST_SEVEN_DAYS -> add(Calendar.DAY_OF_MONTH, 1)
            JournalPeriod.THIS_MONTH -> {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, 1)
            }
        }
    }.timeInMillis
    val search = criteria.search.trim().replace(Spaces, " ").lowercase(Indonesian)
    val category = criteria.category?.trim()?.lowercase(Indonesian).orEmpty()

    val matches = records.mapNotNull { record ->
        val food = record.namaMakanan.trim().replace(Spaces, " ").lowercase(Indonesian)
        if (search.isNotEmpty() && !food.contains(search)) return@mapNotNull null
        val recordCategory = record.kategoriKeluhan.substringBefore('(').trim().lowercase(Indonesian)
        if (category.isNotEmpty() && recordCategory != category) return@mapNotNull null
        if (criteria.period != JournalPeriod.ALL) {
            val exposureDate = dateFormat.parseWhole(record.tanggalPaparan.trim())?.time ?: return@mapNotNull null
            if (exposureDate !in start until end) return@mapNotNull null
        }
        record to dateTimeFormat.parseWhole("${record.tanggalPaparan.trim()} ${record.jamMakan.trim()}")?.time
    }
    val byDate = compareBy<Pair<AllergyRecord, Long?>> { it.second == null }
    val sorted = when (criteria.sort) {
        JournalSort.NEWEST -> matches.sortedWith(byDate.thenByDescending { it.second ?: Long.MIN_VALUE }.thenByDescending { it.first.id })
        JournalSort.OLDEST -> matches.sortedWith(byDate.thenBy { it.second ?: Long.MAX_VALUE }.thenBy { it.first.id })
    }
    return sorted.map { it.first }
}
