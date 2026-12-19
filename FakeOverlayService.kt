package com.surxrat.rat

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView

class FakeOverlayService : Service() {
    private var view: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val type = intent?.getStringExtra("type") ?: "banner"
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        removeView()

        val tv = TextView(this).apply {
            setBackgroundColor(Color.BLACK)
            setTextColor(Color.WHITE)
            textSize = 22f
            gravity = Gravity.CENTER
            text = when (type) {
                "shutdown" -> "Shutting down...\n\nDo not turn off"
                "update"   -> "System Update\n\nInstalling... 0%"
                "banner"   -> intent?.getStringExtra("text") ?: "Banner"
                "block_touch" -> ""
                else -> ""
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            if (type == "banner") 120 else WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = if (type == "banner") Gravity.TOP else Gravity.FILL
        }

        if (type == "block_touch") {
            tv.setOnTouchListener { _, _ -> true }
        } else if (type == "banner") {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }

        wm.addView(tv, params)
        view = tv
        return START_NOT_STICKY
    }

    private fun removeView() {
        view?.let {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it)
        }
        view = null
    }

    override fun onDestroy() { removeView(); super.onDestroy() }
    override fun onBind(i: Intent?): IBinder? = null
}