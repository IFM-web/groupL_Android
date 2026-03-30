package com.ifm360.grouplapp.ifm.scheduleWork

import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivitySubmitSwDetailsBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class SubmitSwDetails : AppCompatActivity() {
    private lateinit var binding: ActivitySubmitSwDetailsBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var signaturePadClient: SignaturePad
    var ClientCode = ""
    var CheckListID = ""
    var asmtID = ""
    var locationID =""
    var companyCode = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    //    setContentView(R.layout.activity_submit_sw_details)
        binding = ActivitySubmitSwDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        signaturePadClient = findViewById(R.id.clientSignature_pad)

        ClientCode = intent.getStringExtra("clientCode").toString()
        CheckListID = intent.getStringExtra("checkListId").toString()
        asmtID = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()




        binding.btnContinue.setOnClickListener {
            if (binding.remarks.text.toString().isEmpty()) {
                // Changed to correct rating check

                CustomToast.showToast(this@SubmitSwDetails, "Please Fill All Details")
            } else {
                if (!signaturePadClient.isEmpty) {
                    val signatureBitmapClient = signaturePadClient.signatureBitmap


                    val base64SignatureClient = encodeToBase64(signatureBitmapClient)
                    insertSwClientDetails(base64SignatureClient)
                } else {
                    CustomToast.showToast(this@SubmitSwDetails, "Please Enter Signature")
                }
            }
        }

        binding.clearPadCl.setOnClickListener {
            signaturePadClient.clear()
        }
    }


    private fun encodeToBase64(image: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray: ByteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun insertSwClientDetails(clientBase64Sign: String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertSwClientDetails(
            "sams",
            ClientCode,
            CheckListID,
            "0",
            UserObject.userNames,
            UserObject.userNames,
            binding.remarks.text.toString(),
            clientBase64Sign,
            asmtID,
            locationID,
            companyCode
        ).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    dialog()
                    /*CustomToast.showToast(this@SubmitClientDetails,"Successfully Submitted")
                    val intent = Intent(this@SubmitClientDetails,MainActivity::class.java)
                    startActivity(intent)
                    finish()*/
                    println("success")
                } else {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@SubmitSwDetails, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                CustomToast.showToast(this@SubmitSwDetails, "Failure")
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
            startActivity(Intent(this@SubmitSwDetails, MainActivity::class.java))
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