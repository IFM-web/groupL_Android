package com.ifm360.grouplapp.ifm.scheduleWork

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
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.ifm.visits.ChekListFmListAdapter
import com.ifm360.grouplapp.ifm.visits.CheckListFm
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityCheckListSwTaskBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class CheckListSwTask : AppCompatActivity() {
    private lateinit var binding: ActivityCheckListSwTaskBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var chekListFmListAdapter: ChekListFmListAdapter
    private var clientCode = ""
    private var checkListId = ""
    private var headerAutoId = ""
    private val checkListItems = mutableListOf<CheckListFm>()
    private var asmtId = ""
    private var companyCode = ""
    private var locationID = ""
    private var scheduleDate = ""
    private var checkedAutoIDs = mutableListOf<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_check_list_sw_task)

        binding = ActivityCheckListSwTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        clientCode = intent.getStringExtra("clientCode").toString()
        checkListId = intent.getStringExtra("checkListId").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        scheduleDate = intent.getStringExtra("scheduleDate").toString()


        getSwCheckList(clientCode,checkListId)

        binding.btnContinue.setOnClickListener {

            val updatedCheckList = chekListFmListAdapter.getUpdatedCheckList()
            println("get CheckList $updatedCheckList")
            // Check for null or empty remarks
            val invalidItems = updatedCheckList.filter { it.remarks.isNullOrEmpty() }
            if (invalidItems.isNotEmpty()) {
                println("Some items have null or empty remarks: $invalidItems")
                // Handle the case where invalid items are found, e.g., show a message to the user
                CustomToast.showToast(this@CheckListSwTask, "Please Fill All the details in CheckList.")
                return@setOnClickListener
            }


            val checkListJson = convertToCheckListJson(
                updatedCheckList,
                clientCode,
                checkListId,
                "",
                UserObject.userId,
                UserObject.userNames,
                asmtId,
                locationID,
                companyCode,
                scheduleDate

            )
            val gson = Gson()
            val jsonArray = gson.toJson(checkListJson)
            insertSwCkList(jsonArray)
            println(jsonArray)

        }
        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@CheckListSwTask, ScheduleTaskScreen::class.java))
            finish()
        }
    }



    private fun getSwCheckList(clientCode:String,checkListId:String) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getSwCheckList("sams", clientCode, checkListId)
            .enqueue(object : Callback<List<CheckListFm>> {
                override fun onResponse(call: Call<List<CheckListFm>>, response: Response<List<CheckListFm>>) {
                    if (response.isSuccessful) {
                        val checkListResponseItem = response.body()
                        if (checkListResponseItem != null) {
                            binding.progressBar.visibility = View.GONE
                            binding.questionRcv.visibility = View.VISIBLE

                            checkListItems.clear()
                            // Initialize isChecked property to false
                           // checkListResponseItem.forEach { it.isChecked = false }
                            checkListItems.addAll(checkListResponseItem)

                            chekListFmListAdapter = ChekListFmListAdapter(
                                this@CheckListSwTask,
                                checkListResponseItem,
                                /*onSwitchToggle = { item, boolean ,remarks->
                                    // Handle the switch toggle and send remarks to the server
                                    item.remarks = remarks
                                    sendRemarksToServer(item)
                                    checkContinueButtonState()
                                }*/
                                onAddPhotoClick = { item ->
                                    // Handle the add photo button click
                                    headerAutoId = item.AutoID
                                    dispatchTakePictureIntent()
                                }, onViewPhotoClick = {  item ->
                                    addViewphotoActivity(item)
                                }
                            )
                            binding.questionRcv.layoutManager = LinearLayoutManager(this@CheckListSwTask)
                            binding.questionRcv.adapter = chekListFmListAdapter
                        }
                    } else {
                        Log.e("API Error", "Failed to fetch site list: ${response.code()}")
                        binding.progressBar.visibility = View.GONE
                        binding.questionRcv.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<List<CheckListFm>>, t: Throwable) {
                    Log.e("API Error", "Failed to fetch site list", t)
                    binding.progressBar.visibility = View.GONE
                    binding.questionRcv.visibility = View.VISIBLE
                }
            })
    }

    fun getUpdatedCheckList(): List<CheckListFm> {
        return checkListItems
    }

    fun convertToCheckListJson(
        checkList: List<CheckListFm>,
        clientCode: String,
        checkListId: String,
        remarks:String,
        empID:String,
        empName:String,
        asmtID:String,
        locationAutoID:String,
        companyCode:String,
        scheduleDate:String

    ): List<SworkListJson> {
        return checkList.map { item ->
            SworkListJson(
                clientCode = clientCode,
                checklistHeaderAutoID =  checkListId,
                checklistID = item.AutoID,
                remarks = item.remarks,
                empID = empID,
                empName =empName,
                asmtID =asmtID,
                locationAutoID = locationAutoID,
                companyCode = companyCode,
                scheduleDate = scheduleDate
            )
        }
    }

    private fun addViewphotoActivity(item: CheckListFm){
        val intent = Intent(this@CheckListSwTask, SwCkPhotView::class.java)
        intent.putExtra("checkListId",checkListId)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("autoID",item.AutoID)
        intent.putExtra("asmtID",asmtId)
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

    private fun insertSwCkList(jsonArray: String){
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertSwCkl(
            "sams",
            jsonArray
           /* clientCode,
            checkListId,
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
                        println("suceess")
                        binding.progressBar.visibility = View.GONE
                        val intent = Intent(this@CheckListSwTask, SubmitSwDetails::class.java)
                        intent.putExtra("clientCode",clientCode)
                        intent.putExtra("checkListId",checkListId)
                        intent.putExtra("locationId",locationID)
                        intent.putExtra("companyCode",companyCode)
                        intent.putExtra("asmtID",asmtId)

                        startActivity(intent)



                    } else {
                        binding.progressBar.visibility = View.GONE
                        CustomToast.showToast(this@CheckListSwTask, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(this@CheckListSwTask, "Failure")

                }
            })


    }

    private fun addPhotoCk(imageString:String){
        retrofitInstance.insertSwClImage(
            "sams",
            clientCode,
            checkListId,
            headerAutoId,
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
                        CustomToast.showToast(this@CheckListSwTask, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(this@CheckListSwTask, "Failure")

                }
            })


    }

    companion object {
        const val REQUEST_IMAGE_CAPTURE = 1
        const val REQUEST_CAMERA_PERMISSION = 2
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@CheckListSwTask, ScheduleTaskScreen::class.java))
        finish()
    }
}