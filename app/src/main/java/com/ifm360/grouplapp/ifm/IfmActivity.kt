package com.ifm360.grouplapp.ifm

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityIfmBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.ifm.scheduleWork.GeoMappedSiteFmResponseItem
import com.ifm360.grouplapp.ifm.scheduleWork.ScheduleTaskScreen
import com.ifm360.grouplapp.ifm.tickets.TicketActivity
import com.ifm360.grouplapp.ifm.visits.QuestionListActivity
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class IfmActivity : AppCompatActivity() {
    lateinit var binding: ActivityIfmBinding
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
    private var designationCode =""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityIfmBinding.inflate(layoutInflater)
        setContentView(binding.root)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance

        for (users in SaveUsersInSharedPreference.getList(this@IfmActivity)) {
            if (users.empId == UserObject.userId) {
                binding.userId.text = users.empId
                binding.userName.text = users.userName
                empName = users.userName
                pin = users.pin
                binding.designation.text = users.designation
                designation = users.designation
                designationCode = users.designationCode
            }
        }

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@IfmActivity, MainActivity::class.java))
            finish()
        }

        binding.todoTask.setOnClickListener {
            val intent = Intent(this@IfmActivity, ScheduleTaskScreen::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            startActivity(intent)

        }
        binding.ticketGen.setOnClickListener {
            val intent = Intent(this@IfmActivity, TicketActivity::class.java)
            intent.putExtra("clientCode", selctedClientCode)
            intent.putExtra("asmtID",selectedAssmtId)
            intent.putExtra("locationId",selectedLocationId)
            intent.putExtra("companyCode",selectedCompanyCode)
            startActivity(intent)

        }


        binding.previousTask.setOnClickListener {

            if (designationCode == "Auditor" || designationCode == "FO" || designationCode == "OperationManage" || designationCode == "ESRT" || designationCode == "MRST") {
                fetchVisitTypes { visitTypes ->
                    // Inflate the dialog layout
                    binding.progressBar.visibility = View.GONE
                    val inflater = LayoutInflater.from(this@IfmActivity)
                    val dialogView = inflater.inflate(R.layout.spinner_dialogbox, null)
                    // Set up the Spinner
                    val spinner: Spinner = dialogView.findViewById(R.id.dialog_spinner)
                    val checklistHeaders = visitTypes.map { it.ChecklistHeader }
                    val adapter = ArrayAdapter(this@IfmActivity, android.R.layout.simple_spinner_item, checklistHeaders)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter

                    // Build and show the dialog
                    val dialog = AlertDialog.Builder(this@IfmActivity)
                        .setTitle("Select Visit Type")
                        .setView(dialogView)
                        .setPositiveButton("OK") { dialogInterface, _ ->
                            val selectedPosition = spinner.selectedItemPosition
                            val selectedVisitType = visitTypes[selectedPosition]
                            val selectedChecklistHeader = selectedVisitType.ChecklistHeader
                            val selectedAutoID = selectedVisitType.AutoID
                            println("selected types $selectedVisitType $selectedChecklistHeader $selectedAutoID")

                            // Handle the selected type
                            val intent = Intent(this@IfmActivity, QuestionListActivity::class.java)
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
                    || designation  == "Chief Solution Officer" ||designation  == "Managing Director"){
                    val intent = Intent(this@IfmActivity, CommonTask::class.java)
                    intent.putExtra("clientCode", selctedClientCode)
                    intent.putExtra("asmtID",selectedAssmtId)
                    intent.putExtra("locationId",selectedLocationId)
                    intent.putExtra("companyCode",selectedCompanyCode)
                    startActivity(intent)
                } else {

                    CustomToast.showToast(this@IfmActivity,"You are not Authorised for this feature..")
                }

            }
        }
    }

    private fun fetchClientSites(locationAutoid: String, latitude: String, longitude: String){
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
                                        CustomToast.showToast(this@IfmActivity, "No Site available within the current location !!")

                                } else {
                                        populateSpinner(clientSites)
                                }
                            } ?: run {
                                    CustomToast.showToast(this@IfmActivity, "Response is empty")
                                    //parentFragmentManager.popBackStack()
                            }
                        } else {
                                CustomToast.showToast(this@IfmActivity, "Failed to fetch client sites")
                                Log.e("AttendRegularisation", "Failed to fetch client sites: ${response.code()}")
                                //parentFragmentManager.popBackStack()

                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                            Toast.makeText(this@IfmActivity, "Server Error", Toast.LENGTH_SHORT).show()
                            binding.progressBar.visibility = View.GONE
                    }
                })
        }
    }

    private fun populateSpinner(clientSites: List<GeoMappedSiteFmResponseItem>) {
            val siteNames = clientSites.map { it.SiteName }
            val adapter = ArrayAdapter(this@IfmActivity, android.R.layout.simple_spinner_item, siteNames)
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

    private fun fetchVisitTypes(callback: (List<VisitTypeResponse>) -> Unit) {
        println("selectedCleidCde $selctedClientCode")
        if (selctedClientCode == "") {
            CustomToast.showToast(this@IfmActivity, "No Visit  is created for this customer..")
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

                                            Toast.makeText(
                                                this@IfmActivity,
                                                "No Visit  is created for this customer..",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                    } else {
                                        val type =
                                            object : TypeToken<List<VisitTypeResponse>>() {}.type
                                            val visitTypes: List<VisitTypeResponse> =
                                            Gson().fromJson(jsonElement, type)

                                            callback(visitTypes)
                                    }
                                } else {
                                        Toast.makeText(
                                            this@IfmActivity,
                                            "Unexpected response format",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                }
                            }
                        } else {
                                Toast.makeText(
                                    this@IfmActivity,
                                    "Failed to fetch visit types",
                                    Toast.LENGTH_SHORT
                                ).show()
                                Log.e(
                                    "API Error",
                                    "Failed to fetch visit types: ${response.code()}"
                                )

                        }
                    }

                    override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                            Toast.makeText(this@IfmActivity, "Network Error", Toast.LENGTH_SHORT)
                                .show()
                            Log.e("API Error", "Error fetching visit types", t)

                    }
                })
        }
    }
    override fun onResume() {
        super.onResume()
        fetchClientSites(UserObject.locationAutoId, GlobalLocation.location.latitude, GlobalLocation.location.longitude)

    }


}