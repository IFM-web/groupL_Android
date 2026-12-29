package com.ifm360.grouplapp.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.databinding.ActivityLoginByPinMobileScreenBinding
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.ActivityIfmBinding
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception

class LoginByPinMobileScreen : AppCompatActivity() {
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var binding: ActivityLoginByPinMobileScreenBinding
    private lateinit var retrofitInstance2:ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginByPinMobileScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        retrofitInstance2 = RetrofitInstanceB.apiInstance
        binding.progressBar.visibility = View.GONE
        CommonClass.get_device_token(this@LoginByPinMobileScreen,true)
        binding.btnContinue.setOnClickListener {
            loginUser()
        }

        binding.employeepinEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (binding.employeeMobileEdt.text.toString().length == 10 && s?.length == 4) {

                    binding.btnContinue.setTextColor(resources.getColor(R.color.white))
                    binding.btnContinue.setBackgroundResource(R.drawable.button_back)

                } else {
                    binding.btnContinue.setTextColor(resources.getColor(R.color.check_btn))
                    binding.btnContinue.setBackgroundResource(R.drawable.button_backwhite)
                }
            }

            override fun afterTextChanged(s: Editable?) {
                /*  val stringWithoutSpaces = s.toString().replace(" ", "")
                  if (s.toString() != stringWithoutSpaces) {
                      binding.employeepinEdt.setText(stringWithoutSpaces)
                      binding.employeepinEdt.setSelection(stringWithoutSpaces.length) // Move cursor to the end
                  }*/
            }
        })

    }

    private fun loginUser() {
        binding.progressBar.visibility = View.VISIBLE

       // val stringWithoutSpaces = binding.employeeMobileEdt.toString().replace(" ", "")
//        if (binding.employeeMobileEdt.toString() != stringWithoutSpaces) {
//            binding.employeepinEdt.setText(stringWithoutSpaces)
//            binding.employeepinEdt.setSelection(stringWithoutSpaces.length) // Move cursor to the end
//        }

        if (binding.employeeMobileEdt.text != null && binding.employeepinEdt.text != null) {

            if (binding.employeeMobileEdt.text.toString().length <= 10 && binding.employeepinEdt.text.toString().length <= 4) {
               binding.employeeMobileEdt.isClickable = false
                binding.employeepinEdt.isClickable = false
                retrofitInstance.loginByPIN(
                    "sams",
                    binding.employeeMobileEdt.text.toString().trim(),
                    binding.employeepinEdt.text.toString(),
                    CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@LoginByPinMobileScreen)!!,
                    CommonClass.getDeviceId(this@LoginByPinMobileScreen)
                ).enqueue(object : Callback<LoginByPINResponse?> {
                    override fun onResponse(
                        call: Call<LoginByPINResponse?>,
                        response: Response<LoginByPINResponse?>
                    ) {
                        if (response.isSuccessful
                        ) {

                            if (response.body()
                                    ?.get(0)?.MessageID?.toInt() == 1
                            ) {

                                val userPin = binding.employeepinEdt.text.toString().trim()
                                val usersList =
                                    UserListModel(
                                        response.body()!![0].EmpName,
                                        userPin,
                                        response.body()!![0].EmpNumber,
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
                                //    callRunnerSession(runnerUserId,sessionID)
                                    SaveUsersInSharedPreference.addUserIfNotExists(
                                        this@LoginByPinMobileScreen,
                                        usersList,
                                        binding.employeepinEdt.text.toString(),
                                        response.body()?.get(0)?.EmpNumber.toString()
                                    )
                                    val intent =
                                        Intent(
                                            this@LoginByPinMobileScreen,
                                            MainActivity::class.java
                                        )
                                    intent.putExtra(
                                        "mPINFromLogin",
                                        binding.employeepinEdt.text.toString().trim()
                                    )
                                    intent.putExtra(
                                        "empId",
                                        response.body()?.get(0)!!.EmpNumber.toString()
                                    )
                                    intent.putExtra(
                                        "empName",
                                        response.body()?.get(0)!!.EmpName.toString()
                                    )
                                    intent.putExtra("companyCode",response.body()?.get(0)?.CompanyCode.toString())
                                    startActivity(intent)
                                    binding.progressBar.visibility = View.GONE

                                    binding.employeepinEdt.text.clear()
                                    binding.employeeMobileEdt.text.clear()

                                } else {
                                    SaveUsersInSharedPreference.addUserIfNotExists(
                                        this@LoginByPinMobileScreen,
                                        usersList,
                                        binding.employeepinEdt.text.toString(),
                                        response.body()?.get(0)?.EmpNumber.toString()
                                    )
                                    val intent =
                                        Intent(
                                            this@LoginByPinMobileScreen,
                                            MainActivity::class.java
                                        )
                                    intent.putExtra(
                                        "mPINFromLogin",
                                        binding.employeepinEdt.text.toString().trim()
                                    )
                                    intent.putExtra(
                                        "empId",
                                        response.body()?.get(0)!!.EmpNumber.toString()
                                    )
                                    intent.putExtra(
                                        "empName",
                                        response.body()?.get(0)!!.EmpName.toString()
                                    )
                                    intent.putExtra("companyCode",response.body()?.get(0)?.CompanyCode.toString())

                                    startActivity(intent)
                                    binding.progressBar.visibility = View.GONE

                                    binding.employeepinEdt.text.clear()
                                    binding.employeeMobileEdt.text.clear()



                                }
                            } else {
                                CustomToast.showToast(
                                    this@LoginByPinMobileScreen,response.body()?.get(0)?.MessageString.toString()
                                )
                                binding.employeeMobileEdt.isClickable = true
                                binding.employeepinEdt.isClickable = true
                                binding.progressBar.visibility = View.GONE

                            }

                        } else {
                            CustomToast.showToast(
                                this@LoginByPinMobileScreen,
                                "You does not have valid pin or Mobile no."
                            )
                            binding.employeeMobileEdt.isClickable = true
                            binding.employeepinEdt.isClickable = true
                            binding.progressBar.visibility = View.GONE
                        }
                    }
                    override fun onFailure(call: Call<LoginByPINResponse?>, t: Throwable) {
                        binding.progressBar.visibility = View.GONE
                        binding.employeeMobileEdt.isClickable = true
                        binding.employeepinEdt.isClickable = true

                    }
                })


            } else {
                CustomToast.showToast(
                    this@LoginByPinMobileScreen,
                    "Please enter valid mobile or pin"
                )
                binding.employeeMobileEdt.isClickable = true
                binding.employeepinEdt.isClickable = true
            }

        } else {
            CustomToast.showToast(this@LoginByPinMobileScreen, "Please enter all details")
            binding.employeeMobileEdt.isClickable = true
            binding.employeepinEdt.isClickable = true
        }


    }

    private fun callRunnerSession(userName:String,sessionToken:String) {
        binding.progressBar.visibility = View.VISIBLE
        val params: MutableMap<String, String> = HashMap()
        params.put("userName", userName)
        params.put("deviceId",CommonClass.getDeviceId(this@LoginByPinMobileScreen))
        params.put("deviceToken",SaveUsersInSharedPreference.getFCMToken(this@LoginByPinMobileScreen)!!)
        params.put("token",sessionToken)
        println("sessionInParams $params")

        retrofitInstance2.runnerInSession(params)
            .enqueue(object :Callback<JsonElement>{
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {

                    try {
                        if (response.isSuccessful)
                        {

                            binding.progressBar.visibility = View.GONE
                            val jsResult = JSONObject(response.body().toString())
                            val jaData = jsResult.getJSONArray("data")
                            val joDetails = jaData.getJSONObject(0)
                            val tripIdRunning = joDetails.get("success")
                            if(tripIdRunning.equals("Login Successfully")){
                                println("getting null")
                                CommonClass.isLogin(this@LoginByPinMobileScreen,true)
                                CommonClass.savePreference(this@LoginByPinMobileScreen,"token",sessionToken)
                                CommonClass.savePreference(this@LoginByPinMobileScreen,"userNameRunner",userName)
                               // val intent = Intent(this@LoginByPinMobileScreen, DashboardRunner::class.java)
                               // startActivity(intent)
                               // binding.progressBar.visibility = View.GONE

                            } else {
                                Toast.makeText(applicationContext,"Not Getting Response", Toast.LENGTH_LONG).show()
                            }

                        }else{
                            try {
                                binding.progressBar.visibility = View.GONE
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e:Exception)
                            {
                                binding.progressBar.visibility = View.GONE
                            }
                        }
                    }catch (e:Exception)
                    {
                        binding.progressBar.visibility = View.GONE
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                }
            })

    }

    fun get_device_token(ctx: Context?, isForce: Boolean) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                println("getInstanceId failed" + task.exception)
                return@OnCompleteListener
            }

            // Get new Instance ID token
            try {
                val token: String = task.result!!
                // App.prefs!!.fcmToken = token
                //Cm.savePreference(ctx!!,"fcmToken",token)
                println("val of fcm token is " + token)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        })
        /*if (isForce) {
            App.prefs!!.fcmToken = "token"

        }*/
    }
}
