package com.example.fintrack.ui.stats

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class ColorPickerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val hsv = floatArrayOf(0f, 0.4f, 1f) 
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var onColorSelected: ((Int) -> Unit)? = null

    fun setOnColorSelectedListener(listener: (Int) -> Unit) {
        onColorSelected = listener
    }

    override fun onDraw(canvas: Canvas) {
        val width = width.toFloat()
        val height = height.toFloat()

        val hueHeight = height * 0.6f
        for (i in 0 until width.toInt()) {
            val h = (i / width) * 360f
            paint.color = Color.HSVToColor(floatArrayOf(h, 0.4f, 1f))
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), hueHeight, paint)
        }

        val satTop = hueHeight + 10f
        for (i in 0 until width.toInt()) {
            val s = (i / width)
            paint.color = Color.HSVToColor(floatArrayOf(hsv[0], s, 1f))
            canvas.drawLine(i.toFloat(), satTop, i.toFloat(), height, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_MOVE || event.action == MotionEvent.ACTION_DOWN) {
            val xPercent = (event.x / width).coerceIn(0f, 1f)
            if (event.y < height * 0.6f) {
                hsv[0] = xPercent * 360f
            } else {
                hsv[1] = xPercent
            }
            invalidate()
            onColorSelected?.invoke(Color.HSVToColor(hsv))
            return true
        }
        return super.onTouchEvent(event)
    }
}
