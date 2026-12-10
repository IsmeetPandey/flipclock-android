package com.flipclock.open.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.flipclock.open.MainActivity

/**
 * Lightweight Foreground Service that publishes a standard Android Chronometer
 * ongoing notification for running Timer and Stopwatch sessions.
 * Compatible with OEM Mini Capsule / Live Alerts, dynamicSpot, and Android status-bar chips
 * with zero background polling (OS renders the chronometer tick natively).
 */
class LiveTimerService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                val endTimeMillis = intent.getLongExtra(EXTRA_TIMESTAMP_MS, 0L)
                val label = intent.getStringExtra(EXTRA_LABEL) ?: "Focus Timer"
                if (endTimeMillis > System.currentTimeMillis()) {
                    startCapsuleNotification(
                        title = label,
                        baseMillis = endTimeMillis,
                        isCountdown = true
                    )
                } else {
                    stopSelfSafely()
                }
            }
            ACTION_START_STOPWATCH -> {
                val baseStartMillis = intent.getLongExtra(EXTRA_TIMESTAMP_MS, System.currentTimeMillis())
                startCapsuleNotification(
                    title = "Stopwatch",
                    baseMillis = baseStartMillis,
                    isCountdown = false
                )
            }
            ACTION_STOP -> stopSelfSafely()
        }
        return START_NOT_STICKY
    }

    private fun startCapsuleNotification(
        title: String,
        baseMillis: Long,
        isCountdown: Boolean
    ) {
        ensureChannel()
        val notification = buildNotification(title, baseMillis, isCountdown)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(
        title: String,
        baseMillis: Long,
        isCountdown: Boolean
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LiveTimerService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setWhen(baseMillis)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(isCountdown)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(
                if (isCountdown) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_PROGRESS
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openAppIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Hide", stopIntent)
            .build()
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Timer & Mini Capsule",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing chronometer notification for Mini Capsule & status bar"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun stopSelfSafely() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val CHANNEL_ID = "flipclock_live_capsule"
        const val NOTIFICATION_ID = 4201
        const val ACTION_START_TIMER = "com.flipclock.open.ACTION_START_TIMER"
        const val ACTION_START_STOPWATCH = "com.flipclock.open.ACTION_START_STOPWATCH"
        const val ACTION_STOP = "com.flipclock.open.ACTION_STOP_CAPSULE"
        const val EXTRA_TIMESTAMP_MS = "extra_timestamp_ms"
        const val EXTRA_LABEL = "extra_label"

        fun startTimer(context: Context, endTimeMillis: Long, label: String) {
            val intent = Intent(context, LiveTimerService::class.java).apply {
                action = ACTION_START_TIMER
                putExtra(EXTRA_TIMESTAMP_MS, endTimeMillis)
                putExtra(EXTRA_LABEL, label)
            }
            runCatching { context.startForegroundService(intent) }
        }

        fun startStopwatch(context: Context, baseStartMillis: Long) {
            val intent = Intent(context, LiveTimerService::class.java).apply {
                action = ACTION_START_STOPWATCH
                putExtra(EXTRA_TIMESTAMP_MS, baseStartMillis)
            }
            runCatching { context.startForegroundService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, LiveTimerService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
