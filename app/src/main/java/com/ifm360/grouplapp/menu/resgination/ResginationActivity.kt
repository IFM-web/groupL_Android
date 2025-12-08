package com.ifm360.grouplapp.menu.resgination

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityResginationBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ResginationActivity : AppCompatActivity() {
    lateinit var binding: ActivityResginationBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var resignSignature: SignaturePad

    private var reasonList = mutableListOf<String>()
    private var selectedReason: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityResginationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        retrofitInstance = RetrofitInstance.apiInstance
        resignSignature = binding.signaturePad

        setupUI()
        getResignationReason()
    }

    private fun setupUI() {
        // Set today's date
        val currentDate = Calendar.getInstance().time
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
      ///  binding.startDateTv.text = sdf.format(currentDate)

        // Date Picker (with min date = 1 month from today)
        binding.startDateLl.setOnClickListener {
            showDatePickerDialog()
        }

        // Clear signature
        binding.clearSignature.setOnClickListener {
            resignSignature.clear()
        }

        // Submit button validation
        binding.btnContinue.setOnClickListener {
            validateAndSubmit()
        }
        binding.navIcon.setOnClickListener {
            onBackPressed()

        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                val formattedDate = String.format(
                    "%02d %s %04d",
                    selectedDay,
                    getMonthAbbreviation(selectedMonth),
                    selectedYear
                )
                binding.startDateTv.text = formattedDate
            },
            year, month, day
        )

        // Set min date = one month after today
        val minDate = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
        }
        datePickerDialog.datePicker.minDate = minDate.timeInMillis

        datePickerDialog.show()
    }

    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }

    private fun getResignationReason() {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.getResignationReason("sams")
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarAr.visibility = View.GONE
                    try {
                        val jsonArray = response.body()?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            reasonList.clear()
                            for (item in jsonArray) {
                                val reason = item.asJsonObject["Reason"]?.asString ?: continue
                                reasonList.add(reason)
                            }

                            setupReasonSpinner()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(
                            this@ResginationActivity,
                            "Some error occurred while loading reasons"
                        )
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(
                        this@ResginationActivity,
                        "Failed to fetch reasons"
                    )
                }
            })
    }

    private fun setupReasonSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            reasonList
        )
        binding.spinnerSelectReason.adapter = adapter

        binding.spinnerSelectReason.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedReason = reasonList[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedReason = null
                }
            }
    }

    private fun validateAndSubmit() {
        val selectedDate = binding.startDateTv.text.toString()
        val signatureBitmap = resignSignature.signatureBitmap

        when {
            selectedReason.isNullOrEmpty() -> {
                CustomToast.showToast(this, "Please select a resignation reason")
            }

            selectedDate.equals("Select Date", true) -> {
                CustomToast.showToast(this, "Please select a valid date")
            }

            resignSignature.isEmpty -> {
                CustomToast.showToast(this, "Please enter your signature")
            }

            else -> {
                val encodedSignature = encodeToBase64(signatureBitmap)
                applyResignation(selectedReason!!, selectedDate, encodedSignature)
            }
        }
    }

    private fun encodeToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun applyResignation(reason: String, date: String, signature: String) {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.applyResignation(
            "sams",
            UserObject.locationAutoId,
            UserObject.userId,
            signature,
            reason, date,
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarAr.visibility = View.GONE
                    try {
                        val jsonArray = response.body()?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val message = jsonArray[0].asJsonObject["Message"]?.asString
                          ///  CustomToast.showToast(this@ResginationActivity, message ?: "Submitted successfully")
                            dialog(message.toString())
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResginationActivity, "Something went wrong, try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@ResginationActivity, "Failed to submit resignation")
                }
            })
    }
    private fun dialog(apiMessage:String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val reasonText: TextView = dialog.findViewById(R.id.reasonForLeave_txt)
        // val dateTextView: TextView = dialog.findViewById(R.id.dateText)
        val message: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val otherTv: TextView = dialog.findViewById(R.id.reasonTv)

        otherTv.visibility = View.GONE

        // dateTextView.text = dateTxt
        reasonText.visibility = View.GONE
        message.text = apiMessage


        doneBtn.setOnClickListener {
            onBackPressed()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@ResginationActivity, ApplyResignationActivity::class.java))
            finish()
    }
}
