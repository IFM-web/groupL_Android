package com.ifm360.grouplapp.menu.leaves

import com.ifm360.grouplapp.common.CustomDialogClass
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityLeaveDateScreenBinding
import com.google.gson.JsonElement
import com.ifm360.grouplapp.home.MainActivity
import com.prolificinteractive.materialcalendarview.CalendarDay
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LeaveDateScreen() : AppCompatActivity(), DateSelectedListener, MultipleDateSelectionListener {
    private val singleLeaveFragment by lazy { SingleLeaveFragment(this) }
    private val multipleLeaveFragment by lazy { MultipleLeaveFragment(this,) }
    private val longleaveFragment by lazy { LongLeaveFragment(this) }
    private lateinit var calendar: Calendar
    private lateinit var customDialog : CustomDialogClass
    private var selectedDate = ""
    private var selectedEndDate = ""
    private lateinit var retrofitInstance: ApiInterface
    var leaveType = ""
    var reasonDetail = ""
    var isMultipleDates = false
    var jsonArray = JSONArray()
    lateinit var transparentProgressDialog: TransparentProgressDialog


    private lateinit var binding: ActivityLeaveDateScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_leave_date_screen)
        ViewCompat.setOnApplyWindowInsetsListener(binding.leavetxtCL) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())

            view.setPadding(
                view.paddingLeft,
                statusBar.top,
                view.paddingRight,
                view.paddingBottom
            )

            insets
        }
        // Default fragment
        calendar = Calendar.getInstance()
        leaveType = intent.getStringExtra("leave").toString()
        reasonDetail = intent.getStringExtra("reasonDetail").toString()
        println("Reason Detail $reasonDetail")
        retrofitInstance = RetrofitInstance.apiInstance
       // longLeaveFragment.setCalendarUpdateListener(this)
        customDialog = CustomDialogClass(this)
        addFragment(singleLeaveFragment)
        // Set the listener in the appropriate fragment
        singleLeaveFragment.setDateSelectedListener(this)
        multipleLeaveFragment.setDateSelectionListener(this)
        longleaveFragment.setDateSelectedListener(this)

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        transparentProgressDialog.dismiss()


        binding.btnLeaveApprove.setOnClickListener {
            if(selectedDate == "" ){
                CustomToast.showToast(this@LeaveDateScreen, "Please select Date")
            }else {
                if(isMultipleDates){
                    applyMultipleLeave()
                }else {
                    applyLeave()
                }
            }


        }

        binding.singleLeave.setOnClickListener {
            updateButtonUI(binding.singleLeave)
            selectedDate = ""
            selectedEndDate = ""
            isMultipleDates = false
            addFragment(singleLeaveFragment)
        }

        binding.multipleLeave.setOnClickListener {
            updateButtonUI(binding.multipleLeave)
            selectedDate = ""
            selectedEndDate = ""
            isMultipleDates = true
            addFragment(multipleLeaveFragment)
        }

        binding.longLeave.setOnClickListener {
            updateButtonUI(binding.longLeave)
            selectedDate = ""
            selectedEndDate = ""
            isMultipleDates = true
            addFragment(longleaveFragment)

        }

    }


    private fun addFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.leaveFrameLayout, fragment)
            .commit()
    }

    private fun updateButtonUI(selectedButton: Button) {
        // Reset all buttons to default state
        resetButtonUI(binding.singleLeave)
        resetButtonUI(binding.multipleLeave)
        resetButtonUI(binding.longLeave)

        // Update the selected button's UI
        selectedButton.setBackgroundResource(R.drawable.button_back)
        selectedButton.setTextColor(resources.getColor(R.color.white))
    }

    private fun resetButtonUI(button: Button ) {
        button.setBackgroundResource(R.drawable.site_selection_back)
        button.setTextColor(resources.getColor(R.color.btn_continue))
    }


    private fun dialog(dateTxt:String,reasonTxt:String,apiMessage:String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
       // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val reasonText: TextView = dialog.findViewById(R.id.reasonForLeave_txt)
        val dateTextView:TextView = dialog.findViewById(R.id.dateText)
        val message:TextView = dialog.findViewById(R.id.no_of_daysLeave)

        dateTextView.text = dateTxt
        reasonText.text = reasonTxt
        message.text = apiMessage


        doneBtn.setOnClickListener {
            startActivity(Intent(this@LeaveDateScreen, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }
       /* crossDialog.setOnClickListener {
            dialog.dismiss()
        }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    override fun onResume() {
        super.onResume()
        Log.d("TARRRRRRRRRRRRRR", "onCreate: TRRRRRR............name ${UserObject.userNames}")
        Log.d("TARRRRRRRRRRRRRR", "onCreate: TRRRRRR............empid ${UserObject.userId}")
        Log.d("TARRRRRRRRRRRRRR", "onCreate: TRRRRRR............pin ${UserObject.userPin}")

    }
    override fun onBackPressed() {
       // startActivity(Intent(this@LeaveDateScreen, LeaveReasonScreen::class.java))
        super.onBackPressed()
    }

    override fun onDateSelected(date: Date? , endDate:Date?) {
        // Format the selected date
        if(date == null ){
            selectedDate = ""
        } else {
            selectedDate = formatDate(date!!)
            selectedEndDate = formatDate(endDate!!)
            if(selectedDate == selectedEndDate){
                selectedDate = formatDate(date!!)
                selectedEndDate = formatDate(endDate!!)
            }else {
                jsonArray = generateDateRangeJsonArray(selectedDate, selectedEndDate)
            }



            // Handle the formatted date here
            // For example:
            Log.d(
                "LeaveDateScreen",
                "Selected Date From Fragement: $selectedDate  $selectedEndDate"
            )
        }
    }


    fun generateDateRangeJsonArray(startDateStr: String, endDateStr: String): JSONArray {
        val jsonArray = JSONArray()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val startDate = sdf.parse(startDateStr)
        val endDate = sdf.parse(endDateStr)

        val calendar = Calendar.getInstance()
        calendar.time = startDate

        while (calendar.time <= endDate) {
            val jsonObj = JSONObject()
            jsonObj.put("EmployeeID", UserObject.userId)
            jsonObj.put("LocationAutoId", UserObject.locationAutoId)
            jsonObj.put("LeaveType", leaveType)
            jsonObj.put("LeaveReason", reasonDetail)
            jsonObj.put("FromDateTime", sdf.format(calendar.time))
            jsonObj.put("ToDateTime", sdf.format(calendar.time))
            jsonArray.put(jsonObj)
            calendar.add(Calendar.DATE, 1)
        }

        println("longjsonarray $jsonArray")

        return jsonArray

    }

    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(date)
    }

    private fun applyLeave() {
        transparentProgressDialog.show()
        retrofitInstance.applyForLeave(
            "sams",
            UserObject.userId,
            UserObject.locationAutoId,
            leaveType,
            reasonDetail,
            selectedDate!!,
            selectedEndDate!!
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        transparentProgressDialog.dismiss()
                        val jsonResponse = response.body()?.asJsonArray
                        if (jsonResponse != null && jsonResponse.size() > 0) {
                            val jsonObject = jsonResponse[0].asJsonObject
                            val message = jsonObject.get("Message").asString
                           // CustomToast.showToast(this@LeaveDateScreen, message)
                            dialog(selectedDate!!, reasonDetail,message)
                        } else {
                            CustomToast.showToast(this@LeaveDateScreen, "Unexpected Response Format")
                        }

                    } else {
                        transparentProgressDialog.dismiss()
                        CustomToast.showToast(this@LeaveDateScreen, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    transparentProgressDialog.dismiss()
                    CustomToast.showToast(this@LeaveDateScreen, "Request Failed: ${t.message}")
                }
            })
    }


    private fun applyMultipleLeave() {
        transparentProgressDialog.show()
        val jsonArrayString = jsonArray.toString()
        retrofitInstance.applyForMultipleLeave(
            "sams",
            jsonArrayString,
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        //CustomToast.showToast(this@BackGroundService,"Out OF Location")
                        println("Out OF RANGE")
                        val jsonResponse = response.body()?.asJsonArray
                        if (jsonResponse != null && jsonResponse.size() > 0) {
                            val jsonObject = jsonResponse[0].asJsonObject
                            val message = jsonObject.get("Message").asString
                            // CustomToast.showToast(this@LeaveDateScreen, message)
                            dialog(selectedDate!!, reasonDetail,message)
                        } else {
                            CustomToast.showToast(this@LeaveDateScreen, "Unexpected Response Format")
                        }

                    } else {
                        transparentProgressDialog.dismiss()
                        CustomToast.showToast(this@LeaveDateScreen, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    transparentProgressDialog.dismiss()
                }
            })


    }

    override fun onDatesSelected(selectedDates: Set<CalendarDay>) {
        jsonArray = generateJSONArray(selectedDates)
        selectedDate = selectedDates.toString()
        println("jsonArray Multiple $jsonArray")
    }
    private fun generateJSONArray(selectedDates: Set<CalendarDay>): JSONArray {
        val leaveEntries = selectedDates.map { date ->
            // Create LeaveEntry objects here
            LeaveEntry(
                UserObject.userId,
                UserObject.locationAutoId,
                leaveType,
                reasonDetail,
                formatDate(date),
                formatDate(date),
            )
        }
        val jsonArray = JSONArray()
        leaveEntries.forEach { leaveEntry ->
            val jsonObject = JSONObject()
            jsonObject.put("EmployeeID", leaveEntry.employeeID)
            jsonObject.put("LocationAutoId", leaveEntry.locationAutoId)
            jsonObject.put("LeaveType", leaveEntry.leaveType)
            jsonObject.put("LeaveReason", leaveEntry.leaveReason)
            jsonObject.put("FromDateTime", leaveEntry.fromDateTime)
            jsonObject.put("ToDateTime", leaveEntry.toDateTime)
            // Add other fields to the jsonObject
            jsonArray.put(jsonObject)
        }
        return jsonArray
    }
    private fun formatDate(calendarDay: CalendarDay): String {
        val calendar = Calendar.getInstance()
        calendar.set(calendarDay.year, calendarDay.month-1, calendarDay.day)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }
    data class LeaveEntry(
        val employeeID: String,
        val locationAutoId: String,
        val leaveType: String,
        val leaveReason: String,
        val fromDateTime: String,
        val toDateTime: String
    )


}
