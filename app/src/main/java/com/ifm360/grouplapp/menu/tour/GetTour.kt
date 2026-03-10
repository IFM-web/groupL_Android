package com.ifm360.grouplapp.menu.tour


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.gson.JsonArray
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.ShiftDetailsObject
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityGetTourBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GetTour : AppCompatActivity() {
    lateinit var binding: ActivityGetTourBinding
    private lateinit var routeArray: JsonArray
    private val routeNames = ArrayList<String>()
    private var companyCode: String = ""
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGetTourBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        companyCode = intent.getStringExtra("companyCode").toString()

        getRoutes()

        binding.submit.setOnClickListener {

            val position = binding.year.selectedItemPosition
            val obj = routeArray[position].asJsonObject

            val startTime = obj.get("StartTime").asString
            val endTime = obj.get("EndTime").asString

            if (isCurrentTimeInRange(startTime, endTime)) {

                val intent = Intent(this@GetTour, InsertTour::class.java)
                intent.putExtra("routeName", obj.get("RouteName").asString)
                intent.putExtra("routeDes", obj.get("RouteDesc").asString)
                intent.putExtra("companyCode", companyCode)
                startActivity(intent)
                finish()

            } else {

                CustomToast.showToast(this@GetTour, "This Tour is not active now")
            }
        }
        binding.backIv.setOnClickListener {
            finish()
        }

    }
    private fun isCurrentTimeInRange(start: String, end: String): Boolean {

        val format = SimpleDateFormat("HH:mm", Locale.getDefault())

        val startTime = format.parse(start)
        val endTime = format.parse(end)

        val current = format.parse(format.format(Date()))

        return current!!.after(startTime) && current.before(endTime)
    }
    private fun getRoutes() {

        binding.progressBarLr.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val result = retrofitInstance.getTourLists(
                    "sams",
                    companyCode,
                    UserObject.shiftCode,
                )

                binding.progressBarLr.visibility = View.GONE

                routeArray = result.asJsonArray
                routeNames.clear()

                for (i in 0 until routeArray.size()) {
                    val obj = routeArray[i].asJsonObject
                    routeNames.add(obj.get("RouteName").asString)
                }

                val adapter = ArrayAdapter(
                    this@GetTour,
                    android.R.layout.simple_spinner_dropdown_item,
                    routeNames
                )

                binding.year.adapter = adapter




            } catch (e: Exception) {
                binding.progressBarLr.visibility = View.GONE
                CustomToast.showToast(this@GetTour, "Failure: ${e.message}")
            }
        }
    }




}