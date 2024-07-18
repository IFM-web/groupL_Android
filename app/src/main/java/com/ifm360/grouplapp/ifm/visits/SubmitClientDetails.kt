package com.ifm360.grouplapp.ifm.visits

import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivitySubmitClientDetailsBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class SubmitClientDetails : AppCompatActivity() {
    private lateinit var binding: ActivitySubmitClientDetailsBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var signaturePadClient: SignaturePad
    private lateinit var signaturePadOwner: SignaturePad

    var clientCode = ""
    var visitType = ""
    var autoID = ""
    var asmtId = ""
    var locationID =""
    var companyCode = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubmitClientDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        visitType = intent.getStringExtra("visitType").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        autoID = intent.getStringExtra("autoID").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()

        signaturePadClient = findViewById(R.id.clientSignature_pad)
        signaturePadOwner = findViewById(R.id.ownSignature_pad)

        binding.btnContinue.setOnClickListener {
            if (binding.clNameEd.text.toString().isEmpty() ||
                binding.clphoneEt.text.toString().isEmpty() ||
                binding.clEmailEt.text.toString().isEmpty() ||
                binding.clDesignEt.text.toString().isEmpty() ||
                binding.ratingNo.rating == 0f || binding.remarks.text.toString().isEmpty()) {
                // Changed to correct rating check
                println("ratingNo ${binding.ratingNo.rating}")
                CustomToast.showToast(this@SubmitClientDetails, "Please Fill All Details")
            } else {
                if (!signaturePadClient.isEmpty && !signaturePadOwner.isEmpty) {
                    val signatureBitmapClient = signaturePadClient.signatureBitmap
                    val signatureBitmapOwner = signaturePadOwner.signatureBitmap

                    val base64SignatureClient = encodeToBase64(signatureBitmapClient)
                    val base64SignatureOwner = encodeToBase64(signatureBitmapOwner)
                    insertClientCkDetails(base64SignatureClient, base64SignatureOwner)
                } else {
                    CustomToast.showToast(this@SubmitClientDetails, "Please Enter Signature")
                }
            }
        }

        binding.clearPadCl.setOnClickListener {
            signaturePadClient.clear()
        }

        binding.ownclearButton.setOnClickListener {
            signaturePadOwner.clear()
        }
    }

    private fun encodeToBase64(image: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray: ByteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun insertClientCkDetails(clientBase64Sign: String, ownBase64Sign: String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertCkListClientDetails(
            "sams",
            clientCode,
            UserObject.designation,
            visitType,
            autoID,
            UserObject.userId,
            UserObject.userNames,
            binding.clNameEd.text.toString(),
            binding.clphoneEt.text.toString(),
            binding.clEmailEt.text.toString(),
            binding.clDesignEt.text.toString(),
            binding.ratingNo.rating.toString(), // Get the rating value correctly
            binding.remarks.text.toString(),
            clientBase64Sign,
            ownBase64Sign,
            asmtId,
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
                    CustomToast.showToast(this@SubmitClientDetails, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                CustomToast.showToast(this@SubmitClientDetails, "Failure")
            }
        })
    }

    private fun dialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        val reasonTv:TextView = dialog.findViewById(R.id.reasonTv)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonType: TextView = dialog.findViewById(R.id.reasonForLeave_txt)

        reasonType.visibility = View.GONE
        reasonTv.visibility = View.GONE

        statusText.text = "Successfully Submitted"


        doneBtn.setOnClickListener {
            startActivity(Intent(this@SubmitClientDetails,
                MainActivity::class.java))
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
