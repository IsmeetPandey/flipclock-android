package com.flipclock.open.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.flipclock.open.MainActivity
import com.flipclock.open.model.AlarmItem
import com.flipclock.open.model.TimeFormatter
import java.time.ZonedDateTime

object AlarmScheduler {

    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_ALARM_VIBRATE = "extra_alarm_vibrate"

    fun schedule(context: Context, alarm: AlarmItem) {
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            return
        }
        val triggerAtMillis = TimeFormatter.computeNextTriggerMillis(alarm, ZonedDateTime.now())
        scheduleAtMillis(context, alarm.id, alarm.label, alarm.vibrate, triggerAtMillis)
    }

    fun scheduleSnooze(context: Context, alarmId: Int, label: String, vibrate: Boolean, minutes: Int = 5) {
        val triggerAtMillis = System.currentTimeMillis() + minutes * 60_000L
        scheduleAtMillis(context, alarmId, "$label (Snooze)", vibrate, triggerAtMillis)
    }

    private fun scheduleAtMillis(
        context: Context,
        alarmId: Int,
        label: String,
        vibrate: Boolean,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, alarmId, label, vibrate)

        val showIntent = PendingIntent.getActivity(
            context,
            alarmId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            alarmManager.setAlarmClock(info, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, alarmId, "", true)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun buildPendingIntent(
        context: Context,
        alarmId: Int,
        label: String,
        vibrate: Boolean
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, label)
            putExtra(EXTRA_ALARM_VIBRATE, vibrate)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
