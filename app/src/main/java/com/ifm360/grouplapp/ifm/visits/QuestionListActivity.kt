package com.ifm360.grouplapp.ifm.visits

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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityQuestionListBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class QuestionListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuestionListBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var chekListFmListAdapter: ChekListFmListAdapter
    private var visitType = ""
    private var clientCode = ""
    private var autoID = ""
    private var checkListAutoId = ""
    private var asmtId = ""
    private val checkListItems = mutableListOf<CheckListFm>()
    private val checkedAutoIDs = mutableSetOf<String>()
    private var companyCode = ""
    private var locationID = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuestionListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        visitType = intent.getStringExtra("visitType").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        autoID = intent.getStringExtra("autoID").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        println("datas ${visitType} ${clientCode} ${autoID} ${asmtId} ${locationID} ${companyCode}")
        getCheckList()

        binding.btnContinue.setOnClickListener {

            val updatedCheckList = chekListFmListAdapter.getUpdatedCheckList()
            println("get CheckList $updatedCheckList")

            // Check for null or empty remarks
            val invalidItems = updatedCheckList.filter { it.remarks.isNullOrEmpty() }
            if (invalidItems.isNotEmpty()) {
                println("Some items have null or empty remarks: $invalidItems")
                // Handle the case where invalid items are found, e.g., show a message to the user
                CustomToast.showToast(this@QuestionListActivity, "Please Fill All the details in CheckList.")
                return@setOnClickListener
            }

            // Replace with your actual values
            val checkListJson = convertToCheckListJson(
                updatedCheckList,
                clientCode,
                UserObject.designation,
                visitType,
                "",
                "",
                UserObject.userId,
                UserObject.userNames,
                asmtId,
                locationID,
                companyCode
            )
            val gson = Gson()
            val jsonArray = gson.toJson(checkListJson)
            insertVisitCkList(jsonArray)
            println(jsonArray)

        }
        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@QuestionListActivity, MainActivity::class.java))
            finish()
        }
    }

    fun convertToCheckListJson(
        checkList: List<CheckListFm>,
        clientCode: String,
        designation:String,
        visitType:String,
        visitAutoID:String,
        remarks:String,
        empID:String,
        empName:String,
        asmtID:String,
        locationAutoID:String,
        companyCode:String

    ): List<CheckListVisitJson> {
        return checkList.map { item ->
            CheckListVisitJson(
                clientCode = clientCode,
                designation = designation,
                visitType = visitType,
                visitAutoID = item.AutoID,
                remarks = item.remarks,
                empID = empID,
                empName =empName,
                asmtID =asmtID,
                locationAutoID = locationAutoID,
                companyCode = companyCode
            )
        }
    }



    private fun getCheckList() {
        binding.progressBar.visibility = View.VISIBLE

        retrofitInstance.getVisitCheckListFm("sams", clientCode, UserObject.designation, visitType, asmtId)
            .enqueue(object : Callback<JsonElement> { // Use JsonElement to handle any JSON response
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    if (response.isSuccessful) {
                        val jsonResponse = response.body()

                        try {
                            val jsonArray = jsonResponse?.asJsonArray

                            if (jsonArray != null && jsonArray.size() > 0) {
                                if (jsonArray[0].asJsonObject.has("Message")) {
                                    // Handle error response
                                    val errorResponse = Gson().fromJson(jsonArray, Array<ErrorResponse>::class.java).first()
                                    Log.e("API Error", "Error message: ${errorResponse.Message}")
                                    CustomToast.showToast(this@QuestionListActivity,"No CheckList Available")
                                    binding.progressBar.visibility = View.GONE
                                    binding.questionRcv.visibility = View.GONE
                                    setResult(Activity.RESULT_OK)
                                    finish()
                                    // Optionally, display the error message to the user
                                } else {
                                    // Handle successful response
                                    val checkListResponseItems = Gson().fromJson(jsonArray, Array<CheckListFm>::class.java).toList()
                                    binding.progressBar.visibility = View.GONE
                                    binding.questionRcv.visibility = View.VISIBLE

                                    checkListItems.clear()
                                    checkListItems.addAll(checkListResponseItems)

                                    chekListFmListAdapter = ChekListFmListAdapter(
                                        this@QuestionListActivity,
                                        checkListItems,
                                        onAddPhotoClick = { item ->
                                            checkListAutoId = item.AutoID
                                            dispatchTakePictureIntent()
                                        },
                                        onViewPhotoClick = { item ->
                                            addViewphotoActivity(item)
                                        }
                                    )
                                    binding.questionRcv.layoutManager = LinearLayoutManager(this@QuestionListActivity)
                                    binding.questionRcv.adapter = chekListFmListAdapter
                                }
                            } else {
                                Log.e("API Error", "Received empty response")
                                binding.progressBar.visibility = View.GONE
                                binding.questionRcv.visibility = View.GONE
                            }
                        } catch (e: Exception) {
                            Log.e("API Error", "Parsing error", e)
                            binding.progressBar.visibility = View.GONE
                            binding.questionRcv.visibility = View.GONE
                        }
                    } else {
                        Log.e("API Error", "Failed to fetch site list: ${response.code()}")
                        binding.progressBar.visibility = View.GONE
                        binding.questionRcv.visibility = View.GONE
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Log.e("API Error", "Failed to fetch site list", t)
                    binding.progressBar.visibility = View.GONE
                    binding.questionRcv.visibility = View.GONE
                }
            })
    }

    private fun addViewphotoActivity(item: CheckListFm){
        val intent = Intent(this@QuestionListActivity, ViewPhotoCkFm::class.java)
        intent.putExtra("visitType",visitType)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("autoID",item.AutoID)
        intent.putExtra("asmtId",asmtId)
        intent.putExtra("locationId",locationID)
        intent.putExtra("companyCode",companyCode)
        startActivity(intent)
        println("view photoItem ${item.AutoID}")

    }

    private fun dispatchTakePictureIntent() {
        // Implement the logic to dispatch the camera intent
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE )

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
            println("base64 $base64String")

            addPhotoCk(base64String)
        }
    }

    private fun insertVisitCkList(jsonArray: String){
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertVisitCkl(
            "sams",
            jsonArray
            /*clientCode,
            UserObject.designation,
            visitType,
            autoID,
            remarks,
            UserObject.userId,
            UserObject.userNames,
            asmtId*/

        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        binding.progressBar.visibility = View.GONE
                        println("suceess")
                        val intent = Intent(this@QuestionListActivity, SubmitClientDetails::class.java)
                        ClientDetails.clientCode = clientCode
                        ClientDetails.visitType = visitType
                        ClientDetails.autoID = autoID
                        ClientDetails.asmtId = asmtId
                        ClientDetails.locationID = locationID
                        ClientDetails.companyCode = companyCode
                       /// intent.putExtra("visitType",visitType)
                       /// intent.putExtra("clientCode",clientCode)
                       /// intent.putExtra("autoID",autoID)
                       /// intent.putExtra("asmtID",asmtId)
                      ///  intent.putExtra("locationId",locationID)
                      ///  intent.putExtra("companyCode",companyCode)
                        startActivity(intent)
                        finish()


                    } else {
                        binding.progressBar.visibility = View.GONE
                        CustomToast.showToast(this@QuestionListActivity, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@QuestionListActivity, "Failure")

                }
            })


    }

    private fun addPhotoCk(imageString:String){
        retrofitInstance.insertVisitImage(
            "sams",
            clientCode,
            UserObject.designation,
            visitType,
            checkListAutoId,
            UserObject.userId,
            UserObject.userNames,
            imageString,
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



                    } else {
                        CustomToast.showToast(this@QuestionListActivity, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(this@QuestionListActivity, "Failure")
                }
            })
    }

    companion object {
        const val REQUEST_IMAGE_CAPTURE = 1
        const val REQUEST_CAMERA_PERMISSION = 2
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@QuestionListActivity, MainActivity::class.java))
        finish()
    }
}



