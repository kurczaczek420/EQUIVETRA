package pl.equivetra.app

import pl.equivetra.app.domain.model.CareRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class CareDueStatus {
    OVERDUE,
    DUE_TODAY,
    UPCOMING
}

data class CareScheduleItem(
    val record: CareRecord,
    val status: CareDueStatus
)

/**
 * Builds a date-aware care schedule. Due dates are calendar dates in the
 * device's selected zone, so a date stored at midnight is not overdue
 * during the rest of that same day.
 */
fun buildCareSchedule(
    records: List<CareRecord>,
    now: Instant,
    zoneId: ZoneId,
    limit: Int = 4
): List<CareScheduleItem> {
    if (limit <= 0) return emptyList()
    val today = now.atZone(zoneId).toLocalDate()
    return records
        .mapNotNull { record ->
            val dueMillis = record.nextDueAtEpochMillis ?: return@mapNotNull null
            val dueDate = Instant.ofEpochMilli(dueMillis).atZone(zoneId).toLocalDate()
            val status = when {
                dueDate.isBefore(today) -> CareDueStatus.OVERDUE
                dueDate.isEqual(today) -> CareDueStatus.DUE_TODAY
                else -> CareDueStatus.UPCOMING
            }
            CareScheduleItem(record, status)
        }
        .sortedWith(
            compareBy<CareScheduleItem> { it.record.nextDueAtEpochMillis }
                .thenBy { it.record.title.lowercase() }
        )
        .take(limit)
}
