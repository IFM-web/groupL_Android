package com.ifm360.grouplapp.menu.musters

import android.content.Context
import android.graphics.Paint
import android.graphics.drawable.Drawable
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import androidx.core.content.ContextCompat

class CircleBackgroundDecorator(private val context: Context, private val dates: Set<CalendarDay>, private val drawableResId: Int) : DayViewDecorator {
    override fun shouldDecorate(day: CalendarDay): Boolean {
        return dates.contains(day)
    }

    override fun decorate(view: DayViewFacade) {
        ContextCompat.getDrawable(context, drawableResId)?.let { view.setBackgroundDrawable(it) }
    }
}