package com.ifm360.grouplapp.ifm

import android.app.Dialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance

import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityCommonTaskBinding
import com.ifm360.grouplapp.common.CustomToast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Arrays

class CommonTask : AppCompatActivity() {
    private lateinit var binding: ActivityCommonTaskBinding
    private lateinit var retrofitInstance: ApiInterface
    private var selectedVisitType = ""
    private var selectedClientCode= ""
    private var asmtId = ""
    private var companyCode = ""
    private var locationID = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_common_task)
        binding = ActivityCommonTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        selectedClientCode= intent.getStringExtra("clientCode").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        println("ClientCode $selectedClientCode")


        val types: MutableList<String> = ArrayList()
        types.addAll(Arrays.asList("New","Termination","Escallation","General Visit"))
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnertypeSel.adapter = typeAdapter

        // Spinner item selected listeners
        binding.spinnertypeSel.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedVisitType = parent?.getItemAtPosition(position).toString()
                // Toast.makeText(this@MaterialReviewActivity, "Selected Month: $selectedMonth", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@CommonTask, MainActivity::class.java))
            finish()

        }

        binding.btnContinue.setOnClickListener {
            if(binding.remarks.text.toString() == ""){
                CustomToast.showToast(this@CommonTask, "Please Enter Remarks")
            } else {
                submitMoMVisit(selectedVisitType,binding.remarks.text.toString())
            }
        }


    }

    private fun submitMoMVisit(VisitType:String,RemarksTxt:String){
        binding.btnContinue.isClickable = false
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.insertVisitMoM(
            "sams",
            selectedClientCode,
            UserObject.designation,
            VisitType,
            RemarksTxt,
            UserObject.userId,
            UserObject.userNames,
            asmtId,
            locationID,
            companyCode
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        println("suceess")
                        binding.progressBarAr.visibility = View.GONE
                        binding.btnContinue.isClickable = true
                        dialog()

                    } else {
                        CustomToast.showToast(this@CommonTask, "Response Unsuccessful")
                        binding.progressBarAr.visibility = View.GONE
                        binding.btnContinue.isClickable = true
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    binding.btnContinue.isClickable = true
                    CustomToast.showToast(this@CommonTask, "Failure")
                }
            })


    }

    private fun dialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        val reasonTv: TextView = dialog.findViewById(R.id.reasonTv)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonType: TextView = dialog.findViewById(R.id.reasonForLeave_txt)

        reasonType.visibility = View.GONE
        reasonTv.visibility = View.GONE

        statusText.text = "Successfully Submitted"


        doneBtn.setOnClickListener {
            startActivity(Intent(this@CommonTask, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }
}