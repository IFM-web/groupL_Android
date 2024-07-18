package com.ifm360.grouplapp.menu.attendregular

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonElement
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityAttendRegularisationBinding
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.home.MainActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AttendRegularisation : AppCompatActivity() {
    private lateinit var binding: ActivityAttendRegularisationBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var clientSitesAdapter: ArrayAdapter<String>
    private var clientSitesList: MutableList<String> = mutableListOf()
    private var clientSiteDataMap: MutableMap<String, Pair<String, String>> = mutableMapOf()
    private var selectedClientCode = ""
    private var selectedClientSiteName = ""
    private var selectedAsmtId= ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_attend_regularisation)
        binding = ActivityAttendRegularisationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        setupViews()
        fetchClientSites(UserObject.locationAutoId, UserObject.userId)
    }

    private fun setupViews() {
        clientSitesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, clientSitesList)
        clientSitesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = clientSitesAdapter

        // Initialize the start date TextView with today's date
        val currentDate = Calendar.getInstance().time
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val formattedDate = sdf.format(currentDate)
        binding.startDateTv.text = formattedDate

        binding.startDateLl.setOnClickListener {
            showDatePickerDialog()
        }

        binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedClientSite = clientSitesList[position]
                val pair = clientSiteDataMap[selectedClientSite]
                pair?.let { data ->
                    val (asmtId, clientCode) = data
                    Log.d("TAG", "Selected Client Site: $selectedClientSite, AsmtId: $asmtId, ClientCode: $clientCode")
                    selectedClientCode = clientCode
                    selectedAsmtId =asmtId
                    selectedClientSiteName = selectedClientSite
                    // Perform further actions based on selection
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnContinue.setOnClickListener {
            if(binding.checkTime.text.toString().equals("") || binding.checkOutTime.text.toString().equals("")){
                CustomToast.showToast(this@AttendRegularisation, "Fill All the details!!")
            } else {
                println("submit data ${binding.checkTime.text.toString()} ${binding.checkOutTime.text} ${binding.startDateTv.text} ${UserObject.userId} ${UserObject.userNames} ${UserObject.designation}")
                binding.progressBarAr.visibility =View.VISIBLE
                applyAttendanceRegularlisation(selectedClientCode,selectedClientSiteName,selectedAsmtId,binding.startDateTv.text.toString(),binding.checkTime.text.toString(),binding.checkOutTime.text.toString())
            }

        }

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@AttendRegularisation,
                MainActivity::class.java))
            finish()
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
                val formattedDate = String.format("%02d %s %04d", selectedDay, getMonthAbbreviation(selectedMonth), selectedYear)
                binding.startDateTv.text = formattedDate
            },
            year, month, day
        )

        // Set the minimum date to today
       // datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }



    private fun fetchClientSites(locationAutoid: String, userId: String) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            retrofitInstance.getGeoMappedSites("sams", userId, locationAutoid)
                .enqueue(object : Callback<GeoMappedResponse?> {
                    override fun onResponse(
                        call: Call<GeoMappedResponse?>,
                        response: Response<GeoMappedResponse?>
                    ) {
                        if (response.isSuccessful) {
                            response.body()?.let { list ->
                                for (item in list) {
                                    val clientSiteName = item.ClientSiteName
                                    val asmtId = item.AsmtId
                                    val clientCode = item.ClientCode
                                    clientSitesList.add(clientSiteName)
                                    clientSiteDataMap[clientSiteName] = Pair(asmtId, clientCode)
                                }
                                clientSitesAdapter.notifyDataSetChanged()
                            }
                        } else {
                            Toast.makeText(this@AttendRegularisation, "Failed to fetch client sites", Toast.LENGTH_SHORT).show()
                            Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<GeoMappedResponse?>, t: Throwable) {
                        Toast.makeText(this@AttendRegularisation, "Network Error", Toast.LENGTH_SHORT).show()
                        Log.e("AttendRegularisation", "Error fetching client sites", t)
                    }
                })
        }
    }

    private fun applyAttendanceRegularlisation(clientCode:String,siteName:String,asmtId:String,selectedDate:String,inTime:String,outTime:String) {
        binding.btnContinue.isClickable = false
        binding.btnContinue.isClickable = false
        retrofitInstance.applyForAttRegul(
            "sams",
            clientCode,
            asmtId,
            siteName,
            UserObject.userId,
            UserObject.userNames,
            UserObject.designation,
            UserObject.locationAutoId,
            selectedDate,
            inTime,
            outTime,
            binding.remarks.text.toString()
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        binding.progressBarAr.visibility =View.GONE
                        binding.btnContinue.isClickable = true
                        binding.btnContinue.isClickable = true
                        //CustomToast.showToast(this@BackGroundService,"Out OF Location")
                        CustomToast.showToast(this@AttendRegularisation, "Attendance Regularisation Request Sent For The Approval.")
                        startActivity(Intent(this@AttendRegularisation, MainActivity::class.java))
                        finish()


                    } else {
                        binding.progressBarAr.visibility =View.GONE
                        binding.btnContinue.isClickable = true
                        binding.btnContinue.isClickable = true
                        CustomToast.showToast(this@AttendRegularisation, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.btnContinue.isClickable = true
                    binding.btnContinue.isClickable = true
                    binding.progressBarAr.visibility =View.GONE
                }
            })


    }

}