package com.ifm360.grouplapp.ifm.tickets

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityTicketGenrationBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.home.MainActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class TicketGenrationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTicketGenrationBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var priorityAdapter: ArrayAdapter<String>
    private lateinit var signaturePadTicket: SignaturePad
    private var priorityList:MutableList<String> = mutableListOf()
    var ticketType = ""
    var ticketCategory = ""
    var priority = ""
    private var companyCode = ""
    private var locationID = ""
    private var clientCode = ""
    private var asmtId = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_ticket_genration)
        binding = ActivityTicketGenrationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        signaturePadTicket = findViewById(R.id.clientTicketSignature_pad)

        ticketType = intent.getStringExtra("ticketType").toString()
        ticketCategory = intent.getStringExtra("ticketCategory").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        priorityList.add("Low")
        priorityList.add("Medium")
        priorityList.add("High")

        priorityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorityList)
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.prioritySpinner.adapter = priorityAdapter

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@TicketGenrationActivity, TicketActivity::class.java))
            finish()
        }

        binding.btnContinue.setOnClickListener {


            if (binding.remarks.text.toString().isEmpty()) {
                // Changed to correct rating check

                CustomToast.showToast(this@TicketGenrationActivity, "Please Fill All Details")
            } else {
                if (!signaturePadTicket.isEmpty) {
                    val signatureBitmapClient = signaturePadTicket.signatureBitmap


                    val base64SignatureClient = encodeToBase64(signatureBitmapClient)
                    moveToImageSubmitScreen(base64SignatureClient)
                   /*val intent = Intent(this@TicketGenrationActivity, TicketImageActivity::class.java)
                    intent.putExtra("ticketId", "2")
                    startActivity(intent)
                    finish()*/
                } else {
                    CustomToast.showToast(this@TicketGenrationActivity, "Please Enter Signature")
                }
            }
        }

        binding.prioritySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedPriority = priorityList[position]
                priority = selectedPriority
                println("selected priority $priority")

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }


        binding.clearPadCl.setOnClickListener {
            signaturePadTicket.clear()
        }

    }

    private fun encodeToBase64(image: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray: ByteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun moveToImageSubmitScreen(signatureImgbase64: String) {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.generateTicket(
            "sams",
            ticketType,
            ticketCategory,
            binding.remarks.text.toString(),
            priority,
            signatureImgbase64,
            clientCode,
            asmtId,
            locationID,
            companyCode,
            UserObject.userId,
            UserObject.userNames
        ).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                binding.progressBarAr.visibility = View.GONE
                if (response.isSuccessful) {
                    /*val intent = Intent(this@TicketGenrationActivity, TicketImageActivity::class.java)
                    intent.putExtra("ticketId", "3")
                    startActivity(intent)
                    finish()*/
                    response.body()?.let { jsonElement ->
                        val jsonArray = jsonElement.asJsonArray
                        if (jsonArray.size() > 0) {
                            val ticketObject = jsonArray[0].asJsonObject
                            val ticketID = ticketObject.get("TicketID").asString
                            println("TicketID: $ticketID")

                            // Move to TicketImageActivity with the TicketID
                            val intent = Intent(this@TicketGenrationActivity, TicketImageActivity::class.java)
                            intent.putExtra("ticketId", ticketID)
                            startActivity(intent)
                            finish()
                        } else {
                            CustomToast.showToast(this@TicketGenrationActivity, "No TicketID Found")
                        }
                    } ?: run {
                        CustomToast.showToast(this@TicketGenrationActivity, "Empty Response")
                    }
                } else {
                    CustomToast.showToast(this@TicketGenrationActivity, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBarAr.visibility = View.GONE
                CustomToast.showToast(this@TicketGenrationActivity, "Failure")
            }
        })
    }

}