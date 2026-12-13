package com.flipclock.open.data

import android.content.Context
import android.content.SharedPreferences
import com.flipclock.open.model.AccentTheme
import com.flipclock.open.model.AlarmItem
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import java.time.DayOfWeek

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("flipclock_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): ClockSettings {
        val themeName = prefs.getString("accent_theme", AccentTheme.RETRO_WHITE.name)
        val theme = AccentTheme.entries.firstOrNull { it.name == themeName } ?: AccentTheme.RETRO_WHITE
        val styleName = prefs.getString("clock_style", ClockStyle.FULLSCREEN_MINIMAL.name)
        val style = ClockStyle.entries.firstOrNull { it.name == styleName } ?: ClockStyle.FULLSCREEN_MINIMAL
        return ClockSettings(
            clockStyle = style,
            is24Hour = prefs.getBoolean("is_24_hour", true),
            showSeconds = prefs.getBoolean("show_seconds", false),
            showDate = prefs.getBoolean("show_date", false),
            showFlaps = prefs.getBoolean("show_flaps", true),
            showCardBackground = prefs.getBoolean("show_card_background", true),
            hollowFont = prefs.getBoolean("hollow_font", true),
            outlineWidthDp = prefs.getFloat("outline_width_dp", 3.0f).coerceIn(1.5f, 8.0f),
            cardCornerRadiusDp = prefs.getFloat("card_corner_radius_dp", 16f).coerceIn(0f, 28f),
            cornerPaddingDp = prefs.getFloat("corner_padding_dp", 12f).coerceIn(0f, 24f),
            showCornerBadge = prefs.getBoolean("show_corner_badge", true),
            showBattery = prefs.getBoolean("show_battery", false),
            clockScale = prefs.getFloat("clock_scale", 1.0f).coerceIn(0.65f, 1.15f),
            amoledBlack = prefs.getBoolean("amoled_black", true),
            oledBurnInProtection = prefs.getBoolean("oled_burn_in", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            soundEffects = prefs.getBoolean("sound_effects", false),
            accentTheme = theme
        )
    }

    fun saveSettings(settings: ClockSettings) {
        prefs.edit()
            .putString("clock_style", settings.clockStyle.name)
            .putBoolean("is_24_hour", settings.is24Hour)
            .putBoolean("show_seconds", settings.showSeconds)
            .putBoolean("show_date", settings.showDate)
            .putBoolean("show_flaps", settings.showFlaps)
            .putBoolean("show_card_background", settings.showCardBackground)
            .putBoolean("hollow_font", settings.hollowFont)
            .putFloat("outline_width_dp", settings.outlineWidthDp)
            .putFloat("card_corner_radius_dp", settings.cardCornerRadiusDp)
            .putFloat("corner_padding_dp", settings.cornerPaddingDp)
            .putBoolean("show_corner_badge", settings.showCornerBadge)
            .putBoolean("show_battery", settings.showBattery)
            .putFloat("clock_scale", settings.clockScale)
            .putBoolean("amoled_black", settings.amoledBlack)
            .putBoolean("oled_burn_in", settings.oledBurnInProtection)
            .putBoolean("keep_screen_on", settings.keepScreenOn)
            .putBoolean("sound_effects", settings.soundEffects)
            .putString("accent_theme", settings.accentTheme.name)
            .apply()
    }

    fun saveTimerState(
        endTimeMillis: Long,
        remainingSeconds: Long,
        isRunning: Boolean,
        focusCount: Int,
        phaseName: String
    ) {
        prefs.edit()
            .putLong("timer_end_ms", endTimeMillis)
            .putLong("timer_rem_s", remainingSeconds)
            .putBoolean("timer_running", isRunning)
            .putInt("timer_focus_count", focusCount)
            .putString("timer_phase", phaseName)
            .apply()
    }

    fun loadTimerState(): Triple<Long, Long, Boolean> {
        return Triple(
            prefs.getLong("timer_end_ms", 0L),
            prefs.getLong("timer_rem_s", 25L * 60L),
            prefs.getBoolean("timer_running", false)
        )
    }

    fun loadFocusCount(): Int = prefs.getInt("timer_focus_count", 1)

    fun loadTimerPhaseName(): String = prefs.getString("timer_phase", "FOCUS") ?: "FOCUS"

    fun saveStopwatchState(baseStartMillis: Long, elapsedMillis: Long, isRunning: Boolean) {
        prefs.edit()
            .putLong("sw_base_ms", baseStartMillis)
            .putLong("sw_elapsed_ms", elapsedMillis)
            .putBoolean("sw_running", isRunning)
            .apply()
    }

    fun loadStopwatchState(): Triple<Long, Long, Boolean> {
        return Triple(
            prefs.getLong("sw_base_ms", 0L),
            prefs.getLong("sw_elapsed_ms", 0L),
            prefs.getBoolean("sw_running", false)
        )
    }

    fun loadAlarms(): List<AlarmItem> {
        val raw = prefs.getString("alarms_v1", null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 6) return@mapNotNull null
            val id = parts[0].toIntOrNull() ?: return@mapNotNull null
            val hour = parts[1].toIntOrNull() ?: return@mapNotNull null
            val minute = parts[2].toIntOrNull() ?: return@mapNotNull null
            val enabled = parts[3].toBooleanStrictOrNull() ?: true
            val vibrate = parts[4].toBooleanStrictOrNull() ?: true
            val days = parts[5].split(",")
                .mapNotNull { token -> DayOfWeek.entries.firstOrNull { it.name == token } }
                .toSet()
            val label = parts.getOrNull(6)?.replace("\\n", "\n") ?: "Alarm"
            AlarmItem(
                id = id,
                hour24 = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                label = label.ifBlank { "Alarm" },
                enabled = enabled,
                repeatDays = days,
                vibrate = vibrate
            )
        }
    }

    fun saveAlarms(alarms: List<AlarmItem>) {
        val encoded = alarms.joinToString("\n") { alarm ->
            val safeLabel = alarm.label.replace("|", " ").replace("\n", " ")
            val days = alarm.repeatDays.joinToString(",") { it.name }
            "${alarm.id}|${alarm.hour24}|${alarm.minute}|${alarm.enabled}|${alarm.vibrate}|$days|$safeLabel"
        }
        prefs.edit().putString("alarms_v1", encoded).apply()
    }
}
