package com.ifm360.grouplapp.runner.vehicleTypeTrip

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Looper
import android.util.Base64
import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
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
import com.ifm360.grouplapp.databinding.ActivityEndSelfTripBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class EndSelfTripActivity : AppCompatActivity() {
    var binding: ActivityEndSelfTripBinding? = null
    private val cameraRequest = 1888
    var totaldistance = 0
    var currentLoc = 0.00
    var currentLong = 0.00
    var imageString = ""
    var selfTripKms = ""
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    lateinit var dialoG: Dialog
    var transparentProgressDialog: TransparentProgressDialog?=null
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_end_self_trip)
        binding = ActivityEndSelfTripBinding.inflate(layoutInflater)
        val view = binding!!.root
        setContentView(view)
        retrofitInstance = RetrofitInstanceB.apiInstance

        // initilization()
        dialoG = Dialog(this, android.R.style.Theme_Translucent_NoTitleBar)

        selfTripKms = intent.getStringExtra("SelfTripStartKm").toString()
        binding!!.endStartKm.text = selfTripKms
        println("startKilometer $selfTripKms")
        //  }

        //  private fun initilization() {
        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader,"")
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        requestLocationUpdates()
        singleButtonDialog(this@EndSelfTripActivity)


        //  var startKilometer = Cm.getPreference(this,"startKm")
        println("startKilometer $selfTripKms")






        ///binding!!.acceptedHeader.text = "TRIP ID: " + Cm.getPreference(this, "tripID")

        //singleButtonDialog(this@EndSelfTripActivity)

     /*   binding!!.endEndKm.addTextChangedListener { onDecimalValueChanged() }*/




/*
        binding!!.endImg.setOnClickListener {

            if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_DENIED
            )
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    cameraRequest
                )

            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(cameraIntent, cameraRequest)
        }

        binding!!.endEndTripButton.setOnClickListener {


            if (binding!!.endEndKm.text.toString().isEmpty()) {
                binding!!.endEndKm.error = "Please Fill End Km"
                binding!!.endEndKm.requestFocus()
            }

            else if (binding!!.endEndKm.text.toString().toDouble() <= binding!!.endStartKm.text.toString().toDouble() ) {
                binding!!.endDistance.error = "End Km Error"
                Toast.makeText(this,"Distance Travelled Error",Toast.LENGTH_SHORT).show()
            } else if (imageString == "") {
                Toast.makeText(this@EndSelfTripActivity,"Please Upload Image",Toast.LENGTH_SHORT).show()
            }else {

                if (currentLoc == 0.00 && currentLong == 0.00){
                    Toast.makeText(this,"Please Enabled Location",Toast.LENGTH_SHORT).show()

                }  else {
                    stopRunnerTrips()
                }



            }
        }*/





    }

    /*private fun onDecimalValueChanged(){
        val enteredValue = binding!!.endEndKm.text.toString().toDoubleOrNull()
        if (enteredValue != null) {
            val result =  enteredValue - selfTripKms.toDouble()

          //  val formattedResult = decimalFormat.format(result)
            binding!!.endDistance.text = result.toString()


        }
        else {
            binding!!.endDistance.text = "Invalid decimal value"
        }

    }*/

    /*private fun getCurrentLatLoc() {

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
    }*/

    private fun requestLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 2000 // 10 seconds
            fastestInterval = 2000 // 5 seconds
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
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                // Handle the new location
                currentLoc = location.latitude
                currentLong = location.longitude
                println("currentLocEndSelf$currentLoc $currentLong")



               /* // Stop location updates after receiving a valid location
                if (requestingLocationUpdates) {
                    stopLocationUpdate()

                }*/
            }
        }
    }

    private fun stopLocationUpdate(){
        mFusedLocationClient.removeLocationUpdates(locationCallback)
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

            binding!!.endImg.setImageBitmap(photo)
        }
    }



    private fun stopRunnerTrips() {
        binding!!.endEndTripButton.isClickable = false
        transparentProgressDialog!!.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("tripId", CommonClass.getPreference(this,"tripID"))
        params.put("endKilometer",binding!!.endEndKm.text.toString())
        params.put("totalDistance",binding!!.endDistance.text.toString())
        params.put("remark",binding!!.remarks.text.toString())
        params.put("latitude",currentLoc.toString())
        params.put("longitude",currentLong.toString())
        params.put("image","data:image/png;base64,"+imageString)

        retrofitInstance.stopRunnerTrip(CommonClass.getPreference(this,"token"),params)
            .enqueue(object :Callback<JsonElement>{
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {

                    try {
                        if (response.isSuccessful)
                         {
                             transparentProgressDialog!!.dismiss()
                             binding!!.endEndTripButton.isClickable = true
                            /// Cm.clearPrefrence(this@EndSelfTripActivity,"runningTripId")
                             dialoG.dismiss()
                             setResult(Activity.RESULT_OK)
                             finish()
                            // Optionally close the current activity
                         }else{
                            transparentProgressDialog!!.dismiss()
                            try {
                                transparentProgressDialog!!.dismiss()
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                                binding!!.endEndTripButton.isClickable = true
                            }catch (e:Exception)
                            {
                                transparentProgressDialog!!.dismiss()
                            }
                         }
                    }catch (e:Exception){
                        transparentProgressDialog!!.dismiss()
                    }

                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    transparentProgressDialog!!.dismiss()
                    binding!!.endEndTripButton.isClickable = true
                }
            })
    }

    override fun onResume() {
        super.onResume()
        requestLocationUpdates()
        /*if (currentLoc != 0.00 && currentLong != 0.00){
            singleButtonDialog(this@EndSelfTripActivity)

        }*/


    }

    override fun onBackPressed() {
        super.onBackPressed()
        setResult(Activity.RESULT_OK)
        finish()

    }

    fun singleButtonDialog(ctx: Context) {
        dialoG = Dialog(this, android.R.style.Theme_Translucent_NoTitleBar)
        dialoG.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialoG.setContentView(R.layout.two_button_dialog)
        dialoG.window!!.setBackgroundDrawable(ColorDrawable(Color.BLACK))
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialoG.window!!.attributes)
        lp.gravity = Gravity.CENTER
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.MATCH_PARENT
        dialoG.window!!.attributes = lp
        val siteName = dialoG.findViewById<TextView>(R.id.siteName)
        val tv_accept = dialoG.findViewById<TextView>(R.id.tv_accept)
        val tv_cancel = dialoG.findViewById<TextView>(R.id.tv_cancel)
        dialoG.show()
        dialoG.setCancelable(true)

        tv_accept.setOnClickListener {

            if (currentLoc == 0.00 && currentLong == 0.00){
                Toast.makeText(this,"Not Getting Location Try Again ",Toast.LENGTH_SHORT).show()
                requestLocationUpdates()

            }  else {
                stopRunnerTrips()

            }



        }

        tv_cancel.setOnClickListener {
            dialoG.dismiss()
            setResult(Activity.RESULT_OK)
            finish()

        }
    }



    override fun onDestroy() {
        super.onDestroy()
        stopLocationUpdate()
    }
}