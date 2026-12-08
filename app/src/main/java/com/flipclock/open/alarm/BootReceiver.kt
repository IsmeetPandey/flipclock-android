package com.flipclock.open.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.flipclock.open.data.SettingsStore

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) {
            val store = SettingsStore(context)
            store.loadAlarms()
                .filter { it.enabled }
                .forEach { AlarmScheduler.schedule(context, it) }
        }
    }
}
