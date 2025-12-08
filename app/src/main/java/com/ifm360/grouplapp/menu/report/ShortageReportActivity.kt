package com.ifm360.grouplapp.menu.report

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
import com.ifm360.grouplapp.databinding.ActivityShortageDashboardBinding
import com.ifm360.grouplapp.databinding.ActivityShortageReportBinding
import com.ifm360.grouplapp.menu.resgination.ResginationDetailsAdapter
import com.ifm360.grouplapp.menu.resgination.ResignationDetailsList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ShortageReportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityShortageReportBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var reportDetailsAdapter: ReportDetailsAdapter
    var date = ""
    var status = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityShortageReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        date = intent.getStringExtra("date").toString()
        status = intent.getStringExtra("status").toString()
        getReportStatus()
        binding.backIv.setOnClickListener {
            onBackPressed()
        }
    }

    private fun getReportStatus() {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.getShortageReportDetails("sams",date,UserObject.userId ,status)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    binding.progressBarLr.visibility = View.GONE
                    val json = response.body()

                    if (json != null && json.isJsonArray) {
                        val jsonArray = json.asJsonArray
                        val firstItem = jsonArray[0].asJsonObject

                        if (firstItem.has("Message")) {
                            val message = firstItem["Message"].asString
                            CustomToast.showToast(this@ShortageReportActivity, "Records Are Not Available !!")
                            binding.regnRecordsRcv.visibility = View.GONE
                            onBackPressed()
                        } else {
                            // ✅ Convert array to data class list
                            val list = Gson().fromJson(jsonArray, Array<ReportResponse>::class.java).toList()
                            binding.regnRecordsRcv.visibility = View.VISIBLE
                            reportDetailsAdapter = ReportDetailsAdapter(
                                this@ShortageReportActivity,
                                list,
                            )
                            binding.regnRecordsRcv.layoutManager = LinearLayoutManager(this@ShortageReportActivity)
                            binding.regnRecordsRcv.adapter =  reportDetailsAdapter

                            binding.searchBar.addTextChangedListener(object : TextWatcher {
                                override fun afterTextChanged(s: Editable?) {
                                    reportDetailsAdapter.filter.filter(s.toString())
                                }

                                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                            })
                        }
                    } else {
                        CustomToast.showToast(this@ShortageReportActivity, "Invalid response format")
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ShortageReportActivity, "Network error, please try again")
                }
            })

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@ShortageReportActivity, ShortageDashboardActivity::class.java)
        startActivity(intent)
        finish()

    }
}