package com.ifm360.grouplapp.menu.material

import android.app.AlertDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityMaterialHomeBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.ifm.scheduleWork.GeoMappedSiteFmResponseItem
import com.ifm360.grouplapp.menu.material.response.MaterialEnableDateResponse
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponseItem
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MaterialHome : AppCompatActivity() {
    private lateinit var binding: ActivityMaterialHomeBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null
    private lateinit var retrofitInstance: ApiInterface
    private var selctedClientCode = ""
    private var selectedAssmtId= ""
    private var selectedCompanyCode = ""
    private var selectedLocationId = ""
    private var designation = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMaterialHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        for (users in SaveUsersInSharedPreference.getList(this@MaterialHome)) {
            if (users.empId == UserObject.userId) {
                binding.userId.text = users.empId
                binding.userName.text = users.userName
                empName = users.userName
                pin = users.pin
                binding.designation.text = users.designation
                designation = users.designation
            }
        }
        binding.continueBtn.setOnClickListener {
          /*  val intent = Intent(this@MaterialHome, MaterialReqActivity::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
          //  intent.putExtra("locationId",UserObject.locationAutoId)
            intent.putExtra("companyCode",selectedCompanyCode)
            startActivity(intent)*/

            if (selctedClientCode.isEmpty()) {
                Toast.makeText(this, "Please select site", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            getMaterialDateAndTime()

        }

        binding.materialCons.setOnClickListener {
            showMonthYearDialog()

        }
        binding.backIv.setOnClickListener {
            val intent = Intent(this@MaterialHome, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
        val imagePath = SaveUsersInSharedPreference.getProfileImagePath(this@MaterialHome)
        if (!imagePath.isNullOrEmpty()) {
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.profilePic.setImageBitmap(bitmap)

            }
        }
    }
  /*  private fun fetchClientSites(locationAutoid: String) {
        if (locationAutoid.isNotEmpty()) {
            retrofitInstance.getGeoMappedSites("sams", locationAutoid)
                .enqueue(object : Callback<GeoMappedResponse?> {
                    override fun onResponse(call: Call<GeoMappedResponse?>, response: Response<GeoMappedResponse?>) {
                        binding.progressBar.visibility = View.GONE
                        if (response.isSuccessful) {
                            response.body()?.let { geoMappedResponse ->
                                val type = object : TypeToken<List<GeoMappedResponse?>>() {}.type
                                val clientSites: List<GeoMappedResponse?> = Gson().fromJson(geoMappedResponse.toString(), type)

                                // Check if the response contains the "No Site available" message
                                if (clientSites.isNotEmpty()) {
                                        CustomToast.showToast(this@MaterialHome, "No Site available within the current location !!")

                                } else {
                                        populateSpinner(clientSites)

                                }
                            } ?: run {

                                    CustomToast.showToast(this@MaterialHome, "Response is empty")
                                    //parentFragmentManager.popBackStack()

                            }
                        } else {

                                CustomToast.showToast(this@MaterialHome, "Failed to fetch client sites")
                                Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                                //parentFragmentManager.popBackStack()

                        }
                    }

                    override fun onFailure(call: Call<GeoMappedResponse?>, t: Throwable) {
                            Toast.makeText(this@MaterialHome, "Server Error", Toast.LENGTH_SHORT).show()
                            binding.progressBar.visibility = View.GONE

                    }
                })
        }
    }*/



    private fun getSitesFromServer(locationAutoid: String, userId: String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getGeoMappedSites("sams", userId, locationAutoid)
            .enqueue(object : Callback<GeoMappedResponse?> {
                override fun onResponse(
                    call: Call<GeoMappedResponse?>,
                    response: Response<GeoMappedResponse?>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val sites = response.body()!! // List<GeoMappedResponseItem>
                        binding.progressBar.visibility = View.GONE
                        populateSpinner(sites)
                    } else {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@MaterialHome, "No sites found", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<GeoMappedResponse?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@MaterialHome, "Failed to fetch sites", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun getMaterialDateAndTime() {

        binding.progressBar.visibility = View.VISIBLE

        retrofitInstance.getMaterialEnableDateAndTime("sams", selctedClientCode)
            .enqueue(object : Callback<List<MaterialEnableDateResponse>> {

                override fun onResponse(
                    call: Call<List<MaterialEnableDateResponse>>,
                    response: Response<List<MaterialEnableDateResponse>>
                ) {

                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && !response.body().isNullOrEmpty()) {

                        val data = response.body()!![0]

                        checkDateRange(data.FromDate, data.ToDate, data.DisplayFromDate, data.DisplayToDate)

                    } else {
                        Toast.makeText(
                            this@MaterialHome,
                            "No Date Range Found",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<MaterialEnableDateResponse>>,
                    t: Throwable
                ) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MaterialHome,
                        "Failed to fetch date",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun checkDateRange(
        from: String,
        to: String,
        displayFromDate: String,
        disToDate: String
    ) {

        try {

            val sdf = SimpleDateFormat(
                "M/d/yyyy hh:mm:ss a",
                Locale.getDefault()
            )

            val fromDate = sdf.parse(from)
            val toDate = sdf.parse(to)

            if (fromDate == null || toDate == null) {
                throw Exception("Invalid date")
            }

            val fromCalendar = Calendar.getInstance()
            fromCalendar.time = fromDate

            val toCalendar = Calendar.getInstance()
            toCalendar.time = toDate

            val currentCalendar = Calendar.getInstance()

            // Remove time from all three dates
            fromCalendar.set(Calendar.HOUR_OF_DAY, 0)
            fromCalendar.set(Calendar.MINUTE, 0)
            fromCalendar.set(Calendar.SECOND, 0)
            fromCalendar.set(Calendar.MILLISECOND, 0)

            toCalendar.set(Calendar.HOUR_OF_DAY, 0)
            toCalendar.set(Calendar.MINUTE, 0)
            toCalendar.set(Calendar.SECOND, 0)
            toCalendar.set(Calendar.MILLISECOND, 0)

            currentCalendar.set(Calendar.HOUR_OF_DAY, 0)
            currentCalendar.set(Calendar.MINUTE, 0)
            currentCalendar.set(Calendar.SECOND, 0)
            currentCalendar.set(Calendar.MILLISECOND, 0)

            val currentDate = currentCalendar.time
            val startDate = fromCalendar.time
            val endDate = toCalendar.time

            // Inclusive date check
            if (!currentDate.before(startDate) &&
                !currentDate.after(endDate)
            ) {

                val intent = Intent(
                    this,
                    MaterialReqActivity::class.java
                )

                intent.putExtra("clientCode", selctedClientCode)
                intent.putExtra("asmtID", selectedAssmtId)
                intent.putExtra("companyCode", selectedCompanyCode)

                startActivity(intent)

            } else {

                showMessageDialog(
                    "Material Request is allowed only from $displayFromDate to $disToDate"
                )
            }

        } catch (e: Exception) {

            e.printStackTrace()

            Toast.makeText(
                this,
                "Invalid date received from server",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showMessageDialog(message: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Alert")
            .setMessage(message).setCancelable(false)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun populateSpinner(clientSites: List<GeoMappedResponseItem>) {
        val siteNames = clientSites.map { it.ClientSiteName }

        val adapter = ArrayAdapter(
            this@MaterialHome,
            android.R.layout.simple_spinner_item,
            siteNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = adapter

        binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val selectedSite = clientSites[position]

                selctedClientCode = selectedSite.ClientCode
                selectedAssmtId = selectedSite.AsmtId
                selectedCompanyCode = selectedSite.CompanyCode


                println("Selected Site: ${selectedSite.ClientSiteName}, Code: $selctedClientCode, AsmtId: $selectedAssmtId")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }
    }


    private fun showMonthYearDialog() {

        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year, null)

        val monthSpinner = dialogView.findViewById<Spinner>(R.id.spMonth)
        val yearSpinner = dialogView.findViewById<Spinner>(R.id.spYear)

        val months = listOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )

        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH) // 0-based
        val currentYear = calendar.get(Calendar.YEAR)

        // Only Previous, Current and Next year
        val years = listOf(
            (currentYear - 1).toString(),
            currentYear.toString(),
            (currentYear + 1).toString()
        )

        val monthAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            months
        )

        val yearAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            years
        )

        monthSpinner.adapter = monthAdapter
        yearSpinner.adapter = yearAdapter

        // Default selection = Current Month & Current Year
        monthSpinner.setSelection(currentMonth)
        yearSpinner.setSelection(1) // Current year is at index 1

        AlertDialog.Builder(this)
            .setTitle("Select Month & Year")
            .setView(dialogView)
            .setPositiveButton("Continue") { _, _ ->

                val monthName = months[monthSpinner.selectedItemPosition]
                val monthNumber = String.format("%02d", monthSpinner.selectedItemPosition + 1)
                val year = years[yearSpinner.selectedItemPosition]

                val intent = Intent(this, MaterialConsumptionActivity::class.java)
                intent.putExtra("asmtId", selectedAssmtId)
                intent.putExtra("clientCode",selctedClientCode)
                intent.putExtra("month", monthNumber)
                intent.putExtra("year", year)
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }




    override fun onResume() {
        super.onResume()
        getSitesFromServer(UserObject.locationAutoId, UserObject.userId)

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@MaterialHome, MainActivity::class.java)
        startActivity(intent)
        finish()

    }



}