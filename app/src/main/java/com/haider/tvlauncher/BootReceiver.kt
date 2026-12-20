package com.haider.tvlauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val app = context?.applicationContext ?: return

        fun go() {
            try {
                app.startActivity(
                    Intent(app, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
            }
        }

        // Launch now, and again shortly after in case the stock launcher opens later.
        go()
        val h = Handler(Looper.getMainLooper())
        h.postDelayed({ go() }, 6000)
        h.postDelayed({ go() }, 14000)
    }
}
