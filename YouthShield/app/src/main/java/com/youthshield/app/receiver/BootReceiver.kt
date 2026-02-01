package com.youthshield.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.youthshield.app.service.KeepAliveService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )
        if (intent.action in validActions) {
            val serviceIntent = Intent(context, KeepAliveService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
