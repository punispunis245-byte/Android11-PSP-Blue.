package com.example.pspblue

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val blue = Color.rgb(25, 191, 255)
    private val dark = Color.rgb(5, 10, 18)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = dark
        window.navigationBarColor = dark
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 24, 22, 20)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(4, 12, 25), Color.BLACK)
            )
        }
        val title = TextView(this).apply {
            text = "ANDROID 11  •  PSP BLUE"
            textSize = 25f
            setTextColor(blue)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        content.addView(title)
        val subtitle = TextView(this).apply {
            text = "BLACK / BLUE GAMEPAD INTERFACE"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 5, 0, 22)
        }
        content.addView(subtitle)

        content.addView(section("БЫСТРЫЙ ЗАПУСК"))
        content.addView(makeButton("ЗАПУСТИТЬ ROBLOX", true) { launchRoblox() })
        content.addView(makeButton("ПОКАЗАТЬ ПЛАВАЮЩИЙ ГЕЙМПАД", false) { startOverlay() })
        content.addView(makeButton("СКРЫТЬ ПЛАВАЮЩИЙ ГЕЙМПАД", false) {
            stopService(Intent(this, OverlayService::class.java))
            toast("Плавающая панель остановлена")
        })

        content.addView(section("НАСТРОЙКА РАЗРЕШЕНИЙ"))
        content.addView(makeButton("РАЗРЕШИТЬ ОТОБРАЖЕНИЕ ПОВЕРХ ИГР", false) {
            if (Settings.canDrawOverlays(this)) toast("Разрешение уже выдано")
            else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        content.addView(makeButton("ВКЛЮЧИТЬ СЛУЖБУ PSP BLUE", false) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })

        content.addView(section("ПРОФИЛЬ КНОПОК"))
        content.addView(makeButton("ОТКРЫТЬ ПЛАВАЮЩУЮ ПАНЕЛЬ И НАСТРОИТЬ XBOX / DUALSENSE", false) {
            startOverlay()
            toast("Профиль кнопок переключается в настройках панели")
        })

        val info = TextView(this).apply {
            text = "ПОРЯДОК: 1) Разреши отображение поверх других приложений.  2) При необходимости включи PSP Blue в специальных возможностях.  3) Покажи панель и запусти Roblox.\n\nСтики в этой версии — визуальные. Кнопки выполняют экспериментальные экранные нажатия; совместимость зависит от игры и расположения её элементов."
            textSize = 10f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 18, 8, 8)
        }
        content.addView(info)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        // Permission status is checked again when the user returns from Android settings.
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 11f
        setTextColor(blue)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.START
        setPadding(2, 17, 0, 7)
    }

    private fun makeButton(label: String, primary: Boolean, action: () -> Unit) =
        Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (primary) Color.BLACK else blue)
            background = GradientDrawable().apply {
                setColor(if (primary) blue else Color.rgb(12, 27, 44))
                setStroke(1, blue)
                cornerRadius = 13f
            }
            setOnClickListener { action() }
            val lp = LinearLayout.LayoutParams(-1, 48)
            lp.setMargins(0, 4, 0, 4)
            layoutParams = lp
        }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            toast("Сначала разреши отображение поверх других приложений")
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        try {
            startService(Intent(this, OverlayService::class.java))
            toast("Плавающий геймпад запущен")
        } catch (e: Exception) {
            toast("Не удалось запустить панель: ${e.localizedMessage ?: "ошибка"}")
        }
    }

    private fun launchRoblox() {
        val intent = packageManager.getLaunchIntentForPackage("com.roblox.client")
        if (intent != null) startActivity(intent)
        else toast("Roblox не найден. Установи официальное приложение и попробуй снова.")
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
