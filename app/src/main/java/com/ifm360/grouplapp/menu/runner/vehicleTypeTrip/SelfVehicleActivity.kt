package com.ifm360.grouplapp.runner.vehicleTypeTrip

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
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
import com.ifm360.grouplapp.databinding.ActivitySelfVehicleBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.runner.dashBoard.TripTypeActivity
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream


class SelfVehicleActivity : AppCompatActivity() {
    var binding: ActivitySelfVehicleBinding?=null
    var vehicleName = ""
    var vehicleTypeId = 0
    var vehicleType = 0
    private val cameraRequest = 1888
    var currentLoc = 0.00
    var currentLong = 0.00
    var imageString =""
    var transparentProgressDialog: TransparentProgressDialog?=null
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private var requestingLocationUpdates = false
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_self_vehicle)
        binding = ActivitySelfVehicleBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        retrofitInstance = RetrofitInstanceB.apiInstance

        initilization()

        getCurrentLatLoc()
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

    private fun initilization() {
        getVehicleTypes()

       binding!!.back.setOnClickListener {
           var intent = Intent(this@SelfVehicleActivity, TripTypeActivity::class.java)
           startActivity(intent)
           finish()

       }

        binding!!.imgView.setOnClickListener {
            if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_DENIED)
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), cameraRequest)

            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(cameraIntent, cameraRequest)
        }
        binding!!.startTrip.setOnClickListener {

           /* if (binding!!.startPoint.text.toString().isEmpty())
            {
                binding!!.startPoint.error ="Please Enter Start Point"
                binding!!.startPoint.requestFocus()
            }
            else if (binding!!.destination.text.toString().isEmpty())
            {
                binding!!.destination.error ="Please Enter Destination"
                binding!!.destination.requestFocus()
            }
           else*/ if (binding!!.assigned.text.toString().isEmpty())
            {
                binding!!.assigned.error ="Please assigned"
                binding!!.assigned.requestFocus()
            }

           /* else if (binding!!.km.text.toString().isEmpty() || binding!!.km.text.toString() == "0")
            {

                binding!!.km.error ="Please add kilometer"
                binding!!.km.requestFocus()
            }
            else if (binding!!.km.text.toString().toInt().toDouble() <= 0)
            {
                binding!!.km.error ="Please add kilometer"
                binding!!.km.requestFocus()

            }
            else if (imageString == "") {
                Toast.makeText(this@SelfVehicleActivity,"Please Upload Image",Toast.LENGTH_SHORT).show()
            }*/
            else{
                if (currentLoc == 0.00 && currentLong == 0.00){
                    Toast.makeText(this,"Please Enabled Location",Toast.LENGTH_SHORT).show()

                }  else {
                    createRunnerTrip()

                }

               // Toast.makeText(this@SelfVehicleActivity,"Allowed",Toast.LENGTH_SHORT).show()
            }

        }
    }

    private fun createRunnerTrip() {
        transparentProgressDialog!!.show()
        CommonClass.savePreference(this, "startKm", binding!!.km.text.toString())

        val params: MutableMap<String, String> = HashMap()
        params["vehicleTypeId"] = vehicleTypeId.toString()
        params["startPoint"] = ""
        params["destination"] = ""
        params["assignedBy"] = binding!!.assigned.text.toString()
        params["startKilometer"] = binding!!.km.text.toString()
        params["tripTypeId"] = vehicleType.toString()
        params["remark"] = binding!!.comments.text.toString()
        params["latitude"] = currentLoc.toString()
        params["longitude"] = currentLong.toString()
        params["image"] = "data:image/png;base64,$imageString"

        println("createRunnerTrip params: $params")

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
                                CommonClass.savePreference(this@SelfVehicleActivity, "runningTripId", tripIdRunning.toString())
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
                        Toast.makeText(this@SelfVehicleActivity, "Error processing response: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    transparentProgressDialog!!.dismiss()
                    Toast.makeText(applicationContext, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == cameraRequest) {
            val photo: Bitmap = data?.extras?.get("data") as Bitmap

            val byteArrayOutputStream = ByteArrayOutputStream()
            photo.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
            val imageBytes: ByteArray = byteArrayOutputStream.toByteArray()
            imageString = Base64.encodeToString(imageBytes, Base64.DEFAULT)
            println("imageString $imageString")
            binding!!.imgView.setImageBitmap(photo)


        }
    }


    private fun getVehicleTypes() {

        val params: MutableMap<String, String> = HashMap()
        params.put("tripTypeId","23001")
        println("CheckInRequest $params")

        retrofitInstance.getVehicleTypes(CommonClass.getPreference(this,"token"),params)
            .enqueue(object :Callback<VehicleTypeResponse>{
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
                            }catch (e:Exception)
                            {}
                        }

                    }catch (e:Exception){}
                }

                override fun onFailure(call: Call<VehicleTypeResponse>, t: Throwable) {

                }
            })

    }

    private fun setupSpinner(vichel: List<String>, dataDetails: List<VehicleTypeResponse.Data>) {


            val arrayAdapter = ArrayAdapter(this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, vichel)
            binding!!.spinnerID.adapter = arrayAdapter

        binding!!.spinnerID.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View,
                    position: Int,
                    id: Long,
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
        val intent = Intent(this@SelfVehicleActivity, TripTypeActivity::class.java)
        startActivity(intent)
        finish()

    }
}