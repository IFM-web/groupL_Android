package com.ifm360.grouplapp.ifm.visits

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.databinding.ActivityQuestionListBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.ifm.IfmActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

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
    private var imageUri: Uri? = null

    private val photoViewModel: PhotoUploadViewModel by viewModels()

    private var pendingQuestionAutoId: String? = null
    private var isPhotoUploading = false
    private var isContinueProcessing = false



    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            Log.d("PHOTO_DEBUG", "Camera callback success = $success")
            Log.d("PHOTO_DEBUG", "imageUri = $imageUri")
            Log.d("PHOTO_DEBUG", "questionId = $pendingQuestionAutoId")

            if (isFinishing || isDestroyed) {
                Log.e("PHOTO_DEBUG", "Activity destroyed")
                return@registerForActivityResult
            }

            if (!success) {
                Log.e("PHOTO_DEBUG", "Camera returned FALSE")
                showImageUploadFailedToast()
                return@registerForActivityResult
            }

            val uri = imageUri
            val questionId = pendingQuestionAutoId

            if (uri == null || questionId.isNullOrEmpty()) {
                Log.e("PHOTO_DEBUG", "URI or Question ID is NULL")
                showImageUploadFailedToast()
                return@registerForActivityResult
            }

            Log.d("PHOTO_DEBUG", "Calling ViewModel uploadPhoto")

            photoViewModel.uploadPhoto(
                uri = uri,
                questionAutoId = questionId,
                clientCode = clientCode,
                designation = UserObject.designation,
                visitType = visitType,
                userId = UserObject.userId,
                userName = UserObject.userNames,
                asmtId = asmtId,
                locationId = locationID,
                companyCode = companyCode
            )
        }


    private val viewPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val autoID = result.data?.getStringExtra("autoID")

                autoID?.let { id ->
                    val checklistItem = checkListItems.find { it.AutoID == id }
                    checklistItem?.isPhotoUploaded = true

                    chekListFmListAdapter.notifyDataSetChanged()
                }
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageUri = savedInstanceState
            ?.getString("pending_image_uri")
            ?.toUri()

        pendingQuestionAutoId =
            savedInstanceState?.getString("pending_question_auto_id")

        enableEdgeToEdge()
        binding = ActivityQuestionListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        observePhotoUpload()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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

            if (isPhotoUploading || isContinueProcessing) return@setOnClickListener

            isContinueProcessing = true
            binding.btnContinue.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE

            getVisitImageStatus { canProceed ->

                if (isFinishing || isDestroyed) return@getVisitImageStatus

                if (!canProceed) {
                    isContinueProcessing = false
                    binding.btnContinue.isEnabled = true
                    binding.progressBar.visibility = View.GONE
                    return@getVisitImageStatus
                }

                val updatedCheckList = chekListFmListAdapter.getUpdatedCheckList()

                val invalidItems = updatedCheckList.filter {
                    it.remarks.isNullOrEmpty()
                }

                if (invalidItems.isNotEmpty()) {
                    CustomToast.showToast(
                        this@QuestionListActivity,
                        "Please Fill All the Remarks in CheckList."
                    )

                    isContinueProcessing = false
                    binding.btnContinue.isEnabled = true
                    binding.progressBar.visibility = View.GONE
                    return@getVisitImageStatus
                }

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

                val jsonArray = Gson().toJson(checkListJson)
                insertVisitCkList(jsonArray)
            }
        }
        binding.navIcon.setOnClickListener {

            if (isPhotoUploading || isContinueProcessing) return@setOnClickListener

            startActivity(
                Intent(this@QuestionListActivity, IfmActivity::class.java)
            )
            finish()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (isPhotoUploading || isContinueProcessing) {
                        return
                    }

                    startActivity(
                        Intent(this@QuestionListActivity, IfmActivity::class.java)
                    )
                    finish()
                }
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        imageUri?.let {
            outState.putString("pending_image_uri", it.toString())
        }

        outState.putString(
            "pending_question_auto_id",
            pendingQuestionAutoId
        )
    }

    private fun observePhotoUpload() {

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                photoViewModel.state.collect { state ->

                    when (state) {

                        is PhotoUploadState.Idle -> {
                            setPhotoUploadLoading(false)
                        }

                        is PhotoUploadState.Uploading -> {
                            setPhotoUploadLoading(true)
                        }

                        is PhotoUploadState.Success -> {

                            val item = checkListItems.find {
                                it.AutoID == state.questionId
                            }

                            item?.isPhotoUploaded = true

                            if (::chekListFmListAdapter.isInitialized) {
                                chekListFmListAdapter.notifyDataSetChanged()
                            }

                            Toast.makeText(
                                applicationContext,
                                "Image uploaded successfully",
                                Toast.LENGTH_SHORT
                            ).show()

                            pendingQuestionAutoId = null
                            imageUri = null

                            setPhotoUploadLoading(false)
                            photoViewModel.consumeResult()
                        }

                        is PhotoUploadState.Failed -> {

                         //   pendingQuestionAutoId = null
                         //   imageUri = null

                            setPhotoUploadLoading(false)
                            showImageUploadFailedToast()

                            photoViewModel.consumeResult()
                        }
                    }
                }
            }
        }
    }

    private fun getVisitImageStatus(callback: (Boolean) -> Unit) {
        binding.progressBar.visibility = View.VISIBLE

        retrofitInstance.getVisitImageStatus(
            "sams",
            clientCode,
            UserObject.designation,
            visitType,
            UserObject.userId,
            UserObject.userNames,
            asmtId,
            locationID,
            companyCode
        ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                binding.progressBar.visibility = View.GONE
                if (isFinishing || isDestroyed) return

                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        try {
                            val jsonString = responseBody.string()
                            val jsonArray = JSONArray(jsonString)

                            val unsubmittedIds = mutableListOf<String>()

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val messageId = jsonObject.optString("MesaageID")
                                val id = jsonObject.optString("ID")

                                if (messageId == "-1") {
                                    unsubmittedIds.add(id)
                                }
                            }

                            if (unsubmittedIds.isNotEmpty()) {
                                val idsString = unsubmittedIds.joinToString(", ")
                                CustomToast.showToast(
                                    this@QuestionListActivity,
                                    "Checklist ID $idsString have not submitted images"
                                )
                                callback(false)  // Indicating that validation failed
                            } else {
                                callback(true)   // Indicating that validation passed
                            }

                        } catch (e: JSONException) {
                            CustomToast.showToast(this@QuestionListActivity, "Error parsing JSON")
                            callback(false)
                        } catch (e: IOException) {
                            CustomToast.showToast(this@QuestionListActivity, "Error reading response")
                            callback(false)
                        }
                    } else {
                        CustomToast.showToast(this@QuestionListActivity, "Empty response body")
                        callback(false)
                    }
                } else {
                    CustomToast.showToast(this@QuestionListActivity, "Response Unsuccessful")
                    callback(false)
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                if (isFinishing || isDestroyed) return
                CustomToast.showToast(this@QuestionListActivity, "Failure: ${t.message}")
                callback(false)
            }
        })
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
                    if (isFinishing || isDestroyed) return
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

                                    checkListItems.forEach { item ->
                                        if (photoViewModel.isUploaded(item.AutoID)) {
                                            item.isPhotoUploaded = true
                                        }
                                    }

                                    chekListFmListAdapter = ChekListFmListAdapter(
                                        this@QuestionListActivity,
                                        checkListItems,
                                        onAddPhotoClick = { item ->

                                            if (isPhotoUploading || isContinueProcessing) {
                                                return@ChekListFmListAdapter
                                            }

                                            pendingQuestionAutoId = item.AutoID
                                            checkListAutoId = item.AutoID
                                            openCamera()
                                        },
                                        onViewPhotoClick = { item ->

                                            if (isPhotoUploading || isContinueProcessing) {
                                                return@ChekListFmListAdapter
                                            }

                                            addViewphotoActivity(item)
                                        }
                                    )

                                    binding.questionRcv.layoutManager =
                                        LinearLayoutManager(this@QuestionListActivity)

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
                    if (isFinishing || isDestroyed) return
                    binding.progressBar.visibility = View.GONE
                    binding.questionRcv.visibility = View.GONE
                }
            })
    }

    private fun addViewphotoActivity(item: CheckListFm) {
        val intent = Intent(this@QuestionListActivity, ViewPhotoCkFm::class.java).apply {
            putExtra("visitType", visitType)
            putExtra("clientCode", clientCode)
            putExtra("autoID", item.AutoID)
            putExtra("asmtId", asmtId)
            putExtra("locationId", locationID)
            putExtra("companyCode", companyCode)
        }
    ////    startActivityForResult(intent, REQUEST_VIEW_PHOTO) // Start for result with request code
        println("view photoItem ${item.AutoID}")
        viewPhotoLauncher.launch(intent)
    }

/*    private fun dispatchTakePictureIntent() {
        // Implement the logic to dispatch the camera intent
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE )

        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA_PERMISSION)
        }
    }*/

    private fun openCamera() {

        try {
            if (isFinishing || isDestroyed || isPhotoUploading) return

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQUEST_CAMERA_PERMISSION
                )
                return
            }

            val imageFile = File.createTempFile(
                "IMG_${System.currentTimeMillis()}_",
                ".jpg",
                cacheDir
            )

            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.provider",
                imageFile
            )

            imageUri = uri

            takePictureLauncher.launch(uri)

        } catch (e: Exception) {
            Log.e("CAMERA_ERROR", "Unable to open camera", e)
            pendingQuestionAutoId = null
            imageUri = null
            showImageUploadFailedToast()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_CAMERA_PERMISSION) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                openCamera()

            } else {
                pendingQuestionAutoId = null
                imageUri = null

                showImageUploadFailedToast()
            }
        }
    }

    /*override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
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
        else if (requestCode == REQUEST_VIEW_PHOTO && resultCode == Activity.RESULT_OK) {
            val autoID = data?.getStringExtra("autoID")
            val checklistItem = checkListItems.find { it.AutoID == autoID }
            checklistItem?.isPhotoUploaded = true

            // Notify the adapter about the item change
            chekListFmListAdapter.notifyDataSetChanged()
        }
    }*/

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
                    if (isFinishing || isDestroyed) return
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
                        isContinueProcessing = false
                        binding.btnContinue.isEnabled = true
                        CustomToast.showToast(this@QuestionListActivity, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    if (isFinishing || isDestroyed) return

                    binding.progressBar.visibility = View.GONE
                    isContinueProcessing = false
                    binding.btnContinue.isEnabled = true

                    CustomToast.showToast(
                        this@QuestionListActivity,
                        "Failure"
                    )

                }
            })


    }

    /*private fun addPhotoCk(imageString:String){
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
                        // Mark photo as uploaded
                        val checklistItem = checkListItems.find { it.AutoID == checkListAutoId }
                        checklistItem?.isPhotoUploaded = true
                        println("suceess")



                    } else {
                        CustomToast.showToast(this@QuestionListActivity, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(this@QuestionListActivity, "Failure")
                }
            })
    }*/

    private fun setPhotoUploadLoading(loading: Boolean) {

        isPhotoUploading = loading

        binding.progressBar.visibility =
            if (loading) View.VISIBLE else View.GONE

        binding.btnContinue.isEnabled = !loading
        binding.navIcon.isEnabled = !loading

        binding.questionRcv.isEnabled = !loading

        if (::chekListFmListAdapter.isInitialized) {
            chekListFmListAdapter.setInteractionsEnabled(!loading)
        }
    }


    private fun addPhotoCk(
        imageString: String,
        questionAutoId: String
    ) {

        if (imageString.isEmpty()) {
            setPhotoUploadLoading(false)
            pendingQuestionAutoId = null
            showImageUploadFailedToast()
            return
        }

        try {

            retrofitInstance.insertVisitImage(
                "sams",
                clientCode,
                UserObject.designation,
                visitType,
                questionAutoId,
                UserObject.userId,
                UserObject.userNames,
                imageString,
                asmtId,
                locationID,
                companyCode
            ).enqueue(object : Callback<JsonElement?> {

                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {

                    if (isFinishing || isDestroyed) return

                    if (response.isSuccessful && response.body() != null) {

                        val checklistItem = checkListItems.find {
                            it.AutoID == questionAutoId
                        }

                        checklistItem?.isPhotoUploaded = true

                        if (::chekListFmListAdapter.isInitialized) {
                            chekListFmListAdapter.notifyDataSetChanged()
                        }

                        Toast.makeText(
                            applicationContext,
                            "Image uploaded successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Log.e(
                            "IMAGE_UPLOAD",
                            "HTTP: ${response.code()}, Error: ${
                                response.errorBody()?.string()
                            }"
                        )

                        showImageUploadFailedToast()
                    }

                    pendingQuestionAutoId = null
                    setPhotoUploadLoading(false)
                }

                override fun onFailure(
                    call: Call<JsonElement?>,
                    t: Throwable
                ) {

                    if (isFinishing || isDestroyed) return

                    Log.e("IMAGE_UPLOAD", "Upload failed", t)

                    pendingQuestionAutoId = null
                    setPhotoUploadLoading(false)

                    showImageUploadFailedToast()
                }
            })

        } catch (e: Exception) {

            Log.e("IMAGE_UPLOAD", "Upload exception", e)

            pendingQuestionAutoId = null

            if (!isFinishing && !isDestroyed) {
                setPhotoUploadLoading(false)
                showImageUploadFailedToast()
            }
        }
    }

    private fun showImageUploadFailedToast() {

        if (isFinishing || isDestroyed) return

        android.widget.Toast.makeText(
            applicationContext,
            "Image upload failed. Please try again.",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    companion object {
        const val REQUEST_CAMERA_PERMISSION = 2
    }


}



