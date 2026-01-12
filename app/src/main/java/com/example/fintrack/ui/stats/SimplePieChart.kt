package com.example.fintrack.ui.stats

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class SimplePieChart @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()
    private var data = listOf<Pair<Float, Int>>()

    fun setData(newData: List<Pair<Float, Int>>) {
        data = newData
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = Math.min(width, height).toFloat()
        val strokeWidth = 20f
        val margin = strokeWidth / 2f + 20f
        rect.set(margin, margin, size - margin, size - margin)

        paint.strokeWidth = strokeWidth
        
        if (data.isEmpty()) {
            paint.color = Color.parseColor("#33FFFFFF")
            canvas.drawOval(rect, paint)
            return
        }

        var startAngle = -90f
        val gapAngle = 12f

        data.forEach { (percent, color) ->
            paint.color = color
            val sweep = percent * 360f
            if (sweep > gapAngle * 1.5f) {
                canvas.drawArc(rect, startAngle + gapAngle / 2f, sweep - gapAngle, false, paint)
            } else if (sweep > 0) {
                canvas.drawArc(rect, startAngle, sweep, false, paint)
            }
            startAngle += sweep
        }
    }
}
