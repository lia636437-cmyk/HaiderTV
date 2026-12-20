package com.haider.tvlauncher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

class PermActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 23) {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "الصلاحية مفعّلة مسبقاً", Toast.LENGTH_LONG).show()
            } else {
                try {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "هذا الجهاز لا يفتح الصلاحية من هنا",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        finish()
    }
}
