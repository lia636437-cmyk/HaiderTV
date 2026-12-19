package com.haider.tvlauncher

import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private data class AppEntry(val label: String, val pkg: String)

    private class Slot(
        val card: LinearLayout,
        val icon: ImageView,
        val label: TextView,
        val bg: GradientDrawable
    ) {
        var pkg: String? = null
    }

    private val slotCount = 3
    private val slots = ArrayList<Slot>()

    private var cardW = 0
    private var cardH = 0
    private var iconSize = 0

    private lateinit var clockView: TextView
    private lateinit var dateView: TextView

    private val arabic = Locale("ar")
    private val timeFmt = SimpleDateFormat("hh:mm a", arabic)
    private val dateFmt = SimpleDateFormat("EEEE، d MMMM yyyy", arabic)

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateClock()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(buildUi())
    }

    private fun buildUi(): View {
        val avail = resources.displayMetrics.widthPixels - dp(96)
        cardW = minOf(dp(300), avail / slotCount - dp(32))
        cardH = cardW * 4 / 5
        iconSize = cardH / 2

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)
        root.layoutDirection = View.LAYOUT_DIRECTION_LTR

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.RIGHT
        }
        clockView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 46f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.RIGHT
        }
        dateView = TextView(this).apply {
            setTextColor(Color.parseColor("#B0B0B0"))
            textSize = 22f
            gravity = Gravity.RIGHT
        }
        top.addView(clockView)
        top.addView(dateView)
        root.addView(
            top,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.RIGHT
            ).apply { setMargins(dp(40), dp(32), dp(48), 0) }
        )

        // Settings button, top-left
        val gearBg = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#1A1A1C"))
        }
        val gear = ImageView(this).apply {
            setImageResource(R.drawable.ic_settings)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = gearBg
            isFocusable = true
            isClickable = true
            setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    gearBg.setColor(Color.parseColor("#2A2A2E"))
                    gearBg.setStroke(dp(3), Color.WHITE)
                    v.animate().scaleX(1.15f).scaleY(1.15f).setDuration(120).start()
                } else {
                    gearBg.setColor(Color.parseColor("#1A1A1C"))
                    gearBg.setStroke(0, Color.TRANSPARENT)
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }
            }
            setOnClickListener { showMenu() }
        }
        root.addView(
            gear,
            FrameLayout.LayoutParams(dp(64), dp(64), Gravity.TOP or Gravity.LEFT)
                .apply { setMargins(dp(48), dp(32), 0, 0) }
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            clipChildren = false
            clipToPadding = false
        }
        for (i in 0 until slotCount) {
            val slot = buildCard(i)
            slots.add(slot)
            row.addView(
                slot.card,
                LinearLayout.LayoutParams(cardW, cardH).apply {
                    setMargins(dp(16), 0, dp(16), 0)
                }
            )
        }
        root.clipChildren = false
        root.addView(
            row,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )

        val hint = TextView(this).apply {
            text = "اضغط مطولاً على OK لتغيير التطبيق"
            setTextColor(Color.parseColor("#6E6E6E"))
            textSize = 16f
            gravity = Gravity.CENTER
        }
        root.addView(
            hint,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply { setMargins(0, 0, 0, dp(28)) }
        )
        return root
    }

    private fun buildCard(index: Int): Slot {
        val bg = GradientDrawable().apply {
            cornerRadius = dp(24).toFloat()
            setColor(Color.parseColor("#1A1A1C"))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = bg
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            isLongClickable = true
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        val icon = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        card.addView(icon, LinearLayout.LayoutParams(iconSize, iconSize))
        val label = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 22f
            gravity = Gravity.CENTER
            maxLines = 2
        }
        card.addView(
            label,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        )

        val slot = Slot(card, icon, label, bg)

        card.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                bg.setColor(Color.parseColor("#2A2A2E"))
                bg.setStroke(dp(4), Color.WHITE)
                v.animate().scaleX(1.08f).scaleY(1.08f).setDuration(120).start()
            } else {
                bg.setColor(Color.parseColor("#1A1A1C"))
                bg.setStroke(0, Color.TRANSPARENT)
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }
        }
        card.setOnClickListener { launch(slot.pkg) }
        card.setOnLongClickListener {
            chooseApp(index)
            true
        }
        return slot
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(timeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(timeReceiver, filter)
        }
        updateClock()
        refreshSlots()
        if (slots.isNotEmpty() && currentFocus == null) slots[0].card.requestFocus()
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(timeReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (slots.isNotEmpty()) slots[0].card.requestFocus()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Home screen: ignore Back.
    }

    private fun updateClock() {
        val now = Date()
        clockView.text = timeFmt.format(now)
        dateView.text = dateFmt.format(now)
    }

    private fun installedApps(): List<AppEntry> {
        val pm = packageManager
        val result = LinkedHashMap<String, AppEntry>()
        val categories = arrayOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        for (cat in categories) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(cat)
            for (ri in pm.queryIntentActivities(intent, 0)) {
                val pkg = ri.activityInfo.packageName
                if (pkg == packageName || result.containsKey(pkg)) continue
                result[pkg] = AppEntry(ri.loadLabel(pm).toString(), pkg)
            }
        }
        return result.values.sortedBy { it.label.lowercase() }
    }

    private fun defaultPackage(slot: Int, apps: List<AppEntry>): String? {
        return when (slot) {
            0 -> apps.firstOrNull {
                it.label.contains("tseye", true) || it.pkg.contains("tseye", true)
            }?.pkg

            1 -> apps.firstOrNull { it.pkg == "com.google.android.youtube.tv" }?.pkg
                ?: apps.firstOrNull { it.pkg == "com.google.android.youtube" }?.pkg
                ?: apps.firstOrNull { it.label.contains("youtube", true) }?.pkg

            else -> {
                val keys = listOf("chrome", "firefox", "puffin", "browser", "متصفح")
                apps.firstOrNull { it.pkg == "com.android.chrome" }?.pkg
                    ?: apps.firstOrNull { a ->
                        keys.any { a.label.contains(it, true) || a.pkg.contains(it, true) }
                    }?.pkg
            }
        }
    }

    private fun refreshSlots() {
        val prefs = getSharedPreferences("slots", MODE_PRIVATE)
        val apps = installedApps()
        val pm = packageManager
        for (i in 0 until slotCount) {
            val slot = slots[i]
            val saved = prefs.getString("slot$i", null)
            val pkg = (if (saved != null && apps.any { it.pkg == saved }) saved else null)
                ?: defaultPackage(i, apps)
            slot.pkg = pkg
            if (pkg == null) {
                slot.icon.setImageDrawable(null)
                slot.label.text = "اضغط مطولاً لاختيار تطبيق"
                slot.label.textSize = 18f
            } else {
                try {
                    slot.icon.setImageDrawable(pm.getApplicationIcon(pkg))
                    slot.label.text = apps.first { it.pkg == pkg }.label
                    slot.label.textSize = 22f
                } catch (_: Exception) {
                    slot.icon.setImageDrawable(null)
                    slot.label.text = pkg
                }
            }
        }
    }

    private fun launch(pkg: String?) {
        if (pkg == null) {
            Toast.makeText(this, "اضغط مطولاً على OK لاختيار تطبيق", Toast.LENGTH_SHORT).show()
            return
        }
        val pm = packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(pkg)
            ?: pm.getLaunchIntentForPackage(pkg)
        if (intent == null) {
            Toast.makeText(this, "تعذّر فتح التطبيق", Toast.LENGTH_SHORT).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "تعذّر فتح التطبيق", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseApp(slotIndex: Int) {
        val apps = installedApps()
        val names = ArrayList<String>()
        names.add("◄ الافتراضي (تلقائي)")
        apps.forEach { names.add(it.label) }
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("اختر التطبيق")
            .setItems(names.toTypedArray()) { _, which ->
                val edit = getSharedPreferences("slots", MODE_PRIVATE).edit()
                if (which == 0) edit.remove("slot$slotIndex")
                else edit.putString("slot$slotIndex", apps[which - 1].pkg)
                edit.apply()
                refreshSlots()
            }
            .show()
    }

    // ---- Settings menu -----------------------------------------------------

    private fun showMenu() {
        val items = arrayOf(
            "إعدادات التلفزيون",
            "جعل Haider TV الشاشة الرئيسية الافتراضية"
        )
        AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("القائمة")
            .setItems(items) { _, which ->
                if (which == 0) openSettings() else requestDefaultHome()
            }
            .show()
    }

    private fun openSettings() {
        try {
            startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(this, "تعذّر فتح الإعدادات", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestDefaultHome() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val rm = getSystemService(RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    if (rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                        Toast.makeText(this, "Haider TV هو الافتراضي مسبقاً", Toast.LENGTH_LONG)
                            .show()
                        return
                    }
                    startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_HOME), 1)
                    return
                }
            } catch (_: Exception) {
            }
        }
        try {
            startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "تعذّر الفتح. اضغط Home بالريموت واختر Haider TV ثم دائماً",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
