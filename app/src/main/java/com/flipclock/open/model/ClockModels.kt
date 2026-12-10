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

enum class ClockStyle(val label: String) {
    FULLSCREEN_MINIMAL("Fullscreen Minimal"),
    FLIP_CARDS("Retro Flip Cards")
}

data class ClockSettings(
    val clockStyle: ClockStyle = ClockStyle.FULLSCREEN_MINIMAL,
    val is24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val showDate: Boolean = false,
    val showFlaps: Boolean = true,
    val showBattery: Boolean = false,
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

sealed interface HudState {
    data object Visible : HudState
    data object Hidden : HudState
    data object SettingsOpen : HudState
    data class Fullscreen(val showExitButton: Boolean) : HudState
}

sealed interface HudEvent {
    data object ScreenTapped : HudEvent
    data object AutoHideTimeout : HudEvent
    data object EnterFullscreen : HudEvent
    data object ExitFullscreen : HudEvent
    data object OpenSettings : HudEvent
    data object CloseSettings : HudEvent
    data class OrientationChanged(val isLandscape: Boolean) : HudEvent
    data object PageChanged : HudEvent
}

fun reduceHudState(
    current: HudState,
    event: HudEvent,
    isLandscape: Boolean
): HudState = when (current) {
    is HudState.Fullscreen -> when (event) {
        HudEvent.ScreenTapped -> HudState.Fullscreen(!current.showExitButton)
        HudEvent.AutoHideTimeout -> HudState.Fullscreen(showExitButton = false)
        HudEvent.ExitFullscreen -> HudState.Visible
        HudEvent.CloseSettings,
        HudEvent.EnterFullscreen,
        HudEvent.OpenSettings,
        HudEvent.PageChanged,
        is HudEvent.OrientationChanged -> current
    }
    HudState.SettingsOpen -> when (event) {
        HudEvent.CloseSettings -> HudState.Visible
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.AutoHideTimeout,
        HudEvent.ExitFullscreen,
        HudEvent.OpenSettings,
        HudEvent.PageChanged,
        HudEvent.ScreenTapped,
        is HudEvent.OrientationChanged -> current
    }
    HudState.Visible -> when (event) {
        HudEvent.ScreenTapped -> if (isLandscape) HudState.Hidden else HudState.Visible
        HudEvent.AutoHideTimeout -> if (isLandscape) HudState.Hidden else HudState.Visible
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.OpenSettings -> HudState.SettingsOpen
        HudEvent.CloseSettings,
        HudEvent.ExitFullscreen,
        HudEvent.PageChanged,
        is HudEvent.OrientationChanged -> current
    }
    HudState.Hidden -> when (event) {
        HudEvent.ScreenTapped -> HudState.Visible
        HudEvent.PageChanged -> HudState.Visible
        is HudEvent.OrientationChanged -> if (!event.isLandscape) HudState.Visible else current
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.OpenSettings -> HudState.SettingsOpen
        HudEvent.AutoHideTimeout,
        HudEvent.CloseSettings,
        HudEvent.ExitFullscreen -> current
    }
}
