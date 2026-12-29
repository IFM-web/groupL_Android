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
import com.ifm360.grouplapp.databinding.ActivityChecklistExecutionBinding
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
import com.ifm360.groupL.activities.checklists.housekeeping_model.ViewPhotoResponse
import com.ifm360.groupL.activities.checklists.housekeeping_model.ViewPhotoResponseItem

class ChecklistExecutionActivity : AppCompatActivity(), ExecutionCkAdapter.Clicked {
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
    private var isBeforePhotoCapture = true

    private lateinit var retrofitInstance: ApiInterface
    private lateinit var binding: ActivityChecklistExecutionBinding
    private lateinit var executionListAdapter: ExecutionCkAdapter
    lateinit var transparentProgressDialog: TransparentProgressDialog
    private var isExecutionTask: Boolean = true
    private val takePictureLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as Bitmap?
                if (imageBitmap != null) {
                    if (isBeforePhotoCapture) {
                        addBeforePhotoApi(imageBitmap)
                    } else {
                        addAfterPhotoApi(imageBitmap) // Call your submission API here
                    }
                }
            }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChecklistExecutionBinding.inflate(layoutInflater)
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
        executionListAdapter = ExecutionCkAdapter(
            this@ChecklistExecutionActivity,
            this@ChecklistExecutionActivity)
        binding.houseKeepingRecyclerView.adapter = executionListAdapter
        if (siteSelect != null) {
            getDataTypeMaster()
        }

        for (users in SaveUsersInSharedPreference.getList(this@ChecklistExecutionActivity)) {
            if (users.empId == UserObject.userId) {
                empId = users.empId
                empName = users.userName
                pin = users.pin
            }
        }
        retrofitInstance = RetrofitInstance.apiInstance
        binding.houseKeepingRecyclerView.layoutManager = LinearLayoutManager(this)



        onBackPressedDispatcher.addCallback(
            this@ChecklistExecutionActivity,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    val intent = Intent(this@ChecklistExecutionActivity, TaskProfileScreen::class.java)
                    intent.putExtra("mPIN", pin)
                    intent.putExtra("empName", empName)
                    intent.putExtra("empId", empId)
                    intent.putExtra("isExecutionTask",true)
                    startActivity(intent)
                }
            })
    }
    override fun onAddPhotoClick(checkListModel: CheckListModelItem, position: Int) {
        isBeforePhotoCapture = true
        addPhotoPosition = checkListModel.ChecklistAutoID
        if (checkCameraPermission()) {
            verifyPhotoAndOpenCamera(checkListModel.ChecklistAutoID, checkBeforePhoto = true)
        } else {
            requestCameraPermission()
        }
    }

    override fun onViewPhotoClick(checkListModel: CheckListModelItem, position: Int) {
        val intent = Intent(this@ChecklistExecutionActivity, ViewHouseKeepingPhoto::class.java)
        intent.putExtra("tourCode", tourCode)
        intent.putExtra("siteSelect", siteSelect)
        intent.putExtra("headerSelect", headerSelect)
        intent.putExtra("photoPosition", checkListModel.ChecklistAutoID)
        intent.putExtra("viewType","0")
        Log.d("TAGGGGGGGGGGGGG", "onViewPhotoClick: ${checkListModel.ChecklistAutoID}")
        startActivity(intent)
    }

    override fun onAddAfterPhotoClick(
        checkListModel: CheckListModelItem,
        position: Int
    ) {
        isBeforePhotoCapture = false
        addPhotoPosition = checkListModel.ChecklistAutoID
        if (checkCameraPermission()) {
            verifyPhotoAndOpenCamera(checkListModel.ChecklistAutoID, checkBeforePhoto = false)

        } else {
            requestCameraPermission()
        }

    }

    override fun onViewAfterPhotoClick(
        checkListModel: CheckListModelItem,
        position: Int
    ) {
        val intent = Intent(this@ChecklistExecutionActivity, ViewHouseKeepingPhoto::class.java)
        intent.putExtra("tourCode", tourCode)
        intent.putExtra("siteSelect", siteSelect)
        intent.putExtra("headerSelect", headerSelect)
        intent.putExtra("photoPosition", checkListModel.ChecklistAutoID)
        intent.putExtra("viewType","1")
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
            retrofitInstance.updateChecklistStatustoCompletedHouseKeepingEx(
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
                            CustomToast.showToast(this@ChecklistExecutionActivity, "Status Updated")
                            getCheckList(siteSelect ?: "", tourCode ?: "", headerSelect.toString())
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                                response.body()?.get(0)?.MessageStatus, defaultMsg = null)
                            if (executionListAdapter.getSwitch() != null) {
                                if (executionListAdapter.getSwitch()!!.isChecked)
                                    executionListAdapter.getSwitch()!!.isChecked = false
                            }
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                            response.body()?.get(0)?.MessageStatus, defaultMsg = null)
                        if (executionListAdapter.getSwitch() != null) {
                            if (executionListAdapter.getSwitch()!!.isChecked)
                                executionListAdapter.getSwitch()!!.isChecked = false
                        }
                    }
                    binding.progressBar.visibility = View.GONE
                    transparentProgressDialog.dismiss()
                }

                override fun onFailure(call: Call<ImageAddingModel?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ChecklistExecutionActivity,
                        "Response failed"
                    )
                    binding.progressBar.visibility = View.GONE
                    if (executionListAdapter.getSwitch() != null) {
                        if (executionListAdapter.getSwitch()!!.isChecked)
                            executionListAdapter.getSwitch()!!.isChecked = false
                    }
                    transparentProgressDialog.dismiss()
                }
            })
        } else {
            CustomToast.showToast(this@ChecklistExecutionActivity, "Please Enter Text")
            if (executionListAdapter.getSwitch() != null) {
                if (executionListAdapter.getSwitch()!!.isChecked)
                    executionListAdapter.getSwitch()!!.isChecked = false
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
            this@ChecklistExecutionActivity,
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

    private fun addBeforePhotoApi(base64Image: Bitmap) {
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
            retrofitInstance.insertCheckListImageBefore(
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
                                this@ChecklistExecutionActivity,
                                "Photo Updated"
                            )
                            Log.d("TARRRRRRRRRRRR", "onResponse: response success")
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                                response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                            response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                    }
                }

                override fun onFailure(call: Call<ImageAddingModel?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ChecklistExecutionActivity,
                        "Response Failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@ChecklistExecutionActivity, "Please enter all details")
        }

    }

    private fun addAfterPhotoApi(base64Image: Bitmap) {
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
            retrofitInstance.insertCheckListImageAfter(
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
                                this@ChecklistExecutionActivity,
                                "Photo Updated"
                            )
                            Log.d("TARRRRRRRRRRRR", "onResponse: response success")
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                                response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ChecklistExecutionActivity,
                            response.body()?.get(0)?.MessageStatus, defaultMsg = "Photo Update Failed")
                    }
                }

                override fun onFailure(call: Call<ImageAddingModel?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ChecklistExecutionActivity,
                        "Response Failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@ChecklistExecutionActivity, "Please enter all details")
        }

    }

    private fun getCurrentTimeFormatted(): String {
        val currentTime = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(currentTime)
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this@ChecklistExecutionActivity,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this@ChecklistExecutionActivity,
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
                            this@ChecklistExecutionActivity,
                            "No Master DataType Found"
                        )
                        startActivity(
                            Intent(
                                this@ChecklistExecutionActivity,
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
                            response.body()?.let { executionListAdapter.updateList(it) }
                            binding.progressBar.visibility = View.GONE
                            Log.d("TAEEEEEEEEEEE", "onResponse: this is the checklist ${response.body()}")
                        } else {
                            CustomToast.showToast(
                                this@ChecklistExecutionActivity,
                                "No Checklist Found"
                            )
                            startActivity(
                                Intent(
                                    this@ChecklistExecutionActivity,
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

    private fun verifyPhotoAndOpenCamera(checklistId: String, checkBeforePhoto: Boolean) {
        // 1. Validate required parameters before making the network request
        if (siteSelect.isNullOrEmpty() || tourCode.isNullOrEmpty() || headerSelect.isNullOrEmpty()) {
            CustomToast.showToast(this, "Please select all details first")
            return
        }

        transparentProgressDialog.show()

        // 2. Select the correct API call dynamically based on button target
        val apiCall = if (checkBeforePhoto) {
            retrofitInstance.getChecklistImageUpdatedBefore("sams", siteSelect.toString(), tourCode.toString(), headerSelect.toString(), checklistId, UserObject.userId)
        } else {
            retrofitInstance.getChecklistImageUpdatedAfter("sams", siteSelect.toString(), tourCode.toString(), headerSelect.toString(), checklistId, UserObject.userId)
        }

        apiCall.enqueue(object : Callback<ViewPhotoResponse?> {
            override fun onResponse(call: Call<ViewPhotoResponse?>, response: Response<ViewPhotoResponse?>) {
                transparentProgressDialog.dismiss()

                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    val imagesList = response.body()!!

                    // 1. Get the first item from the server response array list safely
                    val firstItem = imagesList.getOrNull(0)

                    // 2. Check if an image actually exists (is not null and not an empty string "")
                    val hasExistingImage = firstItem != null && !firstItem.ImageBase64String.isNullOrEmpty()

                    if (hasExistingImage) {
                        CustomToast.showToast(this@ChecklistExecutionActivity, "Photo already exists! You can only upload one photo.")
                    } else {
                        // Safe to capture! Launch your camera flow setup
                        isBeforePhotoCapture = checkBeforePhoto
                        addPhotoPosition = checklistId
                        openCamera()
                    }
                } else {
                    // If response is empty or unsuccessful, it means no photo exists yet -> Safe to open camera
                    isBeforePhotoCapture = checkBeforePhoto
                    addPhotoPosition = checklistId
                    openCamera()
                }
            }

            override fun onFailure(call: Call<ViewPhotoResponse?>, t: Throwable) {
                transparentProgressDialog.dismiss()
                CustomToast.showToast(this@ChecklistExecutionActivity, "Verification failed: ${t.message}")
            }
        })
    }

}