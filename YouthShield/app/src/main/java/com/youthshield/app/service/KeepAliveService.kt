package com.youthshield.app.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.youthshield.app.R
import com.youthshield.app.YouthShieldApp

class KeepAliveService : Service() {

    override fun onCreate() {
        super.onCreate()
        val notification = NotificationCompat.Builder(this, YouthShieldApp.CHANNEL_ID)
            .setContentTitle("Device Protection")
            .setContentText("Active")
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        val restartIntent = Intent(this, KeepAliveService::class.java)
        startForegroundService(restartIntent)
    }
}
