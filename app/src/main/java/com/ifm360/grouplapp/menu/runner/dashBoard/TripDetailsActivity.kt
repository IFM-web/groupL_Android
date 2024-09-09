package com.ifm360.grouplapp.runner.dashBoard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.databinding.ActivityTripDetailsBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class TripDetailsActivity : AppCompatActivity() {
    var binding: ActivityTripDetailsBinding?=null
    var tripId = 0
    var startTime = ""
    var endTime = ""
    val vehicleNames = mutableListOf<String>()
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       // setContentView(R.layout.activity_trip_details)
        binding = ActivityTripDetailsBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)
        binding!!.progressBar.visibility = View.VISIBLE
        retrofitInstance = RetrofitInstanceB.apiInstance
        tripId = intent.getIntExtra("tripId",0)
        getRunnerTrips()
        binding!!.newRBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }



    }

    private fun getRunnerTrips() {
        val params: MutableMap<String, Int> = HashMap()
        params.put("tripId", tripId)
        retrofitInstance.getTripDetails(CommonClass.getPreference(this,"token"),params)
            .enqueue(object : Callback<TripDetailsResponse> {
                override fun onResponse(
                    call: Call<TripDetailsResponse>,
                    response: Response<TripDetailsResponse>,
                ) {
                    try {
                        if (response.isSuccessful)
                        {
                            var res = response.body()
                            println("response +"+res)
                            println("disstt" + res!!.data[0].distanceTravelled)


                            binding!!.progressBar.visibility = View.GONE
                            binding!!.detailsLL.visibility = View.VISIBLE

                            if(res.data[0].tripTypeId == 23001){
                                binding!!.date.text = "TRIP ID: "+tripId+" | "+CommonClass.parseDateTimeString(res!!.data[0].startDate)
                                binding!!.startLocTrip.text = res!!.data[0].endPoint
                                binding!!.startAddress.text = "Start: "+res!!.data[0].startPoint
                                binding!!.comments.text = res.data[0].startTripComment
                                binding!!.assignedBy.text = res.data[0].assignedBy
                                binding!!.totalExpTv.text = res.data[0].totalFare
                                binding!!.totalDist.text = res!!.data[0].distanceTravelled
                                binding!!.transportModeRL.visibility = View.GONE
                                Glide.with(this@TripDetailsActivity)
                                    .load(res.data[0].startMeterImage)
                                    .error(R.drawable.image_view_icon)
                                    .into(binding!!.imgViewStart)
                                Glide.with(this@TripDetailsActivity)
                                    .load(res.data[0].endMeterImage)
                                    .error(R.drawable.image_view_icon)
                                    .into(binding!!.imgViewEnd)

                                binding!!.remarks.text = res.data[0].endTripComment
                                binding!!.imgeviewRL.visibility = View.GONE



                            } else {
                                binding!!.date.text = "TRIP ID: "+tripId+" | "+CommonClass.parseDateTimeString(res!!.data[0].startDate)
                                binding!!.startLocTrip.text = res!!.data[0].endPoint
                                binding!!.KiloMeTv.text = "Total Expenses"
                                binding!!.startAddress.text = "Start: "+res!!.data[0].startPoint
                                binding!!.comments.text = res.data[0].startTripComment
                                binding!!.assignedBy.text = res.data[0].assignedBy
                                binding!!.totalDist.text = res!!.data[0].totalFare
                               // binding!!.totalDist.text = res!!.data[0].distanceTravelled
                                binding!!.totalExpenseLL.visibility = View.GONE

                                binding!!.remarks.text = res.data[0].endTripComment
                                binding!!.imgeviewRL.visibility = View.GONE
                                for (i in res.data[0].expense.indices){
                                    var transportName = res.data[0].expense[i].vehicleName

                                    vehicleNames.add(transportName)
                                    println("vehicle name"+transportName)

                                }
                                val allVehicleName = vehicleNames.joinToString(", ")
                                binding!!.transportsTv.text = allVehicleName



                            }




                            startTime = res.data[0].startDate
                            endTime = res.data[0].endDate



                            val timeDifference = getTimeDifference(startTime, endTime)
                            val formattedTimeDifference = formatMillisecondsToTime(timeDifference)
                            binding!!.totalTime.text = formattedTimeDifference


                            println("Time difference: $formattedTimeDifference")


                        }
                        else{
                            try {
                                binding!!.progressBar.visibility = View.GONE
                                binding!!.detailsLL.visibility = View.GONE

                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e: Exception)
                            {
                              //  transparentProgressDialog!!.hide()
                            }
                        }
                    }catch (e: Exception){}

                }

                override fun onFailure(call: Call<TripDetailsResponse>, t: Throwable) {

                }
            })

    }

    fun getTimeDifference(startDate: String, endDate: String): Long {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        try {
            val startDateObj = dateFormat.parse(startDate)
            val endDateObj = dateFormat.parse(endDate)

            return endDateObj.time - startDateObj.time
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return 0
    }

    fun formatMillisecondsToTime(milliseconds: Long): String {
        val hours = (milliseconds / (1000 * 60 * 60)).toInt()
        val minutes = (milliseconds % (1000 * 60 * 60) / (1000 * 60)).toInt()
        val seconds = (milliseconds % (1000 * 60 * 60) % (1000 * 60) / 1000).toInt()

        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        setResult(Activity.RESULT_OK)
        finish()

    }
}