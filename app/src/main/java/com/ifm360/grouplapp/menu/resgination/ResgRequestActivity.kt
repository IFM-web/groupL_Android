package com.ifm360.grouplapp.menu.resgination

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityResgRequestBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResgRequestActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResgRequestBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var resgnRecordAdapter: ResgnReqAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResgRequestBinding.inflate(layoutInflater)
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
        retrofitInstance.getResignationStatus("sams", UserObject.userId,
            UserObject.locationAutoId)
            .enqueue(object : Callback<List<ResgnRecordsResponse>> {
                override fun onResponse(call: Call<List<ResgnRecordsResponse>>, response: Response<List<ResgnRecordsResponse>>) {
                    if (response.isSuccessful) {
                        val leaveRecordResponseItem = response.body()
                        if (leaveRecordResponseItem != null) {
                            binding.progressBarLr.visibility = View.GONE
                            binding.regnRecordsRcv.visibility = View.VISIBLE
                            resgnRecordAdapter = ResgnReqAdapter(this@ResgRequestActivity,leaveRecordResponseItem,"1", onCancelButton = {

                            })
                            binding.regnRecordsRcv.layoutManager = LinearLayoutManager(this@ResgRequestActivity)
                            binding.regnRecordsRcv.adapter = resgnRecordAdapter
                        } else {
                            CustomToast.showToast(this@ResgRequestActivity, "Resignation Requests not found !!")
                            onBackPressed()

                        }
                    } else {
                        // Handle unsuccessful response
                        Log.e("API Error", "Failed to fetch site list: ${response.code()}")
                        binding.progressBarLr.visibility = View.GONE
                        binding.regnRecordsRcv.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<List<ResgnRecordsResponse>>, t: Throwable) {
                    // Handle failure
                    Log.e("API Error", "Failed to fetch site list", t)
                    binding.progressBarLr.visibility = View.GONE
                    binding.regnRecordsRcv.visibility = View.VISIBLE
                }
            })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@ResgRequestActivity, ApplyResignationActivity::class.java))
        finish()
    }
}