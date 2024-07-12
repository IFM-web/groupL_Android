package com.ifm360.groupL.services

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.util.Log
import android.widget.Toast
import androidx.work.Worker
import androidx.work.WorkerParameters

import com.ifm360.groupL.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.groupL.toast.CustomToast
import com.ifm360.groupL.utils.ShiftDetailsObject
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException
import java.util.Locale

/*
class BackgroundWork (context: Context, params: WorkerParameters) : Worker(context, params) {

    private var locationAddress: String? = null
    override fun doWork(): Result {
        getLocationAndProceed()

        return Result.success()
    }

    private fun getLocationAndProceed() {
        val fusedLocationClient: FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(applicationContext)

        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    location?.let {
                        // Latitude and Longitude obtained successfully
                        val latitude = location.latitude
                        val longitude = location.longitude

                        // Proceed with API call
                        getAddressFromLocation(applicationContext,latitude, longitude)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("Location", "Error getting location: $e")
                }
        } catch (e: SecurityException) {
            Log.e("Location", "Security exception: ${e.message}")
        }
    }

    */
/*private fun checkPostWithSite(latitude: Double,longitude:Double) {
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.siteSElect}")
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.asmtId}")
        retrofitInstance.getGeoMappedSitesBasisOfPost(
            "sams",
            CoM.getPreference(applicationContext, "LocationAutoId"),
            latitude.toString(),
            longitude.toString(),
            CoM.getPreference(applicationContext, "ClientCode"),
            CoM.getPreference(applicationContext, "AsmtID"),
            CoM.getPreference(applicationContext, "postAutoId")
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
                            getAddressFromLocation(applicationContext,latitude,longitude)
                            *//*
*/
/*CustomToast.showToast(
                                this@BackGroundService,
                                response.body()?.get(0)!!.MessageString
                            )*//*
*/
/*

                        }
                    } else {
                        CustomToast.showToast(applicationContext, "Response Unsuccessful")

                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {

                }
            })


    }*//*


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
                        Toast.makeText(applicationContext,"locatp",Toast.LENGTH_SHORT).show()
                       // checkOutOfRange(latitude.toString(),longitude.toString())

                    }
                }
            } catch (e: IOException) {
                Log.e("Geocoding", "Error getting address from location: $e")
            }
        }
    }


    */
/*private fun checkOutOfRange(latitude: String,longitude:String) {
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.siteSElect}")
        Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.asmtId}")

        retrofitInstance.insertOutOfRangeEmpDetails(
            "sams",
            CoM.getPreference(applicationContext, "LocationAutoId"),
            latitude,
            longitude,
            CoM.getPreference(applicationContext, "ClientCode"),
            CoM.getPreference(applicationContext, "AsmtID"),
            CoM.getPreference(applicationContext, "postAutoId"),
            CoM.getPreference(applicationContext, "EmpNo"),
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
                        CustomToast.showToast(applicationContext, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {

                }
            })


    }*//*


}*/
