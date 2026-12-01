package com.example.pspblue

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var overlay: View? = null
    private val blue = Color.rgb(25, 191, 255)
    private val prefs by lazy { getSharedPreferences("xbox_style_pad", MODE_PRIVATE) }
    private var leftStick: XboxStickView? = null
    private var rightStick: XboxStickView? = null
    private var controls: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlay == null) showPad()
        return START_NOT_STICKY
    }

    private fun showPad() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 7, 10, 9)
            background = panel()
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val handle = TextView(this).apply {
            text = "XBOX ELITE STYLE  •  ПЕРЕТАЩИ ПАНЕЛЬ"
            textSize = 10f
            setTextColor(blue)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 8, 12, 8)
        }
        header.addView(handle, LinearLayout.LayoutParams(0, 36, 1f))
        val close = TextView(this).apply {
            text = "✕"; textSize = 16f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); background = circle()
        }
        header.addView(close, LinearLayout.LayoutParams(36, 36))
        root.addView(header)

        controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        leftStick = XboxStickView(this, "L • MOVE").apply {
            setSensitivity(prefs.getFloat("left_sens", 1f))
            setOpacity(prefs.getFloat("opacity", 0.92f))
        }
        rightStick = XboxStickView(this, "R • LOOK").apply {
            setSensitivity(prefs.getFloat("right_sens", 1f))
            setOpacity(prefs.getFloat("opacity", 0.92f))
        }
        controls!!.addView(leftStick, LinearLayout.LayoutParams(112, 112))

        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val dualSense = prefs.getString("button_profile", "xbox") == "dualsense"
        val row1 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        if (dualSense) {
            row1.addView(action("△")); row1.addView(action("○"))
        } else {
            row1.addView(action("Y")); row1.addView(action("B"))
        }
        val row2 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        if (dualSense) {
            row2.addView(action("□")); row2.addView(action("×"))
        } else {
            row2.addView(action("X")); row2.addView(action("A"))
        }
        face.addView(row1); face.addView(row2)
        controls!!.addView(face)
        controls!!.addView(rightStick, LinearLayout.LayoutParams(112, 112))
        root.addView(controls)

        val settingsTitle = TextView(this).apply {
            text = "НАСТРОЙКИ СТИКОВ"
            textSize = 9f; setTextColor(blue); gravity = Gravity.CENTER
            setPadding(0, 5, 0, 2)
        }
        root.addView(settingsTitle)

        val profileRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val profileLabel = TextView(this).apply {
            text = "СТИЛЬ КНОПОК"
            textSize = 9f
            setTextColor(Color.LTGRAY)
        }
        profileRow.addView(profileLabel, LinearLayout.LayoutParams(120, 36))
        val profileButton = TextView(this).apply {
            textSize = 11f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            background = roundedButton()
            text = if (prefs.getString("button_profile", "xbox") == "dualsense")
                "DUALSENSE  △ ○ × □" else "XBOX  Y B X A"
            setPadding(12, 6, 12, 6)
        }
        profileRow.addView(profileButton, LinearLayout.LayoutParams(0, 36, 1f))
        profileButton.setOnClickListener {
            val next = if (prefs.getString("button_profile", "xbox") == "xbox") "dualsense" else "xbox"
            prefs.edit().putString("button_profile", next).apply()
            profileButton.text = if (next == "dualsense") "DUALSENSE  △ ○ × □" else "XBOX  Y B X A"
            rebuildOverlay()
        }
        root.addView(profileRow)

        addSetting(root, "ЧУВСТВИТЕЛЬНОСТЬ L", "left_sens", 25, 200,
            (prefs.getFloat("left_sens", 1f) * 100).toInt()) { v ->
            leftStick?.setSensitivity(v / 100f)
        }
        addSetting(root, "ЧУВСТВИТЕЛЬНОСТЬ R", "right_sens", 25, 200,
            (prefs.getFloat("right_sens", 1f) * 100).toInt()) { v ->
            rightStick?.setSensitivity(v / 100f)
        }
        addSetting(root, "ПРОЗРАЧНОСТЬ", "opacity", 25, 100,
            (prefs.getFloat("opacity", 0.92f) * 100).toInt()) { v ->
            leftStick?.setOpacity(v / 100f)
            rightStick?.setOpacity(v / 100f)
        }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = 16
        }
        overlay = root
        try {
            wm.addView(root, lp)
            close.setOnClickListener { stopSelf() }
            handle.setOnTouchListener(object : View.OnTouchListener {
                var sx = 0; var sy = 0; var tx = 0f; var ty = 0f
                override fun onTouch(v: View, e: MotionEvent): Boolean {
                    when (e.action) {
                        MotionEvent.ACTION_DOWN -> { sx = lp.x; sy = lp.y; tx = e.rawX; ty = e.rawY; return true }
                        MotionEvent.ACTION_MOVE -> {
                            lp.x = sx + (e.rawX - tx).toInt()
                            lp.y = sy - (e.rawY - ty).toInt()
                            try { wm.updateViewLayout(root, lp) } catch (_: Exception) {}
                            return true
                        }
                    }
                    return true
                }
            })
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось показать панель: ${e.message}", Toast.LENGTH_LONG).show()
            stopSelf()
        }
    }

    private fun rebuildOverlay() {
        overlay?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        overlay = null
        showPad()
    }

    private fun addSetting(parent: LinearLayout, title: String, key: String,
                           min: Int, max: Int, initial: Int, changed: (Int) -> Unit) {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val label = TextView(this).apply {
            text = title; textSize = 8f; setTextColor(Color.LTGRAY)
        }
        line.addView(label, LinearLayout.LayoutParams(120, 28))
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (initial - min).coerceIn(0, this.max)
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
            thumbTintList = android.content.res.ColorStateList.valueOf(blue)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        val value = progress + min
                        prefs.edit().putFloat(key, value / 100f).apply()
                        changed(value)
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        line.addView(seek, LinearLayout.LayoutParams(150, 28))
        parent.addView(line)
    }

    private fun action(label: String): TextView = TextView(this).apply {
        text = label; textSize = 19f; gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD; setTextColor(blue); background = circle()
        val p = LinearLayout.LayoutParams(46, 46); p.setMargins(4, 3, 4, 3); layoutParams = p
        setOnClickListener {
            val svc = GameInputAccessibilityService.instance
            if (svc == null) {
                Toast.makeText(this@OverlayService, "Включи PSP Blue в специальных возможностях", Toast.LENGTH_SHORT).show()
            } else {
                val dm = resources.displayMetrics
                val topRow = label == "Y" || label == "B" || label == "△" || label == "○"
                val leftCol = label == "Y" || label == "X" || label == "△" || label == "□"
                val x = if (leftCol) dm.widthPixels * 0.88f else dm.widthPixels * 0.94f
                val y = if (topRow) dm.heightPixels * 0.76f else dm.heightPixels * 0.86f
                svc.tap(x, y)
            }
        }
    }

    private fun roundedButton() = GradientDrawable().apply {
        setColor(Color.argb(220, 12, 35, 57))
        setStroke(2, blue)
        cornerRadius = 14f
    }

    private fun panel() = GradientDrawable().apply {
        setColor(Color.argb(218, 7, 16, 29)); setStroke(2, blue); cornerRadius = 22f
    }
    private fun circle() = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.argb(220, 12, 35, 57))
        setStroke(2, blue)
    }

    override fun onDestroy() {
        overlay?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        overlay = null
        super.onDestroy()
    }
}
