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
    val showCardBackground: Boolean = true,
    val hollowFont: Boolean = true,
    val outlineWidthDp: Float = 3.0f,
    val cardCornerRadiusDp: Float = 16f,
    val cornerPaddingDp: Float = 12f,
    val showCornerBadge: Boolean = true,
    val showBattery: Boolean = false,
    val clockScale: Float = 1.0f,
    val amoledBlack: Boolean = true,
    val oledBurnInProtection: Boolean = true,
    val keepScreenOn: Boolean = true,
    val soundEffects: Boolean = false,
    val accentTheme: AccentTheme = AccentTheme.RETRO_WHITE
)

data class FlipCardMetrics(
    val effectiveCornerRadiusDp: Float,
    val cornerInsetDp: Float,
    val topReservedDp: Float,
    val digitFontDp: Float,
    val badgeFontSp: Float,
    val badgeStartPaddingDp: Float,
    val badgeTopPaddingDp: Float
)

data class FlipRowSize(
    val rowWidthDp: Float,
    val cardWidthDp: Float,
    val cardHeightDp: Float
)

object ClockLayoutCalculator {
    fun computeCardMetrics(
        cardWidthDp: Float,
        cardHeightDp: Float,
        digitCount: Int = 2,
        cornerRadiusDp: Float = 16f,
        cornerPaddingDp: Float = 12f,
        outlineWidthDp: Float = 3.0f,
        hollowFont: Boolean = true,
        hasCornerBadge: Boolean = false
    ): FlipCardMetrics {
        val minDim = minOf(cardWidthDp, cardHeightDp).coerceAtLeast(32f)
        val safeRadius = cornerRadiusDp.coerceIn(0f, minDim * 0.35f)
        val arcCutDp = safeRadius * 0.2929f
        val strokeClearance = if (hollowFont) outlineWidthDp.coerceIn(1f, 8f) * 0.6f else 0f
        val userPadding = cornerPaddingDp.coerceIn(0f, 24f)

        val cornerInsetDp = (arcCutDp + userPadding * 0.75f + strokeClearance)
            .coerceIn(4f, minDim * 0.22f)

        val badgeFontSp = (minDim * 0.078f).coerceIn(8.5f, 14f)
        val badgeTopPaddingDp = (safeRadius * 0.22f + userPadding * 0.3f).coerceIn(5f, minDim * 0.14f)
        val badgeStartPaddingDp = (safeRadius * 0.38f + userPadding * 0.3f + 2f)
            .coerceIn(8f, minDim * 0.20f)
        val badgeBottomDp = if (hasCornerBadge) {
            badgeTopPaddingDp + badgeFontSp * 1.15f + 2f
        } else {
            cornerInsetDp
        }
        val topReservedDp = maxOf(cornerInsetDp, badgeBottomDp)

        val safeWidthForGlyphs = (cardWidthDp - 2f * cornerInsetDp).coerceAtLeast(cardWidthDp * 0.42f)
        val maxByWidth = ((safeWidthForGlyphs - strokeClearance * 2f).coerceAtLeast(16f)) /
            (0.66f * digitCount.coerceAtLeast(1))
        val maxByHeight = ((cardHeightDp / 2f - topReservedDp - strokeClearance).coerceAtLeast(12f)) / 0.385f
        val maxBalance = minDim * if (hasCornerBadge) 0.54f else 0.58f
        val digitFontDp = minOf(maxByWidth, maxByHeight, maxBalance).coerceAtLeast(14f)

        return FlipCardMetrics(
            effectiveCornerRadiusDp = safeRadius,
            cornerInsetDp = cornerInsetDp,
            topReservedDp = topReservedDp,
            digitFontDp = digitFontDp,
            badgeFontSp = badgeFontSp,
            badgeStartPaddingDp = badgeStartPaddingDp,
            badgeTopPaddingDp = badgeTopPaddingDp
        )
    }

    fun computeMinimalFontDp(
        availableWidthDp: Float,
        availableHeightDp: Float,
        charCount: Int,
        clockScale: Float = 1.0f,
        hollowFont: Boolean = true,
        outlineWidthDp: Float = 3.0f,
        cornerPaddingDp: Float = 12f
    ): Float {
        val clampedScale = clockScale.coerceIn(0.65f, 1.15f)
        val insetH = maxOf(12f, cornerPaddingDp * 1.2f)
        val insetV = maxOf(10f, cornerPaddingDp)
        val safeW = (availableWidthDp - 2f * insetH).coerceAtLeast(80f)
        val safeH = (availableHeightDp - 2f * insetV).coerceAtLeast(60f)
        val strokeMargin = if (hollowFont) outlineWidthDp.coerceIn(1f, 8f) * 2f else 0f
        val widthUnits = if (charCount >= 8) 4.48f else 2.92f
        val maxByWidth = ((safeW - strokeMargin).coerceAtLeast(40f)) / widthUnits
        val maxByHeight = ((safeH - strokeMargin).coerceAtLeast(40f)) * 0.68f
        val hardMax = minOf(maxByWidth, maxByHeight).coerceAtLeast(24f)
        val scaleRatio = (clampedScale / 1.15f).coerceIn(0.55f, 0.98f)
        return hardMax * scaleRatio
    }

    fun computeFlipRowSize(
        availableWidthDp: Float,
        availableHeightDp: Float,
        cardCount: Int = 2,
        showDateBelow: Boolean = false,
        clockScale: Float = 1.0f,
        aspectRatio: Float = 1.02f,
        spacingDp: Float = 18f,
        cornerPaddingDp: Float = 12f,
        trailingWeight: Float = 0.68f
    ): FlipRowSize {
        val count = cardCount.coerceIn(2, 3)
        val weightSum = if (count == 3) 2f + trailingWeight else 2f
        val clampedScale = clockScale.coerceIn(0.65f, 1.15f)
        val insetH = maxOf(10f, cornerPaddingDp * 0.8f)
        val insetV = maxOf(8f, cornerPaddingDp * 0.7f)
        val dateReserve = if (showDateBelow) 42f else 12f
        val safeW = (availableWidthDp - 2f * insetH).coerceAtLeast(120f)
        val safeH = (availableHeightDp - 2f * insetV - dateReserve).coerceAtLeast(80f)
        val totalGap = spacingDp * (count - 1)
        val maxUnitWidthByW = ((safeW - totalGap).coerceAtLeast(60f)) / weightSum
        val maxUnitWidthByH = safeH * aspectRatio
        val maxPrimaryWidth = minOf(maxUnitWidthByW, maxUnitWidthByH)
        val scaleRatio = (clampedScale / 1.15f).coerceIn(0.55f, 0.96f)
        val primaryWidth = maxPrimaryWidth * scaleRatio
        val cardHeight = primaryWidth / aspectRatio
        val totalRowWidth = primaryWidth * weightSum + totalGap
        return FlipRowSize(
            rowWidthDp = totalRowWidth,
            cardWidthDp = primaryWidth,
            cardHeightDp = cardHeight
        )
    }
}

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
    data object PageChanged : HudEvent
}

fun reduceHudState(
    current: HudState,
    event: HudEvent
): HudState = when (current) {
    is HudState.Fullscreen -> when (event) {
        HudEvent.ScreenTapped -> HudState.Fullscreen(!current.showExitButton)
        HudEvent.AutoHideTimeout -> HudState.Fullscreen(showExitButton = false)
        HudEvent.ExitFullscreen -> HudState.Visible
        HudEvent.CloseSettings,
        HudEvent.EnterFullscreen,
        HudEvent.OpenSettings,
        HudEvent.PageChanged -> current
    }
    HudState.SettingsOpen -> when (event) {
        HudEvent.CloseSettings -> HudState.Visible
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.AutoHideTimeout,
        HudEvent.ExitFullscreen,
        HudEvent.OpenSettings,
        HudEvent.PageChanged,
        HudEvent.ScreenTapped -> current
    }
    HudState.Visible -> when (event) {
        HudEvent.ScreenTapped -> HudState.Hidden
        HudEvent.AutoHideTimeout -> HudState.Hidden
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.OpenSettings -> HudState.SettingsOpen
        HudEvent.CloseSettings,
        HudEvent.ExitFullscreen,
        HudEvent.PageChanged -> current
    }
    HudState.Hidden -> when (event) {
        HudEvent.ScreenTapped -> HudState.Visible
        HudEvent.PageChanged -> HudState.Visible
        HudEvent.EnterFullscreen -> HudState.Fullscreen(showExitButton = false)
        HudEvent.OpenSettings -> HudState.SettingsOpen
        HudEvent.AutoHideTimeout,
        HudEvent.CloseSettings,
        HudEvent.ExitFullscreen -> current
    }
}
