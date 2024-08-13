package com.ifm360.grouplapp.ifm

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.ifm.visits.QuestionListActivity
import com.ifm360.grouplapp.ifm.scheduleWork.ScheduleTaskScreen
import com.ifm360.grouplapp.ifm.scheduleWork.GeoMappedSiteFmResponseItem
import com.ifm360.grouplapp.ifm.tickets.TicketActivity
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.FragmentMytaskBinding
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MyTaskFragment : Fragment() {
    private lateinit var binding: FragmentMytaskBinding
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null
    private var siteSelect: String? = null
    private lateinit var siteNamesList: ArrayList<Pair<String, String>>
    private lateinit var siteList: ArrayList<String>
    private lateinit var retrofitInstance: ApiInterface
    private var selctedClientCode = ""
    private var selectedAssmtId= ""
    private var selectedCompanyCode = ""
    private var selectedLocationId = ""
    private var designation = ""


    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): MyTaskFragment {
            val fragment = MyTaskFragment()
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
            pin = it.getString(ARG_PIN)
            empId = it.getString(ARG_EMP_ID)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_mytask, container, false)
        retrofitInstance = RetrofitInstance.apiInstance

        for (users in SaveUsersInSharedPreference.getList(requireContext())) {
            if (users.empId == UserObject.userId) {
                binding.userId.text = users.empId
                binding.userName.text = users.userName
                empName = users.userName
                pin = users.pin
                binding.designation.text = users.designation
                designation = users.designation
            }
        }

        binding.todoTask.setOnClickListener {
            val intent = Intent(requireContext(), ScheduleTaskScreen::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            startActivity(intent)

        }
        binding.ticketGen.setOnClickListener {
            val intent = Intent(requireContext(), TicketActivity::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            startActivity(intent)

        }


        binding.previousTask.setOnClickListener {

            if (designation == "Auditor" || designation == "Field Officer" || designation == "Operation Manager") {
                fetchVisitTypes { visitTypes ->
                    // Inflate the dialog layout
                    binding.progressBar.visibility = View.GONE
                    val inflater = LayoutInflater.from(requireContext())
                    val dialogView = inflater.inflate(R.layout.spinner_dialogbox, null)
                    // Set up the Spinner
                    val spinner: Spinner = dialogView.findViewById(R.id.dialog_spinner)
                    val checklistHeaders = visitTypes.map { it.ChecklistHeader }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, checklistHeaders)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter

                    // Build and show the dialog
                    val dialog = AlertDialog.Builder(requireContext())
                        .setTitle("Select Visit Type")
                        .setView(dialogView)
                        .setPositiveButton("OK") { dialogInterface, _ ->
                            val selectedPosition = spinner.selectedItemPosition
                            val selectedVisitType = visitTypes[selectedPosition]
                            val selectedChecklistHeader = selectedVisitType.ChecklistHeader
                            val selectedAutoID = selectedVisitType.AutoID
                            println("selected types $selectedVisitType $selectedChecklistHeader $selectedAutoID")

                            // Handle the selected type
                            val intent = Intent(requireContext(), QuestionListActivity::class.java)
                            intent.putExtra("clientCode", selctedClientCode)
                            intent.putExtra("visitType", selectedChecklistHeader)
                            intent.putExtra("autoID", selectedAutoID)
                            intent.putExtra("asmtID",selectedAssmtId)
                            intent.putExtra("locationId",selectedLocationId)
                            intent.putExtra("companyCode",selectedCompanyCode)
                            println("Ccc $selctedClientCode $selectedChecklistHeader $selectedAutoID $selectedAssmtId $selectedCompanyCode $selectedLocationId" )
                            startActivity(intent)
                            dialogInterface.dismiss()
                        }
                        .setNegativeButton("Cancel") { dialogInterface, _ ->
                            dialogInterface.dismiss()
                        }
                        .create()

                    dialog.show()
                }
            } else {
                if (designation == "Regional Manager" || designation == "Branch Manager" || designation == "Head of Operations"
                    || designation  == "Chief Solution Officer" ||designation  == "Managing Director" ){
                    val intent = Intent(requireContext(), CommonTask::class.java)
                    intent.putExtra("clientCode", selctedClientCode)
                    intent.putExtra("asmtID",selectedAssmtId)
                    intent.putExtra("locationId",selectedLocationId)
                    intent.putExtra("companyCode",selectedCompanyCode)
                    startActivity(intent)
                } else {

                    CustomToast.showToast(requireContext(),"No Visit  is created for this customer..")
                }

            }
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        fetchClientSites(UserObject.locationAutoId, GlobalLocation.location.latitude, GlobalLocation.location.longitude)
    }

    private fun fetchClientSites(locationAutoid: String, latitude: String, longitude: String) {
        if (locationAutoid.isNotEmpty()) {
            retrofitInstance.getGeoMappedSitesFm("sams", locationAutoid, latitude, longitude)
                .enqueue(object : Callback<JsonElement?> {
                    override fun onResponse(call: Call<JsonElement?>, response: Response<JsonElement?>) {
                        binding.progressBar.visibility = View.GONE
                        if (response.isSuccessful) {
                            response.body()?.let { jsonElement ->
                                val type = object : TypeToken<List<GeoMappedSiteFmResponseItem>>() {}.type
                                val clientSites: List<GeoMappedSiteFmResponseItem> = Gson().fromJson(jsonElement, type)

                                // Check if the response contains the "No Site available" message
                                if (clientSites.isNotEmpty() && clientSites[0].MessageID == "0") {
                                    if (isAdded) {
                                        CustomToast.showToast(requireContext(), "No Site available within the current location !!")
                                    }
                                } else {
                                    if (isAdded) {
                                        populateSpinner(clientSites)
                                    }
                                }
                            } ?: run {
                                if (isAdded) {
                                    CustomToast.showToast(requireContext(), "Response is empty")
                                    //parentFragmentManager.popBackStack()
                                }
                            }
                        } else {
                            if (isAdded) {
                                CustomToast.showToast(requireContext(), "Failed to fetch client sites")
                                Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                                //parentFragmentManager.popBackStack()
                            }
                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                        if (isAdded) {
                            Toast.makeText(requireContext(), "Server Error", Toast.LENGTH_SHORT).show()
                            binding.progressBar.visibility = View.GONE
                        }
                    }
                })
        }
    }

    private fun populateSpinner(clientSites: List<GeoMappedSiteFmResponseItem>) {
        if (isAdded) {
            val siteNames = clientSites.map { it.SiteName }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, siteNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerSelectSite.adapter = adapter
            binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                    val selectedSite = clientSites[position]
                    selctedClientCode = selectedSite.ClientCode
                    selectedAssmtId = selectedSite.AsmtId
                    selectedCompanyCode = selectedSite.CompanyCode
                    selectedLocationId = selectedSite.LocationAutoID


                    println("selected site and code $selectedSite $selctedClientCode $selectedAssmtId")
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Do nothing
                }
            }
        }
    }

    private fun fetchVisitTypes(callback: (List<VisitTypeResponse>) -> Unit) {
        println("selectedCleidCde $selctedClientCode")
        if (selctedClientCode == "") {
            CustomToast.showToast(requireContext(), "No Visit  is created for this customer..")
        } else {

            retrofitInstance.getVisitTypeFm("sams", selctedClientCode!!, designation,selectedAssmtId)
                .enqueue(object : Callback<JsonElement?> {
                    override fun onResponse(
                        call: Call<JsonElement?>,
                        response: Response<JsonElement?>
                    ) {
                        if (response.isSuccessful) {
                            response.body()?.let { jsonElement ->
                                val jsonArray = jsonElement.asJsonArray
                                val firstElement = jsonArray.firstOrNull()
                                if (firstElement != null && firstElement.isJsonObject) {
                                    val message = firstElement.asJsonObject["Message"]?.asString
                                    if (message == "Invalid Data !!") {
                                        if (isAdded) {
                                            Toast.makeText(
                                                requireContext(),
                                                "No Visit  is created for this customer..",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        val type =
                                            object : TypeToken<List<VisitTypeResponse>>() {}.type
                                        val visitTypes: List<VisitTypeResponse> =
                                            Gson().fromJson(jsonElement, type)
                                        if (isAdded) {
                                            callback(visitTypes)
                                        }
                                    }
                                } else {
                                    if (isAdded) {
                                        Toast.makeText(
                                            requireContext(),
                                            "Unexpected response format",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        } else {
                            if (isAdded) {
                                Toast.makeText(
                                    requireContext(),
                                    "Failed to fetch visit types",
                                    Toast.LENGTH_SHORT
                                ).show()
                                Log.e(
                                    "API Error",
                                    "Failed to fetch visit types: ${response.code()}"
                                )
                            }
                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                        if (isAdded) {
                            Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT)
                                .show()
                            Log.e("API Error", "Error fetching visit types", t)
                        }
                    }
                })
        }
    }



}
