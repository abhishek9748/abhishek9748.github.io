package com.earscroll.app

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(24), dp(22), dp(20)); setBackgroundColor(0xFFF7F7F4.toInt()) }
        root.addView(TextView(this).apply { text = "EarScroll"; textSize = 30f; setTextColor(0xFF202729.toInt()); typeface = android.graphics.Typeface.DEFAULT_BOLD })
        root.addView(TextView(this).apply { text = "Hands-free manga scrolling"; textSize = 15f; setTextColor(0xFF657174.toInt()); setPadding(0, dp(4), 0, dp(18)) })
        status = TextView(this).apply { textSize = 14f; setTextColor(0xFF2F7A86.toInt()); setPadding(dp(12), dp(12), dp(12), dp(12)); setBackgroundColor(0xFFE5F0EF.toInt()) }
        root.addView(status)
        root.addView(button("Enable swipe accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        root.addView(button("Start EarScroll") { startEarScroll() })
        root.addView(button("Stop EarScroll") { stopService(Intent(this, EarScrollService::class.java)) })
        root.addView(section("Scrolling distance"))
        root.addView(seek("Swipe length", 10, 90, Prefs.step(this), "%") { Prefs.save(this, "step", it) })
        root.addView(section("Swipe duration"))
        root.addView(seek("Swipe time", 100, 800, Prefs.duration(this), " ms") { Prefs.save(this, "duration", it) })
        root.addView(section("Auto-scroll interval"))
        root.addView(seek("Pause between swipes", 500, 5000, Prefs.interval(this), " ms") { Prefs.save(this, "interval", it) })
        root.addView(Switch(this).apply { text = "Reverse scroll direction"; isChecked = Prefs.reverse(this@MainActivity); setOnCheckedChangeListener { _, b -> Prefs.save(this@MainActivity, "reverse", b) }; setPadding(0, dp(10), 0, dp(10)) })
        root.addView(Switch(this).apply { text = "Vibrate on auto-scroll toggle"; isChecked = Prefs.vibrate(this@MainActivity); setOnCheckedChangeListener { _, b -> Prefs.save(this@MainActivity, "vibrate", b) }; setPadding(0, dp(6), 0, dp(10)) })
        root.addView(TextView(this).apply { text = "Earbud controls\nNext track: scroll down   •   Previous track: scroll up\nPlay/Pause: toggle auto-scroll\n\nKeep the accessibility service enabled. Some earbuds send only play/pause or use a vendor-specific gesture, so button behavior depends on the earbuds."; textSize = 13f; setTextColor(0xFF526064.toInt()); setPadding(0, dp(16), 0, 0) })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) refreshStatus() }

    private fun refreshStatus() {
        val enabled = try { Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)?.contains(packageName) == true } catch (_: Exception) { false }
        status.text = if (enabled) "Swipe accessibility: enabled" else "Swipe accessibility: not enabled yet — enable it below."
    }

    private fun startEarScroll() {
        val intent = Intent(this, EarScrollService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        status.text = "EarScroll is running. Open your manga app and use your earbuds."
    }

    private fun section(label: String) = TextView(this).apply { text = label; textSize = 17f; setTextColor(0xFF202729.toInt()); typeface = android.graphics.Typeface.DEFAULT_BOLD; setPadding(0, dp(18), 0, dp(3)) }
    private fun button(label: String, action: () -> Unit) = Button(this).apply { text = label; isAllCaps = false; setOnClickListener { action() }; layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(8) } }
    private fun seek(label: String, min: Int, max: Int, initial: Int, suffix: String, save: (Int) -> Unit): LinearLayout {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(4), 0, dp(4)) }
        val value = TextView(this).apply { text = "$label: $initial$suffix"; textSize = 13f; setTextColor(0xFF526064.toInt()) }
        val bar = SeekBar(this).apply { this.max = max - min; progress = initial - min; setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { val v = progress + min; value.text = "$label: $v$suffix"; if (fromUser) save(v) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }) }
        wrap.addView(value); wrap.addView(bar); return wrap
    }
}
