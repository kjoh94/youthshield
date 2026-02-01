package com.youthshield.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.youthshield.app.policy.PolicyManager

class YouthShieldApp : Application() {
    companion object {
        const val CHANNEL_ID = "youthshield_fg"
    }

    override fun onCreate() {
        super.onCreate()
        PolicyManager.init(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Device Protection",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps protection active"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
}
