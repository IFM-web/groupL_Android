package com.ifm360.grouplapp.menu.material

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.ActivityMaterialConsumptionBinding
import com.ifm360.grouplapp.databinding.ActivityMaterialReqBinding
import com.ifm360.grouplapp.menu.material.response.MaterialConsumeResponse
import com.ifm360.grouplapp.menu.material.response.MaterialConsumptionModel
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MaterialConsumptionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMaterialConsumptionBinding
    private val materialList = mutableListOf<MaterialConsumptionModel>()
    private lateinit var adapter: MaterialConsumptionAdapter
    private lateinit var retrofitInstance: ApiInterface

    var month = ""
    var year = ""
    var clientCode = ""
    var asmtId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMaterialConsumptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance



        month = intent.getStringExtra("month")?:""
        year = intent.getStringExtra("year")?:""
        clientCode = intent.getStringExtra("clientCode")?:""
        asmtId = intent.getStringExtra("asmtId")?:""

        fetchMaterialList()

        binding.backIv.setOnClickListener {
            val intent = Intent(this@MaterialConsumptionActivity, MaterialHome::class.java)
            startActivity(intent)
            finish()

        }


        adapter = MaterialConsumptionAdapter(materialList)

        binding.cartRcv.layoutManager = LinearLayoutManager(this)
        binding.cartRcv.adapter = adapter

        binding.submitBtn.setOnClickListener {

            val allZero = materialList.all {
                val consume = it.consumption
                consume == "0"|| consume =="00"
            }

            if (allZero) {
                Toast.makeText(
                    this,
                    "Please Enter Material Consume Value",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val jsonArray = JSONArray()

            materialList.forEach {

                val original = it.availableStock.toIntOrNull() ?: 0
                val consumed = it.consumption?.toIntOrNull() ?: 0

                val obj = JSONObject()
                obj.put("AutoID", it.autoId)
                obj.put("Consumption", consumed)
                obj.put("AvailableStock", original)

                jsonArray.put(obj)
            }

            Log.d("JSON", jsonArray.toString())

            insertMaterialConsumption(jsonArray.toString())
        }
    }

    private fun fetchMaterialList() {
        retrofitInstance.getMaterialConsumedList("sams", clientCode,asmtId,year,month)
            .enqueue(object : Callback<List<MaterialConsumeResponse>> {

                override fun onResponse(
                    call: Call<List<MaterialConsumeResponse>>,
                    response: Response<List<MaterialConsumeResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        val responseList = response.body()!!


                        // Check for Invalid Post
                        if (responseList.isNotEmpty() &&
                            responseList[0].Message.equals("Invalid Post", true)
                        ) {
                            Toast.makeText(
                                this@MaterialConsumptionActivity,
                                "Invalid Post",
                                Toast.LENGTH_SHORT
                            ).show()

                            finish()   // Go back to previous activity
                            return
                        }

                        materialList.clear()

                        responseList.forEach { item ->

                            materialList.add(
                                MaterialConsumptionModel(
                                    autoId = item.AutoID ?: "",
                                    materialName = item.MaterialName ?: "",
                                    availableStock = item.MaterialQuantity ?: "",
                                    originalStock = item.MaterialQuantity,
                                    consumption = "0"
                                )
                            )
                        }

                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onFailure(call: Call<List<MaterialConsumeResponse>>, t: Throwable) {
                    Toast.makeText(
                        this@MaterialConsumptionActivity,
                        "Failed to load materials",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun insertMaterialConsumption(jsonArray: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.insertMaterialConsumption(
            "sams",
            jsonArray
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            binding.progressBarLr.visibility = View.GONE
                            val message = jsonArray[0].asJsonObject["Message"]?.asString
                            dialog(message!!)
                            // CustomToast.showToast(this@MaterialReqActivity, message.toString())


                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        binding.progressBarLr.visibility = View.GONE
                        CustomToast.showToast(this@MaterialConsumptionActivity, "Some error occured please submit again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@MaterialConsumptionActivity, "Some error occured please submit again")
                }
            })
    }

    private fun dialog(apiMessage:String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val reasonText: TextView = dialog.findViewById(R.id.reasonForLeave_txt)
        // val dateTextView: TextView = dialog.findViewById(R.id.dateText)
        val message: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val otherTv: TextView = dialog.findViewById(R.id.reasonTv)

        otherTv.visibility = View.GONE

        // dateTextView.text = dateTxt
        reasonText.visibility = View.GONE
        message.text = apiMessage


        doneBtn.setOnClickListener {
            onBackPressed()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@MaterialConsumptionActivity, MaterialHome::class.java)
        startActivity(intent)
        finish()
    }
}