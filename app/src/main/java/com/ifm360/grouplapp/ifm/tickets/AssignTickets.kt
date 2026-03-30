package com.ifm360.grouplapp.ifm.tickets

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityAssignTicketsBinding
import com.ifm360.grouplapp.databinding.ActivityScheduleTaskScreenBinding
import com.ifm360.grouplapp.databinding.ActivityTicketBinding
import com.ifm360.grouplapp.ifm.scheduleWork.CheckListSwTask
import com.ifm360.grouplapp.ifm.scheduleWork.TaskList
import com.ifm360.grouplapp.ifm.scheduleWork.TaskListAdapter
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class AssignTickets : AppCompatActivity() {
    private lateinit var binding: ActivityAssignTicketsBinding
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_assign_tickets)
        binding = ActivityAssignTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        getAssignTicketList()
        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@AssignTickets,TicketActivity::class.java))
            finish()
        }
    }

    private fun getAssignTicketList() {
        binding.assignTicketRcv.visibility = View.GONE
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getAssignedTicketList(
            "sams",
            UserObject.userId,

            ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                binding.progressBar.visibility = View.GONE // Hide progress bar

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
                                      CustomToast.showToast(this@AssignTickets,"No Assigned Tickets Are Available")
                                    return // Stop processing further if there's an error message
                                }

                                val clientName = jsonObject.optString("ClientName")
                                val siteName = jsonObject.optString("SiteName")
                                val ticketNo = jsonObject.optString("TicketNo")
                                val ticketType = jsonObject.optString("TicketType")
                                val ticketCategory = jsonObject.optString("TicketCategory")
                                val ticketDate = jsonObject.optString("AssignmentDate")

                                ticketAssignedList.add(AssignTicketResponse(clientName,siteName,ticketNo,ticketType,ticketCategory,ticketDate))
                            }

                            // Set up the RecyclerView with the images list
                            setupRecyclerView(ticketAssignedList)

                        } catch (e: JSONException) {
                            CustomToast.showToast(this@AssignTickets, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@AssignTickets, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@AssignTickets, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@AssignTickets, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@AssignTickets, "Failure: ${t.message}")
            }
        })
    }
    private fun setupRecyclerView(assignTicketList: List<AssignTicketResponse>) {
        binding.assignTicketRcv.layoutManager = LinearLayoutManager(this@AssignTickets)
        binding.assignTicketRcv.adapter = TicketAssignAdapter(assignTicketList)
        binding.assignTicketRcv.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
    }

}