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
import com.ifm360.grouplapp.databinding.ActivityElectricalHealthBinding
import com.ifm360.grouplapp.databinding.ActivityThermographyBinding
import com.ifm360.grouplapp.ifm.scheduleWork.CheckListSwTask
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

class ElectricalHealth : AppCompatActivity() {
    private lateinit var binding: ActivityElectricalHealthBinding
    private lateinit var retrofitInstance: ApiInterface
    private var clientCode = ""
    private var assmtId= ""
    private var companyCode = ""
    private var locationId = ""
    private var designation = ""
    private val imageBase64List = MutableList<String?>(41) { null }
    private var currentPhotoIndex = -1
    var newCheckList: ArrayList<RnMData> = ArrayList<RnMData>()
    private lateinit var photoUri: Uri
    private lateinit var currentPhotoPath: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_electrical_health)
        binding = ActivityElectricalHealthBinding.inflate(layoutInflater)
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
            val intent = Intent(this@ElectricalHealth, ValueAddedServicesList::class.java)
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
        binding.addPhotoFourteen.setOnClickListener { openCameraForIndex(13) }
        binding.addPhotoFifteen.setOnClickListener { openCameraForIndex(14) }
        binding.addPhotoSixteen.setOnClickListener { openCameraForIndex(15) }
        binding.addPhotoSevenTeen.setOnClickListener { openCameraForIndex(16) }
        binding.addPhotoEighteen.setOnClickListener { openCameraForIndex(17) }
        binding.addPhotoNineTeen.setOnClickListener { openCameraForIndex(18) }
        binding.addPhotoTwenty.setOnClickListener { openCameraForIndex(19) }
        binding.addPhotoTwentyOne.setOnClickListener { openCameraForIndex(20) }
        binding.addPhotoTwentyTwo.setOnClickListener { openCameraForIndex(21) }
        binding.addPhotoTwentThree.setOnClickListener { openCameraForIndex(22) }
        binding.addPhotoTwentyFour.setOnClickListener { openCameraForIndex(23) }
        binding.addPhotoTwentyFive.setOnClickListener { openCameraForIndex(24) }
        binding.addPhotoTwentySix.setOnClickListener { openCameraForIndex(25) }
        binding.addPhotoTwentySeven.setOnClickListener { openCameraForIndex(26) }
        binding.addPhotoTwentyEight.setOnClickListener { openCameraForIndex(27) }
        binding.addPhotoTwentyNine.setOnClickListener { openCameraForIndex(28) }
        binding.addPhotoThirty.setOnClickListener { openCameraForIndex(29) }
        binding.addPhotoTThirtyOne.setOnClickListener { openCameraForIndex(30) }
        binding.addPhotoThirtyTwo.setOnClickListener { openCameraForIndex(31) }
        binding.addPhotoThirtyThree.setOnClickListener { openCameraForIndex(32) }
        binding.addPhotoThirtyFour.setOnClickListener { openCameraForIndex(33) }
        binding.addPhotoThirtyFive.setOnClickListener { openCameraForIndex(34) }
        binding.addPhotoThirtySix.setOnClickListener { openCameraForIndex(35) }
        binding.addPhotoThirtySeven.setOnClickListener { openCameraForIndex(36) }
        binding.addPhotoThirtyEight.setOnClickListener { openCameraForIndex(37) }
        binding.addPhotoThirtyNine.setOnClickListener { openCameraForIndex(38) }
        binding.addPhotoFourty.setOnClickListener { openCameraForIndex(39) }
        binding.addPhotoFourtyOne.setOnClickListener { openCameraForIndex(40) }


        // submit data
        binding.submitBt.setOnClickListener {
            if (binding.valueOne.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueTwo.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueThree.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueFour.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueFive.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if (binding.valueSix.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if  (binding.valueSeven.text.toString() == "") {
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
            } else if(binding.valueEight.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueNine.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueEleven.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTweleve.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirteen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueFourteen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueFifteen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueSixteen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueSevenTeen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueEighteen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueNineTeen.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwenty.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyOne.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyTwo.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyThree.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyFour.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyFive.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentySix.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentySeven.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyEight.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueTwentyNine.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirty.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtyTwo.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtyThree.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtyFive.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtySix.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtySeven.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtyEight.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueThirtyNine.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueFourty.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }
            else if(binding.valueFourtyOne.text.toString() == ""){
                Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()

            }


            else if(assmtId == "" && clientCode ==""){
                CustomToast.showToast(this@ElectricalHealth, "Client Code is Missing")
                val intent = Intent(this@ElectricalHealth, MaintenanceActivity::class.java)
                startActivity(intent)
                finish()


            }
            else {
                newCheckList.add(RnMData("","","","","","", "", "", "", "1","Red - Yellow (Voltage) - Main incoming voltage servo stabilizer",binding.valueOne.text.toString(),binding.commentOne.text.toString(),imageBase64List[0] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "2","Yellow - Blue (Voltage) - Main incoming voltage servo stabilizer",binding.valueTwo.text.toString(),binding.commentTwo.text.toString(),imageBase64List[1] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "3","Blue - Red (Voltage) - Main incoming voltage servo stabilizer",binding.valueThree.text.toString(),binding.commentThree.text.toString(),imageBase64List[2] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "4","Red - Neutral (Voltage) - Main incoming voltage servo stabilizer",binding.valueFour.text.toString(),binding.commentFour.text.toString(),imageBase64List[3] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "5","Yellow - Neutral (Voltage) - Main incoming voltage servo stabilizer",binding.valueFive.text.toString(),binding.commentFive.text.toString(),imageBase64List[4] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "6","Blue - Neutral (Voltage) - Main incoming voltage servo stabilizer",binding.valueSix.text.toString(),binding.commentSix.text.toString(),imageBase64List[5] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "7","Red - Earth (Voltage) - Main incoming voltage servo stabilizer",binding.valueSeven.text.toString(),binding.commentSeven.text.toString(),imageBase64List[6] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "8","Yellow - Earth (Voltage) - Main incoming voltage servo stabilizer",binding.valueEight.text.toString(),binding.commentEight.text.toString(),imageBase64List[7] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "9","Blue - Earth (Voltage) - Main incoming voltage servo stabilizer",binding.valueNine.text.toString(),binding.commentNine.text.toString(),imageBase64List[8] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "10","Neutral - Earth - Main incoming voltage servo stabilizer",binding.valueTen.text.toString(),binding.commentTen.text.toString(),imageBase64List[9] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "11","Red (Current) - Main incoming voltage servo stabilizer",binding.valueEleven.text.toString(),binding.commentEleven.text.toString(),imageBase64List[10] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "12","Yellow (Current) - Main incoming voltage servo stabilizer",binding.valueTweleve.text.toString(),binding.commentTwelve.text.toString(),imageBase64List[11] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "13","Blue (Current) - Main incoming voltage servo stabilizer",binding.valueThirteen.text.toString(),binding.commentThirteen.text.toString(),imageBase64List[12] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "14","Neutral (Current) - Main incoming voltage servo stabilizer",binding.valueFourteen.text.toString(),binding.commentFourteen.text.toString(),imageBase64List[13] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "15","Earth (Current) - Main incoming voltage servo stabilizer",binding.valueFifteen.text.toString(),binding.commentFifteen.text.toString(),imageBase64List[14] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "16","Phase - Neutral {Incoming (Single Phase)} (Voltage) - UPS Details",binding.valueSixteen.text.toString(),binding.commentSixteen.text.toString(),imageBase64List[15] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "17","Neutral - Earth {Incoming (Single Phase)} (Voltage) - UPS Details",binding.valueSevenTeen.text.toString(),binding.commentSevenTeen.text.toString(),imageBase64List[16] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "18","Phase - Neutral {Outgoing (Single Phase)} (Voltage) - UPS Details",binding.valueEighteen.text.toString(),binding.commentEighteen.text.toString(),imageBase64List[17] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "19","Neutral - Earth {Outgoing (Single Phase)} (Voltage) - UPS Details",binding.valueNineTeen.text.toString(),binding.commentNineTeen.text.toString(),imageBase64List[18] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "20","Phase {Incoming (Single Phase)} (Current) - UPS Details",binding.valueTwenty.text.toString(),binding.commentTwenty.text.toString(),imageBase64List[19] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "21","Neutral {Incoming (Single Phase)} (Current) - UPS Details",binding.valueTwentyOne.text.toString(),binding.commentTwentyOne.text.toString(),imageBase64List[20] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "22","Earth {Incoming (Single Phase)} (Current) - UPS Details",binding.valueTwentyTwo.text.toString(),binding.commentTwentyTwo.text.toString(),imageBase64List[21] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "23","Phase {Outgoing (Single Phase)} (Current) - UPS Details",binding.valueTwentyThree.text.toString(),binding.commentTwentThree.text.toString(),imageBase64List[22] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "24","Neutral {Outgoing (Single Phase)} (Current) - UPS Details",binding.valueTwentyFour.text.toString(),binding.commentTwentyFour.text.toString(),imageBase64List[23] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "25","Each Batteries - 12V, 42 AH Batteries (numeric) 20 Nos. for 7.5 KVA UPS ( Make - Numeric) 20 - numbers (single Phase UPS)",binding.valueTwentyFive.text.toString(),binding.commentTwentyFive.text.toString(),imageBase64List[24] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "26","Each Batteries AH (Current) - 12V, 42 AH Batteries (numeric) 20 Nos. for 7.5 KVA UPS ( Make - Numeric) 20 - numbers (single Phase UPS)",binding.valueTwentySix.text.toString(),binding.commentTwentySix.text.toString(),imageBase64List[25] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "27","Red - Yellow (Voltage) - L.T PANEL",binding.valueTwentySeven.text.toString(),binding.commentTwentySeven.text.toString(),imageBase64List[26] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "28","Yellow - Blue (Voltage) - L.T PANEL",binding.valueTwentyEight.text.toString(),binding.commentTwentyEight.text.toString(),imageBase64List[27] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "29","Blue - Red (Voltage) - L.T PANEL",binding.valueTwentyNine.text.toString(),binding.commentTwentyNine.text.toString(),imageBase64List[28] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "30","Red - Neutral (Voltage) - L.T PANEL",binding.valueThirty.text.toString(),binding.commentThirty.text.toString(),imageBase64List[29] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "31","Yellow - Neutral (Voltage) - L T PANEL",binding.valueThirtyOne.text.toString(),binding.commentThirtyOne.text.toString(),imageBase64List[30] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "32","Blue - Neutral (Voltage) - L T PANEL",binding.valueThirtyTwo.text.toString(),binding.commentThirtyTwo.text.toString(),imageBase64List[31] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "33","Red - Earth (Voltage) - L T PANEL",binding.valueThirtyThree.text.toString(),binding.commentThirtyThree.text.toString(),imageBase64List[32] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "34","Yellow - Earth (Voltage) - L T PANEL",binding.valueThirtyFour.text.toString(),binding.commentThirtyFour.text.toString(),imageBase64List[33] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "35","Blue - Earth (Voltage) - L T PANEL",binding.valueThirtyFive.text.toString(),binding.commentThirtyFive.text.toString(),imageBase64List[34] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "36","Neutral - Earth - L T PANEL",binding.valueThirtySix.text.toString(),binding.commentThirtySix.text.toString(),imageBase64List[35] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "37","Red (Current) - L T PANEL",binding.valueThirtySeven.text.toString(),binding.commentThirtySeven.text.toString(),imageBase64List[36] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "38","Yellow (Current) - L T PANEL",binding.valueThirtyEight.text.toString(),binding.commentThirtyEight.text.toString(),imageBase64List[37] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "39","Blue (Current) - L T PANEL",binding.valueThirtyNine.text.toString(),binding.commentThirtyNine.text.toString(),imageBase64List[38] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "40","Neutral (Current) - L T PANEL",binding.valueFourty.text.toString(),binding.commentFourty.text.toString(),imageBase64List[39] ?: ""))
                newCheckList.add(RnMData("","","","","","", "", "", "", "41","Earth (Current) - L T PANEL",binding.valueFourtyOne.text.toString(),binding.commentFourtyOne.text.toString(),imageBase64List[40] ?: ""))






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
                            `object`.put("ChecklistHeader", "Electrical Health Checkup Report")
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
                    Toast.makeText(this@ElectricalHealth, "Please Fill All The CheckList", Toast.LENGTH_SHORT).show()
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
                13 -> binding.viewPhotoFourteen.setImageBitmap(imageBitmap).also { binding.viewPhotoFourteen.visibility = View.VISIBLE }
                14 -> binding.viewPhotoFifteen.setImageBitmap(imageBitmap).also { binding.viewPhotoFifteen.visibility = View.VISIBLE }
                15 -> binding.viewPhotoSixteen.setImageBitmap(imageBitmap).also { binding.viewPhotoSixteen.visibility = View.VISIBLE }
                16 -> binding.viewPhotoSevenTeen.setImageBitmap(imageBitmap).also { binding.viewPhotoSevenTeen.visibility = View.VISIBLE }
                17 -> binding.viewPhotoEighteen.setImageBitmap(imageBitmap).also { binding.viewPhotoEighteen.visibility = View.VISIBLE }
                18 -> binding.viewPhotoNineTeen.setImageBitmap(imageBitmap).also { binding.viewPhotoNineTeen.visibility = View.VISIBLE }
                19 -> binding.viewPhotoTwenty.setImageBitmap(imageBitmap).also { binding.viewPhotoTwenty.visibility = View.VISIBLE }
                20 -> binding.viewPhotoTwentyOne.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyOne.visibility = View.VISIBLE }
                21 -> binding.viewPhotoTwentyTwo.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyTwo.visibility = View.VISIBLE }
                22 -> binding.viewPhotoTwentThree.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentThree.visibility = View.VISIBLE }
                23 -> binding.viewPhotoTwentyFour.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyFour.visibility = View.VISIBLE }
                24 -> binding.viewPhotoTwentyFive.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyFive.visibility = View.VISIBLE }
                25 -> binding.viewPhotoTwentySix.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentySix.visibility = View.VISIBLE }
                26 -> binding.viewPhotoTwentySeven.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentySeven.visibility = View.VISIBLE }
                27 -> binding.viewPhotoTwentyEight.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyEight.visibility = View.VISIBLE }
                28 -> binding.viewPhotoTwentyNine.setImageBitmap(imageBitmap).also { binding.viewPhotoTwentyNine.visibility = View.VISIBLE }
                29 -> binding.viewPhotoThirty.setImageBitmap(imageBitmap).also { binding.viewPhotoThirty.visibility = View.VISIBLE }
                30 -> binding.viewPhotoThirtyOne.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyOne.visibility = View.VISIBLE }
                31 -> binding.viewPhotoThirtyTwo.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyTwo.visibility = View.VISIBLE }
                32 -> binding.viewPhotoThirtyThree.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyThree.visibility = View.VISIBLE }
                33 -> binding.viewPhotoThirtyFour.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyFour.visibility = View.VISIBLE }
                34 -> binding.viewPhotoThirtyFive.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyFive.visibility = View.VISIBLE }
                35 -> binding.viewPhotoThirtySix.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtySix.visibility = View.VISIBLE }
                36 -> binding.viewPhotoThirtySeven.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtySeven.visibility = View.VISIBLE }
                37 -> binding.viewPhotoThirtyEight.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyEight.visibility = View.VISIBLE }
                38 -> binding.viewPhotoThirtyNine.setImageBitmap(imageBitmap).also { binding.viewPhotoThirtyNine.visibility = View.VISIBLE }
                39 -> binding.viewPhotoFourty.setImageBitmap(imageBitmap).also { binding.viewPhotoFourty.visibility = View.VISIBLE }
                40 -> binding.viewPhotoFourtyOne.setImageBitmap(imageBitmap).also { binding.viewPhotoFourtyOne.visibility = View.VISIBLE }




            }

            // Convert and store Base64
           /* val baos = ByteArrayOutputStream()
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
                    Toast.makeText(this@ElectricalHealth, "Checklist Submitted Successfully !!",Toast.LENGTH_SHORT).show()

                    val intent = Intent(this@ElectricalHealth, ValueAddedServicesList::class.java)
                    intent.putExtra("clientCode",clientCode)
                    intent.putExtra("asmtID",assmtId)
                    intent.putExtra("locationId",locationId)
                    intent.putExtra("companyCode",companyCode)
                    intent.putExtra("designation",designation)
                    startActivity(intent)
                    finish()

                } else {
                    CustomToast.showToast(this@ElectricalHealth, "Response Unsuccessful")
                      binding.progressBar.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                CustomToast.showToast(this@ElectricalHealth, "Failure")
                  binding.progressBar.visibility = View.GONE
            }
        })
    }


    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@ElectricalHealth, ValueAddedServicesList::class.java)
        intent.putExtra("clientCode",clientCode)
        intent.putExtra("asmtID",assmtId)
        intent.putExtra("locationId",locationId)
        intent.putExtra("companyCode",companyCode)
        intent.putExtra("designation",designation)
        startActivity(intent)
        finish()

    }
}
