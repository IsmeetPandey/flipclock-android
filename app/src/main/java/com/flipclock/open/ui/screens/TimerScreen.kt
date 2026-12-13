package com.flipclock.open.ui.screens

import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.alarm.LiveTimerService
import com.flipclock.open.data.SettingsStore
import com.flipclock.open.model.ClockLayoutCalculator
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import com.flipclock.open.model.PomodoroPhase
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
import com.flipclock.open.ui.components.clockDigitTextStyle
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    settings: ClockSettings,
    digitColor: Color,
    isFullscreen: Boolean = false,
    onScreenTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }

    val (savedEndMs, savedRemSec, savedRunning) = remember { store.loadTimerState() }
    val savedPhase = remember {
        val name = store.loadTimerPhaseName()
        PomodoroPhase.entries.firstOrNull { it.name == name } ?: PomodoroPhase.FOCUS
    }
    var focusNumber by remember { mutableIntStateOf(store.loadFocusCount().coerceAtLeast(1)) }
    var pomodoroPhase by remember { mutableStateOf(savedPhase) }

    val expiredInBackground = remember {
        savedRunning && savedEndMs <= System.currentTimeMillis()
    }
    val initialRemaining = remember {
        when {
            savedRunning && savedEndMs > System.currentTimeMillis() ->
                ((savedEndMs - System.currentTimeMillis()) + 999L) / 1000L
            expiredInBackground -> savedPhase.defaultSeconds.toLong()
            else -> savedRemSec.coerceAtLeast(60L)
        }
    }

    var remainingSeconds by remember { mutableLongStateOf(initialRemaining) }
    var isRunning by remember { mutableStateOf(savedRunning && !expiredInBackground && initialRemaining > 0L) }
    var controlsVisible by remember { mutableStateOf(true) }

    fun persistPausedState(rem: Long = remainingSeconds) {
        store.saveTimerState(0L, rem, false, focusNumber, pomodoroPhase.name)
    }

    fun toggleRunning() {
        if (isRunning) {
            isRunning = false
            persistPausedState()
            LiveTimerService.stop(context)
        } else {
            if (remainingSeconds <= 0L) {
                remainingSeconds = pomodoroPhase.defaultSeconds.toLong()
            }
            isRunning = true
        }
    }

    fun advancePhase() {
        isRunning = false
        LiveTimerService.stop(context)
        if (pomodoroPhase == PomodoroPhase.FOCUS) {
            pomodoroPhase = if (focusNumber % 4 == 0) PomodoroPhase.LONG_BREAK else PomodoroPhase.SHORT_BREAK
        } else {
            focusNumber += 1
            pomodoroPhase = PomodoroPhase.FOCUS
        }
        remainingSeconds = pomodoroPhase.defaultSeconds.toLong()
        persistPausedState(remainingSeconds)
        controlsVisible = true
    }

    // If a timer expired while the app was closed, advance cleanly to the next phase once
    LaunchedEffect(Unit) {
        if (expiredInBackground) {
            advancePhase()
        }
    }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val endTimeMillis = System.currentTimeMillis() + remainingSeconds * 1000L
        store.saveTimerState(endTimeMillis, remainingSeconds, true, focusNumber, pomodoroPhase.name)
        val label = if (pomodoroPhase == PomodoroPhase.FOCUS) "Focus $focusNumber" else pomodoroPhase.label
        LiveTimerService.startTimer(context, endTimeMillis, label)
        while (isRunning) {
            val left = ((endTimeMillis - System.currentTimeMillis()) + 999L) / 1000L
            if (left <= 0L) {
                remainingSeconds = 0L
                isRunning = false
                LiveTimerService.stop(context)
                notifyTimerComplete(context)
                advancePhase()
                break
            }
            remainingSeconds = left
            delay(250L)
        }
    }

    LaunchedEffect(isRunning, controlsVisible) {
        if (isRunning && controlsVisible) {
            delay(3000L)
            controlsVisible = false
        }
    }

    val hrs = (remainingSeconds / 3600L).toString().padStart(2, '0')
    val mins = ((remainingSeconds % 3600L) / 60L).toString().padStart(2, '0')
    val secs = (remainingSeconds % 60L).toString().padStart(2, '0')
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
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight
        val density = LocalDensity.current
        val timerSafeHeight = (boxMaxHeight.value - 84f).coerceAtLeast(100f)
        val minimalFontDp = ClockLayoutCalculator.computeMinimalFontDp(
            availableWidthDp = boxMaxWidth.value,
            availableHeightDp = timerSafeHeight,
            charCount = 8,
            clockScale = settings.clockScale,
            hollowFont = settings.hollowFont,
            outlineWidthDp = settings.outlineWidthDp,
            cornerPaddingDp = settings.cornerPaddingDp
        )
        val minimalFontSize = with(density) { minimalFontDp.dp.toSp() }

        // Center HH:MM:SS display (1:1 reference style or Flip Cards)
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
                val formatted = TimeFormatter.formatCountdown(remainingSeconds)
                val rowSize = ClockLayoutCalculator.computeFlipRowSize(
                    availableWidthDp = boxMaxWidth.value,
                    availableHeightDp = timerSafeHeight,
                    cardCount = if (formatted.tertiary != null) 3 else 2,
                    showDateBelow = false,
                    clockScale = settings.clockScale,
                    aspectRatio = 1.05f,
                    spacingDp = 16f,
                    cornerPaddingDp = settings.cornerPaddingDp,
                    trailingWeight = 0.75f
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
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
                            .aspectRatio(1.05f)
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
                            .aspectRatio(1.05f)
                    )
                    if (formatted.tertiary != null) {
                        FlipCard(
                            value = formatted.tertiary,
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
                                .aspectRatio(1.05f)
                        )
                    }
                }
            }
        }

        // 1:1 Reference Bottom Control Bar: ( >| )   Focus 1   ( ▶ )
        AnimatedVisibility(
            visible = !isFullscreen && (controlsVisible || !isRunning),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 76.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { advancePhase() },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C2C2C))
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next phase",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Text(
                        text = if (pomodoroPhase == PomodoroPhase.FOCUS) "Focus $focusNumber" else pomodoroPhase.label,
                        color = digitColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )

                    IconButton(
                        onClick = { toggleRunning() },
                        modifier = Modifier
                            .size(50.dp)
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
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Fullscreen Pomodoro Controls: Next ( >| ) + Play / Pause ( ▶ / ❚❚ )
        AnimatedVisibility(
            visible = isFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { advancePhase() },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2C).copy(alpha = 0.92f))
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next phase",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = { toggleRunning() },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2C).copy(alpha = 0.92f))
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

private fun notifyTimerComplete(context: Context) {
    try {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneManager.getRingtone(context, uri)?.play()
    } catch (_: Exception) {
    }
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(500L, VibrationEffect.DEFAULT_AMPLITUDE))
    } catch (_: Exception) {
    }
}
