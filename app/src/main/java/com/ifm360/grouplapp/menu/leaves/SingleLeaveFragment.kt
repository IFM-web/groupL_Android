package com.ifm360.grouplapp.menu.leaves


import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CustomToast
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date


class SingleLeaveFragment(private var context: Context) : Fragment() {
    private var dateSelectedListener: DateSelectedListener? = null
    private lateinit var calendarView: MaterialCalendarView
    private var selectedDate: CalendarDay? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_single_leave, container, false)
        calendarView = rootView.findViewById(R.id.calendarView)
        setupCalendar()

      /*  val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)*/

        // Set the CalendarView to current date
       // calendarView.date = calendar.timeInMillis
        // Disable user interactions

       /* calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->

            // Check if the selected date is in the past months

            if (year < currentYear || (year == currentYear && month >= currentMonth)) {
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                // Example: Log the selected date
                println("Selected Date: ${selectedDate.time}")
                dateSelectedListener?.onDateSelected(selectedDate.time , selectedDate.time)
            } else {
                // Reset the date to current date
                calendarView.date = calendar.timeInMillis
                CustomToast.showToast(requireContext(), "You cannot select dates from past months!")
            }
            // Handle date selection here

        }*/

        return rootView
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupCalendar() {
        // Get current date
        val today = LocalDate.now()
        val currentMonth = today.monthValue
        val currentYear = today.year

        // Set minimum date to the first day of the current month
        val firstDayOfCurrentMonth = today.withDayOfMonth(1)
        calendarView.state().edit()
            .setMinimumDate(CalendarDay.from(firstDayOfCurrentMonth.year, firstDayOfCurrentMonth.monthValue, 1))
            .commit()

        calendarView.setSelectionMode(MaterialCalendarView.SELECTION_MODE_SINGLE)

        calendarView.setOnDateChangedListener { widget, date, selected ->
            // Check if the date is in the past month
            if (date.year < currentYear || (date.year == currentYear && date.month < currentMonth)) {
                // Reset selection
                widget.clearSelection()
                CustomToast.showToast(context, "You cannot select past dates!")
            } else {
                if (selected) {
                    selectedDate = date
                    printSelectedDate(date)
                    generateAndPassDate()
                } else {
                    selectedDate = null
                }

            }
        }
    }


    private fun printSelectedDate(date: CalendarDay) {
        val formattedDate = String.format("%02d-%02d-%04d", date.day, date.month + 1, date.year) // Adjust month for display
        println("Selected date: $formattedDate")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun generateAndPassDate() {
        // Convert selected date to Date object
        val startDateAsDate = selectedDate?.let {
            Date.from(LocalDate.of(it.year, it.month, it.day).atStartOfDay(ZoneId.systemDefault()).toInstant())
        }

        // Pass the selected date and null for end date
        dateSelectedListener?.onDateSelected(startDateAsDate, startDateAsDate)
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
        calendarView.clearSelection()
        selectedDate = null
    }
   /* interface DateSelectedListener {
        fun onDateSelected(selectedDate: CalendarDay?)
    }*/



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
