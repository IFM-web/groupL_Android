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
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale

class MultipleLeaveFragment(private var context: Context) : Fragment() {
    private var dateSelectionListener: MultipleDateSelectionListener? = null
    private lateinit var calendarView: MaterialCalendarView
    private val selectedDates = mutableSetOf<CalendarDay>()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_multiple_leave, container, false)
        calendarView = view.findViewById(R.id.calendarViewOne)
        setupCalendar()
        // Setup listener for date changes
        return view
    }
    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupCalendar() {
        // Set minimum date to today
        val minDate = LocalDate.now()
        /*calendarView.state().edit()
            .setMinimumDate(CalendarDay.from(minDate.year, minDate.monthValue - 1, minDate.dayOfMonth))
            .commit()*/
        calendarView.state().edit()
            .setMinimumDate(CalendarDay.today())
            .commit()

        calendarView.setSelectionMode(MaterialCalendarView.SELECTION_MODE_MULTIPLE)
        calendarView.setOnDateChangedListener { widget, date, selected ->
            if (!date.isAfterToday()) {
                // If the selected date is before or equal to today, do not allow selection
                // Toast.makeText(context, "Past dates are not selectable", Toast.LENGTH_SHORT).show()
                widget.clearSelection()
            } else {
                if (selected) {
                    selectedDates.add(date)
                    printSelectedDate(date)
                } else {
                    selectedDates.remove(date)
                    // If you want to print when a date is unselected, uncomment the next line
                    // printUnselectedDate(date)
                }
                updateCalendarUI()
                generateAndPassDates()
                //generateAndPrintJSON()
            }
        }
    }

    private fun updateCalendarUI() {
        calendarView.clearSelection()
        for (date in selectedDates) {
            calendarView.setDateSelected(date, true)
        }
    }

    private fun CalendarDay.isAfterToday(): Boolean {
        val today = CalendarDay.today()
        return this.isAfter(today) || this == today
    }

    private fun printSelectedDate(date: CalendarDay) {
        val formattedDate = String.format("%02d-%02d-%04d", date.day, date.month, date.year)
        println("Selected date: $formattedDate")
    }

    fun setDateSelectionListener(listener: MultipleDateSelectionListener) {
        dateSelectionListener = listener
    }
    private fun generateAndPassDates() {
        dateSelectionListener?.onDatesSelected(selectedDates)
    }

   /* private fun generateAndPrintJSON() {
        if (selectedDates.isNotEmpty()) {
            val leaveEntries = selectedDates.map { date ->
                LeaveEntry(
                    UserObject.userId,
                    UserObject.locationAutoId,
                    "20554",
                    "Sick",
                    "",
                    formatDate(date),
                    formatDate(date)
                )
            }
            val jsonArray = JSONArray()
            leaveEntries.forEach { leaveEntry ->
                val jsonObject = JSONObject()
                jsonObject.put("EmployeeID", leaveEntry.employeeID)
                jsonObject.put("LocationAutoId", leaveEntry.locationAutoId)
                jsonObject.put("LeaveType", leaveEntry.leaveType)
                jsonObject.put("LeaveReason", leaveEntry.leaveReason)
                jsonObject.put("FromDateTime", leaveEntry.fromDateTime)
                jsonObject.put("ToDateTime", leaveEntry.toDateTime)
                jsonArray.put(jsonObject)
            }
            val jsonString = jsonArray.toString()
            // Here you can use the jsonString as needed, for example, send it to a server or log it
            Snackbar.make(requireView(), "JSON: $jsonString", Snackbar.LENGTH_LONG).show()
            println("json string $jsonString")
        }
    }*/

    private fun formatDate(calendarDay: CalendarDay): String {
        val calendar = Calendar.getInstance()
        calendar.set(calendarDay.year, calendarDay.month, calendarDay.day)
        val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }


    private fun printUnselectedDate(date: CalendarDay) {
        val formattedDate = String.format("%02d-%02d-%04d", date.day, date.month + 1, date.year)
        println("Unselected date: $formattedDate")
    }
    data class LeaveEntry(
        val employeeID: String,
        val locationAutoId: String,
        val leaveType: String,
        val leaveReason: String,
        val fromDateTime: String,
        val toDateTime: String
    )


    override fun onResume() {
        super.onResume()
        calendarView.clearSelection()
        selectedDates.clear()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MultipleDateSelectionListener) {
            dateSelectionListener = context
        } else {
            throw RuntimeException("$context must implement DateSelectedListener")
        }
    }
}

/*class MultipleLeaveFragment(private var context: Context) : Fragment() {

    private lateinit var calendarView: MaterialCalendarView
    private val selectedDates = mutableSetOf<CalendarDay>()
    //private lateinit var circleDecorator: CircleDecorator
   // private lateinit var circleDecorator: CircleDecorator
    //private val selectedDates = mutableSetOf<CalendarDay>()
     private lateinit var selectedDayDecorator: SelectedDateDecorator

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_multiple_leave, container, false)
        calendarView = rootView.findViewById(R.id.calendarView)

        // Set minimum date to current date
        calendarView.state().edit().setMinimumDate(CalendarDay.today()).commit()

        // Initialize the selected date decorator
        selectedDayDecorator = SelectedDateDecorator()

        // Add the selected date decorator to the calendar view
        calendarView.addDecorators(selectedDayDecorator)

        // Set a listener to handle date selection
        calendarView.setOnDateChangedListener { _, date, selected ->
            handleDateSelection(date, selected)
        }

        return rootView
    }

    private fun handleDateSelection(date: CalendarDay, selected: Boolean) {
        if (selected) {
            // Date is selected, add it to the set of selected dates
            selectedDates.add(date)
        } else {
            // Date is deselected, remove it from the set of selected dates
            selectedDates.remove(date)
        }

        // Log the selected dates for debugging
        Log.d("MultipleLeaveFragment", "Selected dates: $selectedDates")

        // Update the selected date decorator to reflect the changes
        selectedDayDecorator.setSelectedDates(selectedDates)
    }

    inner class SelectedDateDecorator : DayViewDecorator {
        private var selectedDates = mutableSetOf<CalendarDay>()

        override fun shouldDecorate(day: CalendarDay): Boolean {
            return selectedDates.contains(day)
        }

        override fun decorate(view: DayViewFacade) {
            // Apply the circle shape drawable to selected dates
            ContextCompat.getDrawable(requireContext(), R.drawable.circle_round)?.let {
                view.setSelectionDrawable(it)
            }
        }

        fun setSelectedDates(dates: Set<CalendarDay>) {
            selectedDates = dates.toMutableSet()
            calendarView.invalidateDecorators()
            Log.d("SelectedDateDecorator", "Selected dates: $selectedDates")
        }
    }










}*/



/*
class MultipleLeaveFragment(private var context: Context) : Fragment() {
    private lateinit var binding :FragmentMultipleLeaveBinding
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
        binding =  DataBindingUtil.inflate(inflater,R.layout.fragment_multiple_leave, container, false)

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
