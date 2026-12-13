package com.flipclock.open.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.flipclock.open.alarm.LiveTimerService
import com.flipclock.open.data.SettingsStore
import com.flipclock.open.model.ClockLayoutCalculator
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
import com.flipclock.open.ui.components.clockDigitTextStyle
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen(
    settings: ClockSettings,
    digitColor: Color,
    isFullscreen: Boolean = false,
    onScreenTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }

    val (savedBaseMs, savedElapsedMs, savedRunning) = remember { store.loadStopwatchState() }
    val initialElapsed = remember {
        if (savedRunning && savedBaseMs > 0L) {
            (System.currentTimeMillis() - savedBaseMs).coerceAtLeast(0L)
        } else {
            savedElapsedMs.coerceAtLeast(0L)
        }
    }

    var elapsedMillis by remember { mutableLongStateOf(initialElapsed) }
    var isRunning by remember { mutableStateOf(savedRunning) }
    var controlsVisible by remember { mutableStateOf(true) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val baseStart = System.currentTimeMillis() - elapsedMillis
        store.saveStopwatchState(baseStart, elapsedMillis, true)
        LiveTimerService.startStopwatch(context, baseStart)
        while (isRunning) {
            elapsedMillis = System.currentTimeMillis() - baseStart
            delay(200L)
        }
    }

    LaunchedEffect(isRunning, controlsVisible) {
        if (isRunning && controlsVisible) {
            delay(3000L)
            controlsVisible = false
        }
    }

    val totalSeconds = elapsedMillis / 1000L
    val hrs = (totalSeconds / 3600L).toString().padStart(2, '0')
    val mins = ((totalSeconds % 3600L) / 60L).toString().padStart(2, '0')
    val secs = (totalSeconds % 60L).toString().padStart(2, '0')
    val cardColor = if (settings.amoledBlack) Color(0xFF161618) else Color(0xFF1F1F23)
    val backdropColor = if (settings.amoledBlack) Color.Black else Color(0xFF0C0C0E)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isFullscreen) {
                detectTapGestures(onTap = {
                    if (!isFullscreen) {
                        controlsVisible = !controlsVisible
                    }
                    onScreenTap?.invoke()
                })
            }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight
        val density = LocalDensity.current
        val safeHeight = (boxMaxHeight.value - 84f).coerceAtLeast(100f)
        val minimalFontDp = ClockLayoutCalculator.computeMinimalFontDp(
            availableWidthDp = boxMaxWidth.value,
            availableHeightDp = safeHeight,
            charCount = 8,
            clockScale = settings.clockScale,
            hollowFont = settings.hollowFont,
            outlineWidthDp = settings.outlineWidthDp,
            cornerPaddingDp = settings.cornerPaddingDp
        )
        val minimalFontSize = with(density) { minimalFontDp.dp.toSp() }

        Box(
            modifier = Modifier.align(Alignment.Center)
        ) {
            if (settings.clockStyle == ClockStyle.FULLSCREEN_MINIMAL) {
                Text(
                    text = "$hrs:$mins:$secs",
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
            } else {
                val formatted = TimeFormatter.formatStopwatch(elapsedMillis)
                val rowSize = ClockLayoutCalculator.computeFlipRowSize(
                    availableWidthDp = boxMaxWidth.value,
                    availableHeightDp = safeHeight,
                    cardCount = 3,
                    showDateBelow = false,
                    clockScale = settings.clockScale,
                    aspectRatio = 1f,
                    spacingDp = 12f,
                    cornerPaddingDp = settings.cornerPaddingDp,
                    trailingWeight = 0.75f
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(rowSize.rowWidthDp.dp)
                ) {
                    FlipCard(
                        value = formatted.primary,
                        cardColor = cardColor,
                        backdropColor = backdropColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        showCardBackground = settings.showCardBackground,
                        hollowFont = settings.hollowFont,
                        outlineWidthDp = settings.outlineWidthDp,
                        cornerPaddingDp = settings.cornerPaddingDp,
                        cornerRadius = settings.cardCornerRadiusDp.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                    FlipCard(
                        value = formatted.secondary,
                        cardColor = cardColor,
                        backdropColor = backdropColor,
                        digitColor = digitColor,
                        showFlaps = settings.showFlaps,
                        showCardBackground = settings.showCardBackground,
                        hollowFont = settings.hollowFont,
                        outlineWidthDp = settings.outlineWidthDp,
                        cornerPaddingDp = settings.cornerPaddingDp,
                        cornerRadius = settings.cardCornerRadiusDp.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                    FlipCard(
                        value = formatted.tertiary ?: "00",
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
                            .weight(0.75f)
                            .aspectRatio(1f)
                    )
                }
            }
        }

        // 1:1 Reference Bottom Control Bar: ( ■ )   ( ▶ )
        AnimatedVisibility(
            visible = !isFullscreen && (controlsVisible || !isRunning),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 76.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        isRunning = false
                        elapsedMillis = 0L
                        store.saveStopwatchState(0L, 0L, false)
                        LiveTimerService.stop(context)
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2C))
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop and reset",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = {
                        if (isRunning) {
                            isRunning = false
                            store.saveStopwatchState(0L, elapsedMillis, false)
                            LiveTimerService.stop(context)
                        } else {
                            isRunning = true
                        }
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2C))
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
