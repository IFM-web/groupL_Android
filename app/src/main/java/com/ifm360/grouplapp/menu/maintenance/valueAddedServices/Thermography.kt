package com.ifm360.grouplapp.menu.maintenance.valueAddedServices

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
import com.ifm360.grouplapp.databinding.ActivityAtmLobbyBinding
import com.ifm360.grouplapp.databinding.ActivityThermographyBinding
import com.ifm360.grouplapp.databinding.ActivityValueAddedServicesListBinding
import com.ifm360.grouplapp.ifm.scheduleWork.CheckListSwTask
import com.ifm360.grouplapp.menu.maintenance.MainRepairListActivity
import com.ifm360.grouplapp.menu.maintenance.MaintenanceActivity
import com.ifm360.grouplapp.menu.maintenance.RnMData
import com.ifm360.grouplapp.menu.maintenance.ValueAddedServicesList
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

class Thermography : AppCompatActivity() {
    private lateinit var binding: ActivityThermographyBinding
    private lateinit var retrofitInstance: ApiInterface
    private var clientCode = ""
    private var assmtId= ""
    private var companyCode = ""
    private var locationId = ""
    private var designation = ""
    private val imageBase64List = MutableList<String?>(13) { null }
    private var currentPhotoIndex = -1
    var newCheckList: ArrayList<RnMData> = ArrayList<RnMData>()
    private lateinit var photoUri: Uri
    private lateinit var currentPhotoPath: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_thermography)
        binding = ActivityThermographyBinding.inflate(layoutInflater)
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
            val intent = Intent(this@Thermography, ValueAddedServicesList::class.java)
            intent.putExtra("clientCode",clientCode)
            intent.putExtra("asmtID",assmtId)
            intent.putExtra("locationId",locationId)
            intent.putExtra("companyCode",companyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()
        }

        //add photo and view photo
        binding.addPhotoOne.setOnClickListener { openCameraForIndex(0) }
        binding.addPhotoTwo.setOnClickListener { openCameraForIndex(1) }
        binding.addPhotoThree.setOnClickListener { openCameraForIndex(2) }
        binding.addPhotoFour.setOnClickListener { openCameraForIndex(3) }
        binding.addPhotoFive.setOnClickListener { openCameraForIndex(4) }
        binding.addPhotoSix.setOnClickListener { openCameraForIndex(5) }
        binding.addPhotoSeven.setOnClickListener { openCameraForIndex(6) }
        binding.addPhotoEight.setOnClickListener { openCameraForIndex(7) }
        binding.addPhotoNine.setOnClickListener { openCameraForIndex(8) }
        binding.addPhotoTen.setOnClickListener { openCameraForIndex(9) }
        binding.addPhotoEleven.setOnClickListener { openCameraForIndex(10) }
        binding.addPhotoTweleve.setOnClickListener { openCameraForIndex(11) }
        binding.addPhotoThirteen.setOnClickListener { openCameraForIndex(12) }

        // submit data
        binding.submitBt.setOnClickListener {
            if (binding.valueOne.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueTwo.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueThree.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueFour.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueFive.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueSix.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if  (binding.valueSeven.text.toString() == "") {
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if(binding.valueEight.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueNine.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTen.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueEleven.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTweleve.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirteen.text.toString() == ""){
                Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }

            else if(assmtId == "" && clientCode ==""){
                CustomToast.showToast(this@Thermography, "Client Code is Missing")
                val intent = Intent(this@Thermography, MaintenanceActivity::class.java)
                startActivity(intent)
                finish()


            }
            else {
                newCheckList.add(RnMData("","","","","","", "", "", "", "1","Neutral Link",binding.valueOne.text.toString(),binding.commentOne.text.toString(),imageBase64List[0] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "2","63A Main TPN Output",binding.valueTwo.text.toString(),binding.commentTwo.text.toString(),imageBase64List[1] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "3","63A Main TPN Input",binding.valueThree.text.toString(),binding.commentThree.text.toString(),imageBase64List[2] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "4","Main Outgoing Busbar Neutral",binding.valueFour.text.toString(),binding.commentFour.text.toString(),imageBase64List[3] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "5","Main Outgoing Busbar &CT Phase B",binding.valueFive.text.toString(),binding.commentFive.text.toString(),imageBase64List[4] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "6","Main Outgoing Busbar &CT Phase Y",binding.valueSix.text.toString(),binding.commentSix.text.toString(),imageBase64List[5] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "7","Main Outgoing Busbar &CT Phase R",binding.valueSeven.text.toString(),binding.commentSeven.text.toString(),imageBase64List[6] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "8","LT Panel Main MCCB Output Phase-B",binding.valueEight.text.toString(),binding.commentEight.text.toString(),imageBase64List[7] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "9","LT Panel Main MCCB Output Phase Y",binding.valueNine.text.toString(),binding.commentNine.text.toString(),imageBase64List[8] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "10","LT Panel Main MCCB Output Phase R",binding.valueTen.text.toString(),binding.commentTen.text.toString(),imageBase64List[9] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "11","LT Panel Main MCCB Input Phase B",binding.valueEleven.text.toString(),binding.commentEleven.text.toString(),imageBase64List[10] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "12","LT Panel Main MCCB Input Phase Y",binding.valueTweleve.text.toString(),binding.commentTwelve.text.toString(),imageBase64List[11] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "13","LT Panel Main MCCB Input Phase R",binding.valueThirteen.text.toString(),binding.commentThirteen.text.toString(),imageBase64List[12] ?: ""))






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
                                "ChecklistType","Value Added Service"
                            )
                            `object`.put("ChecklistHeader", "Thermography")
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
                    Toast.makeText(this@Thermography, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun openCameraForIndex(index: Int) {
        currentPhotoIndex = index
        dispatchTakePictureIntent()
    }
    private fun dispatchTakePictureIntent() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            val photoFile = createImageFile()
            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                photoFile
            )

            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            startActivityForResult(takePictureIntent, CheckListSwTask.REQUEST_IMAGE_CAPTURE)

        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CheckListSwTask.REQUEST_CAMERA_PERMISSION
            )
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("IMG_$timeStamp", ".jpg", storageDir).apply {
            currentPhotoPath = absolutePath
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
        if (requestCode == CheckListSwTask.REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK && currentPhotoIndex != -1) {
          ///  val imageBitmap = data?.extras?.get("data") as Bitmap
            val imageBitmap = BitmapFactory.decodeFile(currentPhotoPath)

            // Set bitmap to correct ImageView
            when (currentPhotoIndex) {
                0 -> binding.viewPhotoOne.setImageBitmap(imageBitmap).also { binding.viewPhotoOne.visibility = View.VISIBLE }
                1 -> binding.viewPhotoTwo.setImageBitmap(imageBitmap).also { binding.viewPhotoTwo.visibility = View.VISIBLE }
                2 -> binding.viewPhotoThree.setImageBitmap(imageBitmap).also { binding.viewPhotoThree.visibility = View.VISIBLE }
                3 -> binding.viewPhotoFour.setImageBitmap(imageBitmap).also { binding.viewPhotoFour.visibility = View.VISIBLE }
                4 -> binding.viewPhotoFive.setImageBitmap(imageBitmap).also { binding.viewPhotoFive.visibility = View.VISIBLE }
                5 -> binding.viewPhotoSix.setImageBitmap(imageBitmap).also { binding.viewPhotoSix.visibility = View.VISIBLE }
                6 -> binding.viewPhotoSeven.setImageBitmap(imageBitmap).also { binding.viewPhotoSeven.visibility = View.VISIBLE }
                7 -> binding.viewPhotoEight.setImageBitmap(imageBitmap).also { binding.viewPhotoEight.visibility = View.VISIBLE }
                8 -> binding.viewPhotoNine.setImageBitmap(imageBitmap).also { binding.viewPhotoNine.visibility = View.VISIBLE }
                9 -> binding.viewPhotoTen.setImageBitmap(imageBitmap).also { binding.viewPhotoTen.visibility = View.VISIBLE }
                10 -> binding.viewPhotoEleven.setImageBitmap(imageBitmap).also { binding.viewPhotoEleven.visibility = View.VISIBLE }
                11 -> binding.viewPhotoTweleve.setImageBitmap(imageBitmap).also { binding.viewPhotoTweleve.visibility = View.VISIBLE }
                12 -> binding.viewPhotoThirteen.setImageBitmap(imageBitmap).also { binding.viewPhotoThirteen.visibility = View.VISIBLE }


            }

            // Convert and store Base64
            /*val baos = ByteArrayOutputStream()
            imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
            val imageBytes = baos.toByteArray()
            val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)

            imageBase64List[currentPhotoIndex] = base64String
            println("Captured image #$currentPhotoIndex as base64: $base64String")*/

            imageBase64List[currentPhotoIndex] = convertBitmapToBase64(imageBitmap)

            currentPhotoIndex = -1
        }
    }
    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 1024, 1024, true)

        val baos = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val imageBytes = baos.toByteArray()

        return Base64.encodeToString(imageBytes, Base64.NO_WRAP)
    }

    private fun sendRnMCheckList(json: String?) {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.insertRnMChecklistJson("sams", json!!).enqueue(object :
            Callback<JsonElement?> {
            override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                if (response.isSuccessful) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@Thermography, "Checklist Submitted Successfully !!",Toast.LENGTH_SHORT).show()

                    val intent = Intent(this@Thermography, ValueAddedServicesList::class.java)
                    intent.putExtra("clientCode",clientCode)
                    intent.putExtra("asmtID",assmtId)
                    intent.putExtra("locationId",locationId)
                    intent.putExtra("companyCode",companyCode)
                    intent.putExtra("designation",designation)
                    startActivity(intent)
                    finish()

                } else {
                    CustomToast.showToast(this@Thermography, "Response Unsuccessful")
                    binding.progressBar.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@Thermography, "Failure")
                binding.progressBar.visibility = View.GONE
            }
        })
    }


    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@Thermography, ValueAddedServicesList::class.java)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("asmtID",assmtId)
        intent.putExtra("locationId",locationId)
        intent.putExtra("companyCode",companyCode)
        intent.putExtra("designation",designation)
        startActivity(intent)
        finish()

    }
}