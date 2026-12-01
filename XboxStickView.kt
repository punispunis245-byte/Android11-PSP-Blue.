package com.example.pspblue

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.min

class XboxStickView(context: Context, private val label: String) : View(context) {
    private val blue = 0xFF19BFFF.toInt()
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF10263B.toInt()
        style = Paint.Style.FILL
    }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = blue
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
    }
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1A4568.toInt()
        style = Paint.Style.FILL
    }
    private val knobEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF73D9FF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB8EFFF.toInt()
        textSize = 23f
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD)
    }
    private var dx = 0f
    private var dy = 0f
    private var sensitivity = 1f
    private var opacity = 1f
    private var active = false

    fun setSensitivity(value: Float) { sensitivity = value.coerceIn(0.25f, 2f) }
    fun setOpacity(value: Float) { opacity = value.coerceIn(0.25f, 1f); invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.43f
        val knobRadius = radius * 0.42f
        val a = (255 * opacity).toInt().coerceIn(50, 255)
        ringPaint.alpha = (a * 0.72f).toInt()
        edgePaint.alpha = a
        knobPaint.alpha = a
        knobEdge.alpha = a
        canvas.drawCircle(cx, cy, radius, ringPaint)
        canvas.drawCircle(cx, cy, radius, edgePaint)
        canvas.drawCircle(cx, cy, radius * 0.62f, edgePaint.apply { alpha = (a * 0.35f).toInt() })
        canvas.drawCircle(cx + dx, cy + dy, knobRadius, knobPaint)
        canvas.drawCircle(cx + dx, cy + dy, knobRadius, knobEdge.apply { alpha = a })
        canvas.drawText(label, cx, cy + radius + 24f, textPaint.apply { alpha = a })
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val cx = width / 2f
        val cy = height / 2f
        val max = min(width, height) * 0.29f
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                active = true
                var x = event.x - cx
                var y = event.y - cy
                val distance = hypot(x, y)
                if (distance > max) {
                    x = x / distance * max
                    y = y / distance * max
                }
                dx = x
                dy = y
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                active = false
                dx = 0f
                dy = 0f
                invalidate()
                performClick()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
