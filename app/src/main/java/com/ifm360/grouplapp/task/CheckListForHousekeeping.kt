package com.ifm360.grouplapp.task


import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.groupL.activities.checklists.checklist__model.CheckListModel
import com.ifm360.groupL.activities.checklists.checklist__model.CheckListModelItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityCheckListForHousekeepingBinding
import com.ifm360.grouplapp.databinding.ActivityTaskProfileScreenBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.modelclasses.header_list_response_model.HeaderResponseModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.ifm360.grouplapp.task.CheckListAdapter

class CheckListForHousekeeping : AppCompatActivity(), CheckListAdapter.Clicked {
    private var CAMERA_PERMISSION_REQUEST_CODE = 111
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null
    private var siteSelect: String? = null
    private var tourCode: String? = null
    private var mPosition: String? = null
    private var headerId: String? = null
    private var position: String? = null
    private var tourCodes: String? = null

    private lateinit var headerIDSelect: ArrayList<Pair<String, String>>
    private lateinit var headerList: ArrayList<String>
    private var headerSelect: String? = null
    private var addPhotoPosition = ""

    private lateinit var retrofitInstance: ApiInterface
    private lateinit var binding: ActivityCheckListForHousekeepingBinding
    private lateinit var checkListAdapter: CheckListAdapter
    lateinit var transparentProgressDialog: TransparentProgressDialog

    private val takePictureLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as Bitmap?
                if (imageBitmap != null) {
                    addPhotoApi(imageBitmap)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //  setContentView(R.layout.activity_check_list_for_housekeeping)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_task_profile_screen)

        binding = ActivityCheckListForHousekeepingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        transparentProgressDialog.dismiss()
        headerList = ArrayList()
        headerIDSelect = ArrayList()
        empId = intent.getStringExtra("empId")
        headerId = intent.getStringExtra("headerId")
        Log.d("HEADER", "onResume: this is headerId $headerId")
        siteSelect = intent.getStringExtra("siteSelect")
        position = intent.getStringExtra("position")
        tourCode = intent.getStringExtra("tourCode")
        mPosition = intent.getStringExtra("position")
        Log.d("TAGGGGGGGG", "onCreate:tour code... $tourCode")
        Log.d("TAGGGGGGGG", "onCreate:tour code... $siteSelect")
        retrofitInstance = RetrofitInstance.apiInstance
        checkListAdapter = CheckListAdapter(
            this@CheckListForHousekeeping,
            this@CheckListForHousekeeping)
        binding.houseKeepingRecyclerView.adapter = checkListAdapter
        if (siteSelect != null) {
            getDataTypeMaster()
        }

        for (users in SaveUsersInSharedPreference.getList(this@CheckListForHousekeeping)) {
            if (users.empId == UserObject.userId) {
                empId = users.empId
                empName = users.userName
                pin = users.pin
            }
        }
        retrofitInstance = RetrofitInstance.apiInstance
        binding.houseKeepingRecyclerView.layoutManager = LinearLayoutManager(this)



        onBackPressedDispatcher.addCallback(
            this@CheckListForHousekeeping,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    val intent = Intent(this@CheckListForHousekeeping, TaskProfileScreen::class.java)
                    intent.putExtra("mPIN", pin)
                    intent.putExtra("empName", empName)
                    intent.putExtra("empId", empId)
                    startActivity(intent)
                }
            })
    }

    override fun onAddPhotoClick(checkListModel: CheckListModelItem, position: Int) {
        if (checkCameraPermission()) {
            openCamera()
            addPhotoPosition = checkListModel.ChecklistAutoID
        } else {
            requestCameraPermission()
        }
    }

    override fun onViewPhotoClick(checkListModel: CheckListModelItem, position: Int) {
        val intent = Intent(this@CheckListForHousekeeping, ViewHouseKeepingPhoto::class.java)
        intent.putExtra("tourCode", tourCode)
        intent.putExtra("siteSelect", siteSelect)
        intent.putExtra("headerSelect", headerSelect)
        intent.putExtra("photoPosition", checkListModel.ChecklistAutoID)
        intent.putExtra("viewType","")
        Log.d("TAGGGGGGGGGGGGG", "onViewPhotoClick: ${checkListModel.ChecklistAutoID}")
        startActivity(intent)
    }

    override fun onSwitchOnClick(checkListModel: CheckListModelItem, position: Int, text: String) {
        Log.d(
            "TAGGGGGGGGGGG", "onBindViewHolder:123 $siteSelect $tourCode" +
                    " $headerSelect $position $text $empId checklist ${checkListModel.ChecklistAutoID}"
        )

        if (siteSelect != null && tourCode != null && headerSelect != null && text.isNotEmpty()) {
//            binding.progressBar.visibility = View.VISIBLE
            transparentProgressDialog.show()
            retrofitInstance.updateChecklistStatustoCompletedHouseKeeping(
                "sams", siteSelect.toString(), tourCode.toString(),
                headerSelect.toString(), checkListModel.ChecklistAutoID, empId.toString(), text,
                CommonClass.AsmtID,
                CommonClass.LocationAutoID
            ).enqueue(object : Callback<ImageAddingModel?> {
                override fun onResponse(
                    call: Call<ImageAddingModel?>,
                    response: Response<ImageAddingModel?>
                ) {
                    if (response.isSuccessful) {
                        if (response.body()?.get(0)?.MessageID?.toInt() == 1) {
                            CustomToast.showToast(this@CheckListForHousekeeping, "Status Updated")
                            getCheckList(siteSelect ?: "", tourCode ?: "", headerSelect.toString())
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@CheckListForHousekeeping,
                                response.body()?.get(0)?.MessageStatus, defaultMsg = null)
                            if (checkListAdapter.getSwitch() != null) {
                                if (checkListAdapter.getSwitch()!!.isChecked)
                                    checkListAdapter.getSwitch()!!.isChecked = false
                            }
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@CheckListForHousekeeping,
                            response.body()?.get(0)?.MessageStatus, defaultMsg = null)
                        if (checkListAdapter.getSwitch() != null) {
                            if (checkListAdapter.getSwitch()!!.isChecked)
                                checkListAdapter.getSwitch()!!.isChecked = false
                        }
                    }
                    binding.progressBar.visibility = View.GONE
                    transparentProgressDialog.dismiss()
                }

                override fun onFailure(call: Call<ImageAddingModel?>, t: Throwable) {
                    CustomToast.showToast(
                        this@CheckListForHousekeeping,
                        "Response failed"
                    )
                    binding.progressBar.visibility = View.GONE
                    if (checkListAdapter.getSwitch() != null) {
                        if (checkListAdapter.getSwitch()!!.isChecked)
                            checkListAdapter.getSwitch()!!.isChecked = false
                    }
                    transparentProgressDialog.dismiss()
                }
            })
        } else {
            CustomToast.showToast(this@CheckListForHousekeeping, "Please Enter Text")
            if (checkListAdapter.getSwitch() != null) {
                if (checkListAdapter.getSwitch()!!.isChecked)
                    checkListAdapter.getSwitch()!!.isChecked = false
            }
        }
    }


    fun setSiteSelection(
        sites: ArrayList<String>
    ) {
        val _SiteList = ArrayList<String>()
        _SiteList.clear()
        _SiteList.addAll(sites)

        val adapterSelectionShift = ArrayAdapter(
            this@CheckListForHousekeeping,
            com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
            ArrayList<String>()
        )
        adapterSelectionShift.addAll(_SiteList)

        adapterSelectionShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = adapterSelectionShift

        binding.spinnerSelectSite.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                @SuppressLint("SuspiciousIndentation")
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                   // binding.progressBar.visibility = View.VISIBLE
                    val selectedItem = parent?.getItemAtPosition(position)
                    if (selectedItem != null) {
                        var mSelectedheaderId = getClientHeaderBySiteName(selectedItem.toString())
                        headerSelect = mSelectedheaderId

                        if (siteSelect != null && tourCode != null && headerSelect != null) {
                            getCheckList(siteSelect ?: "", tourCode ?: "", headerSelect.toString())
                        }
                    } else {

                        siteSelect == ""
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    parent?.let {
                        if (it.count > 0) {

                        }
                    }
                }
            }
    }


    private fun getHeaderFromServer(
        selectSite: String
    ) {
        headerList.clear()
        retrofitInstance.getChecklistHeader(
            "sams", selectSite
        ).enqueue(object : Callback<HeaderResponseModel?> {
            override fun onResponse(
                call: Call<HeaderResponseModel?>,
                response: Response<HeaderResponseModel?>
            ) {
                if (response.isSuccessful) {
                    val sizes = response.body()?.size?.minus(1)
                    for (i in 0..sizes!!) {
                        headerList.add(response.body()!!.get(i).ChecklistHeader)
                        headerIDSelect.add(
                            response.body()?.get(i)!!.ChecklistHeader to response.body()
                                ?.get(i)!!.ChecklistHeaderAutoID
                        )
                    }
                    Log.d("TAGGGG", "onResponse headerlist: $headerList")
                    setSiteSelection(headerList)
                }
            }

            override fun onFailure(
                call: Call<HeaderResponseModel?>,
                t: Throwable
            ) {

            }
        })
    }

    fun getClientHeaderBySiteName(headerName: String): String? {
        for (pair in headerIDSelect) {
            if (pair.first == headerName) {
                return pair.second // Return ClientCode if ClientSiteName matches
            }
        }
        return null // Return null if no match is found
    }



    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun addPhotoApi(base64Image: Bitmap) {
        val currentTime = getCurrentTimeFormatted()
        val imageIntoBase64 = bitmapToBase64(base64Image)

        Log.d(
            "TAGGGGGGGGGGGGGGGG",
            "addPhotoApi: add photo details $addPhotoPosition $siteSelect $tourCode " +
                    "$headerSelect ${UserObject.userId} ${imageIntoBase64.substring(6)}"
        )
        if (
            addPhotoPosition.isNotEmpty() &&
            imageIntoBase64.isNotEmpty() &&
            siteSelect.toString().isNotEmpty() &&
            tourCode.toString().isNotEmpty() &&
            headerSelect.toString().isNotEmpty() &&
            UserObject.userId.isNotEmpty()
        ) {
            retrofitInstance.insertCheckListImageHouseKeeping(
                "sams", siteSelect.toString(), tourCode.toString(),
                headerSelect.toString(), addPhotoPosition, imageIntoBase64,
                AsmtID = CommonClass.AsmtID,
                UserObject.userId
            ).enqueue(object : Callback<ImageAddingModel?> {
                override fun onResponse(
                    call: Call<ImageAddingModel?>,
                    response: Response<ImageAddingModel?>
                ) {
                    if (response.isSuccessful) {
                        if (response.body()?.get(0)?.MessageID?.toInt() == 1) {
                            CustomToast.showToast(
                                this@CheckListForHousekeeping,
                                "Photo Updated"
                            )
                            Log.d("TARRRRRRRRRRRR", "onResponse: response success")
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@CheckListForHousekeeping,
                                response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@CheckListForHousekeeping,
                            response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                    }
                }

                override fun onFailure(call: Call<ImageAddingModel?>, t: Throwable) {
                    CustomToast.showToast(
                        this@CheckListForHousekeeping,
                        "Response Failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@CheckListForHousekeeping, "Please enter all details")
        }

    }

    private fun getCurrentTimeFormatted(): String {
        val currentTime = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(currentTime)
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this@CheckListForHousekeeping,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this@CheckListForHousekeeping,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST_CODE
        )
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        takePictureLauncher.launch(takePictureIntent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                // Handle permission denied
            }
        }
    }

    private fun getDataTypeMaster() {
        retrofitInstance.getDataTypeMasterApi(
            "sams"
        )
            .enqueue(object : Callback<DataTypeMaster?> {
                override fun onResponse(
                    call: Call<DataTypeMaster?>,
                    response: Response<DataTypeMaster?>
                ) {
                    if (response.isSuccessful) {
                        CommonClass.dataTypeMasterModelList = response.body()
                        Log.d("TAEEEEEEEEEEE", "onResponse: this is the checklist ${response.body()}")
                    }
                    if (CommonClass.dataTypeMasterModelList.isNullOrEmpty()) {
                        CustomToast.showToast(
                            this@CheckListForHousekeeping,
                            "No Master DataType Found"
                        )
                        startActivity(
                            Intent(
                                this@CheckListForHousekeeping,
                                MainActivity::class.java
                            )
                        )
                        finish()
                    } else {
                        getHeaderFromServer(siteSelect.toString())
                    }
                    binding.progressBar.visibility = View.GONE
                }

                override fun onFailure(call: Call<DataTypeMaster?>, t: Throwable) {

                }
            })

    }


    private fun getCheckList(clientCode: String, tourAutoId: String, headerAutoId: String) {
        if (clientCode.isNotEmpty() && tourAutoId.isNotEmpty() && headerAutoId.isNotEmpty()) {
            transparentProgressDialog.show()
            CommonClass.pendingTasks = 0
            retrofitInstance.getChecklistName(
                "sams",
                clientCode,
                tourAutoId,
                headerAutoId,
                UserObject.userId
            )
                .enqueue(object : Callback<CheckListModel?> {
                    override fun onResponse(
                        call: Call<CheckListModel?>,
                        response: Response<CheckListModel?>
                    ) {
                        if (response.isSuccessful) {
                            if (response.body() != null) {
                                for (task in response.body()!!) {
                                    if (task.Status == CommonClass.CHECKLIST_STATUS_PENDING) {
                                        CommonClass.pendingTasks++
                                    }
                                }
                            }
                            response.body()?.let { checkListAdapter.updateList(it) }
                            binding.progressBar.visibility = View.GONE
                            Log.d("TAEEEEEEEEEEE", "onResponse: this is the checklist ${response.body()}")
                        } else {
                            CustomToast.showToast(
                                this@CheckListForHousekeeping,
                                "No Checklist Found"
                            )
                            startActivity(
                                Intent(
                                    this@CheckListForHousekeeping,
                                    MainActivity::class.java
                                )
                            )
                            finish()
                            binding.progressBar.visibility = View.GONE
                        }
                        binding.spinnerSelectSite.isEnabled = CommonClass.pendingTasks == 0
                        transparentProgressDialog.dismiss()
                    }

                    override fun onFailure(call: Call<CheckListModel?>, t: Throwable) {
                        transparentProgressDialog.dismiss()
                    }
                })
        }

    }
}