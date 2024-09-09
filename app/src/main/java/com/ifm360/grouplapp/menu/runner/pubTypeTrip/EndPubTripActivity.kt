package com.ifm360.grouplapp.runner.pubTypeTrip

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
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
import com.ifm360.grouplapp.databinding.ActivityEndPubTripBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.runner.dashBoard.RunningTripResponse
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EndPubTripActivity : AppCompatActivity() {
    var binding: ActivityEndPubTripBinding? = null
    var transparentProgressDialog: TransparentProgressDialog? = null
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    var currentLoc = 0.00
    var currentLong = 0.00
    private var requestingLocationUpdates = false
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_end_pub_trip)
        binding = ActivityEndPubTripBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)
        retrofitInstance = RetrofitInstanceB.apiInstance

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        initilization()

        binding!!.back.setOnClickListener {
            val intent = Intent(this@EndPubTripActivity, RunnerDashboard::class.java)
            startActivity(intent)
            finish()

        }
    }

    private fun initilization() {

        binding!!.tripID.text = "TRIP ID: " + CommonClass.getPreference(this, "tripID")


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
        mFusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
            val location: Location? = task.result
            if (location != null) {
                currentLoc = location.latitude
                currentLong = location.longitude
                println("currentLoc $currentLoc $currentLong")

            } else {
                requestLocationUpdates()
            }
        }

        binding!!.totalFare.text = intent.getStringExtra("totalfare")
        val linearLayout = LinearLayoutManager(this)
        binding!!.pEndRcv.layoutManager = linearLayout

        binding!!.endPublicTripSubmit.setOnClickListener {
            if (currentLoc == 0.00 && currentLong == 0.00){
                Toast.makeText(this,"Please Enabled Location",Toast.LENGTH_SHORT).show()

            }  else {
                StopRunnerTrip()
            }



        }

        getRunnerTrips()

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


    private fun StopRunnerTrip() {

        transparentProgressDialog!!.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("tripId", CommonClass.getPreference(this,"tripID"))
        params.put("endKilometer","")
        params.put("totalDistance","")
        params.put("remark",binding!!.pERemarks.text.toString())
        params.put("latitude", currentLoc.toString())
        params.put("longitude",currentLong.toString())

        retrofitInstance.stopRunnerTrip(CommonClass.getPreference(this,"token"),params)
            .enqueue(object :Callback<JsonElement>{
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {

                    try {
                        if (response.isSuccessful)
                        {
                            transparentProgressDialog!!.dismiss()
                           // val intent = Intent(this@EndPubTripActivity, RunnerDashboard::class.java)
                            setResult(Activity.RESULT_OK)
                            finish()
                        }else{
                            transparentProgressDialog!!.dismiss()
                            try {
                                transparentProgressDialog!!.dismiss()
                                var jsonobject = JSONObject(response.body()!!.toString())
                                var message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                transparentProgressDialog!!.dismiss()
                            }
                        }
                    }catch (e:Exception){

                    }

                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    transparentProgressDialog!!.dismiss()
                }
            })
    }

    private fun getRunnerTrips() {
        transparentProgressDialog!!.show()
        retrofitInstance.runnungTrip(CommonClass.getPreference(this,"token"))
            .enqueue(object : Callback<RunningTripResponse> {
                override fun onResponse(
                    call: Call<RunningTripResponse>,
                    response: Response<RunningTripResponse>,
                ) {
                    try {
                        if (response.isSuccessful)
                        {
                            transparentProgressDialog!!.dismiss()
                            var res = response.body()

                            val runnerAdapter = PubEndTripAdapter(this@EndPubTripActivity,res!!.data[0].expense)
                            binding!!.pEndRcv.adapter = runnerAdapter
                        }
                        else{
                            try {
                                transparentProgressDialog!!.dismiss()
                                var jsonobject = JSONObject(response.body()!!.toString())
                                var message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e: Exception)
                            {
                                transparentProgressDialog!!.dismiss()
                            }
                        }
                    }catch (e: Exception){

                    }

                }

                override fun onFailure(call: Call<RunningTripResponse>, t: Throwable) {

                }
            })

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@EndPubTripActivity, RunnerDashboard::class.java)
        startActivity(intent)
        finish()

    }
}