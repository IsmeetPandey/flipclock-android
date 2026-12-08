package com.flipclock.open.model

import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class FormattedClock(
    val hours: String,
    val minutes: String,
    val seconds: String,
    val amPm: String?,
    val dateLine: String
)

data class FormattedDuration(
    val primary: String,
    val secondary: String,
    val tertiary: String?
)

object TimeFormatter {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())

    fun formatClock(now: ZonedDateTime, is24Hour: Boolean): FormattedClock {
        val rawHour = now.hour
        val displayHour = if (is24Hour) {
            rawHour
        } else {
            val h = rawHour % 12
            if (h == 0) 12 else h
        }
        val amPm = if (is24Hour) null else if (rawHour < 12) "AM" else "PM"
        return FormattedClock(
            hours = displayHour.toString().padStart(2, '0'),
            minutes = now.minute.toString().padStart(2, '0'),
            seconds = now.second.toString().padStart(2, '0'),
            amPm = amPm,
            dateLine = now.format(dateFormatter).uppercase(Locale.getDefault())
        )
    }

    fun formatCountdown(totalSeconds: Long): FormattedDuration {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600L
        val minutes = (clamped % 3600L) / 60L
        val seconds = clamped % 60L
        return if (hours > 0L) {
            FormattedDuration(
                primary = hours.toString().padStart(2, '0'),
                secondary = minutes.toString().padStart(2, '0'),
                tertiary = seconds.toString().padStart(2, '0')
            )
        } else {
            FormattedDuration(
                primary = minutes.toString().padStart(2, '0'),
                secondary = seconds.toString().padStart(2, '0'),
                tertiary = null
            )
        }
    }

    fun formatStopwatch(elapsedMillis: Long): FormattedDuration {
        val clamped = elapsedMillis.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val minutes = (totalSeconds / 60L) % 100L
        val seconds = totalSeconds % 60L
        val centis = (clamped % 1000L) / 10L
        return FormattedDuration(
            primary = minutes.toString().padStart(2, '0'),
            secondary = seconds.toString().padStart(2, '0'),
            tertiary = centis.toString().padStart(2, '0')
        )
    }

    fun computeNextTriggerMillis(alarm: AlarmItem, now: ZonedDateTime): Long {
        var candidate = now
            .withHour(alarm.hour24)
            .withMinute(alarm.minute)
            .withSecond(0)
            .withNano(0)

        if (alarm.repeatDays.isEmpty()) {
            if (!candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
            return candidate.toInstant().toEpochMilli()
        }

        for (offset in 0L..7L) {
            val dayCandidate = candidate.plusDays(offset)
            if (dayCandidate.dayOfWeek in alarm.repeatDays && dayCandidate.isAfter(now)) {
                return dayCandidate.toInstant().toEpochMilli()
            }
        }
        return candidate.plusDays(1).toInstant().toEpochMilli()
    }

    fun formatRepeatSummary(days: Set<DayOfWeek>): String {
        if (days.isEmpty()) return "Once"
        if (days.size == 7) return "Every day"
        val weekdays = setOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
        )
        if (days == weekdays) return "Weekdays"
        val weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
        if (days == weekend) return "Weekends"
        return DayOfWeek.entries
            .filter { it in days }
            .joinToString(" ") { it.name.take(3).lowercase().replaceFirstChar(Char::uppercase) }
    }
}
