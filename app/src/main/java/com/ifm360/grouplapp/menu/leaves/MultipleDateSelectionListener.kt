package com.ifm360.grouplapp.menu.leaves

import com.prolificinteractive.materialcalendarview.CalendarDay

interface MultipleDateSelectionListener {
    fun onDatesSelected(selectedDates: Set<CalendarDay>)
}