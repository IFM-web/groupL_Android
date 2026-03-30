package com.ifm360.grouplapp.menu.maintenance.softService

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityBranchAndOfficeBinding
import com.ifm360.grouplapp.databinding.ActivityServerElectricalRoomBinding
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ServerElectricalRoom : AppCompatActivity() {
    private lateinit var binding: ActivityServerElectricalRoomBinding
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
    var imageBase64 = ""
    var newCheckList: ArrayList<RnMData> = ArrayList<RnMData>()
    private lateinit var photoUri: Uri
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityServerElectricalRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        clientCode = intent.getStringExtra("clientCode").toString()
        assmtId = intent.getStringExtra("asmtID").toString()
        locationId = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        designation = intent.getStringExtra("designation").toString()

        binding.imgBack.setOnClickListener{
            val intent = Intent(this@ServerElectricalRoom, MainRepairListActivity::class.java)
            intent.putExtra("clientCode",clientCode)
            intent.putExtra("asmtID",assmtId)
            intent.putExtra("locationId",locationId)
            intent.putExtra("companyCode",companyCode)
            intent.putExtra("designation",designation)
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

        //add photo and view photo
        binding.addPhoto.setOnClickListener {
            imageBase64 = ""
            dispatchTakePictureIntent()
        }


        // submit data
        binding.submitBt.setOnClickListener {
            if (radioOne == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()

            } else if (radioTwo == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioThree == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioFour == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioFive == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioSix == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (imageBase64 == "") {
                Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()

            }else if(assmtId == "" && clientCode ==""){
                CustomToast.showToast(this@ServerElectricalRoom, "Client Code is Missing")
                val intent = Intent(this@ServerElectricalRoom, MaintenanceActivity::class.java)
                startActivity(intent)
                finish()


            }
            else {
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "62",
                        "Doors and handles are cleaned",
                        radioOne,
                        binding.commentOne.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "63",
                        "Electrical equipments/panels/UPS/Servo etc. are cleaned",
                        radioTwo,
                        binding.commentTwo.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "64",
                        "Light fittings/switch board are cleaned",
                        radioThree,
                        binding.commentThree.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "65",
                        "Ac indoor units are cleaned",
                        radioFour,
                        binding.commentFour.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "66",
                        "Fire extinguishers are cleaned",
                        radioFive,
                        binding.commentFive.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "67",
                        "Rubber mat is available and cleaned",
                        radioSix,
                        binding.commentSix.text.toString(),
                        ""
                    )
                )
                newCheckList.add(
                    RnMData(
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "68",
                        "Checklist Image",
                        "",
                        "",
                        imageBase64
                    )
                )


                val jsonArray = JSONArray()
                if (newCheckList.size > 0) {
                    for (i in newCheckList.indices) {
                        val newCheckListModel = newCheckList[i]
                        val `object` = JSONObject()
                        try {
                            `object`.put(
                                "CompanyCode", companyCode
                            )
                            `object`.put("ClientCode", clientCode)
                            `object`.put("asmtID", assmtId)
                            `object`.put("LocationAutoID", locationId)
                            `object`.put(
                                "empID", UserObject.userId
                            )
                            `object`.put(
                                "empName", UserObject.userNames
                            )
                            `object`.put(
                                "Designation", designation
                            )
                            `object`.put(
                                "ChecklistType", "Soft Services"
                            )
                            `object`.put("ChecklistHeader", "Server/Electrical room")
                            `object`.put("ChecklistID", newCheckListModel.ChecklistID)
                            `object`.put("ChecklistName", newCheckListModel.ChecklistName)
                            `object`.put("Status", newCheckListModel.Status)
                            `object`.put("Remarks", newCheckListModel.Remarks)
                            `object`.put("PhotoBase64", newCheckListModel.PhotoBase64)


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
                    Toast.makeText(this@ServerElectricalRoom, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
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
                    CustomToast.showToast(this@ServerElectricalRoom, "Checklist Submitted Successfully !!")

                    val intent = Intent(this@ServerElectricalRoom, MainRepairListActivity::class.java)
                    intent.putExtra("clientCode",clientCode)
                    intent.putExtra("asmtID",assmtId)
                    intent.putExtra("locationId",locationId)
                    intent.putExtra("companyCode",companyCode)
                    intent.putExtra("designation",designation)
                    startActivity(intent)
                    finish()
                    println("success")

                } else {
                    CustomToast.showToast(this@ServerElectricalRoom, "Response Unsuccessful")
                    binding.progressBar.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@ServerElectricalRoom, "Failure")
                binding.progressBar.visibility = View.GONE
            }
        })
    }

    private fun dispatchTakePictureIntent() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CheckListSwTask.REQUEST_CAMERA_PERMISSION
            )
            return
        }

        val photoFile = createImageFile()

        photoUri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            photoFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }

        startActivityForResult(intent, CheckListSwTask.REQUEST_IMAGE_CAPTURE)
    }
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("IMG_$timeStamp", ".jpg", storageDir)
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CheckListSwTask.REQUEST_CAMERA_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CheckListSwTask.REQUEST_IMAGE_CAPTURE &&
            resultCode == Activity.RESULT_OK) {

            val bitmap = BitmapFactory.decodeStream(
                contentResolver.openInputStream(photoUri)
            )

            binding.viewPhoto.visibility = View.VISIBLE
            binding.viewPhoto.setImageBitmap(bitmap)

            // Convert to Base64 (HIGH QUALITY)
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            imageBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@ServerElectricalRoom, MainRepairListActivity::class.java)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("asmtID",assmtId)
        intent.putExtra("locationId",locationId)
        intent.putExtra("companyCode",companyCode)
        intent.putExtra("designation",designation)
        startActivity(intent)
        finish()

    }




}