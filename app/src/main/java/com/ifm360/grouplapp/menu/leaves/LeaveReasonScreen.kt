package com.ifm360.grouplapp.menu.leaves

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.DatePicker
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityLeaveScreenBinding
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LeaveReasonScreen : AppCompatActivity(), DatePickerDialog.OnDateSetListener {
    private lateinit var binding: ActivityLeaveScreenBinding
    private lateinit var retrofitInstance: ApiInterface
    private var leaveType: String? = null
    private var reasonDetail = ""
    private var startDateTextView: TextView? = null
    private var endDateTextView: TextView? = null
    private var startDatePickerDialog: DatePickerDialog? = null
    private var endDatePickerDialog: DatePickerDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_leave_screen)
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
        retrofitInstance = RetrofitInstance.apiInstance
        startDateTextView = binding.startDateTv
        endDateTextView = binding.endDateTv
        //reasonDetail = binding.leaveReasoneT.text.toString()

        binding.btnContinue.setOnClickListener {
            if (binding.sickCheck.isChecked || binding.familyCheck.isChecked || binding.otherCheck.isChecked) {
               // reasonDetail = binding.leaveReasoneT.text.toString()
                val intent = Intent(this, LeaveDateScreen::class.java)
                intent.putExtra("leave", leaveType)
                intent.putExtra("reasonDetail",reasonDetail)
                println("leaveReasomss $reasonDetail")
                startActivity(intent)
            } else {
                CustomToast.showToast(this@LeaveReasonScreen, "Please select an option")
            }


           /* if (binding.sickCheck.isChecked || binding.familyCheck.isChecked || binding.otherCheck.isChecked) {
                if(startDateTextView!!.text.toString() == "Start Date" || endDateTextView!!.text.toString() == "End Date" ){
                    CustomToast.showToast(this@LeaveReasonScreen,"Please Select Date")
                }else {
                    applyLeave()
                }
            } else {
                CustomToast.showToast(this@LeaveReasonScreen, "Please select an option")
            }*/
        }

       // binding.reasonEdt.visibility = View.GONE
        binding.sickCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                //resetCheckboxesAndViews()
                binding.familyCheck.isChecked = false
                binding.otherCheck.isChecked = false
                binding.btnContinue.setBackgroundResource(R.drawable.button_back)
                binding.btnContinue.setTextColor(resources.getColor(R.color.white))
                binding.reasonEdt.visibility = View.GONE
                binding.leaveReasoneT.clearFocus()
                binding.leaveReasoneT.text = null
                leaveType = "CL"
                reasonDetail = "Casual Leave"
            }
        }

        binding.familyCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
               // resetCheckboxesAndViews()
                binding.sickCheck.isChecked = false
                binding.otherCheck.isChecked = false
                binding.btnContinue.setBackgroundResource(R.drawable.button_back)
                binding.btnContinue.setTextColor(resources.getColor(R.color.white))
                binding.reasonEdt.visibility = View.GONE
                binding.leaveReasoneT.text = null
                leaveType = "EL"
                reasonDetail = "Earn Leave"
            }
        }

        binding.otherCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.sickCheck.isChecked = false
                binding.familyCheck.isChecked = false
                binding.btnContinue.setBackgroundResource(R.drawable.button_back)
                binding.btnContinue.setTextColor(resources.getColor(R.color.white))
               // resetCheckboxesAndViews()
                binding.reasonEdt.visibility = View.VISIBLE
                reasonDetail = binding.leaveReasoneT.text.toString()
                leaveType = "Other Reason"

            }
        }
        binding.startDateLl.setOnClickListener {
            showStartDatePicker() // Pass true for start date
        }

        binding.endDateLl.setOnClickListener {
           showEndDatePicker() // Pass false for end date
        }
    }

    private fun showStartDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

        startDatePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val dateFormat = SimpleDateFormat("d MMM yy", Locale.getDefault())
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            val formattedDate = dateFormat.format(calendar.time)
            binding.startDateTv.text = formattedDate
        }, year, month, dayOfMonth)

        // Set minimum date to current date to disable selection of previous dates
        startDatePickerDialog?.datePicker?.minDate = System.currentTimeMillis() - 1000

        startDatePickerDialog?.show()
    }

    private fun showEndDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

        endDatePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val dateFormat = SimpleDateFormat("d MMM yy", Locale.getDefault())
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            val formattedDate = dateFormat.format(calendar.time)
            binding.endDateTv.text = formattedDate
        }, year, month, dayOfMonth)

        // Set minimum date to current date to disable selection of previous dates
        endDatePickerDialog?.datePicker?.minDate = System.currentTimeMillis() - 1000

        endDatePickerDialog?.show()
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        // Format the date
        val dateFormat = SimpleDateFormat("d MMM yy", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.set(year, month, dayOfMonth)
        val formattedDate = dateFormat.format(calendar.time)

        // Update the appropriate TextView based on whether it's the start date or end date
        if (startDateTextView != null && view == startDatePickerDialog!!.datePicker) {
            startDateTextView?.text = formattedDate
        } else if (endDateTextView != null && view == endDatePickerDialog!!.datePicker) {
            endDateTextView?.text = formattedDate
        }
    }



    private fun resetCheckboxesAndViews() {
        binding.sickCheck.isChecked = false
        binding.familyCheck.isChecked = false
        binding.otherCheck.isChecked = false
        binding.btnContinue.setBackgroundResource(R.drawable.button_back)
        binding.btnContinue.setTextColor(resources.getColor(R.color.white))
        binding.reasonEdt.visibility = View.GONE
    }

    private fun applyLeave() {
        retrofitInstance.applyForLeave(
            "sams",
            UserObject.userId,
            UserObject.locationAutoId,
            leaveType!!,
            reasonDetail,
            startDateTextView!!.text.toString(),
            endDateTextView!!.text.toString()
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        //CustomToast.showToast(this@BackGroundService,"Out OF Location")
                        println("Out OF RANGE")

                    } else {
                        //CustomToast.showToast(this@BackGroundService, "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {

                }
            })


    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

}