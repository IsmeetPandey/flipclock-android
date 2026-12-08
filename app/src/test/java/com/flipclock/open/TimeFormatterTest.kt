package com.flipclock.open

import com.flipclock.open.model.AlarmItem
import com.flipclock.open.model.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class TimeFormatterTest {

    @Test
    fun formatClock_12HourMidnightAndNoon() {
        val zone = ZoneId.of("UTC")
        val midnight = ZonedDateTime.of(2026, 12, 9, 0, 5, 9, 0, zone)
        val noon = ZonedDateTime.of(2026, 12, 9, 12, 30, 0, 0, zone)

        val fmtMidnight = TimeFormatter.formatClock(midnight, is24Hour = false)
        assertEquals("12", fmtMidnight.hours)
        assertEquals("05", fmtMidnight.minutes)
        assertEquals("09", fmtMidnight.seconds)
        assertEquals("AM", fmtMidnight.amPm)

        val fmtNoon = TimeFormatter.formatClock(noon, is24Hour = false)
        assertEquals("12", fmtNoon.hours)
        assertEquals("30", fmtNoon.minutes)
        assertEquals("PM", fmtNoon.amPm)
    }

    @Test
    fun formatClock_24HourOmitsAmPm() {
        val zone = ZoneId.of("UTC")
        val evening = ZonedDateTime.of(2026, 12, 9, 21, 7, 4, 0, zone)
        val fmt = TimeFormatter.formatClock(evening, is24Hour = true)
        assertEquals("21", fmt.hours)
        assertEquals("07", fmt.minutes)
        assertEquals("04", fmt.seconds)
        assertNull(fmt.amPm)
    }

    @Test
    fun formatCountdown_handlesMinutesAndHours() {
        val shortTimer = TimeFormatter.formatCountdown(125L)
        assertEquals("02", shortTimer.primary)
        assertEquals("05", shortTimer.secondary)
        assertNull(shortTimer.tertiary)

        val longTimer = TimeFormatter.formatCountdown(3665L)
        assertEquals("01", longTimer.primary)
        assertEquals("01", longTimer.secondary)
        assertEquals("05", longTimer.tertiary)
    }

    @Test
    fun formatStopwatch_formatsMinutesSecondsCentiseconds() {
        val fmt = TimeFormatter.formatStopwatch(65_430L)
        assertEquals("01", fmt.primary)
        assertEquals("05", fmt.secondary)
        assertEquals("43", fmt.tertiary)
    }

    @Test
    fun computeNextTriggerMillis_rollsToNextDayWhenPassed() {
        val zone = ZoneId.of("UTC")
        val now = ZonedDateTime.of(2026, 12, 9, 8, 30, 0, 0, zone)
        val alarm = AlarmItem(id = 1, hour24 = 7, minute = 0)
        val expected = ZonedDateTime.of(2026, 12, 10, 7, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, TimeFormatter.computeNextTriggerMillis(alarm, now))
    }

    @Test
    fun formatRepeatSummary_detectsWeekdaysAndWeekends() {
        val weekdays = setOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
        )
        assertEquals("Weekdays", TimeFormatter.formatRepeatSummary(weekdays))
        assertEquals("Once", TimeFormatter.formatRepeatSummary(emptySet()))
        assertEquals("Every day", TimeFormatter.formatRepeatSummary(DayOfWeek.entries.toSet()))
    }
}
