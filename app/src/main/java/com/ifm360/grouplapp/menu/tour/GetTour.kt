package com.ifm360.grouplapp.menu.tour


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.gson.JsonArray
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.ShiftDetailsObject
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityGetTourBinding
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.modelclasses.InOutTimeModel
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GetGeoMappedSmartFm
import com.ifm360.grouplapp.modelclasses.shiftwithtime_model.ShiftWithTimeResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GetTour : AppCompatActivity() {
    lateinit var binding: ActivityGetTourBinding
    private lateinit var routeArray: JsonArray
    private val routeNames = ArrayList<String>()
    private val routeDescript = ArrayList<String>()
    private var companyCode: String = ""

    private val siteNames = ArrayList<String>()
    private val siteIds = ArrayList<String>()
    private val clientCode = ArrayList<String>()
    private val shiftCodes = ArrayList<String>()
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGetTourBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        companyCode = intent.getStringExtra("companyCode").toString()
        if (SaveUsersInSharedPreference.getCompanyCode(this@GetTour) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                this@GetTour) == "MMPL") {
            getGeoMappedSitesSmartFm(UserObject.locationAutoId, UserObject.userId,
                GlobalLocation.location.latitude,
                GlobalLocation.location.longitude)


        } else {
            //site list called//site list called
            getSitesFromServer(
                UserObject.locationAutoId,
                UserObject.userId
            )

        }
        binding.siteSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                    val selectedSiteId = siteIds[position]
                    val selectedClientCode = clientCode[position]

                    getShiftsFromServer(
                        UserObject.locationAutoId,
                        UserObject.userId,
                        selectedClientCode,
                        selectedSiteId
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.shiftSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                    val selectedShiftCode = shiftCodes[position]

                    getRoutes(selectedShiftCode)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }



        binding.submit.setOnClickListener {
            println("Shifts ${shiftCodes[binding.shiftSpinner.selectedItemPosition]}")

            if (!::routeArray.isInitialized || routeArray.size() == 0) {
                CustomToast.showToast(this@GetTour, "No Route Selected")
                return@setOnClickListener
            }

            if (!binding.year.isEnabled) {
                CustomToast.showToast(this@GetTour, "No Routes Available")
                return@setOnClickListener
            }

            val position = binding.year.selectedItemPosition

            if (position < 0 || position >= routeArray.size()) {
                CustomToast.showToast(this@GetTour, "Invalid Route")
                return@setOnClickListener
            }

            val obj = routeArray[position].asJsonObject

            val startTime = obj.get("StartTime").asString
            val endTime = obj.get("EndTime").asString


            if (isCurrentTimeInRange(startTime, endTime)) {

                val intent = Intent(this@GetTour, InsertTour::class.java)
                intent.putExtra("routeName", obj.get("RouteName").asString)
                intent.putExtra("routeDes", obj.get("RouteDesc").asString)
                intent.putExtra("companyCode", companyCode)
                intent.putExtra("shiftCode", shiftCodes[binding.shiftSpinner.selectedItemPosition])
                startActivity(intent)
                finish()

            } else {
                CustomToast.showToast(this@GetTour, "This Tour is not active now")
            }
        }
        binding.backIv.setOnClickListener {
            finish()
        }

    }
    private fun isCurrentTimeInRange(start: String, end: String): Boolean {

        val format = SimpleDateFormat("HH:mm", Locale.getDefault())

        val startTime = format.parse(start)
        val endTime = format.parse(end)

        val current = format.parse(format.format(Date()))

        return current!!.after(startTime) && current.before(endTime)
    }
    private fun getGeoMappedSitesSmartFm(
        locationAutoid: String, userId: String, latitude: String, longitude: String
    ) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            retrofitInstance.getGeoMappedSitesName(
                "sams", locationAutoid, latitude, longitude
            ).enqueue(object : Callback<GetGeoMappedSmartFm?> {
                override fun onResponse(
                    call: Call<GetGeoMappedSmartFm?>,
                    response: Response<GetGeoMappedSmartFm?>
                ) {
                    if (response.isSuccessful) {
                        Log.d("TZZZZZZZZZ", "onResponse: this is here 2")
                        if (response.body()!![0].MessageID.toInt() == 1) {
                            val body = response.body()
                            siteNames.clear()
                            siteIds.clear()

                            for (i in body!!.indices) {
                                val obj = body[i]
                                siteNames.add(obj.SiteName)
                                siteIds.add(obj.AsmtId)
                                clientCode.add(obj.ClientCode)

                            }

                            val adapter = ArrayAdapter(
                                this@GetTour,
                                android.R.layout.simple_spinner_dropdown_item,
                                siteNames
                            )

                            binding.siteSpinner.adapter = adapter

                            //fetchAllShiftsForSites(locationAutoid, userId, siteList)
                        } else {
                            CustomToast.showToast(this@GetTour,
                                response.body()?.get(0)?.MessageString.toString())
                        }
                    } else {
                        binding.progressBar.visibility = View.GONE
                        CustomToast.showToast(this@GetTour, "Server Not Responding")
                    }
                }

                override fun onFailure(
                    call: Call<GetGeoMappedSmartFm?>,
                    t: Throwable
                ) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@GetTour, "Server Not Responding")

                }
            })
        }

    }

    private fun getSitesFromServer(
        locationAutoid: String,
        userId: String
    ) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            retrofitInstance.getGeoMappedSites(
                "sams", userId, locationAutoid
            ).enqueue(object : Callback<GeoMappedResponse?> {
                override fun onResponse(
                    call: Call<GeoMappedResponse?>,
                    response: Response<GeoMappedResponse?>
                ) {
                    if (response.isSuccessful) {
                        Log.d("TZZZZZZZZZ", "onResponse: this is here 2")
                        if (response.body()!![0].MessageID.toInt() == 1) {
                            val body = response.body()

                            siteNames.clear()
                            siteIds.clear()

                            for (i in body!!.indices) {
                                val obj = body[i]
                                siteNames.add(obj.ClientSiteName)
                                siteIds.add(obj.AsmtId)
                                clientCode.add(obj.ClientCode)

                            }

                            val adapter = ArrayAdapter(
                                this@GetTour,
                                android.R.layout.simple_spinner_dropdown_item,
                                siteNames
                            )

                            binding.siteSpinner.adapter = adapter

                        } else {

                            CustomToast.showToast(this@GetTour,
                                "No Site available within the current location !!")
                            binding.progressBar.visibility = View.GONE
                        }
                    } else {
                        ///startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                        CustomToast.showToast(this@GetTour,
                            "No Site available within the current location !!")
                        binding.progressBar.visibility = View.GONE
                    }
                }

                override fun onFailure(
                    call: Call<GeoMappedResponse?>,
                    t: Throwable
                ) {
                    /// startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@GetTour, "No Site available within the current location !!")

                }
            })
        }

    }

    private fun getShiftsFromServer(
        locationAutoid: String,
        userId: String,
        siteSelect: String,
        asmtId: String
    ) {
        Log.d(
            "TAGGGGGGGGGGGG",
            "getShiftsFromServer: $locationAutoid ${UserObject.userId} $siteSelect ${ShiftDetailsObject.asmtId}"
        )
        if (siteSelect.isNotEmpty() && userId.isNotEmpty() && locationAutoid.isNotEmpty() && asmtId.isNotEmpty()) {
            retrofitInstance.getAttendancDailyWithShift(
                "sams",
                siteSelect, ShiftDetailsObject.asmtId,
                locationAutoid, UserObject.userId
            ).enqueue(object : Callback<ShiftWithTimeResponse?> {
                override fun onResponse(
                    call: Call<ShiftWithTimeResponse?>,
                    response: Response<ShiftWithTimeResponse?>
                ) {
                    if (response.isSuccessful) {

                        val data = response.body()

                        shiftCodes.clear()

                        for (i in data!!.indices) {
                            val obj = data[i]
                            obj.ShiftCode?.let { shiftCodes.add(it) }
                        }

                        val adapter = ArrayAdapter(
                            this@GetTour,
                            android.R.layout.simple_spinner_dropdown_item,
                            shiftCodes
                        )

                        binding.shiftSpinner.adapter = adapter


                    } else {
                        CustomToast.showToast(this@GetTour, "Shifts Not Found")
                    }
                }

                override fun onFailure(call: Call<ShiftWithTimeResponse?>, t: Throwable) {
                    startActivity(Intent(this@GetTour, DashBoardScreen::class.java))

                }
            })
        }


    }

    private fun getRoutes(shiftCode: String) {

        binding.progressBarLr.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val result = retrofitInstance.getTourLists(
                    "sams",
                    companyCode,
                    shiftCode
                )

                binding.progressBarLr.visibility = View.GONE
                val jsonArray = result.asJsonArray

                // 👉 Safety check
                if (result == null || jsonArray.size() == 0) {
                    handleNoRouteData()
                    return@launch
                }

                // 👉 Check if API returned "No Data Available"
                val firstObj = jsonArray[0].asJsonObject

                if (firstObj.has("Message")) {
                    val message = firstObj.get("Message").asString

                    if (message.contains("No Data", true)) {
                        handleNoRouteData()
                        return@launch
                    }
                }

                // ✅ Normal flow
                routeArray = result.asJsonArray
                routeNames.clear()

                for (i in 0 until routeArray.size()) {
                    val obj = routeArray[i].asJsonObject
                    routeNames.add(obj.get("RouteName").asString)
                    routeDescript.add(obj.get("RouteDesc").asString)
                }

                val adapter = ArrayAdapter(
                    this@GetTour,
                    android.R.layout.simple_spinner_dropdown_item,
                    routeDescript
                )

                binding.year.adapter = adapter
                binding.year.isEnabled = true

            } catch (e: Exception) {
                binding.progressBarLr.visibility = View.GONE
                handleNoRouteData()
            }
        }
    }
    private fun handleNoRouteData() {

        routeNames.clear()
        routeDescript.clear()

        val emptyList = arrayListOf("No Routes Available")

        val adapter = ArrayAdapter(
            this@GetTour,
            android.R.layout.simple_spinner_dropdown_item,
            emptyList
        )

        binding.year.adapter = adapter

        //  Disable spinner
        binding.year.isEnabled = false

        //  Clear routeArray to avoid crash
        routeArray = JsonArray()

        CustomToast.showToast(this@GetTour, "No Routes Available")
    }




}