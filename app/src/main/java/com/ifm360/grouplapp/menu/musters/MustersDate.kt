package com.ifm360.grouplapp.menu.musters

import android.content.Intent
import android.icu.text.SimpleDateFormat
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityMustersDateBinding
import com.ifm360.grouplapp.home.MainActivity
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.util.Locale

class MustersDate : AppCompatActivity() {
    private lateinit var binding: ActivityMustersDateBinding
    private lateinit var retrofitInstance: ApiInterface
    private val monthMap: MutableMap<String, String> = HashMap()
    private var selectedMonth: String? = null
    private var selectedYear: String? = null
    private lateinit var calendarView: MaterialCalendarView
    private val highlightedDates = mutableSetOf<CalendarDay>()
    private val attendanceRecords = mutableMapOf<CalendarDay, AttendanceMusterResponse>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMustersDateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        calendarView = findViewById(R.id.musterCalenderView)
        calendarView.visibility = View.GONE

        calendarView.setShowOtherDates(MaterialCalendarView.SHOW_NONE)

        calendarView.setOnMonthChangedListener { _, _ -> updateCalendarView() }

        calendarView.setOnDateChangedListener { _, date, selected ->
            if (attendanceRecords.containsKey(date)) {
                showAttendancePopup(date)
            } else {
                Toast.makeText(this, "No data available for this date.", Toast.LENGTH_SHORT).show()
                if (selected) {
                    calendarView.setDateSelected(date, false)
                }
            }
        }

        populateMonthAndYearSpinners()

        binding.submit.setOnClickListener {
            getLeaveRecords(selectedYear!!, selectedMonth!!)
            val year = selectedYear!!.toInt()
            val month = selectedMonth!!.toInt()
            calendarView.setCurrentDate(CalendarDay.from(year, month, 1))
            binding.legendFlow.visibility = View.VISIBLE
        }

        binding.backIv.setOnClickListener {
            startActivity(Intent(this@MustersDate, MainActivity::class.java))
            finish()
        }
    }

    private fun populateMonthAndYearSpinners() {
        val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val monthAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.month.adapter = monthAdapter

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear -1..currentYear + 1).map { it.toString() }
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years)
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.year.adapter = yearAdapter
        binding.year.setSelection(1)

        binding.month.setSelection(Calendar.getInstance().get(Calendar.MONTH))

        initMonthMap()

        binding.month.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedMonthName = parent?.getItemAtPosition(position).toString()
                selectedMonth = monthMap[selectedMonthName]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.year.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedYear = parent?.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun initMonthMap() {
        monthMap["January"] = "01"
        monthMap["February"] = "02"
        monthMap["March"] = "03"
        monthMap["April"] = "04"
        monthMap["May"] = "05"
        monthMap["June"] = "06"
        monthMap["July"] = "07"
        monthMap["August"] = "08"
        monthMap["September"] = "09"
        monthMap["October"] = "10"
        monthMap["November"] = "11"
        monthMap["December"] = "12"
    }

    private fun getLeaveRecords(selectedYear: String, selectedMonth: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.getAttendanceMuster("sams", UserObject.userId, UserObject.locationAutoId, selectedYear, selectedMonth)
            .enqueue(object : Callback<List<AttendanceMusterResponse>> {
                override fun onResponse(call: Call<List<AttendanceMusterResponse>>, response: Response<List<AttendanceMusterResponse>>) {
                    binding.progressBarLr.visibility = View.GONE
                    if (response.isSuccessful) {
                        calendarView.visibility = View.VISIBLE
                        response.body()?.let { highlightApplyDates(it) }
                    } else {
                        Log.e("API Error", "Failed to fetch leave records: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<List<AttendanceMusterResponse>>, t: Throwable) {
                    Log.e("API Error", "Failed to fetch leave records", t)
                    binding.progressBarLr.visibility = View.GONE
                }
            })
    }

    private fun highlightApplyDates(leaveRecords: List<AttendanceMusterResponse>) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        highlightedDates.clear()
        attendanceRecords.clear()
        // Clear previous decorators if needed
        calendarView.removeDecorators()

        for (record in leaveRecords) {
            try {
                val date = dateFormat.parse(record.Date)
                val calendar = Calendar.getInstance().apply { time = date }
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH) + 1
                val day = calendar.get(Calendar.DAY_OF_MONTH)
                val calendarDay = CalendarDay.from(year, month, day)

                // Store attendance record
                attendanceRecords[calendarDay] = record
                highlightedDates.add(calendarDay)

                // Decide the color based on the status
                val drawableResId = when (record.Status) {
                    "P" -> R.drawable.circle_green
                    "A" -> R.drawable.circle_red
                    "L" -> R.drawable.circle_pink
                    "HD" ->R.drawable.circle_purple
                    "R" ->R.drawable.circle_white
                    "H" ->R.drawable.circle_lime
                    "OD" ->R.drawable.circle_blue
                    else -> continue
                }

                // Create and apply the circle background decorator
                val decorator = CircleBackgroundDecorator(this, setOf(calendarDay), drawableResId)
                calendarView.addDecorator(decorator)

            } catch (e: Exception) {
                Log.e("Date Parsing Error", "Failed to parse date: ${record.Date}", e)
            }
        }
    }



    private fun showAttendancePopup(date: CalendarDay) {
        val record = attendanceRecords[date]
        record?.let {
            AlertDialog.Builder(this)
                .setTitle("Attendance Details")
                .setMessage("Date: ${it.Date}\nCheckIn: ${it.CheckIn}\nCheckOut: ${it.CheckOut}")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun updateCalendarView() {
        if (selectedYear != null && selectedMonth != null) {
            val year = selectedYear!!.toInt()
            val month = selectedMonth!!.toInt()
            calendarView.setCurrentDate(CalendarDay.from(year, month, 1))
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@MustersDate, MainActivity::class.java))
        finish()
    }
}










