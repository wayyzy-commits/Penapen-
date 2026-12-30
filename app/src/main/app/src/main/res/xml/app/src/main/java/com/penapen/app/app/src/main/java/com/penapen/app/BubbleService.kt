package com.penapen.app

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class BubbleService : AccessibilityService() {
    private var bubble: TextView? = null

    override fun onServiceConnected() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val size = (56 * resources.displayMetrics.density).toInt()
        val params = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.y = 300

        val view = TextView(this)
        view.text = "🔍"
        view.textSize = 24f
        view.gravity = Gravity.CENTER
        view.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.rgb(33, 150, 243))
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        view.setOnTouchListener { _, e ->
            val dx = (e.rawX - touchX).toInt()
            val dy = (e.rawY - touchY).toInt()
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = e.rawX
                    touchY = e.rawY
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + dx
                    params.y = startY + dy
                    wm.updateViewLayout(view, params)
                }
                MotionEvent.ACTION_UP -> if (abs(dx) < 10 && abs(dy) < 10) {
                    Toast.makeText(this, "Penapen aktif", Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        wm.addView(view, params)
        bubble = view
    }

    override fun onDestroy() {
        bubble?.let { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) }
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
