package com.flipclock.open

import com.flipclock.open.model.ClockLayoutCalculator
import com.flipclock.open.model.ClockSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockAppearanceTest {

    @Test
    fun defaultSettings_enableHollowOutlineAndCornerControls() {
        val defaults = ClockSettings()
        assertTrue(defaults.hollowFont)
        assertTrue(defaults.showCardBackground)
        assertTrue(defaults.showCornerBadge)
        assertEquals(3.0f, defaults.outlineWidthDp, 0.01f)
        assertEquals(16f, defaults.cardCornerRadiusDp, 0.01f)
        assertEquals(12f, defaults.cornerPaddingDp, 0.01f)
    }

    @Test
    fun flipCardMetrics_preventDigitOverlapWithCornersAndAmPmBadge() {
        val roundedWithBadge = ClockLayoutCalculator.computeCardMetrics(
            cardWidthDp = 96f,
            cardHeightDp = 94f,
            digitCount = 2,
            cornerRadiusDp = 24f,
            cornerPaddingDp = 12f,
            outlineWidthDp = 4f,
            hollowFont = true,
            hasCornerBadge = true
        )

        val arcCutDp = roundedWithBadge.effectiveCornerRadiusDp * 0.293f
        val estimatedDigitWidth = roundedWithBadge.digitFontDp * 1.24f + 4f
        val digitLeftEdge = (96f - estimatedDigitWidth) / 2f
        val digitTopEdge = (94f / 2f) - (roundedWithBadge.digitFontDp * 0.37f)
        val badgeBottomEdge = roundedWithBadge.badgeTopPaddingDp + (roundedWithBadge.badgeFontSp * 1.15f)

        assertTrue(
            "Digit left edge ($digitLeftEdge) must clear rounded corner arc ($arcCutDp)",
            digitLeftEdge > arcCutDp + 2f
        )
        assertTrue(
            "Digit top edge ($digitTopEdge) must clear corner AM/PM badge bottom ($badgeBottomEdge)",
            digitTopEdge >= badgeBottomEdge
        )
    }

    @Test
    fun flipCardMetrics_zeroCornerRadiusRemovesRounding() {
        val sharpCard = ClockLayoutCalculator.computeCardMetrics(
            cardWidthDp = 200f,
            cardHeightDp = 196f,
            digitCount = 2,
            cornerRadiusDp = 0f,
            cornerPaddingDp = 12f,
            outlineWidthDp = 3f,
            hollowFont = true,
            hasCornerBadge = false
        )

        assertEquals(0f, sharpCard.effectiveCornerRadiusDp, 0.01f)
        assertTrue(sharpCard.digitFontDp > 0f)
    }

    @Test
    fun minimalClockFont_neverOverflowsViewportCornersAtMaxScale() {
        val portraitFont = ClockLayoutCalculator.computeMinimalFontDp(
            availableWidthDp = 312f,
            availableHeightDp = 640f,
            charCount = 8,
            clockScale = 1.15f,
            hollowFont = true,
            outlineWidthDp = 5f,
            cornerPaddingDp = 12f
        )
        val landscapeFont = ClockLayoutCalculator.computeMinimalFontDp(
            availableWidthDp = 752f,
            availableHeightDp = 336f,
            charCount = 5,
            clockScale = 1.15f,
            hollowFont = true,
            outlineWidthDp = 5f,
            cornerPaddingDp = 12f
        )

        // Conservative upper bound for "88:88:88" with 5dp outer stroke inside portrait width
        assertTrue("Portrait 8-char font $portraitFont must fit within 312dp", portraitFont * 4.3f < 280f)
        assertTrue("Landscape 5-char font $landscapeFont must fit within 336dp height", landscapeFont * 0.85f < 300f)
    }

    @Test
    fun flipRowLayout_keepsAllCardsWithinAvailableBoundsAtMaxScale() {
        val weightedRow = ClockLayoutCalculator.computeFlipRowSize(
            availableWidthDp = 752f,
            availableHeightDp = 336f,
            cardCount = 3,
            showDateBelow = true,
            clockScale = 1.15f,
            spacingDp = 18f,
            cornerPaddingDp = 12f,
            trailingWeight = 0.68f
        )

        assertTrue("Weighted row width ${weightedRow.rowWidthDp} must fit within 752dp", weightedRow.rowWidthDp <= 752f)
        assertTrue(
            "Card height ${weightedRow.cardHeightDp} must leave room for date and insets in 336dp",
            weightedRow.cardHeightDp <= 280f
        )

        val equalRow = ClockLayoutCalculator.computeFlipRowSize(
            availableWidthDp = 752f,
            availableHeightDp = 336f,
            cardCount = 3,
            showDateBelow = true,
            clockScale = 1.15f,
            spacingDp = 18f,
            cornerPaddingDp = 12f,
            trailingWeight = 1.0f
        )

        val totalWidth = equalRow.cardWidthDp * 3 + 18f * 2
        assertTrue("Equal row width $totalWidth must fit within 752dp", totalWidth <= 752f)
    }
}
