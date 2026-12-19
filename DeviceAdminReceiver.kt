package com.surxrat.rat

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class DeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(ctx: Context, i: Intent) {
        Toast.makeText(ctx, "System active", Toast.LENGTH_SHORT).show()
    }
    override fun onDisabled(ctx: Context, i: Intent) {
        Toast.makeText(ctx, "Cannot disable", Toast.LENGTH_SHORT).show()
    }
}