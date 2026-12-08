package com.flipclock.open.model

import java.time.DayOfWeek

enum class AppMode(val label: String) {
    CLOCK("Clock"),
    TIMER("Timer"),
    ALARM("Alarm"),
    STOPWATCH("Stopwatch")
}

enum class AccentTheme(val label: String, val hex: Long) {
    RETRO_WHITE("Retro White", 0xFFEBEBEB),
    WARM_AMBER("Warm Amber", 0xFFFF9F0A),
    MINT_PHOSPHOR("Mint Phosphor", 0xFF30D158),
    ICE_BLUE("Ice Blue", 0xFF64D2FF)
}

data class ClockSettings(
    val is24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val showFlaps: Boolean = true,
    val showBattery: Boolean = true,
    val clockScale: Float = 1.0f,
    val amoledBlack: Boolean = true,
    val oledBurnInProtection: Boolean = true,
    val keepScreenOn: Boolean = true,
    val soundEffects: Boolean = false,
    val accentTheme: AccentTheme = AccentTheme.RETRO_WHITE
)

data class AlarmItem(
    val id: Int,
    val hour24: Int,
    val minute: Int,
    val label: String = "Alarm",
    val enabled: Boolean = true,
    val repeatDays: Set<DayOfWeek> = emptySet(),
    val vibrate: Boolean = true
)

enum class PomodoroPhase(val label: String, val defaultSeconds: Int) {
    FOCUS("Focus", 25 * 60),
    SHORT_BREAK("Short Break", 5 * 60),
    LONG_BREAK("Long Break", 15 * 60)
}
