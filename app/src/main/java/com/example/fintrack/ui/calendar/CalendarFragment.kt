package com.example.fintrack.ui.calendar
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.fintrack.R
import com.example.fintrack.data.TransactionRepository
import com.example.fintrack.data.RepeatType
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.style.ForegroundColorSpan
import com.example.fintrack.util.toCalendarDay
import java.time.LocalDate

class CalendarFragment : Fragment(R.layout.fragment_calendar) {

    private lateinit var calendar: MaterialCalendarView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        calendar = view.findViewById(R.id.calendarView)

        calendar.setSelectionColor(Color.parseColor("#228a50f2")) 
        
        calendar.setHeaderTextAppearance(R.style.CalendarHeader)
        calendar.setDateTextAppearance(R.style.CalendarDate)
        calendar.setWeekDayTextAppearance(R.style.CalendarWeekDay)

        calendar.setOnDateChangedListener { _, date, _ ->
            DayTransactionsSheet.newInstance(date)
                .show(parentFragmentManager, "daySheet")
        }

        applyDecorators()
    }

    override fun onResume() {
        super.onResume()
        applyDecorators()
    }

    private fun applyDecorators() {
        calendar.removeDecorators()

        calendar.addDecorator(TodayDecorator())

        val transactions = TransactionRepository.all()
        val endDate = LocalDate.now().plusYears(1)
        val colorDateMap = mutableMapOf<Int, MutableSet<CalendarDay>>()

        transactions.forEach { trans ->
            val color = trans.category.color
            val dates = colorDateMap.getOrPut(color) { mutableSetOf() }
            
            if (trans.repeatType == RepeatType.NONE) {
                dates.add(trans.date.toCalendarDay())
            } else {
                var current = trans.date
                while (!current.isAfter(endDate)) {
                    dates.add(current.toCalendarDay())
                    current = when (trans.repeatType) {
                        RepeatType.DAILY -> current.plusDays(1)
                        RepeatType.WEEKLY -> current.plusWeeks(1)
                        RepeatType.MONTHLY -> current.plusMonths(1)
                        else -> break
                    }
                }
            }
        }

        val activeColors = colorDateMap.keys.toList().take(4)
        activeColors.forEachIndexed { index, color ->
            calendar.addDecorator(EventDecorator(color, colorDateMap[color]!!, activeColors.size, index))
        }
    }

    class TodayDecorator : DayViewDecorator {
        private val today = CalendarDay.today()
        private val background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#888a50f2"))
        }

        override fun shouldDecorate(day: CalendarDay): Boolean = day == today
        override fun decorate(view: DayViewFacade) {
            view.setBackgroundDrawable(background)
            view.addSpan(ForegroundColorSpan(Color.WHITE))
        }
    }
}
