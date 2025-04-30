package com.ifm360.grouplapp.menu.maintenance.rapairNMaint

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityPantryAreaNmBinding
import com.ifm360.grouplapp.databinding.ActivityServerElectRoomNmBinding
import com.ifm360.grouplapp.ifm.scheduleWork.CheckListSwTask
import com.ifm360.grouplapp.menu.maintenance.MainRepairListActivity
import com.ifm360.grouplapp.menu.maintenance.MaintenanceActivity
import com.ifm360.grouplapp.menu.maintenance.RnMData
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class ServerElectRoomNM : AppCompatActivity() {
    private lateinit var binding: ActivityServerElectRoomNmBinding
    private lateinit var retrofitInstance: ApiInterface
    private var clientCode = ""
    private var assmtId= ""
    private var companyCode = ""
    private var locationId = ""
    private var designation = ""
    var radioOne = ""
    var radioTwo = ""
    var radioThree = ""
    var radioFour = ""
    var radioFive = ""
    var radioSix = ""
    var radioSeven = ""
    var imageBase64 = ""
    var newCheckList: ArrayList<RnMData> = ArrayList<RnMData>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_server_elect_room_nm)
        binding = ActivityServerElectRoomNmBinding.inflate(layoutInflater)
        setContentView(binding.root)
        retrofitInstance = RetrofitInstance.apiInstance
        clientCode = intent.getStringExtra("clientCode").toString()
        assmtId = intent.getStringExtra("asmtID").toString()
        locationId = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        designation = intent.getStringExtra("designation").toString()

        binding.imgBack.setOnClickListener {
            val intent = Intent(this@ServerElectRoomNM, MainRepairListActivity::class.java)
            intent.putExtra("clientCode",clientCode)
            intent.putExtra("asmtID",assmtId)
            intent.putExtra("locationId",locationId)
            intent.putExtra("companyCode",companyCode)
            intent.putExtra("designation",designation)
            intent.putExtra("type","Maintenance")
            startActivity(intent)
            finish()
        }

        binding.radioGpOne.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioOne = radioButton.text.toString()

        }
        binding.radioGpTwo.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioTwo = radioButton.text.toString()

        }
        binding.radioGpThree.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioThree = radioButton.text.toString()

        }
        binding.radioGpFour.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioFour = radioButton.text.toString()

        }
        binding.radioGpFive.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioFive = radioButton.text.toString()

        }
        binding.radioGpSix.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioSix = radioButton.text.toString()

        }
        binding.radioGpSeven.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioSeven = radioButton.text.toString()

        }


        //add photo and view photo
        binding.addPhoto.setOnClickListener {
            imageBase64 = ""
            dispatchTakePictureIntent()
        }

        binding.submitBt.setOnClickListener {
            if (radioOne == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioTwo == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioThree == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioFour == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioFive == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioSix == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (radioSeven == "") {
                Toast.makeText(this@ServerElectRoomNM, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            }
            else if(imageBase64 == ""){
                Toast.makeText(this@ServerElectRoomNM, "Please Add image", Toast.LENGTH_SHORT).show()

            }else if(assmtId == "" && clientCode ==""){
                CustomToast.showToast(this@ServerElectRoomNM, "Client Code is Missing")
                val intent = Intent(this@ServerElectRoomNM, MaintenanceActivity::class.java)
                startActivity(intent)
                finish()


            }
            else {
                newCheckList.add(RnMData("","","","","","", "", "", "", "63","Door locks are working properly",radioOne,binding.commentOne.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "64","Both AC with timer are working",radioTwo,binding.commentTwo.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "65","Cables are properly dressed and tagged",radioThree,binding.commentThree.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "66","Servo stabliser and UPS is working",radioFour,binding.commentFour.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "67","Any issue with electrical equipment/lights/power points/LAN ports etc.",radioFive,binding.commentFive.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "68","Fire extinguishers are available and placed properly.",radioSix,binding.commentSix.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "69","Any issue with wall paint/seepage etc.",radioSeven,binding.commentSeven.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "70","Checklist Image","","",imageBase64))




                val jsonArray = JSONArray()
                if (newCheckList.size > 0) {
                    for (i in newCheckList.indices) {
                        val newCheckListModel = newCheckList[i]
                        val `object` = JSONObject()
                        try {
                            `object`.put(
                                "CompanyCode",companyCode
                            )
                            `object`.put("ClientCode",clientCode)
                            `object`.put("asmtID", assmtId)
                            `object`.put("LocationAutoID", locationId)
                            `object`.put(
                                "empID", UserObject.userId
                            )
                            `object`.put(
                                "empName", UserObject.userNames
                            )
                            `object`.put(
                                "Designation",designation
                            )
                            `object`.put(
                                "ChecklistType","Repair & Maintenance Activities"
                            )
                            `object`.put("ChecklistHeader", "Server/Electrical room")
                            `object`.put("ChecklistID",newCheckListModel.ChecklistID)
                            `object`.put("ChecklistName",newCheckListModel.ChecklistName)
                            `object`.put("Status",newCheckListModel.Status)
                            `object`.put("Remarks",newCheckListModel.Remarks)
                            `object`.put("PhotoBase64",newCheckListModel.PhotoBase64)



                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        jsonArray.put(`object`)
                    }
                    try {
                        val jsonObject = JSONObject()
                        //   jsonObject.put("CheckList", jsonArray)
                        println("checkList New ${jsonArray}")
                        sendRnMCheckList(jsonArray.toString())
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                } else {
                    Toast.makeText(this@ServerElectRoomNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
    private fun sendRnMCheckList(json: String?) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertRnMChecklistJson("sams", json!!).enqueue(object :
            Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    println("success")
                    CustomToast.showToast(this@ServerElectRoomNM, "Checklist Submitted Successfully !!")

                    val intent = Intent(this@ServerElectRoomNM, MainRepairListActivity::class.java)
                    intent.putExtra("type","Maintenance")
                    intent.putExtra("clientCode",clientCode)
                    intent.putExtra("asmtID",assmtId)
                    intent.putExtra("locationId",locationId)
                    intent.putExtra("companyCode",companyCode)
                    intent.putExtra("designation",designation)
                    startActivity(intent)
                    finish()

                } else {
                    CustomToast.showToast(this@ServerElectRoomNM, "Response Unsuccessful")
                    binding.progressBar.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@ServerElectRoomNM, "Failure")
                binding.progressBar.visibility = View.GONE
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
            binding.viewPhoto.visibility = View.VISIBLE

            imageBitmap?.let {
                binding.viewPhoto.setImageBitmap(it)
            }


            val baos = ByteArrayOutputStream()
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
            val imageBytes = baos.toByteArray()
            val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)
            println("base64 $base64String")
            imageBase64 = base64String
        }
    }
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@ServerElectRoomNM, MainRepairListActivity::class.java)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("asmtID",assmtId)
        intent.putExtra("locationId",locationId)
        intent.putExtra("companyCode",companyCode)
        intent.putExtra("designation",designation)
        intent.putExtra("type","Maintenance")
        startActivity(intent)
        finish()

    }
}