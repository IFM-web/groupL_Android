package com.ifm360.grouplapp.ifm.visits

import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Base64
import android.util.Log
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySubmitClientDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        signaturePadClient = findViewById(R.id.clientSignature_pad)
        signaturePadOwner = findViewById(R.id.ownSignature_pad)

        binding.btnContinue.setOnClickListener {
            if (binding.clNameEd.text.toString().isEmpty() ||
                binding.clphoneEt.text.toString().isEmpty() ||
                binding.clEmailEt.text.toString().isEmpty() ||
                binding.clDesignEt.text.toString().isEmpty() ||
                binding.ratingNo.rating == 0f || binding.remarks.text.toString().isEmpty()) {

                CustomToast.showToast(this@SubmitClientDetails, "Please Fill All Details")
            } else {
                if (!signaturePadClient.isEmpty && !signaturePadOwner.isEmpty) {
                    val signatureBitmapClient = signaturePadClient.signatureBitmap
                    val signatureBitmapOwner = signaturePadOwner.signatureBitmap

                    // Optionally scale the bitmaps here before encoding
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
        // Compress the bitmap at a lower quality to reduce size
        image.compress(Bitmap.CompressFormat.PNG, 50, byteArrayOutputStream)
        val byteArray: ByteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun insertClientCkDetails(clientBase64Sign: String, ownBase64Sign: String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertCkListClientDetails(
            "sams",
            ClientDetails.clientCode,
            UserObject.designation,
            ClientDetails.visitType,
            ClientDetails.autoID,
            UserObject.userId,
            UserObject.userNames,
            binding.clNameEd.text.toString(),
            binding.clphoneEt.text.toString(),
            binding.clEmailEt.text.toString(),
            binding.clDesignEt.text.toString(),
            binding.ratingNo.rating.toString(),
            binding.remarks.text.toString(),
            clientBase64Sign,
            ownBase64Sign,
            ClientDetails.asmtId,
            ClientDetails.locationID,
            ClientDetails.companyCode
        ).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    dialog()
                    println("success")
                } else {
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
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonText:TextView = dialog.findViewById(R.id.reasonTv)

        reasonText.visibility = View.GONE

        statusText.text = "Visit Submit Successfully"

        doneBtn.setOnClickListener {
            startActivity(Intent(this@SubmitClientDetails, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }

        dialog.show()
        dialog.setCancelable(false)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("clientName", binding.clNameEd.text.toString())
        outState.putString("clientPhone", binding.clphoneEt.text.toString())
        outState.putString("clientEmail", binding.clEmailEt.text.toString())
        // Avoid saving large signatures or other heavy data
    }

    override fun onResume() {
        super.onResume()
        Log.e("data",ClientDetails.clientCode)
        // Restore data if necessary
    }
}

