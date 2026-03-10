package com.ifm360.grouplapp.services

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonElement
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.ShiftDetailsObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class HalfHourlyWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val retrofitInstance = RetrofitInstance.apiInstance

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override suspend fun doWork(): Result {

        Log.d("HALF_HOUR", "Worker running at ${System.currentTimeMillis()}")

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(applicationContext)

        return try {
            val location = fusedLocationClient.lastLocation.await()

            if (location != null) {

                val address = getAddressFromLatLong(
                    applicationContext,
                    location.latitude,
                    location.longitude
                )

                callHalfHourlyApi(
                    location.latitude.toString(),
                    location.longitude.toString(),
                    address
                )
            }

            //  Schedule NEXT exact 30-min slot
            scheduleNextRun(applicationContext)

            Result.success()

        } catch (e: Exception) {
            Log.e("HALF_HOUR", "Worker error", e)
            Result.retry()
        }
    }


    private fun scheduleNextRun(context: Context) {

        val delayMillis = getNext30MinTime() - System.currentTimeMillis()

        val request = OneTimeWorkRequestBuilder<HalfHourlyWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag("HALF_HOUR")
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "HALF_HOUR_WORK",
                ExistingWorkPolicy.REPLACE,
                request
            )

        Log.d("HALF_HOUR", "Next run scheduled in ${delayMillis / 1000} seconds")
    }

    private fun getNext30MinTime(): Long {
        val now = Calendar.getInstance()

        val minute = now.get(Calendar.MINUTE)

        if (minute < 30) {
            now.set(Calendar.MINUTE, 30)
        } else {
            now.add(Calendar.HOUR_OF_DAY, 1)
            now.set(Calendar.MINUTE, 0)
        }

        now.set(Calendar.SECOND, 0)
        now.set(Calendar.MILLISECOND, 0)

        return now.timeInMillis
    }



    /**
     *  Convert lat/long to address
     */
    private suspend fun getAddressFromLatLong(
        context: Context,
        lat: Double,
        lng: Double
    ): String = withContext(Dispatchers.IO) {

        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lng, 1)

            if (!addresses.isNullOrEmpty()) {
                val a = addresses[0]
                buildString {
                    a.premises?.let { append("$it ") }
                    a.subThoroughfare?.let { append("$it ") }
                    a.thoroughfare?.let { append("$it ") }
                    a.subLocality?.let { append("$it ") }
                    a.locality?.let { append("$it ") }
                    a.adminArea?.let { append("$it ") }
                    a.postalCode?.let { append("$it ") }
                }.trim()
            } else {
                ""
            }

        } catch (e: Exception) {
            ""
        }
    }

    /**
     * API call
     */
    private fun callHalfHourlyApi(
        latitude: String,
        longitude: String,
        locationAddress: String
    ) {

        Log.d("HALF_HOUR", "API CALL $latitude , $longitude , $locationAddress")

        retrofitInstance.insertEmpLocationHalfHourly(
            "sams",
            CoM.getPreference(applicationContext, "LocationAutoId"),
            latitude,
            longitude,
            CoM.getPreference(applicationContext, "ClientCode"),
            CoM.getPreference(applicationContext, "AsmtID"),
            CoM.getPreference(applicationContext, "postAutoId"),
            CoM.getPreference(applicationContext, "EmpNo"),
            locationAddress
        ).enqueue(object : Callback<JsonElement?> {

            override fun onResponse(
                call: Call<JsonElement?>,
                response: Response<JsonElement?>
            ) {
                if (response.isSuccessful) {
                    Log.d("HALF_HOUR", "Half-hourly API success")
                } else {
                    Log.e("HALF_HOUR", "API failed")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                Log.e("HALF_HOUR", "API error", t)
            }
        })
    }
}


