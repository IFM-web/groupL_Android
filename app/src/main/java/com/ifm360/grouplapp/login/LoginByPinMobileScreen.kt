package com.ifm360.grouplapp.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.databinding.ActivityLoginByPinMobileScreenBinding
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception

class LoginByPinMobileScreen : AppCompatActivity() {
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var binding: ActivityLoginByPinMobileScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_by_pin_mobile_screen)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_login_by_pin_mobile_screen)
        retrofitInstance = RetrofitInstance.apiInstance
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
                    CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@LoginByPinMobileScreen)!!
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
                                        response.body()?.get(0)?.Designation.toString()

                                    )


                                SaveUsersInSharedPreference.addUserIfNotExists(
                                    this@LoginByPinMobileScreen,
                                    usersList,
                                    binding.employeepinEdt.text.toString(),
                                    response.body()?.get(0)?.EmpNumber.toString()
                                )
                                val intent =
                                    Intent(this@LoginByPinMobileScreen, MainActivity::class.java)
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
                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE

                                binding.employeepinEdt.text.clear()
                                binding.employeeMobileEdt.text.clear()
                            } else {
                                CustomToast.showToast(
                                    this@LoginByPinMobileScreen,
                                    response.body()?.get(0)?.MessageString.toString()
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
