package com.ifm360.grouplapp.menu.maintenance.rapairNMaint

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
import com.ifm360.grouplapp.databinding.ActivityBranchLobbyNmBinding
import com.ifm360.grouplapp.databinding.ActivityMaleFemWashNmBinding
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

class MaleFemWashNM : AppCompatActivity() {
    private lateinit var binding: ActivityMaleFemWashNmBinding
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
    var radioEight = ""
    var radioNine = ""
    var radioTen = ""
    var radioEleven = ""
    var imageBase64 = ""
    var newCheckList: ArrayList<RnMData> = ArrayList<RnMData>()
    private lateinit var photoUri: Uri
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMaleFemWashNmBinding.inflate(layoutInflater)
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

        binding.imgBack.setOnClickListener {
            val intent = Intent(this@MaleFemWashNM, MainRepairListActivity::class.java)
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
        binding.radioGpEight.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioEight = radioButton.text.toString()

        }
        binding.radioGpNine.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioNine = radioButton.text.toString()

        }
        binding.radioGpTen.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioTen = radioButton.text.toString()

        }
        binding.radioGpEleven.setOnCheckedChangeListener { _, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            radioEleven = radioButton.text.toString()

        }

        //add photo and view photo
        binding.addPhoto.setOnClickListener {
            imageBase64 = ""
            dispatchTakePictureIntent()
        }



        // submit data
        binding.submitBt.setOnClickListener {
            if (radioOne == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioTwo == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioThree == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioFour == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioFive == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if (radioSix == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            } else if  (radioSeven == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            }
            else if  (radioEight == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            }
            else if  (radioNine == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            }
            else if  (radioTen == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            }
            else if  (radioEleven == "") {
                Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
            }
            else if(imageBase64 == ""){
                Toast.makeText(this@MaleFemWashNM, "Please Add Image", Toast.LENGTH_SHORT).show()

            }
            else if(assmtId == "" && clientCode ==""){
                CustomToast.showToast(this@MaleFemWashNM, "Client Code is Missing")
                val intent = Intent(this@MaleFemWashNM, MaintenanceActivity::class.java)
                startActivity(intent)
                finish()


            }
            else {
                newCheckList.add(RnMData("","","","","","", "", "", "", "35","Washroom door air vent grill is available",radioOne,binding.commentOne.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "36","Locks/door closure are working and double locks are available",radioTwo,binding.commentTwo.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "37","All Taps/angle valve/Jet spray/health faucet/bottle trap are working",radioThree,binding.commentThree.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "38","All flushes are working",radioFour,binding.commentFour.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "39","Mirror available and fixed properly",radioFive,binding.commentFive.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "40","WC and urinal port has no leakage and no cracks",radioSix,binding.commentSix.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "41","Water pressure normal",radioSeven,binding.commentSeven.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "42","All drain are clear",radioEight,binding.commentEight.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "43","Lights/Exhaust fans/Hand dryer are working",radioNine,binding.commentNine.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "44","Floor tiles/wash basin slab/door frame are ok",radioTen,binding.commentTen.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "45","Any issue with wall paint/seepage etc.",radioEleven,binding.commentEleven.text.toString(),""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "46","Checklist Image","","",imageBase64))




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
                                "ChecklistType","Repair &Maintenance Activities"
                            )
                            `object`.put("ChecklistHeader", "Male/Female Washrooms")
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
                    Toast.makeText(this@MaleFemWashNM, "Please Fill All The Checklist", Toast.LENGTH_SHORT).show()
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
                    CustomToast.showToast(this@MaleFemWashNM, "Checklist Submitted Successfully !!")

                    val intent = Intent(this@MaleFemWashNM, MainRepairListActivity::class.java)
                    intent.putExtra("type","Maintenance")
                    intent.putExtra("clientCode",clientCode)
                    intent.putExtra("asmtID",assmtId)
                    intent.putExtra("locationId",locationId)
                    intent.putExtra("companyCode",companyCode)
                    intent.putExtra("designation",designation)
                    startActivity(intent)
                    finish()

                } else {
                    CustomToast.showToast(this@MaleFemWashNM, "Response Unsuccessful")
                    binding.progressBar.visibility = View.GONE

                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@MaleFemWashNM, "Failure")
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
        val intent = Intent(this@MaleFemWashNM, MainRepairListActivity::class.java)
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
