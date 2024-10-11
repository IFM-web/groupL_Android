package com.ifm360.grouplapp.menu.runner.dashBoard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.databinding.FragmentRunnerDashboardBinding
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.runner.dashBoard.RunnerAdapter
import com.ifm360.grouplapp.runner.dashBoard.RunningTripResponse
import com.ifm360.grouplapp.runner.dashBoard.TripTypeActivity
import com.ifm360.grouplapp.services.CoM
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class RunnerDashboard : Fragment() {

    var binding: FragmentRunnerDashboardBinding?=null
    var transparentProgressDialog: TransparentProgressDialog?=null
    private lateinit var retrofitInstance: ApiInterface
    private var empId: String? = null
    private var empName: String? = null
    private var pin: String? = null

    companion object {
        private const val ARG_PIN = "pin"
        private const val ARG_EMP_ID = "empId"
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100

        fun newInstance(pin: String, empId: String): RunnerDashboard {
            val fragment = RunnerDashboard()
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
            pin = it.getString(RunnerDashboard.ARG_PIN)
            empId = it.getString(RunnerDashboard.ARG_EMP_ID)
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {



        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_runner_dashboard, container, false)

        retrofitInstance = RetrofitInstanceB.apiInstance

        binding!!.versionNameTv.text = "version "+ CommonClass.getVersionName(requireContext())
        binding!!.SupNameTv.text = CommonClass.getPreference(requireContext(),"userNameRunner")

        val linearLayoutManager = LinearLayoutManager(requireContext())
        binding!!.vehicleRcv.layoutManager = linearLayoutManager

        getRunnerTrips()
        binding!!.newTripButton.setOnClickListener {
            val intent =Intent(requireContext(), TripTypeActivity::class.java)
            startActivity(intent)
        }

        binding!!.swipeRefreshLl.setOnRefreshListener {
            binding!!.swipeRefreshLl.isRefreshing = false
            getRunnerTrips()
        }

        binding!!.logoutRunner.setOnClickListener {
            logOutUser()
        }
        CoM.startServiceAndBroadcastReceiver(requireContext())

        // Inflate the layout for this fragment
        return binding!!.root
    }

    fun refreshData() {
        getRunnerTrips()
        // Implement your data refreshing logic here
    }

    override fun onResume() {
        super.onResume()
        getRunnerTrips()

    }
    private fun getRunnerTrips() {
        ///transparentProgressDialog!!.show()
        binding!!.progressBar.visibility = View.VISIBLE
        retrofitInstance.runnungTrip(CommonClass.getPreference(requireContext(),"token"))
            .enqueue(object : Callback<RunningTripResponse> {
                override fun onResponse(
                    call: Call<RunningTripResponse>,
                    response: Response<RunningTripResponse>,
                ) {
                    try {
                        if (response.isSuccessful)
                        {
                            //  transparentProgressDialog!!.dismiss()
                            binding!!.progressBar.visibility = View.GONE
                            var res = response.body()

                            val runnerAdapter = RunnerAdapter(requireContext(),res!!.data)
                            binding!!.vehicleRcv.adapter = runnerAdapter
                        }
                        else{
                            try {
                                // transparentProgressDialog!!.dismiss()
                                binding!!.progressBar.visibility = View.GONE
                                var jsonobject = JSONObject(response.body()!!.toString())
                                var message= jsonobject.getString("message")
                                Toast.makeText(requireContext(),message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                // transparentProgressDialog!!.dismiss()
                                binding!!.progressBar.visibility = View.GONE
                            }
                        }
                    }catch (e:Exception){
                        binding!!.progressBar.visibility = View.GONE
                    }

                }

                override fun onFailure(call: Call<RunningTripResponse>, t: Throwable) {
                    binding!!.progressBar.visibility = View.GONE
                }
            })

    }

    private fun logOutUser() {
        binding!!.progressBar.visibility = View.VISIBLE
        retrofitInstance.logoutRunner(CommonClass.getPreference(requireContext(),"token"))
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>,
                    response: Response<JsonElement>,
                ) {
                    try {
                        if (response.isSuccessful)
                        {

                            val jsResult = JSONObject(response.body().toString())
                            val jaData = jsResult.getJSONArray("data")
                            val joDetails = jaData.getJSONObject(0)
                            val msg = joDetails.get("success")
                            if(msg == "LOGOUT Successfully"){
                                binding!!.progressBar.visibility = View.GONE
                                CommonClass.clearAllPrefs(requireContext())
                                CoM.stopNewOrderServiceIfRunning(requireContext())
                                val intent = Intent(requireContext(), DashBoardScreen::class.java)
                                startActivity(intent)
                            } else {
                                binding!!.progressBar.visibility = View.GONE
                                Toast.makeText(requireContext(),"Server Error", Toast.LENGTH_LONG).show()
                                CoM.stopNewOrderServiceIfRunning(requireContext())

                            }
                            //  transparentProgressDialog!!.dismiss()
                        }
                        else{
                            try {
                                // transparentProgressDialog!!.dismiss()
                                binding!!.progressBar.visibility = View.GONE
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                CoM.stopNewOrderServiceIfRunning(requireContext())
                                Toast.makeText(requireContext(),message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                // transparentProgressDialog!!.dismiss()
                                binding!!.progressBar.visibility = View.GONE
                                CoM.stopNewOrderServiceIfRunning(requireContext())
                            }
                        }
                    }catch (e:Exception){
                        binding!!.progressBar.visibility = View.GONE
                        CoM.stopNewOrderServiceIfRunning(requireContext())
                    }

                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding!!.progressBar.visibility = View.GONE
                    CoM.stopNewOrderServiceIfRunning(requireContext())
                }
            })

    }


}