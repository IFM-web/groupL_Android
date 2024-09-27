package com.ifm360.grouplapp.menu.leaves

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CustomToast
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.MaterialCalendarView.SELECTION_MODE_RANGE
import com.prolificinteractive.materialcalendarview.OnRangeSelectedListener
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale


class LongLeaveFragment(private var context: Context) : Fragment() {
    private var dateSelectedListener: DateSelectedListener? = null
    private lateinit var startDateTextView: TextView
    private lateinit var endDateTextView: TextView
    private lateinit var materialCalendarView: MaterialCalendarView

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_long_leave, container, false)

        startDateTextView = view.findViewById(R.id.fromLongLeave_edt)
        endDateTextView = view.findViewById(R.id.toLongLeave_edt)
        materialCalendarView = view.findViewById(R.id.calendarViewThree)

        setupCalendar()

        return view
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupCalendar() {
        // Get current date
        val today = LocalDate.now()

        // Set minimum date to the first day of the current month
        val firstDayOfCurrentMonth = today.withDayOfMonth(1)
        materialCalendarView.state().edit()
            .setMinimumDate(CalendarDay.from(firstDayOfCurrentMonth.year, firstDayOfCurrentMonth.monthValue, 1))
            .commit()

        materialCalendarView.selectionMode = SELECTION_MODE_RANGE

        materialCalendarView.setOnRangeSelectedListener(object : OnRangeSelectedListener {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onRangeSelected(
                widget: MaterialCalendarView,
                dates: List<CalendarDay>
            ) {
                // Validate selected range
                if (dates.isNotEmpty()) {
                    val startDate = convertToLocalDate(dates[0])
                    val endDate = convertToLocalDate(dates[dates.size - 1])

                    // Ensure the selected range is valid (not in the past)
                    /*if (startDate.isBefore(today) || endDate.isBefore(today)) {
                        widget.clearSelection()
                        CustomToast.showToast(context, "You cannot select dates from past months!")
                        return
                    }*/

                    updateSelectedDates(startDate, endDate)

                    // Convert LocalDate objects to Date objects
                    val startDateAsDate = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                    val endDateAsDate = Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant())

                    dateSelectedListener?.onDateSelected(startDateAsDate, endDateAsDate)
                }
            }
        })

        materialCalendarView.setOnDateChangedListener { widget, date, selected ->
            if (selected) {
                println("Single date selected")
                dateSelectedListener?.onDateSelected(null, null)
                startDateTextView.text = "DD/MM/YYYY"
                endDateTextView.text = "DD/MM/YYYY"
            } else {
                println("No date selected")
                dateSelectedListener?.onDateSelected(null, null)
                startDateTextView.text = "DD/MM/YYYY"
                endDateTextView.text = "DD/MM/YYYY"
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun convertToLocalDate(calendarDay: CalendarDay): LocalDate {
        return LocalDate.of(calendarDay.year, calendarDay.month , calendarDay.day) // Adjust month
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updateSelectedDates(startDate: LocalDate, endDate: LocalDate) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        startDateTextView.text = dateFormat.format(Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant()))
        endDateTextView.text = dateFormat.format(Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant()))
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

    override fun onResume() {
        super.onResume()
        materialCalendarView.clearSelection()
    }
}








/*class LongLeaveFragment(private var context: Context) : Fragment() {
    private lateinit var binding: FragmentLongLeaveBinding
    private lateinit var calendar: Calendar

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
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_long_leave, container, false)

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
