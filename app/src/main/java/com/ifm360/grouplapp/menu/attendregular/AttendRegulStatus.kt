package com.ifm360.grouplapp.menu.attendregular

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityAttendRegulStatusBinding
import com.ifm360.grouplapp.databinding.ActivityLeaveStatusBinding
import com.ifm360.grouplapp.menu.leaves.LeaveRecordAdapter
import com.ifm360.grouplapp.menu.leaves.LeaveScreen
import com.ifm360.grouplapp.modelclasses.LeaveRecordResponseItem
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Arrays
import java.util.Calendar

class AttendRegulStatus : AppCompatActivity() {
    private lateinit var binding: ActivityAttendRegulStatusBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var attenRegulStatusAdapter: AttenRegulStatusAdapter
    private val monthMap: MutableMap<String, String> = HashMap()
    private var selectedMonth:kotlin.String? = null
    private var selectedYear:kotlin.String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ///setContentView(R.layout.activity_attend_regul_status)
        binding = ActivityAttendRegulStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        // Populate month spinner
        val months: MutableList<String> = ArrayList()
        months.addAll(Arrays.asList("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"))
        val monthAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.month.adapter = monthAdapter

        // Populate year spinner
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years: MutableList<String> = ArrayList()
        for (i in currentYear-1..currentYear + 1) {
            years.add(i.toString())
        }

        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years)
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.year.adapter = yearAdapter
        binding.year.setSelection(1)


        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        binding.month.setSelection(currentMonth)

        // Initialize month map
        initMonthMap()

        // Set initial selected month and year
        selectedMonth = monthMap[binding.month.selectedItem.toString()]
        selectedYear = binding.year.selectedItem.toString()

        // Call getLeaveRecords on activity start
        getAttRegulRecords(selectedYear!!, selectedMonth!!)

        // Spinner item selected listeners
        binding.month.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedMonthName = parent?.getItemAtPosition(position).toString()
                selectedMonth = monthMap[selectedMonthName]
                // Toast.makeText(this@MaterialReviewActivity, "Selected Month: $selectedMonth", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.year.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedYear = parent?.getItemAtPosition(position).toString()
                // Toast.makeText(this@MaterialReviewActivity, "Selected Year: $selectedYear", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        binding.submit.setOnClickListener {
            binding.leaveRecordsRcv.visibility = View.GONE
            getAttRegulRecords(selectedYear!!,selectedMonth!!)


        }
        binding.backIv.setOnClickListener {
            onBackPressed()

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

    private fun getAttRegulRecords(selectedYear:String,selectedMonth:String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.getAttRegulStatus("sams", UserObject.userId,
            UserObject.locationAutoId,selectedYear,selectedMonth)
            .enqueue(object : Callback<List<AttendRegulStatusListResponse>> {
                override fun onResponse(call: Call<List<AttendRegulStatusListResponse>>, response: Response<List<AttendRegulStatusListResponse>>) {
                    if (response.isSuccessful) {
                        val attendReguStatusResponseItem = response.body()
                        if (attendReguStatusResponseItem != null) {
                            binding.progressBarLr.visibility = View.GONE
                            binding.leaveRecordsRcv.visibility = View.VISIBLE

                            attenRegulStatusAdapter = AttenRegulStatusAdapter(this@AttendRegulStatus,attendReguStatusResponseItem)
                            binding.leaveRecordsRcv.layoutManager = LinearLayoutManager(this@AttendRegulStatus)
                            binding.leaveRecordsRcv.adapter = attenRegulStatusAdapter


                        }
                    } else {
                        // Handle unsuccessful response
                        Log.e("API Error", "Failed to fetch site list: ${response.code()}")
                        binding.progressBarLr.visibility = View.GONE
                        binding.leaveRecordsRcv.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<List<AttendRegulStatusListResponse>>, t: Throwable) {
                    // Handle failure
                    Log.e("API Error", "Failed to fetch site list", t)
                    binding.progressBarLr.visibility = View.GONE
                    binding.leaveRecordsRcv.visibility = View.VISIBLE
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()

    }


}