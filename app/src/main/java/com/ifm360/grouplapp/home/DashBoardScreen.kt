package com.ifm360.grouplapp.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import com.google.gson.JsonElement
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.common.checked
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface

import com.ifm360.grouplapp.modelclasses.AddAccountModel
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.databinding.ActivityDashBoardScreenBinding
import com.ifm360.grouplapp.login.RegistrationScreen
import com.ifm360.grouplapp.services.CoM
import com.otpview.OTPListener
import com.otpview.OTPTextView
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class DashBoardScreen : AppCompatActivity(), AddAccountAdapter.OnClickedInterface {
    private lateinit var binding: ActivityDashBoardScreenBinding
    private val LOCATION_PERMISSION_REQUEST_CODE = 111
    private lateinit var otpTextView: OTPTextView
    private lateinit var retrofitInstance:ApiInterface
    private lateinit var addAccountAdapter: AddAccountAdapter
    private lateinit var retrofitInstance2:ApiInterface
    private var mobileNumber: String? = null
    private var empNumber: String? = null
    private var empName: String? = null
    var empPin: String? = null
    var currentEmployee: UserListModel? = null
    private lateinit var currentUser: UserListModel
    private lateinit var usersList: ArrayList<UserListModel>
    private lateinit var allUsersList: ArrayList<UserListModel>
    lateinit var transparentProgressDialog: TransparentProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_board_screen)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_dash_board_screen)
        ViewCompat.setOnApplyWindowInsetsListener(binding.topIconsCL) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())

            view.setPadding(
                view.paddingLeft,
                statusBar.top,
                view.paddingRight,
                view.paddingBottom
            )

            insets
        }
        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        transparentProgressDialog.dismiss()
        retrofitInstance2 = RetrofitInstanceB.apiInstance
        usersList = ArrayList()
        allUsersList = ArrayList()
        retrofitInstance = RetrofitInstance.apiInstance
        SaveUsersInSharedPreference.checkAndRemoveOldCheckInTime(this@DashBoardScreen)
        val newlist = SaveUsersInSharedPreference.getList(this).size
      //  currentUser = SaveUsersInSharedPreference.getList(this)[0]
        for (user in 0 until newlist) {
            usersList.add(SaveUsersInSharedPreference.getList(this)[user])

        }
        if (usersList.size>0){
            empName = usersList[0].userName
            binding.userName.text = "Hi, ${usersList[0].userName}"
            empNumber = usersList[0].empId
        }





        otpTextView = findViewById(R.id.otp_view)

        addAccountAdapter = AddAccountAdapter(this, this)
        binding.accountsRecyclerView.layoutManager =
            GridLayoutManager(this, 4, GridLayoutManager.VERTICAL, true)
        binding.accountsRecyclerView.adapter = addAccountAdapter
        val employeesList = ArrayList<AddAccountModel>()






        for (user in 0 until newlist) {
            if (SaveUsersInSharedPreference.getList(this@DashBoardScreen)[user].userName != empName) {
                allUsersList.add(SaveUsersInSharedPreference.getList(this)[user])
            }
        }
        if (allUsersList.size > 0) {

            addAccountAdapter.updateList(allUsersList)
        } else {
            addAccountAdapter.updateList(emptyList())
        }

        binding.forgotPin.setOnClickListener {
           // startActivity(Intent(this, GnereratePinCodeScreen::class.java))
        }

        binding.addAccount.setOnClickListener {
            checked.isChecked = true
            startActivity(Intent(this, RegistrationScreen::class.java))

        }

        otpTextView.otpListener = object : OTPListener {
            override fun onInteractionListener() {

            }

            override fun onOTPComplete(otp: String) {
             ///   val userList = SaveUsersInSharedPreference.getList(this@DashBoardScreen)
        //        println("val of otp ${otp}")
              ///  for (mUser in userList) {
              ///      if (mUser.pin == otp && mUser.userName == empName) {
                        loginUser(otp,empNumber?:"")
             ///           startActivity(intent)
              ///          return
               ///     }
               /// }

                // If no correct PIN is found in the loop
             ///   CustomToast.showToast(this@DashBoardScreen, "Please Enter Correct Pin")
              ///  otpTextView.resetState()
          //      otpTextView.setOTP("012")
         //       CustomToast.showToast(this@DashBoardScreen, ""+otpTextView.otp)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        otpTextView.resetState()
    }

    override fun onclick(employeeModel:UserListModel, position: Int) {
        binding.userName.text = "Hi, ${employeeModel.userName}"
        empName = employeeModel.userName
        empNumber = employeeModel.empId
        val newlist = SaveUsersInSharedPreference.getList(this).size
        allUsersList.clear()
        for (user in 0 until newlist) {
            if (SaveUsersInSharedPreference.getList(this@DashBoardScreen)[user].userName != empName) {
                allUsersList.add(SaveUsersInSharedPreference.getList(this)[user])
            }
        }
        addAccountAdapter.updateList(allUsersList)
    }

    override fun onCrossAccount(
        employeeModel: UserListModel,
        position: Int
    ) {
        SaveUsersInSharedPreference.removeUserByPin(this@DashBoardScreen,employeeModel.empId)
        SaveUsersInSharedPreference.getRealTimeUsers(this@DashBoardScreen).observe(this@DashBoardScreen){
            Log.d("TAGGGGGGGGGG", "onCrossAccount:observing clicked on cross")

            val newlist = SaveUsersInSharedPreference.getList(this).size
            allUsersList.clear()
            for (user in 0 until newlist) {
                if (SaveUsersInSharedPreference.getList(this@DashBoardScreen)[user].userName != empName) {
                    allUsersList.add(SaveUsersInSharedPreference.getList(this)[user])
                }
            }
            addAccountAdapter.updateList(allUsersList)

        }
        Log.d("TAGGGGGGGGGG", "onCrossAccount: clicked on cross")
    }

    private fun checkPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {

        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            } else {
                requestPermission()
            }
            //Permission Granted

        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@DashBoardScreen, RegistrationScreen::class.java))
    }

    private fun loginUser(pin:String,empId:String){
        SaveUsersInSharedPreference.clearProfileImagePath(this@DashBoardScreen)
        transparentProgressDialog.show()
        retrofitInstance.loginByemployeeId("sams",empId,pin,
            CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@DashBoardScreen)!!,
            CommonClass.getDeviceId(this@DashBoardScreen)).enqueue(object : Callback<LoginByPINResponse?> {
            override fun onResponse(
                call: Call<LoginByPINResponse?>,
                response: Response<LoginByPINResponse?>
            ) {
                println("val of response of loginByemployeeId ${response.body()}")
                if (response.isSuccessful){

                    if (response.body()?.get(0)?.MessageID?.toInt()==1){
                        val usersList =
                            UserListModel(
                                response.body()!![0].EmpName,
                                pin,
                                response.body()!![0].EmpNumber,
                                response.body()?.get(0)?.LocationAutoID.toString(),
                                response.body()?.get(0)?.Designation.toString(),
                                response.body()?.get(0)?.DesignationCode.toString(),
                                response.body()?.get(0)?.CompanyDesc.toString(),
                                response.body()?.get(0)?.ClientName.toString()

                                )
                        val isRunner = response.body()?.get(0)?.Isrunnner.toString()
                        val sessionID = response.body()?.get(0)?.UserSessionID.toString()
                        val runnerUserId = response.body()?.get(0)?.dex_runner_username.toString()
                        if(isRunner == "True") {
                          //  callRunnerSession(runnerUserId,sessionID)

                            SaveUsersInSharedPreference.updateUser(this@DashBoardScreen, usersList)

                            val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                            SaveUsersInSharedPreference.saveCompanyCode(
                                this@DashBoardScreen,
                                companyCode
                            )
                            val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                            if (empImageBase64.isNotEmpty()) {
                                SaveUsersInSharedPreference.saveProfileImage(this@DashBoardScreen, empImageBase64)
                            }
                            val intent = Intent(this@DashBoardScreen, MainActivity::class.java)
                            intent.putExtra("empId", empNumber)
                            intent.putExtra("mPIN", pin)
                            intent.putExtra("mobileNumber", mobileNumber)
                            intent.putExtra("empName", empName)
                            intent.putExtra("companyCode", companyCode)
                            startActivity(intent)

                        } else{
                            transparentProgressDialog.dismiss()
                            CoM.stopNewOrderServiceIfRunning(this@DashBoardScreen)
                            CommonClass.clearAllPrefs(this@DashBoardScreen)
                            SaveUsersInSharedPreference.updateUser(this@DashBoardScreen, usersList)

                            val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                            SaveUsersInSharedPreference.saveCompanyCode(
                                this@DashBoardScreen,
                                companyCode
                            )
                            val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                            if (empImageBase64.isNotEmpty()) {
                                SaveUsersInSharedPreference.saveProfileImage(this@DashBoardScreen, empImageBase64)
                               // SaveUsersInSharedPreference.saveProfileImage(this@DashBoardScreen, empImageBase64)
                            }
                            val intent = Intent(this@DashBoardScreen, MainActivity::class.java)
                            intent.putExtra("empId", empNumber)
                            intent.putExtra("mPIN", pin)
                            intent.putExtra("mobileNumber", mobileNumber)
                            intent.putExtra("empName", empName)
                            intent.putExtra("companyCode", companyCode)
                            startActivity(intent)

                        }

                    }else{
                        otpTextView.setOTP("")
                        response.body()?.get(0)?.MessageString?.let {
                            CustomToast.showToast(this@DashBoardScreen,
                                response.body()?.get(0)?.MessageString.toString()
                            )
                           // SaveUsersInSharedPreference.removeUserByPin(this@DashBoardScreen,empId)

                        }
                    }
                }else{
                    CustomToast.showToast(this@DashBoardScreen,"Please enter correct PIN")
                }
                transparentProgressDialog.dismiss()
            }

            override fun onFailure(call: Call<LoginByPINResponse?>, t: Throwable) {
                transparentProgressDialog.dismiss()
            }
        })
    }




    private fun callRunnerSession(userName:String,sessionToken:String) {
        // Cm.savePreference(this,"startKm",binding!!.km.text.toString())
        transparentProgressDialog.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("userName", userName)
        params.put("deviceId",CommonClass.getDeviceId(this@DashBoardScreen))
        params.put("deviceToken",SaveUsersInSharedPreference.getFCMToken(this@DashBoardScreen)!!)
        params.put("token",sessionToken)
        println("sessionInParams $params")
        retrofitInstance2.runnerInSession(params)
            .enqueue(object :Callback<JsonElement>{
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {

                    try {
                        if (response.isSuccessful)
                        {

                            transparentProgressDialog.dismiss()
                            val jsResult = JSONObject(response.body().toString())
                            val jaData = jsResult.getJSONArray("data")
                            val joDetails = jaData.getJSONObject(0)
                            val tripIdRunning = joDetails.get("success")
                            if(tripIdRunning.equals("Login Successfully")){
                                println("getting null")
                                CommonClass.isLogin(this@DashBoardScreen,true)
                                CommonClass.savePreference(this@DashBoardScreen,"token",sessionToken)
                                CommonClass.savePreference(this@DashBoardScreen,"userNameRunner",userName)
                                // val intent = Intent(this@SignInScreen, DashboardRunner::class.java)
                                // startActivity(intent)

                            } else {
                                transparentProgressDialog.dismiss()
                                Toast.makeText(applicationContext,"Not Getting Response", Toast.LENGTH_LONG).show()
                            }

                        }else{
                            try {
                                transparentProgressDialog.dismiss()
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                transparentProgressDialog.dismiss()
                            }
                        }
                    }catch (e:Exception)
                    {
                        transparentProgressDialog.dismiss()
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    transparentProgressDialog.dismiss()
                }
            })

    }




}



