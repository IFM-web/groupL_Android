package com.ifm360.grouplapp.ifm.tickets

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
    private lateinit var closTickSign: SignaturePad
    private lateinit var clientTickSign:SignaturePad
    var uploadImgBase64 = ""
    private var observations = ""
    private var requirements = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityClosedTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        ticketCloseNo = intent.getStringExtra("ticketNo").toString()
        observations = intent.getStringExtra("observations").toString()
        requirements =  intent.getStringExtra("requirement").toString()
        closTickSign = findViewById(R.id.closedTicketSignature_pad)
        clientTickSign = findViewById(R.id.clientTicketSignature_pad)

        if(observations.isEmpty() || requirements.isEmpty()){
            binding.btnQuatation.visibility = View.VISIBLE
        } else {
            binding.btnQuatation.visibility = View.GONE
            binding.remarks.isEnabled = false
            binding.requirementEd.isEnabled = false
            binding.remarks.setText(observations)
            binding.requirementEd.setText(requirements)
        }




        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@ClosedTicket, AssignTickets::class.java))
            finish()
        }
        binding.imageOne.setOnClickListener {
            dispatchTakePictureIntent()
        }


        binding.clearPadCl.setOnClickListener {
            closTickSign.clear()
        }
        binding.clearClientPadCl.setOnClickListener {
            clientTickSign.clear()

        }


        binding.btnContinue.setOnClickListener {
            binding.closureImageLL.visibility = View.VISIBLE
            if (binding.remarks.text.toString().isEmpty() || binding.requirementEd.text.toString().isEmpty() ||closTickSign.isEmpty || clientTickSign.isEmpty || uploadImgBase64 == "") {
                CustomToast.showToast(this@ClosedTicket, "Please Fill All Details")
            } else {
                val signatureBitmap = closTickSign.signatureBitmap
                val clientSignatureBitmap = clientTickSign.signatureBitmap
                val base64ClosureSignature = encodeToBase64(signatureBitmap)
                val base64SignatureClient = encodeToBase64(clientSignatureBitmap)


                // Send data to server
                insertClosedTicketDetail(base64ClosureSignature,base64SignatureClient)


            }
        }

        binding.btnQuatation.setOnClickListener {
            binding.closureImageLL.visibility = View.GONE
            uploadImgBase64 = ""
            binding.imageViewOne.setImageURI(null)

            if (binding.remarks.text.toString().isEmpty() || binding.requirementEd.text.toString().isEmpty() || closTickSign.isEmpty || clientTickSign.isEmpty) {
                CustomToast.showToast(this@ClosedTicket, "Please Fill All Details")
            } else {
                val signatureBitmap = closTickSign.signatureBitmap
                val clientSignatureBitmap = clientTickSign.signatureBitmap
                val base64ClosureSignature = encodeToBase64(signatureBitmap)
                val base64SignatureClient = encodeToBase64(clientSignatureBitmap)


                // Send data to server
                insertQuotationTicketDetail(base64ClosureSignature,base64SignatureClient)


            }

        }
    }


    private fun insertClosedTicketDetail(signImageBase64: String , clientSignBase64:String) {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.closeTicket("sams", ticketCloseNo, binding.remarks.text.toString(), binding.requirementEd.text.toString(),clientSignBase64,signImageBase64, uploadImgBase64).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBarAr.visibility = View.GONE
                    dialog()
                } else {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@ClosedTicket, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBarAr.visibility = View.GONE
                CustomToast.showToast(this@ClosedTicket, "Failure")
            }
        })
    }

    private fun insertQuotationTicketDetail(signImageBase64: String , clientSignBase64:String) {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.closeMoveForQuotation("sams", ticketCloseNo, binding.remarks.text.toString(), binding.requirementEd.text.toString(),clientSignBase64,signImageBase64).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBarAr.visibility = View.GONE
                    dialog()
                } else {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@ClosedTicket, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBarAr.visibility = View.GONE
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

    private fun dispatchTakePictureIntent() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, ClosedTicket.REQUEST_IMAGE_CAPTURE)
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA),
                ClosedTicket.REQUEST_CAMERA_PERMISSION
            )
        }
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ClosedTicket.REQUEST_CAMERA_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ClosedTicket.REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap
            val base64String = encodeToBase64(imageBitmap)
            uploadImgBase64 = base64String
            decodeBase64AndSetImage(base64String, binding.imageViewOne) // Set imageView where imageBase64 should be shown
        }
    }
    private fun decodeBase64AndSetImage(base64Str: String, imageView: ImageView) {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        imageView.setImageBitmap(bitmap)

    }
    companion object {
        const val REQUEST_IMAGE_CAPTURE = 1
        const val REQUEST_CAMERA_PERMISSION = 2
    }
}




