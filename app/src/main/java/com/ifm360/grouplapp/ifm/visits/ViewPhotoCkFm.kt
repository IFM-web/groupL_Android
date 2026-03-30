package com.ifm360.grouplapp.ifm.visits

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Base64
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityViewPhotoCkFmBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class ViewPhotoCkFm : AppCompatActivity() {
    private lateinit var binding: ActivityViewPhotoCkFmBinding
    private lateinit var retrofitInstance: ApiInterface
    var clientCode = ""
    var visitType = ""
    var autoID = ""
    var asmtId = ""
    var locationID =""
    var companyCode = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_view_photo_ck_fm)
        binding = ActivityViewPhotoCkFmBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        visitType = intent.getStringExtra("visitType").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        autoID = intent.getStringExtra("autoID").toString()
        asmtId = intent.getStringExtra("asmtId").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        viewPhotoCk()
    }
    private fun viewPhotoCk() {
        binding.progressBar.visibility = View.VISIBLE

        retrofitInstance.getVisitImage(
            "sams",
            clientCode,
            UserObject.designation,
            visitType,
            autoID,
            UserObject.userId,
            UserObject.userNames,
            asmtId,
            locationID,
            companyCode
        ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        try {
                            val jsonString = responseBody.string()
                            val jsonArray = JSONArray(jsonString)
                            val imagesList = mutableListOf<Bitmap>()

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val message = jsonObject.optString("Message")

                                if (message.isNotBlank()) {
                                    CustomToast.showToast(this@ViewPhotoCkFm,"No image available")
                                    return // Stop processing further if there's an error message
                                }

                                val imageBase64String = jsonObject.optString("ImageBase64String")
                                val decodedString = Base64.decode(imageBase64String, Base64.DEFAULT)
                                val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                                imagesList.add(decodedByte)
                            }

                            // Set up the RecyclerView with the images list
                            setupRecyclerView(imagesList)

                            // Set result to indicate that the photo was viewed
                            setResult(Activity.RESULT_OK, Intent().apply {
                                putExtra("autoID", autoID) // Pass the autoID back
                            })

                        } catch (e: JSONException) {
                            CustomToast.showToast(this@ViewPhotoCkFm, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@ViewPhotoCkFm, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@ViewPhotoCkFm, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@ViewPhotoCkFm, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                CustomToast.showToast(this@ViewPhotoCkFm, "Failure: ${t.message}")
            }
        })
    }


    private fun setupRecyclerView(imagesList: List<Bitmap>) {
        binding.viewPhotoRecyclerView.layoutManager = LinearLayoutManager(this@ViewPhotoCkFm)
        binding.viewPhotoRecyclerView.adapter = ViewImagesAdapter(imagesList)
        binding.progressBar.visibility = View.GONE
    }
}