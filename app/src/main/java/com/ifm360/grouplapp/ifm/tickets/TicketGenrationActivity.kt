package com.ifm360.grouplapp.ifm.tickets

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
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
    private lateinit var ticketViewModel: TicketViewModel
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var priorityAdapter: ArrayAdapter<String>
  ///  private lateinit var signaturePadTicket: SignaturePad
    private var priorityList:MutableList<String> = mutableListOf()
    var ticketType = ""
    var ticketCategory = ""
    var priority = ""
    private var companyCode = ""
    private var locationID = ""
    private var clientCode = ""
    private var asmtId = ""
    private lateinit var currentImageView: ImageView
    var base64Image1: String? = null
    var base64Image2: String? = null
    var base64Image3: String? = null
    private val cameraPermissionCode = 101


    // ActivityResult contract for taking a picture and getting a Bitmap
    private val takePicturePreview = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            currentImageView.setImageBitmap(it) // Display the captured image
            val encodedImage = encodeToBase64(it)
            when (currentImageView) {
                binding.imageViewOne -> base64Image1 = encodedImage
                binding.imageViewTwo -> base64Image2 = encodedImage
                binding.imageViewThree -> base64Image3 = encodedImage
            }
        }
    }

    private var imageUri: Uri? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_ticket_genration)
        binding = ActivityTicketGenrationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        // Initialize ViewModel
        ticketViewModel = ViewModelProvider(this).get(TicketViewModel::class.java)
       /// signaturePadTicket = findViewById(R.id.clientTicketSignature_pad)


        // Restore ViewModel data or load from intent
        if (ticketViewModel.ticketType.isEmpty()) {
            ticketViewModel.ticketType = intent.getStringExtra("ticketType").orEmpty()
            ticketViewModel.ticketCategory = intent.getStringExtra("ticketCategory").orEmpty()
            ticketViewModel.clientCode = intent.getStringExtra("clientCode").orEmpty()
            ticketViewModel.asmtId = intent.getStringExtra("asmtID").orEmpty()
            ticketViewModel.locationID = intent.getStringExtra("locationId").orEmpty()
            ticketViewModel.companyCode = intent.getStringExtra("companyCode").orEmpty()
        }

        /*ticketType = intent.getStringExtra("ticketType").toString()
        ticketCategory = intent.getStringExtra("ticketCategory").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()*/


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

        binding.imageOne.setOnClickListener {
            currentImageView = binding.imageViewOne
            checkAndOpenCamera()

        }
        binding.imageTwo.setOnClickListener {
            currentImageView = binding.imageViewTwo
            checkAndOpenCamera()
        }
        binding.imageThree.setOnClickListener {
            currentImageView = binding.imageViewThree
            checkAndOpenCamera()
        }

        binding.btnContinue.setOnClickListener {


            /*if (binding.remarks.text.toString().isEmpty()) {
                // Changed to correct rating check

                CustomToast.showToast(this@TicketGenrationActivity, "Please Fill All Details")
            } else {
                if (!signaturePadTicket.isEmpty) {
                    val signatureBitmapClient = signaturePadTicket.signatureBitmap


                    val base64SignatureClient = encodeToBase64(signatureBitmapClient)
                    moveToImageSubmitScreen(base64SignatureClient)
                   *//*val intent = Intent(this@TicketGenrationActivity, TicketImageActivity::class.java)
                    intent.putExtra("ticketId", "2")
                    startActivity(intent)
                    finish()*//*
                } else {
                    CustomToast.showToast(this@TicketGenrationActivity, "Please Enter Signature")
                }
            }*/

            // Validate form inputs and ensure all required images are captured
            if (validateForm()) {
                // If valid, make the API call
                moveToImageSubmitScreen()
            } else {
                CustomToast.showToast(this, "Please fill all required fields and upload images.")
            }
        }

        binding.prioritySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedPriority = priorityList[position]
                priority = selectedPriority
                println("selected priority $priority")
                ticketViewModel.priority = priority

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }


       /* binding.clearPadCl.setOnClickListener {
            signaturePadTicket.clear()
        }*/

    }

    private fun checkAndOpenCamera() {
        // Check if the camera permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            // Request the camera permission
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), cameraPermissionCode)
        }
    }

    private fun encodeToBase64(image: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray: ByteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun moveToImageSubmitScreen() {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.generateTicket(
            "sams",
            ticketViewModel.ticketType,
            ticketViewModel.ticketCategory,
            binding.remarks.text.toString(),
            ticketViewModel.priority,
            ticketViewModel.clientCode,
            ticketViewModel.asmtId,
            ticketViewModel.locationID,
            ticketViewModel.companyCode,
            UserObject.userId,
            UserObject.userNames,
            binding.clientName.text.toString(),
            binding.clientMobileNo.text.toString(),
            binding.clientEmail.text.toString(),
            base64Image1!!,
            base64Image2!!,
            base64Image3!!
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
                            ///val ticketID = ticketObject.get("TicketID").asString
                            val Message = ticketObject.get("Message").asString
                            println("Message: $Message")
                            dialog()

                            // Move to TicketImageActivity with the TicketID
                            /*val intent = Intent(this@TicketGenrationActivity, TicketImageActivity::class.java)
                            intent.putExtra("ticketId", ticketID)
                            startActivity(intent)
                            finish()*/
                        } else {
                            binding.progressBarAr.visibility = View.GONE
                            CustomToast.showToast(this@TicketGenrationActivity, "No TicketID Found")
                        }
                    } ?: run {
                        binding.progressBarAr.visibility = View.GONE
                        CustomToast.showToast(this@TicketGenrationActivity, "Empty Response")
                    }
                } else {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@TicketGenrationActivity, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                binding.progressBarAr.visibility = View.GONE
                CustomToast.showToast(this@TicketGenrationActivity, "Failure")
            }
        })
    }
    private fun openCamera() {

        // Launch the camera app to take a picture
        takePicturePreview.launch(null)
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == cameraPermissionCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                CustomToast.showToast(this, "Camera permission is required to capture images.")
            }
        }
    }

    private fun validateForm(): Boolean {
        // Ensure all required fields are filled and images are captured
        return (binding.remarks.text.isNotEmpty() &&
                base64Image1 != null &&
                base64Image2 != null &&
                base64Image3 != null &&
                priority.isNotEmpty() &&
                binding.clientName.text.isNotEmpty() &&
                binding.clientMobileNo.text.isNotEmpty() &&
                binding.clientEmail.text.isNotEmpty())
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
            startActivity(Intent(this@TicketGenrationActivity, MainActivity::class.java))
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