package com.flipclock.open.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.flipclock.open.model.AppMode
import com.flipclock.open.model.ClockSettings
import kotlinx.coroutines.delay

@Composable
fun FlipClockApp(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    var mode by remember { mutableStateOf(AppMode.CLOCK) }
    var hudVisible by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.85f) }
    var burnInStep by remember { mutableIntStateOf(0) }

    // Auto-hide HUD in pure Clock mode for distraction-free Fliqlo look
    LaunchedEffect(mode, hudVisible, showSettings) {
        if (mode == AppMode.CLOCK && hudVisible && !showSettings) {
            delay(4000L)
            hudVisible = false
        }
    }

    // Periodic 1-2px OLED burn-in shift every 60 seconds
    LaunchedEffect(settings.oledBurnInProtection) {
        if (!settings.oledBurnInProtection) {
            burnInStep = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(60_000L)
            burnInStep = (burnInStep + 1) % 4
        }
    }

    val shiftX = when (burnInStep) {
        1 -> 2
        3 -> -2
        else -> 0
    }
    val shiftY = when (burnInStep) {
        2 -> 2
        3 -> -2
        else -> 0
    }

    val backgroundColor = if (settings.amoledBlack) Color.Black else Color(0xFF0E0E10)
    val digitColor = Color(settings.accentTheme.hex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .systemBarsPadding()
            .pointerInput(mode) {
                detectTapGestures(
                    onTap = {
                        if (mode == AppMode.CLOCK) {
                            hudVisible = !hudVisible
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    brightness = (brightness - dragAmount / 1200f).coerceIn(0.05f, 1.0f)
                    onBrightnessChange(brightness)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shiftX, shiftY) }
        ) {
            when (mode) {
                AppMode.CLOCK -> ClockScreen(settings = settings, digitColor = digitColor)
                AppMode.TIMER -> TimerScreen(settings = settings, digitColor = digitColor)
                AppMode.ALARM -> AlarmScreen(settings = settings, digitColor = digitColor)
                AppMode.STOPWATCH -> StopwatchScreen(settings = settings, digitColor = digitColor)
            }
        }

        // Top-right Settings button
        AnimatedVisibility(
            visible = hudVisible || mode != AppMode.CLOCK,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Surface(
                color = Color(0xFF1A1A1D).copy(alpha = 0.85f),
                shape = RoundedCornerShape(14.dp)
            ) {
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White
                    )
                }
            }
        }

        // Bottom Navigation Bar
        AnimatedVisibility(
            visible = hudVisible || mode != AppMode.CLOCK,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            NavigationBar(
                containerColor = Color(0xFF161619).copy(alpha = 0.92f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AppMode.entries.forEach { item ->
                    val icon = when (item) {
                        AppMode.CLOCK -> Icons.Default.AccessTime
                        AppMode.TIMER -> Icons.Default.HourglassBottom
                        AppMode.ALARM -> Icons.Default.Alarm
                        AppMode.STOPWATCH -> Icons.Default.Timer
                    }
                    NavigationBarItem(
                        selected = mode == item,
                        onClick = {
                            mode = item
                            hudVisible = true
                        },
                        icon = { Icon(icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            onUpdate = onUpdateSettings,
            onDismiss = { showSettings = false }
        )
    }
}
