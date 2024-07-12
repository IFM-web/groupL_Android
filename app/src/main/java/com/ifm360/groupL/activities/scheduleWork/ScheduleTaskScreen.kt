package com.ifm360.groupL.activities.scheduleWork

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.groupL.MainActivity
import com.ifm360.groupL.R
import com.ifm360.groupL.RetrofitInstance
import com.ifm360.groupL.activities.checklists.checkListFm.QuestionListActivity
import com.ifm360.groupL.activities.checklists.checkListFm.ViewImagesAdapter
import com.ifm360.groupL.activities.tasks.CommonTask
import com.ifm360.groupL.activities.tasks.taskapi_response.GeoMappedSiteFmResponseItem
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponseItem
import com.ifm360.groupL.activities.tasks.taskapi_response.VisitTypeResponse
import com.ifm360.groupL.apiinterface.ApiInterface
import com.ifm360.groupL.databinding.ActivityScheduleTaskScreenBinding
import com.ifm360.groupL.shared_preference.SaveUsersInSharedPreference
import com.ifm360.groupL.toast.CustomToast
import com.ifm360.groupL.utils.GlobalLocation
import com.ifm360.groupL.utils.UserObject
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class ScheduleTaskScreen : AppCompatActivity() , OnTaskItemClick {
    private lateinit var binding: ActivityScheduleTaskScreenBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null
    private var siteSelect: String? = null
    private lateinit var siteNamesList: ArrayList<Pair<String, String>>
    private lateinit var siteList: ArrayList<String>
    private lateinit var retrofitInstance: ApiInterface
    private var selctedClientCode:String? = null
    private var asmtId = ""
    private var selectedAsmtId = ""
    private var selectedCompanyCode = ""
    private var selectedLocationId = ""

    private lateinit var previousTaskLists: ArrayList<TaskApiResponseItem>
    private lateinit var todoTaskList: ArrayList<TaskApiResponseItem>
    private lateinit var upComingTaskList: ArrayList<TaskApiResponseItem>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_task_profile_screen)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_schedule_task_screen)
        empId = intent.getStringExtra("empId")
        asmtId = intent.getStringExtra("asmtID").toString()

        //Initialization
        retrofitInstance = RetrofitInstance.apiInstance
        previousTaskLists = ArrayList()
        todoTaskList = ArrayList()
        upComingTaskList = ArrayList()
        siteList = ArrayList()
        siteNamesList = ArrayList()

        Log.d("TAGGGGGGGG", "onCreate: task profile screen...............$empId")

        /*binding.scheduleWorkBt.setOnClickListener {
            getTaskList()
        }*/

        binding.navIcon.setOnClickListener {
            val intent = Intent(this@ScheduleTaskScreen, MainActivity::class.java)
            startActivity(intent)
            finish()
        }


    }

    override fun onResume() {
        super.onResume()
        binding.progressBar.visibility = View.VISIBLE

        fetchClientSites(UserObject.locationAutoId,GlobalLocation.location.latitude ,GlobalLocation.location.longitude)



    }
    //vivek code
    private fun fetchClientSites(locationAutoid: String, latitude: String, longitude: String) {
        if (locationAutoid.isNotEmpty()) {
            retrofitInstance.getGeoMappedSitesFm("sams", locationAutoid, latitude, longitude)
                .enqueue(object : Callback<JsonElement?> {
                    override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {

                        if (response.isSuccessful) {
                            binding.progressBar.visibility = View.GONE
                            response.body()?.let { jsonElement ->
                                val type = object : TypeToken<List<GeoMappedSiteFmResponseItem>>() {}.type
                                val clientSites: List<GeoMappedSiteFmResponseItem> = Gson().fromJson(jsonElement, type)

                                // Check if the response contains the "No Site available" message
                                if (clientSites.isNotEmpty() && clientSites[0].MessageID == "0") {
                                    CustomToast.showToast(this@ScheduleTaskScreen,"No Site available within the current location !!")
                                    startActivity(Intent(this@ScheduleTaskScreen, MainActivity::class.java))
                                    finish()

                                } else {
                                    populateSpinner(clientSites)
                                }
                            } ?: run {
                                Toast.makeText(this@ScheduleTaskScreen, "Response is empty", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@ScheduleTaskScreen, MainActivity::class.java))
                                finish()
                            }
                        } else {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this@ScheduleTaskScreen, "Failed to fetch client sites", Toast.LENGTH_SHORT).show()
                            Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                            startActivity(Intent(this@ScheduleTaskScreen, MainActivity::class.java))
                            finish()
                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@ScheduleTaskScreen, "Network Error", Toast.LENGTH_SHORT).show()
                        Log.e("AttendRegularisation", "Error fetching client sites", t)
                    }
                })
        }
    }

    private fun populateSpinner(clientSites: List<GeoMappedSiteFmResponseItem>) {
        val siteNames = clientSites.map { it.SiteName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, siteNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = adapter
        binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val selectedSite = clientSites[position]
                selctedClientCode = selectedSite.ClientCode
                selectedAsmtId = selectedSite.AsmtId
                selectedLocationId = selectedSite.LocationAutoID
                selectedCompanyCode = selectedSite.CompanyCode


                getTaskList()

                println("selcted site and code $selectedSite $selctedClientCode")
                // Do something with the selected client code
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }
    }

    private fun getTaskList() {
        binding.taskListRcv.visibility = View.GONE
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.viewTodayScheduleWork(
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
                            val taskNameList = mutableListOf<TaskList>()

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val message = jsonObject.optString("Message")

                                if (message.isNotBlank()) {
                                    dialog()
                                  //  CustomToast.showToast(this@ScheduleTaskScreen,"You are not in the Geo location of the selected customer.")
                                    return // Stop processing further if there's an error message
                                }

                                val clientCode = jsonObject.optString("ClientCode")
                                val checkListName = jsonObject.optString("ChecklistName")
                                val checkListId = jsonObject.optString("ChecklistID")
                                val clientCodeName = jsonObject.optString("ClientCodeName")
                                val asmtIdTask = jsonObject.optString("AsmtID")

                                taskNameList.add(TaskList(clientCode,checkListName,checkListId,clientCodeName,asmtIdTask))
                            }

                            // Set up the RecyclerView with the images list
                            setupRecyclerView(taskNameList)

                        } catch (e: JSONException) {
                            CustomToast.showToast(this@ScheduleTaskScreen, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@ScheduleTaskScreen, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@ScheduleTaskScreen, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@ScheduleTaskScreen, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@ScheduleTaskScreen, "Failure: ${t.message}")
            }
        })
    }
    private fun setupRecyclerView(taskNameList: List<TaskList>) {
        binding.taskListRcv.layoutManager = LinearLayoutManager(this@ScheduleTaskScreen)
        binding.taskListRcv.adapter = TaskListAdapter(taskNameList,this@ScheduleTaskScreen)
        binding.taskListRcv.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
    }

    override fun onItemClick(task: TaskList) {
       println("selected clicked ${task.checklistId} ${task.clientCode}")

        if(task.clientCode == selctedClientCode && task.asmtID == selectedAsmtId){
            val intent = Intent(this@ScheduleTaskScreen, CheckListSwTask::class.java)
             intent.putExtra("clientCode",task.clientCode)
             intent.putExtra("checkListId",task.checklistId)
            intent.putExtra("asmtID",selectedAsmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            startActivity(intent)
        } else{
            dialog()
           // CustomToast.showToast(this@ScheduleTaskScreen,"You are not in the Geo location of the selected customer.")
        }

    }





    override fun onBackPressed() {
        val intent = Intent(this@ScheduleTaskScreen, MainActivity::class.java)
        startActivity(intent)
        finish()
        super.onBackPressed()
    }

    private fun dialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        val imgView:ImageView = dialog.findViewById(R.id.right)
        doneBtn.setText("OK")
        val reasonTv:TextView = dialog.findViewById(R.id.reasonTv)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonType: TextView = dialog.findViewById(R.id.reasonForLeave_txt)

        reasonType.visibility = View.GONE
        imgView.visibility = View.GONE
        reasonTv.visibility = View.GONE

        statusText.text = "You are not in the Geo location of the selected customer."


        doneBtn.setOnClickListener {
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }




}