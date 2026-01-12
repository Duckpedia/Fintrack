package com.example.fintrack.ui.calendar

import android.graphics.Canvas
import android.graphics.Paint
import android.text.style.LineBackgroundSpan
import com.prolificinteractive.materialcalendarview.*

class EventDecorator(
    private val color: Int,
    private val dates: Set<CalendarDay>,
    private val dotCount: Int,
    private val index: Int
) : DayViewDecorator {

    override fun shouldDecorate(day: CalendarDay): Boolean {
        return dates.contains(day)
    }

    override fun decorate(view: DayViewFacade) {
        view.addSpan(CustomDotSpan(10f, color, dotCount, index))
    }
}

class CustomDotSpan(
    private val radius: Float,
    private val color: Int,
    private val dotCount: Int,
    private val index: Int
) : LineBackgroundSpan {
    override fun drawBackground(
        canvas: Canvas,
        paint: Paint,
        left: Int,
        right: Int,
        top: Int,
        baseline: Int,
        bottom: Int,
        text: CharSequence,
        start: Int,
        end: Int,
        lineNumber: Int
    ) {
        val oldColor = paint.color
        paint.color = color
        
        val center = (left + right) / 2f
        val spacing = 30f
        val totalWidth = (dotCount - 1) * spacing
        val startX = center - (totalWidth / 2f)
        val xPos = startX + (index * spacing)
        
        canvas.drawCircle(xPos, bottom + 25f, radius, paint)
        paint.color = oldColor
    }
}
