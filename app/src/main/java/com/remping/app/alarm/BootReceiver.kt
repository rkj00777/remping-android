package com.remping.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.remping.app.RemPingApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pendingResult = goAsync()
        val app = context.applicationContext as RemPingApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.getActiveReminders().forEach { app.scheduler.schedule(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
