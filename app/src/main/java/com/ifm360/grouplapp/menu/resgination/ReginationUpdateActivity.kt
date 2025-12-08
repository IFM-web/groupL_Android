package com.ifm360.grouplapp.menu.resgination

import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.DatePickerDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityReginationUpdateBinding
import com.ifm360.grouplapp.databinding.ActivityResgRequestBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class ReginationUpdateActivity : AppCompatActivity(), ResginationDetailsAdapter.ResignationActionListener {
    private lateinit var binding: ActivityReginationUpdateBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var resignDetailsAdapter: ResginationDetailsAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReginationUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        getResgnRequestStatus()
        binding.backIv.setOnClickListener {
            onBackPressed()
        }
    }
    private fun getResgnRequestStatus() {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.getResignationDetails("sams", UserObject.userId)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    binding.progressBarLr.visibility = View.GONE
                    val json = response.body()

                    if (json != null && json.isJsonArray) {
                        val jsonArray = json.asJsonArray
                        val firstItem = jsonArray[0].asJsonObject

                        if (firstItem.has("Message")) {
                            val message = firstItem["Message"].asString
                            CustomToast.showToast(this@ReginationUpdateActivity, "Resignation Requests Are Not Available")
                            binding.regnRecordsRcv.visibility = View.GONE
                            onBackPressed()
                        } else {
                            // ✅ Convert array to data class list
                            val list = Gson().fromJson(jsonArray, Array<ResignationDetailsList>::class.java).toList()
                            binding.regnRecordsRcv.visibility = View.VISIBLE
                            resignDetailsAdapter = ResginationDetailsAdapter(
                                this@ReginationUpdateActivity,
                                list,
                                this@ReginationUpdateActivity
                            )
                            binding.regnRecordsRcv.layoutManager = LinearLayoutManager(this@ReginationUpdateActivity)
                            binding.regnRecordsRcv.adapter = resignDetailsAdapter
                        }
                    } else {
                        CustomToast.showToast(this@ReginationUpdateActivity, "Invalid response format")
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ReginationUpdateActivity, "Network error, please try again")
                }
            })

    }






    override fun onAccept(
        resignationId: String,
        selectedDate: String,
        remarks: String
    ) {
        acceptResignation(resignationId, selectedDate, remarks)

    }

    override fun onReject(resignationId: String, remarks: String) {
        rejectResignation(resignationId,remarks)


    }

    private fun acceptResignation(resignationID: String, selectedDate: String, remarks: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.acceptResignation("sams", resignationID, selectedDate, remarks)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val message = jsonArray[0].asJsonObject["MessageString"]?.asString
                            CustomToast.showToast(
                                this@ReginationUpdateActivity,
                                message ?: ""
                            )
                            // ✅ Refresh the list after successful accept
                            getResgnRequestStatus()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ReginationUpdateActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ReginationUpdateActivity, "Network error, please try again")
                }
            })
    }
    private fun rejectResignation(resignationID: String, remarks: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.rejectResignation("sams", resignationID, remarks)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val message = jsonArray[0].asJsonObject["MessageString"]?.asString
                            CustomToast.showToast(
                                this@ReginationUpdateActivity,
                                message ?: ""
                            )
                            // ✅ Refresh the list after successful reject
                            getResgnRequestStatus()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ReginationUpdateActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ReginationUpdateActivity, "Network error, please try again")
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}