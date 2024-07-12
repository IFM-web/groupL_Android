package com.ifm360.groupL.fragments

import com.prolificinteractive.materialcalendarview.CalendarDay

interface MultipleDateSelectionListener {
    fun onDatesSelected(selectedDates: Set<CalendarDay>)
}