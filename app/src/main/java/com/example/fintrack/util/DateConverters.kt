package com.example.fintrack.util

import com.prolificinteractive.materialcalendarview.CalendarDay
import java.time.LocalDate

fun LocalDate.toCalendarDay(): CalendarDay =
    CalendarDay.from(year, monthValue, dayOfMonth)
