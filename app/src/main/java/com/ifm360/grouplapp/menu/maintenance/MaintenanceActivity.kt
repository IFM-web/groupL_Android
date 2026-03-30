package com.ifm360.grouplapp.menu.maintenance

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityMainRepairListBinding
import com.ifm360.grouplapp.databinding.ActivityMaintenanceBinding
import com.ifm360.grouplapp.ifm.scheduleWork.GeoMappedSiteFmResponseItem
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MaintenanceActivity : AppCompatActivity() {
    lateinit var binding:ActivityMaintenanceBinding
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
       // setContentView(R.layout.activity_maintenance)
        binding = ActivityMaintenanceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        for (users in SaveUsersInSharedPreference.getList(this@MaintenanceActivity)) {
            if (users.empId == UserObject.userId) {
                binding.userId.text = users.empId
                binding.userName.text = users.userName
                empName = users.userName
                pin = users.pin
                binding.designation.text = users.designation
                designation = users.designation
            }
        }

        binding.softServiceBt.setOnClickListener {
            val intent = Intent(this@MaintenanceActivity, MainRepairListActivity::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()

        }
        binding.repairBtn.setOnClickListener {
            val intent = Intent(this@MaintenanceActivity, MainRepairListActivity::class.java)
            intent.putExtra("type","Maintenance")
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()

        }

        binding.valueAddedService.setOnClickListener {
            val intent = Intent(this@MaintenanceActivity, ValueAddedServicesList::class.java)
            intent.putExtra("type","Maintenance")
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()

        }
        fetchClientSites(UserObject.locationAutoId, GlobalLocation.location.latitude, GlobalLocation.location.longitude)



    }

    private fun fetchClientSites(locationAutoid: String, latitude: String, longitude: String) {
        if (locationAutoid.isNotEmpty()) {
            retrofitInstance.getGeoMappedSitesFm("sams", locationAutoid, latitude, longitude)
                .enqueue(object : Callback<JsonElement?> {
                    override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                        binding.progressBar.visibility = View.GONE
                        if (response.isSuccessful) {
                            response.body()?.let { jsonElement ->
                                val type = object : TypeToken<List<GeoMappedSiteFmResponseItem>>() {}.type
                                val clientSites: List<GeoMappedSiteFmResponseItem> = Gson().fromJson(jsonElement, type)

                                // Check if the response contains the "No Site available" message
                                if (clientSites.isNotEmpty() && clientSites[0].MessageID == "0") {
                                 //   if (isAdded) {
                                        CustomToast.showToast(this@MaintenanceActivity, "No Site available within the current location !!")
                                  //  }
                                } else {
                                 //   if (isAdded) {
                                        populateSpinner(clientSites)
                                 //   }
                                }
                            } ?: run {
                                //if (isAdded) {
                                    CustomToast.showToast(this@MaintenanceActivity, "Response is empty")
                                    //parentFragmentManager.popBackStack()
                              //  }
                            }
                        } else {
                           // if (isAdded) {
                                CustomToast.showToast(this@MaintenanceActivity, "Failed to fetch client sites")
                                Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                                //parentFragmentManager.popBackStack()
                          //  }
                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                      //  if (isAdded) {
                            Toast.makeText(this@MaintenanceActivity, "Server Error", Toast.LENGTH_SHORT).show()
                            binding.progressBar.visibility = View.GONE
                     //   }
                    }
                })
        }
    }

    private fun populateSpinner(clientSites: List<GeoMappedSiteFmResponseItem>) {
        //if (isAdded) {
            val siteNames = clientSites.map { it.SiteName }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, siteNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerSelectSite.adapter = adapter
            binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                    val selectedSite = clientSites[position]
                    selctedClientCode = selectedSite.ClientCode
                    selectedAssmtId = selectedSite.AsmtId
                    selectedCompanyCode = selectedSite.CompanyCode
                    selectedLocationId = selectedSite.LocationAutoID


                    println("selected site and code $selectedSite $selctedClientCode $selectedAssmtId")
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Do nothing
                }
            }
        }
  //  }
}