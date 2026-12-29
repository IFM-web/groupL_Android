package com.ifm360.grouplapp.menu

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.google.gson.JsonElement
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation
import com.ifm360.grouplapp.menu.leaves.LeaveScreen
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceC
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.FragmentMenuBinding
import com.ifm360.grouplapp.ifm.IfmActivity
import com.ifm360.grouplapp.menu.eregister.ERegisterActivity
import com.ifm360.grouplapp.menu.maintenance.MaintenanceActivity
import com.ifm360.grouplapp.menu.material.MaterialHome
import com.ifm360.grouplapp.menu.material.MaterialReqActivity
import com.ifm360.grouplapp.menu.musters.MustersDate
import com.ifm360.grouplapp.menu.profile.ProfileDetails
import com.ifm360.grouplapp.menu.report.ShortageDashboardActivity
import com.ifm360.grouplapp.menu.resgination.ApplyResignationActivity
import com.ifm360.grouplapp.menu.resgination.ReginationUpdateActivity
import com.ifm360.grouplapp.menu.resgination.ResgRequestActivity
import com.ifm360.grouplapp.menu.resgination.ResginationActivity
import com.ifm360.grouplapp.menu.salary.AppoinmentLetter
import com.ifm360.grouplapp.menu.salary.SalaryScreen
import com.ifm360.grouplapp.menu.tour.GetTour
import com.ifm360.grouplapp.menu.uniform.UniformActivity
import com.ifm360.grouplapp.task.OldTaskFragment
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MenuFragment : Fragment() {
    private lateinit var binding: FragmentMenuBinding
    private var pin: String? = null
    private var userName: String? = null
    private var empNumber: String? = null
    private var username: String? = null
    private var designation: String? = null
    private var companyCode:String? = null
    private lateinit var retrofitInstance: ApiInterface

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_USER_NAME = "userName"
        private const val ARG_EMP_NUMBER = "empNumber"

        fun newInstance(pin: String, userName: String, empNumber: String,companyCode:String): MenuFragment {
            val fragment = MenuFragment()
            val args = Bundle()
            args.putString(ARG_PIN, pin)
            args.putString(ARG_USER_NAME, userName)
            args.putString(ARG_EMP_NUMBER, empNumber)
            args.putString("companyCode", companyCode)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pin = it.getString(ARG_PIN)
            userName = it.getString(ARG_USER_NAME)
            empNumber = it.getString(ARG_EMP_NUMBER)
            companyCode = it.getString("companyCode")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_menu, container, false)

        val usersList = SaveUsersInSharedPreference.getList(requireContext())
        retrofitInstance = RetrofitInstanceC.apiInstance

        for (user in usersList) {
            if (user.pin == UserObject.userPin && user.userName == UserObject.userNames) {
                username = user.userName
                designation = user.designation
            }
        }
        if(SaveUsersInSharedPreference.getCompanyCode(requireContext())== "MMPL" || SaveUsersInSharedPreference.getCompanyCode(requireContext()) == "GroupL-InternalN"){
            binding.rnM.visibility = View.VISIBLE
            binding.ifm.visibility = View.VISIBLE
            binding.rsignRequestll.visibility = View.VISIBLE
            binding.shortageDb.visibility = View.VISIBLE

        } else {
            binding.rnM.visibility = View.GONE
            binding.ifm.visibility = View.GONE
            binding.rsignRequestll.visibility = View.GONE
            binding.shortageDb.visibility = View.GONE
        }

        binding.leavesBtm.setOnClickListener {
            val intent = Intent(requireContext(), LeaveScreen::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            startActivity(intent)
        }

        binding.ifm.setOnClickListener {
            if(SaveUsersInSharedPreference.getCompanyCode(requireContext())== "MMPL" || SaveUsersInSharedPreference.getCompanyCode(requireContext()) == "GroupL-InternalN"){
                val intent = Intent(requireContext(), IfmActivity::class.java)
                intent.putExtra("mPIN", pin)
                intent.putExtra("empName", username)
                startActivity(intent)

            } else {
                CustomToast.showToast(requireContext(),"Not Allowed For This Company")
            }

        }

        binding.eSalary.setOnClickListener {
            if(SaveUsersInSharedPreference.getClientCode(requireContext()) == "GL00120") {
                CustomToast.showToast(requireContext(),"Not Available")
            } else {
                val intent = Intent(requireContext(), SalaryScreen::class.java)
                intent.putExtra("mPIN", pin)
                intent.putExtra("empName", username)
                startActivity(intent)

            }


        }
        binding.tourLL.setOnClickListener {
            val intent = Intent(requireContext(), GetTour::class.java)
            intent.putExtra("mPIN", pin)
            intent.putExtra("empName", username)
            intent.putExtra("companyCode",companyCode)
            startActivity(intent)

        }
        binding.eAppointmentLetter.setOnClickListener {
            getWebToken()
        }
        binding.profile.setOnClickListener {
            val intent = Intent(requireContext(), ProfileDetails::class.java)
            startActivity(intent)

        }
        binding.uniform.setOnClickListener {
            val intent = Intent(requireContext(), UniformActivity::class.java)
            startActivity(intent)

        }
        binding.rsignll.setOnClickListener {
            val intent = Intent(requireContext(), ApplyResignationActivity::class.java)
            startActivity(intent)

        }
        binding.rsignRequestll.setOnClickListener {
            val intent = Intent(requireContext(), ReginationUpdateActivity::class.java)
            startActivity(intent)

        }


        binding.rnM.setOnClickListener{
            if(SaveUsersInSharedPreference.getCompanyCode(requireContext())== "MMPL" || SaveUsersInSharedPreference.getCompanyCode(requireContext()) == "GroupL-InternalN")
            {
                val intent = Intent(requireContext(), MaintenanceActivity::class.java)
                startActivity(intent)

            } else {
                CustomToast.showToast(requireContext(),"Not Allowed For This Company")

            }



        }
        binding.materialReq.setOnClickListener {
            val intent = Intent(requireContext(), MaterialHome::class.java)
            startActivity(intent)

        }
        binding.shortageDb.setOnClickListener {
            val intent = Intent(requireContext(), ShortageDashboardActivity::class.java)
            startActivity(intent)

        }
        binding.exCkl.setOnClickListener {
            val fragment = OldTaskFragment()
            // 1. Create a bundle and add your extra keys
            val bundle = Bundle().apply {
                putBoolean("EXECUTION_TASK", true)        // Example String extra
            }
            // 2. Attach the bundle to your fragment
            fragment.arguments = bundle
            parentFragmentManager.beginTransaction()
                .replace(R.id.frameLayout_Main, fragment) // container where fragment should be placed
                .addToBackStack(null) // so you can go back with back button
                .commit()

        }


        binding.mytask.setOnClickListener {
            val fragment = OldTaskFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.frameLayout_Main, fragment) // container where fragment should be placed
                .addToBackStack(null) // so you can go back with back button
                .commit()

        }


        return binding.root
    }

    private fun getWebToken() {
        val params: MutableMap<String, String> = HashMap()
        params["UserName"] = "grouplprod"
        params["Password"] = "Z3JvdXBsYWRtaW4yMDI0"
        params["AppId"] = "Ng=="

        retrofitInstance.getAuthWebToken(params).enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                try {
                    if (response.isSuccessful && response.body() != null) {
                        val jsonResponse = JSONObject(response.body().toString())

                        val authToken = jsonResponse.getString("Auth_token_no") // Extract Auth_token_no
                        val errorCode = jsonResponse.getString("Error_Code")
                        val errorMessage = jsonResponse.getString("Error_Message")

                        if (errorCode == "01") { // Check if the response indicates success
                            //  Toast.makeText(applicationContext, "Token Retrieved: $authToken", Toast.LENGTH_LONG).show()

                            // Call the next API using the retrieved authToken
                            getAppointmentLetterLink(authToken)
                        } else {
                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        // Handle error when the response is not successful
                        val errorJson = JSONObject(response.errorBody()?.string() ?: "")
                        val errorMessage = errorJson.optString("Error_Message", "Unknown error")
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(context, "Error parsing response", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                Toast.makeText(context, "Failed to connect to API: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun getAppointmentLetterLink(AuthToken: String) {

        // Extract numeric part from UserObject.userId
        val userId = UserObject.userId // Assuming you have this in your object
        val empCode = userId.filter { it.isDigit() } // Extract only digits from the string

        val params: MutableMap<String, String> = HashMap()
        params["EmpCode"] = empCode
        params["EmployeeType"] = "Front"
        params["Username"] = "grouplprod"
        params["Password"] = "Z3JvdXBsYWRtaW4yMDI0"
        params["AppId"] = "Ng=="
        params["Auth_token_no"] = AuthToken


        retrofitInstance.getAppointmentLetterSlip(params).enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                try {
                    if (response.isSuccessful && response.body() != null) {
                        val jsonResponse = JSONObject(response.body().toString())
                        val statusCode = jsonResponse.getString("StatusCode")
                        val message = jsonResponse.getString("Message")

                        if (statusCode == "01") { // Check if the response indicates success
                            val pdfLink = jsonResponse.getString("LetterPdfLink") // Extract PDF link
                            openAppointmentLetterActivity(pdfLink)
                        } else {
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        val errorJson = JSONObject(response.errorBody()?.string() ?: "")
                        val errorMessage = errorJson.optString("Message", "Unknown error")
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(context, "Error parsing response", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                Toast.makeText(context, "Failed to connect to API: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }


    private fun openAppointmentLetterActivity(pdfLink: String) {
        val intent = Intent(requireContext(), AppoinmentLetter::class.java)
        intent.putExtra("PDF_LINK", pdfLink) // Pass the PDF link to the activity
        startActivity(intent)
    }

   /* private fun openPdfLink(pdfLink: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(pdfLink)
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "No application found to open the PDF", Toast.LENGTH_LONG).show()
        }
    }*/

    private fun addFragment(fragment: Fragment) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.blur_CL, fragment)
            .commit()
    }
}
