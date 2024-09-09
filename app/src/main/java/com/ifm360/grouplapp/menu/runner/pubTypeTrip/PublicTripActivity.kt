package com.ifm360.grouplapp.runner.pubTypeTrip

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.databinding.ActivityPublicTripBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.runner.dashBoard.TripTypeActivity
import com.ifm360.grouplapp.runner.vehicleTypeTrip.VehicleTypeResponse
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PublicTripActivity : AppCompatActivity() {
    var binding:ActivityPublicTripBinding?=null
    var vehicleTypeId = 0
    var vehicleType = 0
    var currentLoc = 0.00
    var currentLong = 0.00
    var tripId:Any? = null
    var imageString =""
    var transparentProgressDialog: TransparentProgressDialog?=null
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private var requestingLocationUpdates = false
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       // setContentView(R.layout.activity_public_trip)

        binding = ActivityPublicTripBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)
        retrofitInstance = RetrofitInstanceB.apiInstance

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        initilization()
        binding!!.back.setOnClickListener {
            var intent = Intent(this@PublicTripActivity, TripTypeActivity::class.java)
            startActivity(intent)
            finish()
        }

        getCurrentLatLoc()
    }

    private fun initilization() {
        getVehicleTypes()

        binding!!.pStartTrip.setOnClickListener {

            if (binding!!.psp.text.toString().isEmpty())
            {
                binding!!.psp.error ="Please Enter Start Point"
                binding!!.psp.requestFocus()
            }
            else   if (binding!!.pdp.text.toString().isEmpty())
            {
                binding!!.pdp.error ="Please Enter Destination"
                binding!!.pdp.requestFocus()
            }
            else if (binding!!.pAssigned.text.toString().isEmpty())
            {
                binding!!.pAssigned.error ="Please assinged"
                binding!!.pAssigned.requestFocus()
            }

            else if (binding!!.pf.text.toString().isEmpty())
            {

                binding!!.pf.error ="Please add fare"
                binding!!.pf.requestFocus()
            }
            else{
                if (currentLoc == 0.00 && currentLong == 0.00){
                    Toast.makeText(this,"Please Enabled Location",Toast.LENGTH_SHORT).show()

                }  else {
                    createRunnerTrip()
                }


            }

        }
    }

    private fun getCurrentLatLoc() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        mFusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
            val location: Location? = task.result
            if (location != null) {
                currentLoc =  location.latitude
                currentLong = location.longitude
                println("currentLoc $currentLoc $currentLong")

            } else {
                requestLocationUpdates()

            }
        }
    }

    private fun requestLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000 // 10 seconds
            fastestInterval = 5000 // 5 seconds
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        mFusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
        requestingLocationUpdates = true
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                // Handle the new location
                currentLoc = location.latitude
                currentLong = location.longitude
                println("currentLoc $currentLoc $currentLong")

                // Stop location updates after receiving a valid location
                if (requestingLocationUpdates) {
                    stopLocationUpdate()

                }
            }
        }
    }

    private fun stopLocationUpdate(){
        mFusedLocationClient.removeLocationUpdates(locationCallback)
        requestingLocationUpdates = false
    }

    private fun createRunnerTrip() {
       // Cm.savePreference(this,"startKm",binding!!.km.text.toString())
        transparentProgressDialog!!.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("vehicleTypeId", vehicleTypeId.toString())
        params.put("startPoint",binding!!.psp.text.toString())
        params.put("destination",binding!!.pdp.text.toString())
        params.put("assignedBy",binding!!.pAssigned.text.toString())
        params.put("fare",binding!!.pf.text.toString())
        params.put("tripTypeId",vehicleType.toString())
        params.put("remark",binding!!.pRemarks.text.toString())
        params.put("latitude", currentLoc.toString())
        params.put("longitude",currentLong.toString())

        println("creatRunnerTRip $params")


        retrofitInstance.getRunnerTrip(CommonClass.getPreference(this, "token"), params)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    transparentProgressDialog!!.dismiss()
                    try {
                        if (response.isSuccessful) {
                            val responseBody = response.body()?.toString() ?: "{}"
                            val jsonResult = JSONObject(responseBody)
                            val jaData = jsonResult.getJSONArray("data")
                            if (jaData.length() > 0) {
                                val joDetails = jaData.getJSONObject(0)
                                val tripIdRunning = joDetails.getInt("tripId")
                               // CommonClass.savePreference(this@SelfVehicleActivity, "runningTripId", tripIdRunning.toString())
                                setResult(Activity.RESULT_OK)
                                finish()
                            } else {
                                Toast.makeText(applicationContext, "No trip data found", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            val errorBody = response.errorBody()?.string() ?: "{}"
                            val jsonObject = JSONObject(errorBody)
                            val message = jsonObject.getString("message")
                            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@PublicTripActivity, "Error processing response: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    transparentProgressDialog!!.dismiss()
                    Toast.makeText(applicationContext, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })

    }

    private fun getVehicleTypes() {

        val params: MutableMap<String, String> = HashMap()
        params.put("tripTypeId","23002")
        println("CheckInRequest $params")

        retrofitInstance.getVehicleTypes(CommonClass.getPreference(this,"token"),params)
            .enqueue(object : Callback<VehicleTypeResponse> {
                override fun onResponse(
                    call: Call<VehicleTypeResponse>,
                    response: Response<VehicleTypeResponse>,
                ) {
                    try {
                        if (response.isSuccessful)
                        {
                            val res =  response.body()
                            val dataDetails = res!!.data
                            val vichel = dataDetails.map { it.vehicleName }
                            println("vichel $vichel")

                            setupSpinner(vichel,dataDetails)
                        }
                        else{
                            try {
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e: Exception)
                            {
                                Toast.makeText(applicationContext,"Server Error", Toast.LENGTH_LONG).show()
                            }
                        }

                    }catch (e: Exception){
                        Toast.makeText(applicationContext,"Server Error", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<VehicleTypeResponse>, t: Throwable) {
                    Toast.makeText(applicationContext,"Server Error", Toast.LENGTH_LONG).show()
                }
            })

    }

    private fun setupSpinner(vichel: List<String>, dataDetails: List<VehicleTypeResponse.Data>) {


        val arrayAdapter = ArrayAdapter(this, com.google.android.material.R.layout.support_simple_spinner_dropdown_item, vichel)
        binding!!.pSpinnerID.adapter = arrayAdapter

        binding!!.pSpinnerID.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View,
                position: Int,
                id: Long
            ) {
                vehicleTypeId = dataDetails[position].vehicleTypeId
                vehicleType = dataDetails[position].vehicleType
                println("vehicleTypeId $vehicleTypeId")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Code to perform some action when nothing is selected
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        var intent = Intent(this@PublicTripActivity, TripTypeActivity::class.java)
        startActivity(intent)
        finish()

    }
}