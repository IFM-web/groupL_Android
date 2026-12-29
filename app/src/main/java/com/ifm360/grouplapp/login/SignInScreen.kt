package com.ifm360.grouplapp.login

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.google.gson.JsonElement
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.databinding.ActivitySignUpScreenBinding
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.ActivityIfmBinding
import com.ifm360.grouplapp.services.CoM
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignInScreen : AppCompatActivity() {

    private lateinit var retrofitInstance: ApiInterface
    private lateinit var retrofitInstance2:ApiInterface
    private lateinit var binding: ActivitySignUpScreenBinding
    lateinit var transparentProgressDialog: TransparentProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignUpScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        transparentProgressDialog.dismiss()
        retrofitInstance = RetrofitInstance.apiInstance
        retrofitInstance2 = RetrofitInstanceB.apiInstance
        CommonClass.get_device_token(this@SignInScreen,true)


        binding.progressBar.visibility = View.GONE
        binding.btnContinue.isEnabled = false

        binding.btnContinue.setOnClickListener {
          ///  binding.progressBar.visibility = View.VISIBLE

            binding.employeepinEdt.isClickable = false
            binding.employeeidEdt.isClickable = false
            /*   val stringWithoutSpaces = binding.employeeidEdt.toString().replace(" ", "")
               if (binding.employeeidEdt.toString() != stringWithoutSpaces) {
                   binding.employeeidEdt.setText(stringWithoutSpaces)
                   binding.employeeidEdt.setSelection(stringWithoutSpaces.length) // Move cursor to the end
               }*/
            loginByEmployeeId(
                binding.employeeidEdt.text.toString().trim(),
                binding.employeepinEdt.text.toString().trim()
            )

        }
        binding.employeepinEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (binding.employeeidEdt.text.toString().trim().length <= 12
                    && binding.employeepinEdt.text.toString().trim().length == 4
                ) {
                    binding.btnContinue.isEnabled = true

                    binding.btnContinue.setBackgroundResource(R.drawable.button_back)
                    binding.btnContinue.setTextColor(resources.getColor(R.color.white))

                }
            }

            override fun afterTextChanged(s: Editable?) {
                val stringWithoutSpaces = s.toString().replace(" ", "")
                /*  if (s.toString() != stringWithoutSpaces) {
                      binding.employeepinEdt.setText(stringWithoutSpaces)
                      binding.employeepinEdt.setSelection(stringWithoutSpaces.length) // Move cursor to the end
                  }*/
            }
        })
    }

    private fun loginByEmployeeId(empId: String, pin: String) {
        SaveUsersInSharedPreference.clearProfileImagePath(this)
        transparentProgressDialog.show()
        retrofitInstance.loginByemployeeId("sams", empId, pin,CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@SignInScreen)!!,CommonClass.getDeviceId(this@SignInScreen))
            .enqueue(object : Callback<LoginByPINResponse?> {
                override fun onResponse(
                    call: Call<LoginByPINResponse?>,
                    response: Response<LoginByPINResponse?>
                ) {
                    if (response.isSuccessful) {
                        if (response.body()?.get(0)?.MessageID.toString().toInt() == 1) {

                            val user = UserListModel(
                                response.body()?.get(0)?.EmpName.toString(),
                                pin,
                                empId,
                                response.body()?.get(0)?.LocationAutoID.toString(),
                                response.body()?.get(0)?.Designation.toString(),
                                response.body()?.get(0)?.DesignationCode.toString(),

                                response.body()?.get(0)?.CompanyDesc.toString(),
                                response.body()?.get(0)?.ClientName.toString(),

                            )
                            val isRunner = response.body()?.get(0)?.Isrunnner.toString()
                            val sessionID = response.body()?.get(0)?.UserSessionID.toString()
                            val runnerUserId = response.body()?.get(0)?.dex_runner_username.toString()
                            if(isRunner == "True"){
                               /// callRunnerSession(runnerUserId,sessionID)
                                SaveUsersInSharedPreference.addUserIfNotExists(
                                    this@SignInScreen,
                                    user,
                                    pin,
                                    response.body()?.get(0)?.EmpNumber.toString()
                                )
                                val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                                SaveUsersInSharedPreference.saveCompanyCode(
                                    this@SignInScreen,
                                    companyCode
                                )
                                val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                                if (empImageBase64.isNotEmpty()) {
                                    SaveUsersInSharedPreference.saveProfileImage(this@SignInScreen, empImageBase64)
                                }

                                val intent = Intent(this@SignInScreen, MainActivity::class.java)
                                intent.putExtra("pinFromSignin", pin)
                                intent.putExtra("empId", response.body()?.get(0)?.EmpNumber)
                                intent.putExtra("empName", response.body()?.get(0)?.EmpName)
                                intent.putExtra("companyCode", companyCode)
                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE

                            } else {
                                CommonClass.clearAllPrefs(this@SignInScreen)
                                CoM.stopNewOrderServiceIfRunning(this@SignInScreen)
                                SaveUsersInSharedPreference.addUserIfNotExists(
                                    this@SignInScreen,
                                    user,
                                    pin,
                                    response.body()?.get(0)?.EmpNumber.toString()
                                )
                                val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                                SaveUsersInSharedPreference.saveCompanyCode(
                                    this@SignInScreen,
                                    companyCode
                                )
                                val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                                if (empImageBase64.isNotEmpty()) {
                                    SaveUsersInSharedPreference.saveProfileImage(this@SignInScreen, empImageBase64)
                                }

                                val intent = Intent(this@SignInScreen, MainActivity::class.java)
                                intent.putExtra("pinFromSignin", pin)
                                intent.putExtra("empId", response.body()?.get(0)?.EmpNumber)
                                intent.putExtra("empName", response.body()?.get(0)?.EmpName)
                                intent.putExtra("companyCode", companyCode)
                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE


                            }

                        } else {
                            /*CommonClass.tryMessageStringOrCommonErrorMsg(this@SignInScreen,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.progressBar.visibility = View.GONE*/
                            CustomToast.showToast(this@SignInScreen, response.body()?.get(0)?.MessageString.toString())
                        }
                    } else {
                        /*CommonClass.tryMessageStringOrCommonErrorMsg(this@SignInScreen,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.progressBar.visibility = View.GONE*/
                        CustomToast.showToast(this@SignInScreen, "Invalid login details !!")


                    }
                    transparentProgressDialog.dismiss()
                }

                override fun onFailure(call: Call<LoginByPINResponse?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    transparentProgressDialog.dismiss()
                }
            })


    }

    private fun callRunnerSession(userName:String,sessionToken:String) {
        // Cm.savePreference(this,"startKm",binding!!.km.text.toString())
        transparentProgressDialog.show()
        val params: MutableMap<String, String> = HashMap()
        params.put("userName", userName)
        params.put("deviceId",CommonClass.getDeviceId(this@SignInScreen))
        params.put("deviceToken",SaveUsersInSharedPreference.getFCMToken(this@SignInScreen)!!)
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
                                CommonClass.isLogin(this@SignInScreen,true)
                                CommonClass.savePreference(this@SignInScreen,"token",sessionToken)
                                CommonClass.savePreference(this@SignInScreen,"userNameRunner",userName)
                               // val intent = Intent(this@SignInScreen, DashboardRunner::class.java)
                               // startActivity(intent)
                                binding.progressBar.visibility = View.GONE

                            } else {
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
