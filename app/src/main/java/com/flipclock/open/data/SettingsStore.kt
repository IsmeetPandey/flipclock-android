package com.flipclock.open.data

import android.content.Context
import android.content.SharedPreferences
import com.flipclock.open.model.AccentTheme
import com.flipclock.open.model.AlarmItem
import com.flipclock.open.model.ClockSettings
import java.time.DayOfWeek

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("flipclock_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): ClockSettings {
        val themeName = prefs.getString("accent_theme", AccentTheme.RETRO_WHITE.name)
        val theme = AccentTheme.entries.firstOrNull { it.name == themeName } ?: AccentTheme.RETRO_WHITE
        return ClockSettings(
            is24Hour = prefs.getBoolean("is_24_hour", false),
            showSeconds = prefs.getBoolean("show_seconds", true),
            showDate = prefs.getBoolean("show_date", true),
            showFlaps = prefs.getBoolean("show_flaps", true),
            showBattery = prefs.getBoolean("show_battery", true),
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
            .putBoolean("is_24_hour", settings.is24Hour)
            .putBoolean("show_seconds", settings.showSeconds)
            .putBoolean("show_date", settings.showDate)
            .putBoolean("show_flaps", settings.showFlaps)
            .putBoolean("show_battery", settings.showBattery)
            .putFloat("clock_scale", settings.clockScale)
            .putBoolean("amoled_black", settings.amoledBlack)
            .putBoolean("oled_burn_in", settings.oledBurnInProtection)
            .putBoolean("keep_screen_on", settings.keepScreenOn)
            .putBoolean("sound_effects", settings.soundEffects)
            .putString("accent_theme", settings.accentTheme.name)
            .apply()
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
