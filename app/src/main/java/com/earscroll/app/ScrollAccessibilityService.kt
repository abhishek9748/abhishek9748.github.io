package com.earscroll.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build
import android.view.accessibility.AccessibilityEvent

class ScrollAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var auto = false
    private var busy = false
    private val repeat = object : Runnable {
        override fun run() {
            if (!auto) return
            swipe(if (Prefs.reverse(this@ScrollAccessibilityService)) -1 else 1)
            handler.postDelayed(this, Prefs.interval(this@ScrollAccessibilityService).toLong())
        }
    }

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stopAuto() }
    override fun onDestroy() { stopAuto(); if (instance === this) instance = null; super.onDestroy() }

    fun scroll(direction: Int) {
        val dir = if (Prefs.reverse(this)) -direction else direction
        swipe(dir)
    }

    fun toggleAuto() {
        auto = !auto
        handler.removeCallbacks(repeat)
        if (auto) handler.post(repeat)
        if (Prefs.vibrate(this)) vibrate()
    }

    private fun stopAuto() { auto = false; handler.removeCallbacks(repeat) }

    private fun swipe(direction: Int) {
        if (busy) return
        val dm = resources.displayMetrics
        val x = dm.widthPixels * 0.5f
        val distance = Prefs.step(this) / 100f
        val startY = if (direction > 0) dm.heightPixels * 0.78f else dm.heightPixels * 0.22f
        val endY = if (direction > 0) dm.heightPixels * (0.78f - distance) else dm.heightPixels * (0.22f + distance)
        val path = Path().apply { moveTo(x, startY); lineTo(x, endY) }
        val gesture = GestureDescription.Builder().addStroke(
            GestureDescription.StrokeDescription(path, 0, Prefs.duration(this).toLong())
        ).build()
        busy = true
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) { busy = false }
            override fun onCancelled(gestureDescription: GestureDescription?) { busy = false }
        }, null)
    }

    private fun vibrate() {
        val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE)) else @Suppress("DEPRECATION") v.vibrate(35)
    }

    companion object { @Volatile var instance: ScrollAccessibilityService? = null }
}
