package com.ifm360.grouplapp.task

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponse
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponseItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityLeaveStatusBinding
import com.ifm360.grouplapp.databinding.ActivityTaskProfileScreenBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskProfileScreen : AppCompatActivity() {
    private lateinit var binding: ActivityTaskProfileScreenBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null
    private var siteSelect: String? = null
    private lateinit var siteNamesList: ArrayList<Pair<String, String>>
    private lateinit var siteList: ArrayList<String>
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var previousTaskLists: ArrayList<TaskApiResponseItem>
    private lateinit var todoTaskList: ArrayList<TaskApiResponseItem>
    private lateinit var upComingTaskList: ArrayList<TaskApiResponseItem>

    private var isExecutionTask: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_task_profile_screen)

        binding = ActivityTaskProfileScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        empId = intent.getStringExtra("empId")
        isExecutionTask = intent.getBooleanExtra("isExecutionTask",false)

        //Initialization
        retrofitInstance = RetrofitInstance.apiInstance
        previousTaskLists = ArrayList()
        todoTaskList = ArrayList()
        upComingTaskList = ArrayList()
        siteList = ArrayList()
        siteNamesList = ArrayList()

        Log.d("TAGGGGGGGG", "onCreate: task profile screen...............$empId")

        val imagePath = SaveUsersInSharedPreference.getProfileImagePath(this@TaskProfileScreen)
        if (!imagePath.isNullOrEmpty()) {
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.profilePic.setImageBitmap(bitmap)

            }
        }

        onBackPressedDispatcher.addCallback(
            this@TaskProfileScreen,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    val intent = Intent(this@TaskProfileScreen, MainActivity::class.java)
                    intent.putExtra("mPIN", pin)
                    intent.putExtra("empName", empName)
                    intent.putExtra("empId", empId)
                    startActivity(intent)




                }
            })


    }

    override fun onResume() {
        super.onResume()
        binding.progressBar.visibility = View.VISIBLE

        for (users in SaveUsersInSharedPreference.getList(this@TaskProfileScreen)) {
            if (users.empId == UserObject.userId) {
                binding.userId.text = users.empId
                binding.userName.text = users.userName
                empName = users.userName
                pin = users.pin
                binding.designation.text = users.designation
            }
        }
        getSitesFromServer(UserObject.locationAutoId, UserObject.userId)

        binding.previousTask.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE

            if (previousTaskLists.isNotEmpty()) {
                makeButtonHighlighted(binding.previousTask)
                makeButtonNonHighlighted(binding.todoTask)
                makeButtonNonHighlighted(binding.upComingTask)
                addFragment(PreviousTaskFragment(siteSelect.toString(), previousTaskLists))
                binding.progressBar.visibility = View.GONE

            } else {

                addFragment(PreviousTaskFragment(siteSelect.toString(), ArrayList()))
                binding.progressBar.visibility = View.GONE

            }
            binding.progressBar.visibility = View.GONE


        }
        binding.todoTask.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            makeButtonHighlighted(binding.todoTask)
            makeButtonNonHighlighted(binding.previousTask)
            makeButtonNonHighlighted(binding.upComingTask)


            val listToSend = if (todoTaskList.isNotEmpty()) todoTaskList else ArrayList()

            // Call the safe static constructor!
            val fragment = TodoTaskFragment.newInstance(siteSelect.toString(), listToSend,isExecutionTask)
            addFragment(fragment)

            binding.progressBar.visibility = View.GONE

           /* if (todoTaskList.isNotEmpty()) {
                makeButtonHighlighted(binding.todoTask)
                makeButtonNonHighlighted(binding.previousTask)
                makeButtonNonHighlighted(binding.upComingTask)
                addFragment(TodoTaskFragment())
                binding.progressBar.visibility = View.GONE

            } else {
                addFragment(TodoTaskFragment())
                binding.progressBar.visibility = View.GONE
            }
            binding.progressBar.visibility = View.GONE*/
        }
        binding.upComingTask.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE

            makeButtonHighlighted(binding.upComingTask)
            makeButtonNonHighlighted(binding.todoTask)
            makeButtonNonHighlighted(binding.previousTask)

            val listToSend = if (upComingTaskList.isNotEmpty()) upComingTaskList else ArrayList()

            // Call the safe static constructor!
            val fragment = UpComingTaskFragment.newInstance(siteSelect.toString(), listToSend,isExecutionTask)
            addFragment(fragment)

            binding.progressBar.visibility = View.GONE
        }


    }

    private fun addFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.task_FrameLayout, fragment)
            .commit()

    }

    private fun makeButtonHighlighted(textview: TextView) {
        textview.setBackgroundResource(R.drawable.button_back)
        textview.setTextColor(resources.getColor(R.color.white))
    }

    private fun makeButtonNonHighlighted(textview: TextView) {
        textview.setBackgroundResource(R.drawable.task_buttons_back_white)
        textview.setTextColor(resources.getColor(R.color.taskButton))
    }




    fun getCurrentTimeFormatted(): String {
        val currentTime = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(currentTime)
    }

    fun getFutureTimeFormatted(hoursToAdd: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd)
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

    fun timeToSeconds(time: String?): Long {
        if (time == null) {
            return -1
        }
        val parts = time.split(":")
        if (parts.size == 3) {
            val hours = parts[0].toLong()
            val minutes = parts[1].toLong()
            val seconds = parts[2].toLong()

            return hours * 3600 + minutes * 60 + seconds
        } else {
            return -1
        }
    }


    private fun getTasksList() {
        previousTaskLists.clear()
        todoTaskList.clear()
        upComingTaskList.clear()
        Log.d("TASSSSKKKK", "onResponse:...............task api $siteSelect")

        var fakerList = ArrayList<TaskApiResponseItem>()
        retrofitInstance.getTourTasks("sams", siteSelect.toString()).enqueue(object : Callback<TaskApiResponse?> {
            override fun onResponse(
                call: Call<TaskApiResponse?>,
                response: Response<TaskApiResponse?>
            ) {
                if (response.isSuccessful) {

                    var currentTime = getCurrentTimeFormatted()
                    var currentTimeInSeconds = timeToSeconds(currentTime)
                    var afterTime = getFutureTimeFormatted(2)
                    var afterTimeInSeconds = timeToSeconds(afterTime)

                    Log.d("TASSSSKKKK", "onResponse:...............task api called here 1")

                    val responseBodySize = response.body()?.size

                    if (responseBodySize != null && responseBodySize > 0) {
                        Log.d("TASSSSKKKK", "onResponse:...............task api called here 2")

                        for (i in 0 until responseBodySize) {
                            var fromTimeInSeconds = timeToSeconds(response.body()?.get(i)?.FromTime)
                            val toTimeInSeconds = timeToSeconds(response.body()?.get(i)?.ToTime)


                            if (fromTimeInSeconds < currentTimeInSeconds && toTimeInSeconds > currentTimeInSeconds) {

                                todoTaskList.add(response.body()!![i])
                                fakerList.add(response.body()!![i])

                            } else if (fromTimeInSeconds < currentTimeInSeconds) {
                                previousTaskLists.add(response.body()!![i])
                                fakerList.add(response.body()!![i])

                            } else {
                                upComingTaskList.add(response.body()!![i])
                                fakerList.add(response.body()!![i])

                            }
                        }

                        Log.d("PREE", "onResponse_T:$todoTaskList ")
                        Log.d("PREE", "onResponse_U:$upComingTaskList")
                        Log.d("PREE", "onResponse_P:$previousTaskLists ")




                        binding.upComingTask.isClickable = !upComingTaskList.isEmpty()


                        if (previousTaskLists.isEmpty()) {
                            binding.previousTask.isClickable = false
                            Log.d("PREE", "onResponse_P:mee called 1 ")

                        } else {
                            if (previousTaskLists.get(0).TourDesc == null) {
                                binding.previousTask.isClickable = false
                                Log.d("PREE", "onResponse_P:mee called 3 ")
                            } else {
                                binding.previousTask.isClickable = true
                                Log.d("PREE", "onResponse_P:mee called 2 ")
                            }
                        }
                        if (todoTaskList.isEmpty()) {
                            CustomToast.showToast(this@TaskProfileScreen, "No Checklist Found For This Site")
                            addFragment(TodoTaskFragment())
                            binding.todoTask.isClickable = false
                            binding.progressBar.visibility = View.GONE

                        } else {

                            val fragment = TodoTaskFragment.newInstance(siteSelect.toString(), todoTaskList, isExecutionTask)
                            addFragment(fragment)

                        }
                        binding.progressBar.visibility = View.GONE
                    } else {
                        CustomToast.showToast(this@TaskProfileScreen, "No Checklist Found For This Site")
                        binding.progressBar.visibility = View.GONE

                    }
                } else {
                    previousTaskLists.clear()
                    todoTaskList.clear()
                    upComingTaskList.clear()
                  //  addFragment(TodoTaskFragment(siteSelect.toString(), todoTaskList))
                    CustomToast.showToast(this@TaskProfileScreen, "No Checklist Found For This Site")
                    binding.progressBar.visibility = View.GONE



                }
            }

            override fun onFailure(call: Call<TaskApiResponse?>, t: Throwable) {
                CustomToast.showToast(this@TaskProfileScreen, t.localizedMessage)
                binding.progressBar.visibility = View.GONE

            }
        })
    }

    fun setSiteSelection(
        userId: String,
        sites: ArrayList<String>
    ) {
        val _SiteList = ArrayList<String>()
        _SiteList.clear()
        _SiteList.addAll(sites)

        val adapterSelectionShift = ArrayAdapter(
            this@TaskProfileScreen,
            com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
            ArrayList<String>()
        )

        for (site in SaveUsersInSharedPreference.getCurrentUserShifts(this@TaskProfileScreen, userId)) {
            if (sites.contains(site.site)) {
                _SiteList.clear()
                _SiteList.add(site.site)
            }
        }
        adapterSelectionShift.addAll(_SiteList)

        adapterSelectionShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = adapterSelectionShift

        binding.spinnerSelectSite.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedItem = parent?.getItemAtPosition(position)
                    if (selectedItem != null) {

                        val mSelectedSite = getClientCodeBySiteName(selectedItem.toString())
                        siteSelect = mSelectedSite


                        previousTaskLists.clear()
                        todoTaskList.clear()
                        upComingTaskList.clear()
                        getTasksList()

                        Log.d("TAGGGGG", "onItemSelected: this condition $mSelectedSite")
                    } else {
                        Log.d("TAGGGGG", "onItemSelected: this condition null")

                        siteSelect == ""
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    parent?.let {
                        if (it.count > 0) {
                            siteSelect = it.getItemAtPosition(0).toString()
                        }
                    }
                }
            }
    }

    fun getClientCodeBySiteName(clientSiteName: String): String? {
        for (pair in siteNamesList) {
            if (pair.first == clientSiteName) {
                return pair.second // Return ClientCode if ClientSiteName matches
            }
        }
        return null // Return null if no match is found
    }

    private fun getSitesFromServer(
        locationAutoid: String,
        userId: String
    ) {
        siteList.clear()
        retrofitInstance.getGeoMappedSites(
            "sams", UserObject.userId, locationAutoid
        ).enqueue(object : Callback<GeoMappedResponse?> {
            override fun onResponse(
                call: Call<GeoMappedResponse?>,
                response: Response<GeoMappedResponse?>
            ) {
                if (response.isSuccessful) {

                    val sizes = response.body()?.size?.minus(1)
                    for (i in 0..sizes!!) {
                        siteList.add(response.body()!!.get(i).ClientSiteName)

                        siteNamesList.add(
                            response.body()?.get(i)!!.ClientSiteName to response.body()
                                ?.get(i)!!.ClientCode
                        )
                    }
                    Log.d("TAGGGGGGGGGGGGG", "onResponse: this is site list..............$siteList")
                    CommonClass.LocationAutoID = locationAutoid
                    setSiteSelection(userId, siteList)
                }
            }

            override fun onFailure(
                call: Call<GeoMappedResponse?>,
                t: Throwable
            ) {

            }
        })
    }
}