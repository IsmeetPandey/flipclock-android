package com.flipclock.open.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.TimeFormatter
import com.flipclock.open.ui.components.FlipCard
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen(
    settings: ClockSettings,
    digitColor: Color,
    modifier: Modifier = Modifier
) {
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val baseStart = System.currentTimeMillis() - elapsedMillis
        while (isRunning) {
            elapsedMillis = System.currentTimeMillis() - baseStart
            delay(40L)
        }
    }

    val formatted = TimeFormatter.formatStopwatch(elapsedMillis)
    val cardColor = if (settings.amoledBlack) Color(0xFF161618) else Color(0xFF1F1F23)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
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
            FlipCard(
                value = formatted.tertiary ?: "00",
                cardColor = cardColor,
                digitColor = digitColor.copy(alpha = 0.85f),
                modifier = Modifier
                    .weight(0.75f)
                    .aspectRatio(1f)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (isRunning) {
                        laps.add(0, elapsedMillis)
                    } else {
                        elapsedMillis = 0L
                        laps.clear()
                    }
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Flag else Icons.Default.Refresh,
                    contentDescription = if (isRunning) "Lap" else "Reset"
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRunning) "Lap" else "Reset")
            }

            Button(
                onClick = { isRunning = !isRunning },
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
        }

        if (laps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(140.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(laps) { index, lapMillis ->
                    val lapFmt = TimeFormatter.formatStopwatch(lapMillis)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Lap ${laps.size - index}",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${lapFmt.primary}:${lapFmt.secondary}.${lapFmt.tertiary}",
                            color = digitColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
