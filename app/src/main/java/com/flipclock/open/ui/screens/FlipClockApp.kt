package com.flipclock.open.ui.screens

import android.content.Context
import android.content.res.Configuration
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.BatteryManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryStd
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.AppMode
import com.flipclock.open.model.ClockSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FlipClockApp(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { AppMode.entries.size })
    val mode = AppMode.entries[pagerState.currentPage]

    var hudVisible by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.85f) }
    var burnInStep by remember { mutableIntStateOf(0) }
    var batteryPct by remember { mutableIntStateOf(readBatteryPercent(context)) }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 20) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { toneGenerator?.release() }
    }

    val flipSoundCallback: (() -> Unit)? = if (settings.soundEffects) {
        {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 18) }
        }
    } else {
        null
    }

    // Auto-hide bottom options & settings HUD after 3.5s only when horizontal (landscape)
    LaunchedEffect(mode, hudVisible, showSettings, isLandscape) {
        if (!isLandscape) {
            hudVisible = true
        } else if (hudVisible && !showSettings) {
            delay(3500L)
            hudVisible = false
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        hudVisible = true
    }

    // Periodic 1-2px OLED burn-in shift + battery refresh every 60 seconds
    LaunchedEffect(settings.oledBurnInProtection, settings.showBattery) {
        while (true) {
            batteryPct = readBatteryPercent(context)
            delay(60_000L)
            if (settings.oledBurnInProtection) {
                burnInStep = (burnInStep + 1) % 4
            } else {
                burnInStep = 0
            }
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
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        hudVisible = !hudVisible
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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shiftX, shiftY) }
        ) { page ->
            when (AppMode.entries[page]) {
                AppMode.CLOCK -> ClockScreen(
                    settings = settings,
                    digitColor = digitColor,
                    onFlipSound = flipSoundCallback
                )
                AppMode.TIMER -> TimerScreen(
                    settings = settings,
                    digitColor = digitColor,
                    onScreenTap = { hudVisible = !hudVisible }
                )
                AppMode.ALARM -> AlarmScreen(settings = settings, digitColor = digitColor)
                AppMode.STOPWATCH -> StopwatchScreen(
                    settings = settings,
                    digitColor = digitColor,
                    onScreenTap = { hudVisible = !hudVisible }
                )
            }
        }

        // Top-left subtle battery indicator
        if (settings.showBattery) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryStd,
                    contentDescription = "Battery",
                    tint = digitColor.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$batteryPct%",
                    color = digitColor.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Top-right Settings button
        AnimatedVisibility(
            visible = hudVisible || !isLandscape,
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
            visible = hudVisible || !isLandscape,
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
                AppMode.entries.forEachIndexed { index, item ->
                    val icon = when (item) {
                        AppMode.CLOCK -> Icons.Default.AccessTime
                        AppMode.TIMER -> Icons.Default.HourglassBottom
                        AppMode.ALARM -> Icons.Default.Alarm
                        AppMode.STOPWATCH -> Icons.Default.Timer
                    }
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            hudVisible = true
                            scope.launch { pagerState.animateScrollToPage(index) }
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

private fun readBatteryPercent(context: Context): Int {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    return bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
}
