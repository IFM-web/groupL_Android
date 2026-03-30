package com.ifm360.grouplapp.ifm.tickets

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityTicketBinding
import com.ifm360.grouplapp.databinding.ActivityTicketDetailBinding
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.IOException

class TicketDetail : AppCompatActivity() {
    private lateinit var binding: ActivityTicketDetailBinding
    private lateinit var retrofitInstance: ApiInterface
    var ticketNo = ""
    var uploadImgBase64 = ""
    var observations = ""
    var requirments = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_ticket_detail)
        binding = ActivityTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        ticketNo = intent.getStringExtra("ticket_no").toString()
        getTicketDetail(ticketNo)

        binding.btnContinue.setOnClickListener {
            val intent = Intent(this@TicketDetail, ClosedTicket::class.java)
            intent.putExtra("ticketNo", ticketNo)
            intent.putExtra("observations",observations)
            intent.putExtra("requirement",requirments)
            startActivity(intent)
            finish()
        }
        binding.navIcon.setOnClickListener {
            val intent = Intent(this@TicketDetail, AssignTickets::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun getTicketDetail(ticketNo:String) {
        retrofitInstance.getTicketDetail(
            "sams",
            ticketNo,

            ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        try {
                            val jsonString = responseBody.string()
                            val jsonArray = JSONArray(jsonString)
                            val ticketAssignedList = mutableListOf<AssignTicketResponse>()

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val message = jsonObject.optString("Message")

                                if (message.isNotBlank()) {
                                    CustomToast.showToast(this@TicketDetail,"No Assigned Tickets Are Available")
                                    return // Stop processing further if there's an error message
                                }

                                val clientName = jsonObject.optString("ClientName")
                                val siteName = jsonObject.optString("SiteName")
                                val ticketNo = jsonObject.optString("TicketNo")
                                val ticketType = jsonObject.optString("TicketType")
                                val ticketCategory = jsonObject.optString("TicketCategory")
                                val ticketDescription = jsonObject.optString("TicketDescription")
                                val ticketPri = jsonObject.optString("TicketPriority")
                                val ticketDate = jsonObject.optString("TicketAssignmentDate")
                                val ticketImge = jsonObject.optString("ImageBase64String")
                                observations = jsonObject.optString("Observation")
                                requirments = jsonObject.optString("Requirements")

                                decodeBase64AndSetImage(ticketImge, binding.ticketImge)

                                binding.clientName.text = clientName
                                binding.ticketDesc.text = ticketDescription
                                binding.ticketCat.text = ticketCategory
                                binding.ticketPri.text = ticketPri
                                binding.tickedDate.text = ticketDate
                                binding.ticketNumber.text = ticketNo
                                binding.ticketType.text = ticketType
                                binding.siteName.text = siteName


                                //ticketAssignedList.add(AssignTicketResponse(clientName,siteName,ticketNo,ticketType,ticketCategory))
                            }


                        } catch (e: JSONException) {
                            CustomToast.showToast(this@TicketDetail, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@TicketDetail, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@TicketDetail, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@TicketDetail, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
               // binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@TicketDetail, "Failure: ${t.message}")
            }
        })
    }

    private fun decodeBase64AndSetImage(base64Str: String, imageView: ImageView) {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        imageView.setImageBitmap(bitmap)

    }




}