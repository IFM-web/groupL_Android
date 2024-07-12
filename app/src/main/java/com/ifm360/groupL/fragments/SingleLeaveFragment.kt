package com.ifm360.groupL.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import androidx.fragment.app.Fragment
import com.ifm360.groupL.fragments.DateSelectedListener
import com.ifm360.groupL.R
import java.util.Calendar


class SingleLeaveFragment(private var context: Context) : Fragment() {
    private var dateSelectedListener: DateSelectedListener? = null
    private lateinit var calendarView: CalendarView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_single_leave, container, false)
        calendarView = rootView.findViewById(R.id.calendarView)

        // Get current date
        val currentDate = Calendar.getInstance()

        // Set minimum date to current date
        calendarView.minDate = currentDate.timeInMillis

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            // Handle date selection here
            val selectedDate = Calendar.getInstance()
            selectedDate.set(year, month, dayOfMonth)
            // Example: Log the selected date
            println("Selected Date: ${selectedDate.time}")
            dateSelectedListener?.onDateSelected(selectedDate.time , selectedDate.time)
        }

        return rootView
    }
    fun setDateSelectedListener(listener: DateSelectedListener) {
        this.dateSelectedListener = listener
    }
    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is DateSelectedListener) {
            dateSelectedListener = context
        } else {
            throw RuntimeException("$context must implement DateSelectedListener")
        }
    }
}













/*
class SingleLeaveFragment(private var context: Context) : Fragment()  {

    private lateinit var binding:FragmentSingleLeaveBinding
    private lateinit var calendar: Calendar
    private var selectedDate: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        calendar = Calendar.getInstance()
        retainInstance = true
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_single_leave, container, false)

        if (::calendar.isInitialized) {
            calendar = Calendar.getInstance()
            updateCalendar()
        }
        binding.previousMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            updateCalendar()
        }

        binding.nextMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            updateCalendar()
        }


        checkCalendar()
    return binding.root
    }

    private fun updateCalendar() {
        val dateFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val monthYearString = dateFormat.format(calendar.time)

        (activity as? AppCompatActivity)?.supportActionBar?.title = monthYearString

        val daysOfWeek = arrayListOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        val dates = arrayListOf<String>()

        // Add days of the week as the first row
        dates.addAll(daysOfWeek)

        val firstDayOfMonth = calendar.get(Calendar.DAY_OF_WEEK)
        val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val txtYear = calendar.get(Calendar.YEAR)
        val txtMonth = calendar.get(Calendar.MONTH)

        binding.leaveMonthTxt.text = "${getMonthName(txtMonth)} $txtYear"

        // Add empty cells before the first day of the month
        for (i in 1 until firstDayOfMonth) {
            dates.add("")
        }

        // Add days of the month
        for (i in 1..maxDaysInMonth) {
            dates.add(i.toString())
        }

        val adapter = CustomGridAdapter(
            context,
            android.R.layout.simple_list_item_1,
            dates
        )
        binding.gridView.adapter = adapter
    }



    private fun getMonthName(monthNumber: Int): String {
        val monthNames = arrayOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )

        return if (monthNumber in 0..11) {
            monthNames[monthNumber]
        } else {
            "Invalid month number"
        }
    }

    fun getMonth(): Int {
        return calendar.get(Calendar.MONTH)
    }

    fun getYear(): Int {
        return calendar.get(Calendar.YEAR)
    }


    fun getCalendar():Calendar{
        return this.calendar
    }

    //kotlin.UninitializedPropertyAccessException: lateinit property calendar has not been initialized
    private fun checkCalendar() {
        if (isAdded &&::binding.isInitialized) {
            updateCalendar()

        }}

}*/
