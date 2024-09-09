package com.ifm360.grouplapp.runner.pubTypeTrip

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.databinding.ActivityAddExpenseBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.runner.vehicleTypeTrip.VehicleTypeResponse
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddExpenseActivity : AppCompatActivity() {
    var binding: ActivityAddExpenseBinding?=null
    var vehicleTypeId = 0
    var vehicleType = 0
    var transparentProgressDialog: TransparentProgressDialog?=null
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_add_expense)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)
        retrofitInstance = RetrofitInstanceB.apiInstance

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        initilization()
    }

    private fun initilization() {

        binding!!.acceptedHeader.text = "TRIP ID: " + CommonClass.getPreference(this,"tripID")
        getVehicleTypes()

        binding!!.exAddButton.setOnClickListener {

            if (binding!!.exStartPoint.text.toString().isEmpty())
            {
                binding!!.exStartPoint.error ="Please Enter Start Point"
                binding!!.exStartPoint.requestFocus()
            }
            else   if (binding!!.exDestination.text.toString().isEmpty())
            {
                binding!!.exDestination.error ="Please Enter Destination"
                binding!!.exDestination.requestFocus()
            }
            else if (binding!!.exFare.text.toString().isEmpty())
            {
                binding!!.exFare.error ="Please add fare"
                binding!!.exFare.requestFocus()
            }


            else{
                addRunnerTripExpense()
            }

        }
    }

    private fun addRunnerTripExpense() {
        transparentProgressDialog!!.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("tripId",CommonClass.getPreference(this,"tripID"))
        params.put("vehicleTypeId",vehicleTypeId.toString())
        params.put("startPoint",binding!!.exStartPoint.text.toString())
        params.put("destination",binding!!.exDestination.text.toString())
        params.put("fare",binding!!.exFare.text.toString())


        println("CheckInRequest $params")

        retrofitInstance.runnerTripExpense(CommonClass.getPreference(this,"token"),params)
            .enqueue(object :Callback<JsonElement>{
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    try {
                        if (response.isSuccessful)
                        {
                            transparentProgressDialog!!.hide()
                            setResult(Activity.RESULT_OK)
                            finish()

                        }else{
                            try {
                                transparentProgressDialog!!.hide()
                                var jsonobject = JSONObject(response.body()!!.toString())
                                var message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                transparentProgressDialog!!.hide()
                            }
                        }
                    }catch (e:Exception)
                    {
                        transparentProgressDialog!!.hide()
                    }

                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {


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
                            var res =  response.body()
                            var dataDetails = res!!.data
                            val vichel = dataDetails.map { it.vehicleName }
                            println("vichel $vichel")

                            setupSpinner(vichel,dataDetails)
                        }
                        else{
                            try {
                                var jsonobject = JSONObject(response.body()!!.toString())
                                var message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e: Exception)
                            {}
                        }

                    }catch (e: Exception){}
                }

                override fun onFailure(call: Call<VehicleTypeResponse>, t: Throwable) {

                }
            })

    }

    private fun setupSpinner(vichel: List<String>, dataDetails: List<VehicleTypeResponse.Data>) {


        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, vichel)
        binding!!.exSpinnerID.adapter = arrayAdapter

        binding!!.exSpinnerID.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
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
        setResult(Activity.RESULT_OK)
        finish()

    }
}