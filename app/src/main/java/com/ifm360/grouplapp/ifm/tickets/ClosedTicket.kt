package com.ifm360.grouplapp.ifm.tickets

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.ActivityClosedTicketBinding
import com.ifm360.grouplapp.home.MainActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClosedTicket : AppCompatActivity() {
    private lateinit var binding: ActivityClosedTicketBinding
    private lateinit var retrofitInstance: ApiInterface
    private var ticketCloseNo = ""
    private var uploadImage = ""
    private lateinit var currentPhotoPath: String
    private lateinit var signatureFilePath: String
    private lateinit var closTickSign: SignaturePad

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClosedTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        ticketCloseNo = intent.getStringExtra("ticketNo").toString()
        closTickSign = findViewById(R.id.closedTicketSignature_pad)
        uploadImage = intent.getStringExtra("uploadImg").toString()


        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@ClosedTicket, TicketDetail::class.java))
            finish()
        }


        binding.clearPadCl.setOnClickListener {
            closTickSign.clear()
        }

        binding.btnContinue.setOnClickListener {
            if (binding.remarks.text.toString().isEmpty() || closTickSign.isEmpty) {
                CustomToast.showToast(this@ClosedTicket, "Please Fill All Details")
            } else {
                val signatureBitmap = closTickSign.signatureBitmap
                val base64SignatureClient = encodeToBase64(signatureBitmap)
                // Send data to server
                insertClosedTicketDetail(base64SignatureClient)


            }
        }
    }


    private fun insertClosedTicketDetail(signImageBase64: String) {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.closeTicket("sams", ticketCloseNo, binding.remarks.text.toString(), signImageBase64, uploadImage).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBarAr.visibility = View.GONE
                    dialog()
                } else {
                    CustomToast.showToast(this@ClosedTicket, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@ClosedTicket, "Failure")
            }
        })
    }

    private fun dialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        val reasonTv: TextView = dialog.findViewById(R.id.reasonTv)
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonType: TextView = dialog.findViewById(R.id.reasonForLeave_txt)

        reasonType.visibility = View.GONE
        reasonTv.visibility = View.GONE

        statusText.text = "Successfully Submitted"

        doneBtn.setOnClickListener {
            startActivity(Intent(this@ClosedTicket, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }

        dialog.show()
        dialog.setCancelable(false)
    }

    private fun encodeToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}




