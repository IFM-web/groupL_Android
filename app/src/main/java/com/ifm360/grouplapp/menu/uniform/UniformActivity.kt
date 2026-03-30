package com.ifm360.grouplapp.menu.uniform

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityQuestionListBinding
import com.ifm360.grouplapp.databinding.ActivityUniformBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.ifm.scheduleWork.CheckListSwTask
import com.ifm360.grouplapp.ifm.visits.CheckListFm
import com.ifm360.grouplapp.ifm.visits.ChekListFmListAdapter
import com.ifm360.grouplapp.ifm.visits.ErrorResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class UniformActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUniformBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var uniformAdapter: UniformAdapter
    private val checkListItems = mutableListOf<UniformItems>()
    private val IMAGE_REQUEST_CODE = 101
    private var selectedItem: UniformItems? = null
    private var selectedPosition: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUniformBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        getUniformList()
        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@UniformActivity, MainActivity::class.java))
            finish()
        }
    }

    private fun getUniformList() {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getEmpUniformDetails("sams", UserObject.userId, UserObject.locationAutoId)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val checkListResponseItems = Gson().fromJson(jsonArray, Array<UniformItems>::class.java).toList()
                            checkListItems.clear()
                            checkListItems.addAll(checkListResponseItems)
                            uniformAdapter = UniformAdapter(this@UniformActivity,checkListItems) { item, position ->
                                selectedItem = item
                                selectedPosition = position
                                dispatchTakePictureIntent()
                            }
                            binding.questionRcv.layoutManager = LinearLayoutManager(this@UniformActivity)
                            binding.questionRcv.adapter = uniformAdapter
                        } else {
                            CustomToast.showToast(this@UniformActivity, "No List Available")
                        }
                    } else {
                        CustomToast.showToast(this@UniformActivity, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@UniformActivity, "Failure")
                }
            })
    }

    private fun dispatchTakePictureIntent() {
        // Implement the logic to dispatch the camera intent
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, CheckListSwTask.REQUEST_IMAGE_CAPTURE)

        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA),
                CheckListSwTask.REQUEST_CAMERA_PERMISSION
            )
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CheckListSwTask.REQUEST_CAMERA_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CheckListSwTask.REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap
            val baos = ByteArrayOutputStream()
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
            val imageBytes = baos.toByteArray()
            val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)
            println("base64 $base64String")
            addUniformItemPhoto(base64String)
        }
    }

    private fun addUniformItemPhoto(imageString:String){
        retrofitInstance.updateEmpUniformStatus(
            "sams",
            UserObject.locationAutoId,
            UserObject.userId,
            imageString,
            selectedItem!!.UniformItem,
            selectedItem!!.Quantity.toString()
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                      //  uniformAdapter.updatePhotoSubmissionStatus(selectedPosition)
                        getUniformList()
                        CustomToast.showToast(this@UniformActivity, "Photo submitted successfully")
                    } else {
                        CustomToast.showToast(this@UniformActivity, "Failed to submit photo")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(this@UniformActivity, "Failure")
                }
            })
    }
}