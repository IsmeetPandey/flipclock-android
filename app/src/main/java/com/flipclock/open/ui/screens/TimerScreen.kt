package com.flipclock.open.ui.screens

import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.PomodoroPhase
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(
    settings: ClockSettings,
    digitColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSeconds by remember { mutableLongStateOf(25L * 60L) }
    var remainingSeconds by remember { mutableLongStateOf(25L * 60L) }
    var isRunning by remember { mutableStateOf(false) }
    var pomodoroEnabled by remember { mutableStateOf(false) }
    var pomodoroPhase by remember { mutableStateOf(PomodoroPhase.FOCUS) }
    var completedFocusCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val endTimeMillis = System.currentTimeMillis() + remainingSeconds * 1000L
        while (isRunning) {
            val left = ((endTimeMillis - System.currentTimeMillis()) + 999L) / 1000L
            if (left <= 0L) {
                remainingSeconds = 0L
                isRunning = false
                notifyTimerComplete(context)
                if (pomodoroEnabled) {
                    if (pomodoroPhase == PomodoroPhase.FOCUS) {
                        completedFocusCount += 1
                        pomodoroPhase = if (completedFocusCount % 4 == 0) {
                            PomodoroPhase.LONG_BREAK
                        } else {
                            PomodoroPhase.SHORT_BREAK
                        }
                    } else {
                        pomodoroPhase = PomodoroPhase.FOCUS
                    }
                    selectedSeconds = pomodoroPhase.defaultSeconds.toLong()
                    remainingSeconds = selectedSeconds
                }
                break
            }
            remainingSeconds = left
            delay(250L)
        }
    }

    val formatted = TimeFormatter.formatCountdown(remainingSeconds)
    val cardColor = if (settings.amoledBlack) Color(0xFF161618) else Color(0xFF1F1F23)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (pomodoroEnabled) {
            Text(
                text = "POMODORO • ${pomodoroPhase.label.uppercase()}",
                color = digitColor.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            FlipCard(
                value = formatted.primary,
                cardColor = cardColor,
                digitColor = digitColor,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            )
            FlipCard(
                value = formatted.secondary,
                cardColor = cardColor,
                digitColor = digitColor,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            )
            if (formatted.tertiary != null) {
                FlipCard(
                    value = formatted.tertiary,
                    cardColor = cardColor,
                    digitColor = digitColor.copy(alpha = 0.85f),
                    modifier = Modifier
                        .weight(0.75f)
                        .aspectRatio(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val presets = listOf(1, 5, 15, 25, 45)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { mins ->
                val secs = mins * 60L
                FilterChip(
                    selected = !pomodoroEnabled && selectedSeconds == secs,
                    onClick = {
                        isRunning = false
                        pomodoroEnabled = false
                        selectedSeconds = secs
                        remainingSeconds = secs
                    },
                    label = { Text("${mins}m") }
                )
            }
            FilterChip(
                selected = pomodoroEnabled,
                onClick = {
                    isRunning = false
                    pomodoroEnabled = !pomodoroEnabled
                    if (pomodoroEnabled) {
                        pomodoroPhase = PomodoroPhase.FOCUS
                        selectedSeconds = pomodoroPhase.defaultSeconds.toLong()
                        remainingSeconds = selectedSeconds
                    }
                },
                label = { Text("Pomodoro") }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    isRunning = false
                    remainingSeconds = (remainingSeconds - 60L).coerceAtLeast(60L)
                    selectedSeconds = remainingSeconds
                },
                enabled = !isRunning,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("-1m")
            }

            Button(
                onClick = {
                    if (remainingSeconds == 0L) {
                        remainingSeconds = selectedSeconds
                    }
                    isRunning = !isRunning
                },
                colors = ButtonDefaults.buttonColors(containerColor = digitColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start",
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRunning) "Pause" else "Start",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    remainingSeconds = selectedSeconds
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset")
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    remainingSeconds += 60L
                    selectedSeconds = remainingSeconds
                },
                enabled = !isRunning,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("+1m")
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
