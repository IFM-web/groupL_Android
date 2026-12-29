package com.ifm360.grouplapp.task


import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.groupL.activities.checklists.housekeeping_model.ViewPhotoResponse
import com.ifm360.groupL.activities.checklists.housekeeping_model.ViewPhotoResponseItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityChecklistExecutionBinding
import com.ifm360.grouplapp.databinding.ActivityViewHouseKeepingPhotoBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.ifm360.grouplapp.task.ViewPhotoHouseKeepingAdapter

class ViewHouseKeepingPhoto : AppCompatActivity() {
    private lateinit var binding: ActivityViewHouseKeepingPhotoBinding
    private var siteSelect: String? = null
    private var tourCode: String? = null
    private var position: String? = null
    private var headerSelect: String? = null
    private var viewType: String? = null
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var viewPhotoRecyclerView: RecyclerView
    private lateinit var viewPhotoHouseKeepingAdapter: ViewPhotoHouseKeepingAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityViewHouseKeepingPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        siteSelect = intent.getStringExtra("siteSelect")
        tourCode = intent.getStringExtra("tourCode")
        position = intent.getStringExtra("photoPosition")
        headerSelect = intent.getStringExtra("headerSelect")
        viewType = intent.getStringExtra("viewType")?:""
        Log.d("TAGGGGGGGGG", "onCreate: $position is the position")
        viewPhotoRecyclerView = findViewById(R.id.viewPhotoRecyclerView)
        viewPhotoHouseKeepingAdapter = ViewPhotoHouseKeepingAdapter(this@ViewHouseKeepingPhoto)
        viewPhotoRecyclerView.layoutManager = LinearLayoutManager(this@ViewHouseKeepingPhoto)

        viewPhotoRecyclerView.adapter = viewPhotoHouseKeepingAdapter

        if(viewType == "0"){
            viewBeforePhoto()
        } else if(viewType == "1"){
            viewAfterPhoto()
        } else {
            viewPhoto()

        }



    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun getCurrentTimeFormatted(): String {
        val currentTime = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(currentTime)
    }

    fun viewPhoto() {


        val currentTime = getCurrentTimeFormatted()

        Log.d(
            "VIEWPHOTO",
            "viewPhoto: TAGGG................1 ${UserObject.userId} 2 ${headerSelect}" +
                    "3 ${UserObject.locationAutoId} 4 ${siteSelect.toString()} 5 ${currentTime} 6 ${tourCode.toString()} 7 $position"
        )

        if (
            position != null &&
            headerSelect.toString().isNotEmpty() &&
            siteSelect.toString().isNotEmpty() &&
            tourCode.toString().isNotEmpty() && UserObject.userId.isNotEmpty()
        ) {
            Log.d("TAGGGGGGGGGGG", "viewPhoto: enter here")

            retrofitInstance.getChecklistImageUpdatedHouseKeeping(
                "sams",
                siteSelect.toString(),
                tourCode.toString(),
                headerSelect.toString(),
                position.toString(), UserObject.userId

            ).enqueue(object : Callback<ViewPhotoResponse?> {
                override fun onResponse(
                    call: Call<ViewPhotoResponse?>,
                    response: Response<ViewPhotoResponse?>
                ) {
                    if (response.isSuccessful) {
                        val responseBodySize = response.body()?.size
                        if (responseBodySize != null && responseBodySize > 0) {
                            val imagesList = ArrayList<ViewPhotoResponseItem>()
                            for (i in 0 until responseBodySize) {
                                if (response.body()?.get(i) != null) {
                                    imagesList.add(response.body()?.get(i)!!)
                                }
                            }

                            if (imagesList.get(0).ImageBase64String.isNullOrEmpty()) {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(emptyList())
                                CustomToast.showToast(this@ViewHouseKeepingPhoto, "No images found")
//                                CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
//                                    response.body()?.get(0)?.Message, defaultMsg = null)
                            } else {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:non empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(imagesList)
                            }
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
                            response.body()?.get(0)?.Message, defaultMsg = null)
                    }
                }

                override fun onFailure(call: Call<ViewPhotoResponse?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ViewHouseKeepingPhoto,
                        "Response failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@ViewHouseKeepingPhoto, "Please Enter All Details")
        }

    }


    fun viewBeforePhoto() {


        val currentTime = getCurrentTimeFormatted()

        Log.d(
            "VIEWPHOTO",
            "viewPhoto: TAGGG................1 ${UserObject.userId} 2 ${headerSelect}" +
                    "3 ${UserObject.locationAutoId} 4 ${siteSelect.toString()} 5 ${currentTime} 6 ${tourCode.toString()} 7 $position"
        )

        if (
            position != null &&
            headerSelect.toString().isNotEmpty() &&
            siteSelect.toString().isNotEmpty() &&
            tourCode.toString().isNotEmpty() && UserObject.userId.isNotEmpty()
        ) {
            Log.d("TAGGGGGGGGGGG", "viewPhoto: enter here")

            retrofitInstance.getChecklistImageUpdatedBefore(
                "sams",
                siteSelect.toString(),
                tourCode.toString(),
                headerSelect.toString(),
                position.toString(), UserObject.userId

            ).enqueue(object : Callback<ViewPhotoResponse?> {
                override fun onResponse(
                    call: Call<ViewPhotoResponse?>,
                    response: Response<ViewPhotoResponse?>
                ) {
                    if (response.isSuccessful) {
                        val responseBodySize = response.body()?.size
                        if (responseBodySize != null && responseBodySize > 0) {
                            val imagesList = ArrayList<ViewPhotoResponseItem>()
                            for (i in 0 until responseBodySize) {
                                if (response.body()?.get(i) != null) {
                                    imagesList.add(response.body()?.get(i)!!)
                                }
                            }

                            if (imagesList.get(0).ImageBase64String.isNullOrEmpty()) {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(emptyList())
                                CustomToast.showToast(this@ViewHouseKeepingPhoto, "No images found")
//                                CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
//                                    response.body()?.get(0)?.Message, defaultMsg = null)
                            } else {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:non empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(imagesList)
                            }
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
                            response.body()?.get(0)?.Message, defaultMsg = null)
                    }
                }

                override fun onFailure(call: Call<ViewPhotoResponse?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ViewHouseKeepingPhoto,
                        "Response failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@ViewHouseKeepingPhoto, "Please Enter All Details")
        }

    }

    fun viewAfterPhoto() {


        val currentTime = getCurrentTimeFormatted()

        Log.d(
            "VIEWPHOTO",
            "viewPhoto: TAGGG................1 ${UserObject.userId} 2 ${headerSelect}" +
                    "3 ${UserObject.locationAutoId} 4 ${siteSelect.toString()} 5 ${currentTime} 6 ${tourCode.toString()} 7 $position"
        )

        if (
            position != null &&
            headerSelect.toString().isNotEmpty() &&
            siteSelect.toString().isNotEmpty() &&
            tourCode.toString().isNotEmpty() && UserObject.userId.isNotEmpty()
        ) {
            Log.d("TAGGGGGGGGGGG", "viewPhoto: enter here")

            retrofitInstance.getChecklistImageUpdatedAfter(
                "sams",
                siteSelect.toString(),
                tourCode.toString(),
                headerSelect.toString(),
                position.toString(), UserObject.userId

            ).enqueue(object : Callback<ViewPhotoResponse?> {
                override fun onResponse(
                    call: Call<ViewPhotoResponse?>,
                    response: Response<ViewPhotoResponse?>
                ) {
                    if (response.isSuccessful) {
                        val responseBodySize = response.body()?.size
                        if (responseBodySize != null && responseBodySize > 0) {
                            val imagesList = ArrayList<ViewPhotoResponseItem>()
                            for (i in 0 until responseBodySize) {
                                if (response.body()?.get(i) != null) {
                                    imagesList.add(response.body()?.get(i)!!)
                                }
                            }

                            if (imagesList.get(0).ImageBase64String.isNullOrEmpty()) {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(emptyList())
                                CustomToast.showToast(this@ViewHouseKeepingPhoto, "No images found")
//                                CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
//                                    response.body()?.get(0)?.Message, defaultMsg = null)
                            } else {
                                Log.d("TAGGGGGGGGGGGG", "onResponse:non empty list $imagesList")
                                viewPhotoHouseKeepingAdapter.updateList(imagesList)
                            }
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@ViewHouseKeepingPhoto,
                            response.body()?.get(0)?.Message, defaultMsg = null)
                    }
                }

                override fun onFailure(call: Call<ViewPhotoResponse?>, t: Throwable) {
                    CustomToast.showToast(
                        this@ViewHouseKeepingPhoto,
                        "Response failed"
                    )
                }
            })
        } else {
            CustomToast.showToast(this@ViewHouseKeepingPhoto, "Please Enter All Details")
        }

    }
}