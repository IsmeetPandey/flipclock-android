package com.flipclock.open.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.ClockLayoutCalculator
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
import com.flipclock.open.ui.components.clockDigitTextStyle
import kotlinx.coroutines.delay
import java.time.ZonedDateTime

@Composable
fun ClockScreen(
    settings: ClockSettings,
    digitColor: Color,
    onFlipSound: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            val millisToNextSecond = 1000L - (now.nano / 1_000_000L)
            delay(millisToNextSecond.coerceIn(50L, 1000L))
        }
    }

    val formatted = TimeFormatter.formatClock(now, settings.is24Hour)
    val cardColor = if (settings.amoledBlack) Color(0xFF161618) else Color(0xFF1F1F23)
    val backdropColor = if (settings.amoledBlack) Color.Black else Color(0xFF0C0C0E)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight
        val density = LocalDensity.current

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (settings.clockStyle == ClockStyle.FULLSCREEN_MINIMAL) {
                val timeText = if (settings.showSeconds) {
                    "${formatted.hours}:${formatted.minutes}:${formatted.seconds}"
                } else {
                    "${formatted.hours}:${formatted.minutes}"
                }
                val dateReserveDp = if (settings.showDate) 34f else 0f
                val amPmReserveDp = if (!settings.is24Hour && settings.showCornerBadge && formatted.amPm != null) 28f else 0f
                val minimalFontDp = ClockLayoutCalculator.computeMinimalFontDp(
                    availableWidthDp = boxMaxWidth.value,
                    availableHeightDp = (boxMaxHeight.value - dateReserveDp - amPmReserveDp).coerceAtLeast(80f),
                    charCount = timeText.length,
                    clockScale = settings.clockScale,
                    hollowFont = settings.hollowFont,
                    outlineWidthDp = settings.outlineWidthDp,
                    cornerPaddingDp = settings.cornerPaddingDp
                )
                val minimalFontSize = with(density) { minimalFontDp.dp.toSp() }
                Text(
                    text = timeText,
                    color = digitColor,
                    style = clockDigitTextStyle(
                        fontSize = minimalFontSize,
                        digitFontDp = minimalFontDp,
                        density = density,
                        hollowFont = settings.hollowFont,
                        outlineWidthDp = settings.outlineWidthDp
                    ),
                    maxLines = 1,
                    softWrap = false
                )
                if (!settings.is24Hour && settings.showCornerBadge && formatted.amPm != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatted.amPm,
                        color = digitColor.copy(alpha = 0.65f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 3.sp
                    )
                }
            } else {
                val rowSize = ClockLayoutCalculator.computeFlipRowSize(
                    availableWidthDp = boxMaxWidth.value,
                    availableHeightDp = boxMaxHeight.value,
                    cardCount = if (settings.showSeconds) 3 else 2,
                    showDateBelow = settings.showDate,
                    clockScale = settings.clockScale,
                    aspectRatio = 1.02f,
                    spacingDp = 18f,
                    cornerPaddingDp = settings.cornerPaddingDp,
                    trailingWeight = 0.68f
                )
                val badgeText = if (settings.showCornerBadge) formatted.amPm else null
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(rowSize.rowWidthDp.dp)
                ) {
                    FlipCard(
                        value = formatted.hours,
                        cardColor = cardColor,
                        backdropColor = backdropColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        showCardBackground = settings.showCardBackground,
                        hollowFont = settings.hollowFont,
                        outlineWidthDp = settings.outlineWidthDp,
                        cornerPaddingDp = settings.cornerPaddingDp,
                        cornerRadius = settings.cardCornerRadiusDp.dp,
                        cornerBadge = badgeText,
                        onFlip = onFlipSound,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.02f)
                    )
                    FlipCard(
                        value = formatted.minutes,
                        cardColor = cardColor,
                        backdropColor = backdropColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        showCardBackground = settings.showCardBackground,
                        hollowFont = settings.hollowFont,
                        outlineWidthDp = settings.outlineWidthDp,
                        cornerPaddingDp = settings.cornerPaddingDp,
                        cornerRadius = settings.cardCornerRadiusDp.dp,
                        onFlip = onFlipSound,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.02f)
                    )
                    if (settings.showSeconds) {
                        FlipCard(
                            value = formatted.seconds,
                            cardColor = cardColor,
                            backdropColor = backdropColor,
                            digitColor = digitColor.copy(alpha = 0.85f),
                            showFlaps = settings.showFlaps,
                            showCardBackground = settings.showCardBackground,
                            hollowFont = settings.hollowFont,
                            outlineWidthDp = settings.outlineWidthDp,
                            cornerPaddingDp = settings.cornerPaddingDp,
                            cornerRadius = settings.cardCornerRadiusDp.dp,
                            modifier = Modifier
                                .weight(0.68f)
                                .aspectRatio(1.02f)
                        )
                    }
                }
            }

            if (settings.showDate) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = formatted.dateLine,
                    color = digitColor.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp
                )
            }
        }
    }
}
