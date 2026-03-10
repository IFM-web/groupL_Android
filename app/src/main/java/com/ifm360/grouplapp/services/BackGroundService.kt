package com.ifm360.grouplapp.services

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.ShiftDetailsObject
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonElement
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException
import java.lang.Exception
import java.util.HashMap
import java.util.Locale


class BackGroundService: Service(){

    private val mainHandler = Handler(Looper.getMainLooper())
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var lastLocation: Location? = null
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var retrofitInstanceB:ApiInterface
    var lati = ""
    var longi = ""
    private var locationAddress: String? = null
    private var stopHandler: Handler? = null
    private var stopRunnable: Runnable? = null

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        retrofitInstance = RetrofitInstance.apiInstance
        retrofitInstanceB = RetrofitInstanceB.apiInstance

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        println("Service")
      //  cratePermission()

    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        println("Service onstart command")




        handlerStart()
        // Schedule auto-stop after 12 hours from check-in
        scheduleAutoStop()
        startCustomForegroundService("")

        //START HALF-HOURLY WORKER HERE
        startHalfHourlyWorker()

        return START_STICKY
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            for (location in locationResult.locations) {
                // Handle the new location here
                lastLocation = location
            }
        }
    }

    fun handlerStart() {
        // Set up location request for continuous updates

        if(CommonClass.checkLogin(this@BackGroundService)){
            println("RunnerLocation")
          ////  runnerLocation()
        } else {
            ifmLocation()
        }


        // Set up location request for continuous updates
        val locationRequest = LocationRequest.create().apply {
            interval = 10000 // Set the desired interval for active location updates, in milliseconds.
            fastestInterval = 5000 // Set the fastest interval for location updates, in milliseconds.
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        // Request location updates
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
        fusedLocationClient?.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
    }

    private fun scheduleAutoStop() {
        val prefs = getSharedPreferences("EMPLOYEES", Context.MODE_PRIVATE)
        val checkInTime = prefs.getLong("CHECK_IN_TIME", -1)

        if (checkInTime != -1L) {
            val twelveHoursMillis = 12 * 60 * 60 * 1000L
            val currentTime = System.currentTimeMillis()
            val timePassed = currentTime - checkInTime
            val timeLeft = twelveHoursMillis - timePassed

            if (timeLeft > 0) {
                stopHandler = Handler(Looper.getMainLooper())
                stopRunnable = Runnable {
                    println("12 hours completed, stopping service")
                    stopSelf()
                }
                stopHandler?.postDelayed(stopRunnable!!, timeLeft)
            } else {
                // Already exceeded → stop immediately
                stopSelf()
            }
        }
    }

    private fun runnerLocation() {
        mainHandler.post(object : Runnable {
            override fun run() {
                if (lastLocation != null) {
                    val latitude = lastLocation!!.latitude
                    val longitude = lastLocation!!.longitude
                    sendLocationUpdates(latitude.toString(), longitude.toString())
                }
                // Schedule to run again every 1 minutes
                mainHandler.postDelayed(this, 60000)
            }
        })
    }

    private fun ifmLocation() {
        mainHandler.post(object : Runnable {
            override fun run() {
                if (lastLocation != null) {
                    val latitude = lastLocation!!.latitude
                    val longitude = lastLocation!!.longitude
                    checkPostWithSite(latitude, longitude)
                }
                // Schedule to run again every 1 hour
                mainHandler.postDelayed(this, 3600000)
            }
        })
    }

    private fun startCustomForegroundService(orderId: String) {
        val notiId: Int = CoM.getServiceNotiId(this)
        var body = "Attendance"
        val notification: Notification = CoM.getMyServiceNotification(this, body)
        startForeground(
            notiId,
            notification
        )


    }

    override fun onDestroy() {
         super.onDestroy()
         stopMainHandler()
        stopHandler?.removeCallbacks(stopRunnable!!) // cancel auto-stop timer

     }

     private fun stopMainHandler() {
         mainHandler.removeCallbacksAndMessages(null)
     }

    private fun checkPostWithSite(latitude: Double,longitude:Double) {
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.siteSElect}")
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.asmtId}")
        retrofitInstance.getGeoMappedSitesBasisOfPost(
            "sams",
            CoM.getPreference(this@BackGroundService, "LocationAutoId"),
            latitude.toString(),
            longitude.toString(),
            CoM.getPreference(this@BackGroundService, "ClientCode"),
            CoM.getPreference(this@BackGroundService, "AsmtID"),
            CoM.getPreference(this@BackGroundService, "postAutoId")
        )
            .enqueue(object : Callback<VerifyOtpResponse?> {
                override fun onResponse(
                    call: Call<VerifyOtpResponse?>,
                    response: Response<VerifyOtpResponse?>
                ) {
                    if (response.isSuccessful) {
                        if (response.body()?.get(0)!!.MessageID.toInt() == 1) {
                            //checkOutOfRange(latitude,longitude)
                            println("With in Range")
                           // CustomToast.showToast(this@BackGroundService,"Running Background")
                        } else {
                            getAddressFromLocation(this@BackGroundService,latitude,longitude)
                            /*CustomToast.showToast(
                                this@BackGroundService,
                                response.body()?.get(0)!!.MessageString
                            )*/

                        }
                    } else {
                        CustomToast.showToast(this@BackGroundService, "Response Unsuccessful")

                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {

                }
            })


    }

    private fun getAddressFromLocation(
        context: Context,
        latitude: Double,
        longitude: Double
    ) {
        GlobalScope.launch(Dispatchers.IO) {
            val geocoder = Geocoder(context, Locale.getDefault())

            try {
                val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address: Address = addresses[0]
                    withContext(Dispatchers.Main) {

                        val subThoroughfare = address.subThoroughfare ?: ""
                        val thoroughfare = address.thoroughfare ?: ""
                        val premises = address.premises ?: ""
                        val postalCode = address.postalCode ?: ""
                        val subLocality = address.subLocality ?: ""
                        val subAdminArea = address.subAdminArea ?: ""
                        val locality = address.locality ?: ""
                        val adminArea = address.adminArea ?: ""

                        val formattedAdress = buildString {
                            if (premises.isNotEmpty()) append("$premises ")
                            if (subThoroughfare.isNotEmpty()) append("$subThoroughfare ")
                            if (thoroughfare.isNotEmpty()) append("$thoroughfare ")
                            if (postalCode.isNotEmpty()) append("$postalCode ")
                            if (subLocality.isNotEmpty()) append("$subLocality ")
                            if (subAdminArea.isNotEmpty()) append("$subAdminArea ")
                            if (locality.isNotEmpty()) append("$locality ")
                            if (adminArea.isNotEmpty()) append("$adminArea ")
                        }

                        locationAddress = formattedAdress
                        println(locationAddress.toString())
                        checkOutOfRange(latitude.toString(),longitude.toString())

                    }
                }
            } catch (e: IOException) {
                Log.e("Geocoding", "Error getting address from location: $e")
            }
        }
    }

    private fun startHalfHourlyWorker() {

        val request = OneTimeWorkRequestBuilder<HalfHourlyWorker>()
            .addTag("HALF_HOUR")
            .build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniqueWork(
                "HALF_HOUR_WORK",
                ExistingWorkPolicy.REPLACE,
                request
            )
    }




    private fun checkOutOfRange(latitude: String,longitude:String) {
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.siteSElect}")
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.asmtId}")

        retrofitInstance.insertOutOfRangeEmpDetails(
            "sams",
            CoM.getPreference(this@BackGroundService, "LocationAutoId"),
            latitude,
            longitude,
            CoM.getPreference(this@BackGroundService, "ClientCode"),
            CoM.getPreference(this@BackGroundService, "AsmtID"),
            CoM.getPreference(this@BackGroundService, "postAutoId"),
            CoM.getPreference(this@BackGroundService, "EmpNo"),
            locationAddress!!
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                            //CustomToast.showToast(this@BackGroundService,"Out OF Location")
                        println("Out OF RANGE")

                    } else {
                        CustomToast.showToast(this@BackGroundService, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {

                }
            })


    }

    private fun sendLocationUpdates(latitude:String, longitude:String) {
        // binding!!.employeeCheckinRcv.visibility = View.GONE
        //  binding!!.checkInProgress.visibility = View.VISIBLE
        val params: MutableMap<String, String> = HashMap()
        params.put("tripId",CommonClass.getPreference(this@BackGroundService,"runningTripId"))
        params.put("latitude",latitude)
        params.put("longitude",longitude)
        println("locationUpdateParams $params")
        // println("old locations ${Cm.getPreference(this@BackGroundService,"oldLat")} long ${Cm.getPreference(this@BackGroundService,"oldLong")}")

        retrofitInstanceB.updateTripLoc(CommonClass.getPreference(this,"token"),params).enqueue(
            object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    try {
                        if (response.isSuccessful)
                        {

                            val res = response.body()
                            val jsResult = JSONObject(response.body().toString())
                            val jaData = jsResult.getJSONArray("data")
                            println("runnerLocation$res")
                            // binding!!.checkInProgress.visibility = View.VISIBLE
                            //Cm.savePreference(this@BackGroundService,"oldLat",latitude)
                            //Cm.savePreference(this@BackGroundService,"oldLong",longitude)
                            //Toast.makeText(this@BackGroundService,"location ${latitude} ${longitude} ${Cm.getPreference(this@BackGroundService,"runningTripId")}",Toast.LENGTH_SHORT).show()

                        }
                        else{
                            // binding!!.checkInProgress.visibility = View.GONE
                            if (!response.isSuccessful){
                                try {
                                    val jsonobject = JSONObject(response.errorBody()!!.string())
                                    val message= jsonobject.getString("message")
                                    Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                                    println("ddddddddd $jsonobject")

                                }catch (e: Exception)
                                {
                                    println("Error")
                                }
                            }
                        }
                    }catch (e: Exception){
                        println("Error")
                    }
                    //  binding!!.checkInProgress.visibility = View.GONE
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    //  binding!!.checkInProgress.visibility = View.GONE
                }
            }
        )
    }








}