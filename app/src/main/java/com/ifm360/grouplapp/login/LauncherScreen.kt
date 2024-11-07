package com.ifm360.grouplapp.login

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.CheckInternetConnection
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.UtilModel
import com.ifm360.grouplapp.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.ifm.VisitTypeResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


//AAAAFXAqqtg:APA91bEtVKr-vzafAfGINsli_ysT-_0zKwHVGhhH_1Wdtp4QqP2MAhhoSM39129kVN7HWxJcVi1RyAbbGlJsp-8z41zUeDb6sXVpg6IcpfRUVS5TOAEqFUPFLIcuQZRvbli3JrXI2o0Q
//this is my firebase server key for notification
class LauncherScreen : AppCompatActivity() {
    private var fusedLocationProviderClient: FusedLocationProviderClient? = null
    private var locationRequest: LocationRequest? = null
    private var LOCATION_PERMISSION_REQUEST_CODE = 111
    private val CAMERA_REQUEST_CODE = 11
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher_screen)

        val permissionId = SaveUsersInSharedPreference.getPermissionId(this@LauncherScreen)
        retrofitInstance = RetrofitInstance.apiInstance


        if(permissionId == "1"){

            fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
            locationRequest =
                LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).setIntervalMillis(500)
                    .build()
            createLocationRequest()
            Log.d("TAAAAAAAAAAAAA", "getLastLocation: this is global loc. ${GlobalLocation.location}")
            if (checkPermission()) {
                val welcomeText: TextView = findViewById(R.id.welcomeText)
                welcomeText.text = "Welcome to GroupL" // Set your dynamic text here
                welcomeText.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in))
                welcomeText.visibility = TextView.VISIBLE
                CoroutineScope(Dispatchers.Default).launch {
                    getLastLocation()
                }
                val delayMillis = 2000L
                Handler().postDelayed({
                    ///finish()
                    checkDatabaseUsers()
                }, delayMillis)
            } else {
                requestPermission()
            }


        } else {
            val intent = Intent(this@LauncherScreen, PermissionActivity::class.java)
            startActivity(intent)
            finish()

        }



        /*val checkoutReceiver = CheckoutReceiver()
        val checkoutTime = System.currentTimeMillis() + 1 * 60 * 1000 // 1 minutes from now
        checkoutReceiver.setCheckoutTime(this, checkoutTime)
        checkoutReceiver.checkCheckoutTime(this@LauncherScreen)*/




    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            super.onLocationResult(locationResult)
            locationResult.lastLocation?.let { location ->
                GlobalLocation.location = UtilModel(
                    location.latitude.toString(),
                    location.longitude.toString(),
                    location.altitude.toString())
            }
        }
    }


    private fun checkDatabaseUsers() {
        forceUpdateApiCall()

    }

    private fun checkPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val welcomeText: TextView = findViewById(R.id.welcomeText)
                welcomeText.text = "Welcome to GroupL" // Set your dynamic text here
                welcomeText.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in))
                welcomeText.visibility = TextView.VISIBLE
                CoroutineScope(Dispatchers.Default).launch {
                    getLastLocation()
                }
                val delayMillis = 3000L
                Handler().postDelayed({
                    ///finish()
                    checkDatabaseUsers()
                }, delayMillis)


            } else {
                CustomToast.showToast(this@LauncherScreen, "please allow for location")
            }
            //Permission Granted
        }
    }

    @SuppressLint("MissingPermission")
    fun createLocationRequest() {
        try {
            fusedLocationProviderClient?.requestLocationUpdates(
                LocationRequest.create().apply {
                    priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                    interval = 1000 // Update interval in milliseconds
                    fastestInterval = 500 // Fastest update interval in milliseconds
                },
                locationCallback!!,
                null
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /*protected fun createLocationRequestz() {
        mLocationRequest = LocationRequest()
        mLocationRequest.setInterval(com.example.lenovo.sam.GeoAdressList.GeoAdress.INTERVAL)
        mLocationRequest.setFastestInterval(com.example.lenovo.sam.GeoAdressList.GeoAdress.FASTEST_INTERVAL)
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
    }*/

    private fun removeLocationUpdates() {
        locationCallback.let {
            if (it != null) {
                fusedLocationProviderClient?.removeLocationUpdates(it)
            }
        }

    }

    @SuppressLint("MissingPermission")
    suspend fun getLastLocation() {
        fusedLocationProviderClient?.lastLocation
            ?.addOnSuccessListener { location: Location? ->
                // Got last known location
                location?.let {
                    CheckInternetConnection().GetLocation(this@LauncherScreen)?.latitude.toString()
                    CheckInternetConnection().GetLocation(this@LauncherScreen)?.longitude.toString()
                    CheckInternetConnection().GetLocation(this@LauncherScreen)?.altitude.toString()
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        removeLocationUpdates()
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_REQUEST_CODE
        )
    }

    private fun forceUpdateApiCall() {
        retrofitInstance.appUpdateCheck("sams")
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let { jsonElement ->
                            val jsonArray = jsonElement.asJsonArray
                            val firstElement = jsonArray.firstOrNull()
                            if (firstElement != null && firstElement.isJsonObject) {
                                val versionNo = firstElement.asJsonObject["Version"]?.asString
                                println("Version $versionNo")
                                val currentVersion = CommonClass.getVersionName(this@LauncherScreen)

                                if (isUpdateRequired(currentVersion, versionNo)) {
                                    appUpdateAlert()
                                } else {

                                    val allUsers = SaveUsersInSharedPreference.getList(this@LauncherScreen)

                                    if (allUsers.isNotEmpty()) {
                                        startActivity(Intent(this@LauncherScreen, DashBoardScreen::class.java))
                                    } else {
                                        startActivity(Intent(this@LauncherScreen, RegistrationScreen::class.java))
                                    }
                                }
                            }
                        }
                    } else {
                        Toast.makeText(this@LauncherScreen, "Failed to fetch visit types", Toast.LENGTH_SHORT).show()
                        Log.e("API Error", "Failed to fetch response: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    Toast.makeText(this@LauncherScreen, "Network Error", Toast.LENGTH_SHORT).show()
                    Log.e("API Error", "Error fetching visit types", t)
                }
            })
    }

    private fun isUpdateRequired(currentVersion: String, latestVersion: String?): Boolean {
        if (latestVersion == null) return false

        val currentParts = currentVersion.split(".").map { it.toInt() }
        val latestParts = latestVersion.split(".").map { it.toInt() }

        for (i in 0 until maxOf(currentParts.size, latestParts.size)) {
            val currentPart = currentParts.getOrNull(i) ?: 0
            val latestPart = latestParts.getOrNull(i) ?: 0

            if (currentPart < latestPart) {
                return true
            } else if (currentPart > latestPart) {
                return false
            }
        }
        return false
    }


    private fun appUpdateAlert(){
        val builder = androidx.appcompat.app.AlertDialog.Builder(this@LauncherScreen)
        builder.setCancelable(false)

        builder.setTitle("Update")
        builder.setMessage("A new version of GroupL App is available.To continue using the app, please update to the latest version")

        builder.setPositiveButton("Update") { dialog, which ->
            // appPackageName = this.packageName
            //println("pakege" +appPackageName)
            try {

                val i =Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.ifm360.grouplapp"))
                i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(i)
                finish()

            }
            catch (exception:java.lang.Exception)
            {
                exception.message
            }
        }
        builder.show()
    }



}