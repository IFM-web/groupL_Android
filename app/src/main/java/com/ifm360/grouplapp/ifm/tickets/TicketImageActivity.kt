package com.ifm360.grouplapp.ifm.tickets

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityTicketImageBinding
import com.ifm360.grouplapp.common.CustomToast
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class TicketImageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTicketImageBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var imageAdapter: TicketsImageAdapter
    private val images = mutableListOf<ImageData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTicketImageBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        val ticketId = intent.getStringExtra("ticketId").toString()

        // Initialize the adapter with an empty list
        imageAdapter = TicketsImageAdapter(images)
        binding.viewPhotoRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.viewPhotoRecyclerView.adapter = imageAdapter

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@TicketImageActivity,TicketGenrationActivity::class.java))
            finish()
        }

        binding.uploadImages.setOnClickListener {
            dispatchTakePictureIntent()
        }

        binding.submit.setOnClickListener {
            sendImagesToServer(ticketId)
        }
    }

    private fun dispatchTakePictureIntent() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA_PERMISSION)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap
            val baos = ByteArrayOutputStream()
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
            val imageBytes = baos.toByteArray()
            val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)

            val image = ImageData(base64String)
            images.add(image)
            imageAdapter.notifyItemInserted(images.size - 1)
        }
    }

    private fun sendImagesToServer(ticketId: String) {
        val jsonArray = JSONArray()
        images.forEach { image ->
            val jsonObject = JSONObject().apply {
                put("TicketID", ticketId)
                put("TicketImageBase64", image.base64String)
            }
            jsonArray.put(jsonObject)
        }


        if(jsonArray.length() == 0){
            CustomToast.showToast(this@TicketImageActivity,"Please Upload Image")
        } else{
            val jsonString = jsonArray.toString()
            println("jsonData $jsonString")
            addTicketPhoto(jsonString)
        }

    }

    private fun addTicketPhoto(jsonData: String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertTicketImage("sams", jsonData).enqueue(object : Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    println("success")
                    dialog()

                } else {
                    CustomToast.showToast(this@TicketImageActivity, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@TicketImageActivity, "Failure")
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
            startActivity(Intent(this@TicketImageActivity, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    companion object {
        const val REQUEST_IMAGE_CAPTURE = 1
        const val REQUEST_CAMERA_PERMISSION = 2
    }
}



