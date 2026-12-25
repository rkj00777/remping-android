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
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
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
