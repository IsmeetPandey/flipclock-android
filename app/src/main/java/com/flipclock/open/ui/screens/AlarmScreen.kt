package com.flipclock.open.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.flipclock.open.alarm.AlarmScheduler
import com.flipclock.open.data.SettingsStore
import com.flipclock.open.model.AlarmItem
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.TimeFormatter
import java.time.DayOfWeek

@Composable
fun AlarmScreen(
    settings: ClockSettings,
    digitColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    var alarms by remember { mutableStateOf(store.loadAlarms()) }
    var showAddDialog by remember { mutableStateOf(false) }

    fun updateAlarms(newList: List<AlarmItem>) {
        alarms = newList
        store.saveAlarms(newList)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (alarms.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NO ALARMS SET",
                    color = digitColor.copy(alpha = 0.6f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap + to schedule an exact alarm",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 72.dp)
            ) {
                items(alarms, key = { it.id }) { alarm ->
                    val cardBg = if (settings.amoledBlack) Color(0xFF141416) else Color(0xFF1E1E22)
                    val displayHour = if (settings.is24Hour) {
                        alarm.hour24.toString().padStart(2, '0')
                    } else {
                        val h = alarm.hour24 % 12
                        (if (h == 0) 12 else h).toString().padStart(2, '0')
                    }
                    val amPm = if (settings.is24Hour) "" else if (alarm.hour24 < 12) " AM" else " PM"

                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$displayHour:${alarm.minute.toString().padStart(2, '0')}",
                                        color = if (alarm.enabled) digitColor else Color.Gray,
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (amPm.isNotEmpty()) {
                                        Text(
                                            text = amPm,
                                            color = if (alarm.enabled) digitColor.copy(alpha = 0.7f) else Color.Gray,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 5.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${alarm.label} • ${TimeFormatter.formatRepeatSummary(alarm.repeatDays)}",
                                    color = Color(0xFF9E9EA6),
                                    fontSize = 13.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    AlarmScheduler.cancel(context, alarm.id)
                                    updateAlarms(alarms.filterNot { it.id == alarm.id })
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete alarm",
                                        tint = Color(0xFF8E8E93)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { checked ->
                                        val updated = alarm.copy(enabled = checked)
                                        if (checked) {
                                            AlarmScheduler.schedule(context, updated)
                                        } else {
                                            AlarmScheduler.cancel(context, updated.id)
                                        }
                                        updateAlarms(alarms.map { if (it.id == alarm.id) updated else it })
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = digitColor,
            contentColor = Color.Black,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 64.dp, end = 4.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add alarm")
        }
    }

    if (showAddDialog) {
        AddAlarmDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newAlarm ->
                AlarmScheduler.schedule(context, newAlarm)
                updateAlarms(alarms + newAlarm)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(0) }
    var label by remember { mutableStateOf("Wake up") }
    var repeatDays by remember { mutableStateOf(emptySet<DayOfWeek>()) }
    var vibrate by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A1D),
        title = { Text("New Alarm", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        TextButton(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                        Text(
                            text = hour.toString().padStart(2, '0'),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { hour = (hour + 23) % 24 }) { Text("-") }
                    }
                    Text(":", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        TextButton(onClick = { minute = (minute + 5) % 60 }) { Text("+5") }
                        Text(
                            text = minute.toString().padStart(2, '0'),
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { minute = (minute + 55) % 60 }) { Text("-5") }
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { day ->
                        val selected = day in repeatDays
                        FilterChip(
                            selected = selected,
                            onClick = {
                                repeatDays = if (selected) repeatDays - day else repeatDays + day
                            },
                            label = { Text(day.name.take(2)) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Vibrate", color = Color.White)
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                onSave(
                    AlarmItem(
                        id = id,
                        hour24 = hour,
                        minute = minute,
                        label = label.ifBlank { "Alarm" },
                        enabled = true,
                        repeatDays = repeatDays,
                        vibrate = vibrate
                    )
                )
            }) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
