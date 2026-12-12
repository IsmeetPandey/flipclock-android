package com.flipclock.open.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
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
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = settings.clockScale
                scaleY = settings.clockScale
            }
        ) {
            if (settings.clockStyle == ClockStyle.FULLSCREEN_MINIMAL) {
                val timeText = if (settings.showSeconds) {
                    "${formatted.hours}:${formatted.minutes}:${formatted.seconds}"
                } else {
                    "${formatted.hours}:${formatted.minutes}"
                }
                val factor = if (settings.showSeconds) 0.22f else 0.32f
                val minimalFontSize = with(density) {
                    (minOf(boxMaxWidth * factor, boxMaxHeight * 0.62f)).toSp()
                }
                Text(
                    text = timeText,
                    color = digitColor,
                    style = TextStyle(
                        fontSize = minimalFontSize,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.SansSerif,
                        fontFeatureSettings = "tnum",
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 1,
                    softWrap = false
                )
                if (!settings.is24Hour && formatted.amPm != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatted.amPm,
                        color = digitColor.copy(alpha = 0.65f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 3.sp
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(if (settings.showSeconds) 0.90f else 0.78f)
                ) {
                    FlipCard(
                        value = formatted.hours,
                        cardColor = cardColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        cornerBadge = formatted.amPm,
                        onFlip = onFlipSound,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.02f)
                    )
                    FlipCard(
                        value = formatted.minutes,
                        cardColor = cardColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        onFlip = onFlipSound,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.02f)
                    )
                    if (settings.showSeconds) {
                        FlipCard(
                            value = formatted.seconds,
                            cardColor = cardColor,
                            digitColor = digitColor.copy(alpha = 0.85f),
                            showFlaps = settings.showFlaps,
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
