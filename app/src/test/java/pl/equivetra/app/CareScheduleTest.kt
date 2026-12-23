package pl.equivetra.app

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.equivetra.app.domain.model.CareRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CareScheduleTest {
    private val zone = ZoneId.of("Europe/Warsaw")
    private val today = LocalDate.of(2026, 12, 23)
    private val now = today.atTime(18, 30).atZone(zone).toInstant()

    private fun record(id: String, dueDate: LocalDate?): CareRecord = CareRecord(
        id = id,
        horseId = "horse-$id",
        recordType = "routine",
        title = "Care $id",
        occurredAtEpochMillis = 0L,
        nextDueAtEpochMillis = dueDate?.atStartOfDay(zone)?.toInstant()?.toEpochMilli()
    )

    @Test
    fun emptyRecordsReturnEmptySchedule() {
        assertEquals(emptyList<CareScheduleItem>(), buildCareSchedule(emptyList(), now, zone))
    }

    @Test
    fun dateAtMidnightTodayIsNotOverdueLaterThatDay() {
        val result = buildCareSchedule(listOf(record("today", today)), now, zone)
        assertEquals(CareDueStatus.DUE_TODAY, result.single().status)
    }

    @Test
    fun pastDateIsOverdue() {
        val result = buildCareSchedule(listOf(record("past", today.minusDays(1))), now, zone)
        assertEquals(CareDueStatus.OVERDUE, result.single().status)
    }

    @Test
    fun futureDateIsUpcoming() {
        val result = buildCareSchedule(listOf(record("future", today.plusDays(1))), now, zone)
        assertEquals(CareDueStatus.UPCOMING, result.single().status)
    }

    @Test
    fun scheduleSortsByDueDateAndHonorsLimit() {
        val records = listOf(
            record("later", today.plusDays(3)),
            record("today", today),
            record("earlier", today.minusDays(2)),
            record("tomorrow", today.plusDays(1)),
            record("yesterday", today.minusDays(1))
        )
        val result = buildCareSchedule(records, now, zone, limit = 4)
        assertEquals(listOf("earlier", "yesterday", "today", "tomorrow"), result.map { it.record.id })
    }

    @Test
    fun nonPositiveLimitReturnsEmptySchedule() {
        assertEquals(emptyList<CareScheduleItem>(), buildCareSchedule(listOf(record("today", today)), now, zone, limit = 0))
    }

    @Test
    fun recordsWithoutDueDateAreExcluded() {
        assertEquals(emptyList<CareScheduleItem>(), buildCareSchedule(listOf(record("none", null)), now, zone))
    }
}
