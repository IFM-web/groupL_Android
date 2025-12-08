package com.ifm360.grouplapp.menu.report

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.DatePicker
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityShortageDashboardBinding
import com.ifm360.grouplapp.menu.material.MaterialReqActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ShortageDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityShortageDashboardBinding
    private lateinit var retrofitInstance: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityShortageDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        // Initialize the start date TextView with today's date
        val currentDate = Calendar.getInstance().time
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val formattedDate = sdf.format(currentDate)
        binding.startDateTv.text = formattedDate
        binding.startDateLl.setOnClickListener {
            showDatePickerDialog()
        }
        getDahboardDetails(binding.startDateTv.text.toString())

        binding.totalEmp.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","TotalEmp")
            startActivity(intent)
            finish()
        }
        binding.totalPresent.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Present")
            startActivity(intent)
            finish()

        }
        binding.totalAbsent.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Absent")
            startActivity(intent)
            finish()

        }

        binding.halfDay.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Half Day")
            startActivity(intent)
            finish()

        }
        binding.lessThanHalf.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Absent as Working Less than 4.5Hrs")
            startActivity(intent)
            finish()

        }
        binding.onLeave.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Leave")
            startActivity(intent)
            finish()

        }


        binding.lateReporting.setOnClickListener {
            val intent = Intent(this@ShortageDashboardActivity, ShortageReportActivity::class.java)
            intent.putExtra("date", binding.startDateTv.text.toString())
            intent.putExtra("status","Late")
            startActivity(intent)
            finish()

        }

        binding.backIv.setOnClickListener {
            onBackPressed()
        }
    }
    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                // Format the date as dd MMM yyyy
                val formattedDate = String.format(
                    "%02d %s %04d",
                    selectedDay,
                    getMonthAbbreviation(selectedMonth),
                    selectedYear
                )
                binding.startDateTv.text = formattedDate
                getDahboardDetails(formattedDate)
            },
            year, month, day
        )

        // ✅ Disable future dates (allow only today and past)
        datePickerDialog.datePicker.maxDate = calendar.timeInMillis

        datePickerDialog.show()
    }


    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }

    private fun getDahboardDetails(selectedDate: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.getShortageReportDashboard("sams", selectedDate,UserObject.userId)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val totalEmployee = jsonArray[0].asJsonObject["TotalEmp"]?.asString
                            val absent = jsonArray[0].asJsonObject["Absent"]?.asString
                            val present = jsonArray[0].asJsonObject["Present"]?.asString
                            val leave = jsonArray[0].asJsonObject["Leave"]?.asString
                            val halfDay = jsonArray[0].asJsonObject["Half Day"]?.asString
                            val late = jsonArray[0].asJsonObject["Late"]?.asString
                            val lessThanHalf = jsonArray[0].asJsonObject["Absent as Working Less than 4.5Hrs"]?.asString

                            binding.noTotalEmployee.text = totalEmployee
                            binding.noTotalAbsent.text = absent
                            binding.noTotalPresent.text = present
                            binding.noOnLeave.text = leave
                            binding.noHalfDayWorking.text = halfDay
                            binding.noLateWorking.text = late
                            binding.noWorkingLess.text = lessThanHalf




                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ShortageDashboardActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ShortageDashboardActivity, "Network error, please try again")
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}