package com.ifm360.grouplapp.menu.leaves

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.findNavController
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.FragmentLeaveBinding
import com.ifm360.grouplapp.databinding.FragmentMytaskBinding
import com.ifm360.grouplapp.home.HomeFragment
import com.ifm360.grouplapp.ifm.MyTaskFragment
import com.ifm360.grouplapp.ifm.MyTaskFragment.Companion
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.shiftwithtime_model.ShiftWithTimeResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class LeaveFragment : Fragment() {
    private lateinit var binding: FragmentLeaveBinding
    private var empName: String? = null
    private var empId: String? = null
    private var pin: String? = null
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var clientSitesAdapter: ArrayAdapter<String>
    private var clientSitesList: MutableList<String> = mutableListOf()
    private var clientSiteDataMap: MutableMap<String, Pair<String, String>> = mutableMapOf()
    private var selectedClientCode = ""
    private var selectedClientSiteName = ""
    private var selectedAsmtId= ""
    private lateinit var shiftAdapter: ArrayAdapter<String>
    private var shiftList: MutableList<String> = mutableListOf()
    private var shiftDetailsMap: MutableMap<String, String> = mutableMapOf()
    private var shiftCode = ""
    private var selectedshiftDetail = ""

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): LeaveFragment {
            val fragment = LeaveFragment()
            val args = Bundle()
            args.putString(ARG_PIN, pin)
            args.putString(ARG_EMP_ID, empId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pin = it.getString(LeaveFragment.ARG_PIN)
            empId = it.getString(LeaveFragment.ARG_EMP_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_leave, container, false)
        retrofitInstance = RetrofitInstance.apiInstance

        setupViews()
        fetchClientSites(UserObject.locationAutoId, UserObject.userId)









        return binding.root



    }

    private fun setupViews() {
        clientSitesAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, clientSitesList)
        clientSitesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = clientSitesAdapter


        shiftAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, shiftList)
        shiftAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectShift.adapter = shiftAdapter

        // Initialize the start date TextView with today's date
        val currentDate = Calendar.getInstance().time
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val formattedDate = sdf.format(currentDate)
        binding.startDateTv.text = formattedDate

        binding.startDateLl.setOnClickListener {
            showDatePickerDialog()
        }

        binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedClientSite = clientSitesList[position]
                val pair = clientSiteDataMap[selectedClientSite]
                pair?.let { data ->
                    val (asmtId, clientCode) = data
                    Log.d("TAG", "Selected Client Site: $selectedClientSite, AsmtId: $asmtId, ClientCode: $clientCode")
                    selectedClientCode = clientCode
                    selectedAsmtId =asmtId
                    selectedClientSiteName = selectedClientSite
                    fetchShifts(selectedClientCode, selectedAsmtId)
                    // Perform further actions based on selection
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }

        binding.spinnerSelectShift.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedShiftCode = shiftList[position]
                val shiftDetails = shiftDetailsMap[selectedShiftCode]
                shiftCode = selectedShiftCode
                selectedshiftDetail = shiftDetails!!
                Log.d("TAG", "Selected Shift Code: $selectedShiftCode, Shift Details: $shiftDetails")
                // Perform further actions based on selected shift
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnContinue.setOnClickListener {
            if(binding.checkTime.text.toString().equals("") || binding.checkOutTime.text.toString().equals("")){
                CustomToast.showToast(requireContext(), "Fill All the details!!")
            } else {
                println("submit data ${binding.checkTime.text.toString()} ${binding.checkOutTime.text} ${binding.startDateTv.text} ${UserObject.userId} ${UserObject.userNames} ${UserObject.designation}")
                binding.progressBarAr.visibility =View.VISIBLE
                applyAttendanceRegularlisation(selectedClientCode,selectedClientSiteName,selectedAsmtId,binding.startDateTv.text.toString(),binding.checkTime.text.toString(),binding.checkOutTime.text.toString())
            }

        }


    }
    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                // Format the date as dd MMM yyyy
                val formattedDate = String.format("%02d %s %04d", selectedDay, getMonthAbbreviation(selectedMonth), selectedYear)
                binding.startDateTv.text = formattedDate
            },
            year, month, day
        )

        // Set the minimum date to today
        // datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }

    private fun fetchClientSites(locationAutoid: String, userId: String) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            retrofitInstance.getGeoMappedSites("sams", userId, locationAutoid)
                .enqueue(object : Callback<GeoMappedResponse?> {
                    override fun onResponse(
                        call: Call<GeoMappedResponse?>,
                        response: Response<GeoMappedResponse?>
                    ) {
                        if (response.isSuccessful) {
                            response.body()?.let { list ->
                                for (item in list) {
                                    val clientSiteName = item.ClientSiteName
                                    val asmtId = item.AsmtId
                                    val clientCode = item.ClientCode
                                    clientSitesList.add(clientSiteName)
                                    clientSiteDataMap[clientSiteName] = Pair(asmtId, clientCode)
                                }
                                clientSitesAdapter.notifyDataSetChanged()
                            }
                        } else {
                            Toast.makeText(requireContext(), "Failed to fetch client sites", Toast.LENGTH_SHORT).show()
                            Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<GeoMappedResponse?>, t: Throwable) {
                        Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
                        Log.e("AttendRegularisation", "Error fetching client sites", t)
                    }
                })
        }
    }

    private fun fetchShifts(clientCode: String, asmtId: String) {
        retrofitInstance.getAttendancDailyWithShift("sams", clientCode, asmtId, UserObject.locationAutoId, UserObject.userId)
            .enqueue(object : Callback<ShiftWithTimeResponse?> {
                override fun onResponse(call: Call<ShiftWithTimeResponse?>, response: Response<ShiftWithTimeResponse?>) {
                    if (response.isSuccessful) {
                        response.body()?.let { list ->
                            shiftList.clear()
                            shiftDetailsMap.clear()
                            for (item in list) {
                                shiftList.add(item.ShiftCode!!)
                                shiftDetailsMap[item.ShiftCode] = item.ShiftDetails!!
                            }
                            shiftAdapter.notifyDataSetChanged()
                        }
                    } else {
                        Toast.makeText(requireContext(), "Failed to fetch shifts", Toast.LENGTH_SHORT).show()
                        Log.e("AttendRegularisation", "Failed to fetch shifts: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<ShiftWithTimeResponse?>, t: Throwable) {
                    Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show()
                    Log.e("AttendRegularisation", "Error fetching shifts", t)
                }
            })
    }

    private fun applyAttendanceRegularlisation(
        clientCode: String,
        siteName: String,
        asmtId: String,
        selectedDate: String,
        inTime: String,
        outTime: String
    ) {
        // Disable button and show progress bar
        binding.btnContinue.isClickable = false
        binding.progressBarAr.visibility = View.VISIBLE

        // Define the input and output date formats
        val inputDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) // Change this to the format of selectedDate
        val outputDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        // Initialize formatted date variable
        var formattedDate: String? = null

        try {
            // Parse the input date string to a Date object
            val date = inputDateFormat.parse(selectedDate)
            // Format the Date object to the desired output format
            formattedDate = outputDateFormat.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
            CustomToast.showToast(requireContext(), "Date format error")
            binding.btnContinue.isClickable = true
            binding.progressBarAr.visibility = View.GONE
            return
        }

        // Make the API call with formatted date
        retrofitInstance.applyForOutDuty(
            "sams",
            clientCode,
            asmtId,
            siteName,
            UserObject.userId,
            UserObject.userNames,
            UserObject.designation,
            UserObject.locationAutoId,
            formattedDate, // Use formattedDate here
            inTime,
            outTime,
            binding.remarks.text.toString(),
            shiftCode,
            selectedshiftDetail
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val jsonResponse = response.body()?.asJsonArray
                        if (jsonResponse != null && jsonResponse.size() > 0) {
                            val jsonObject = jsonResponse[0].asJsonObject
                            val message = jsonObject.get("Message").asString
                            binding.progressBarAr.visibility = View.GONE
                            binding.btnContinue.isClickable = true
                            dialog(message)
                        } else {
                            CustomToast.showToast(requireContext(), "Unexpected Response Format")
                        }
                    } else {
                        binding.progressBarAr.visibility = View.GONE
                        binding.btnContinue.isClickable = true
                        CustomToast.showToast(requireContext(), "Response Unsuccessful")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.btnContinue.isClickable = true
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(requireContext(), "Request Failed: ${t.message}")
                }
            })
    }
    private fun dialog(apiMessage:String) {
        val dialog = Dialog(requireContext())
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
            dialog.dismiss()
            binding.checkTime.setText("")
            binding.checkOutTime.setText("")
            binding.remarks.setText("")
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }


}