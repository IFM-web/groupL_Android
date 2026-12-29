package com.ifm360.grouplapp.login

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.UnderlineSpan
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.databinding.ActivitySignUpWithoutMobileBinding
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.CommonClass
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception

class SignUpWithoutMobile : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpWithoutMobileBinding

    private lateinit var retrofitInstance: ApiInterface
    private lateinit var retrofitInstance2:ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_sign_up_without_mobile)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up_without_mobile)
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
        retrofitInstance = RetrofitInstance.apiInstance
        retrofitInstance2 = RetrofitInstanceB.apiInstance
        CommonClass.get_device_token(this@SignUpWithoutMobile,true)
        binding.progressBar.visibility = View.GONE
        binding.btnGenerate.isEnabled = false
        binding.progressBar.visibility = View.GONE
        val textToUnderline = binding.validatePin.text.toString()
        binding.validatePin.visibility = View.VISIBLE
        // Create a SpannableString with the text you want to underline
        val underlinedText = SpannableString(textToUnderline)

        // Apply the UnderlineSpan to the entire text
        underlinedText.setSpan(
            UnderlineSpan(),
            0,
            textToUnderline.length,
            Spanned.SPAN_INCLUSIVE_INCLUSIVE
        )

        // Set the SpannableString to the TextView
        binding.validatePin.text = underlinedText

        binding.btnGenerate.setOnClickListener {
            binding.employeeidEdt.isClickable = false
            binding.employeeidEdt.isEnabled = false
            pinGenerationByEmployeeId(
                "sams",
                binding.employeeidEdt.text.toString().trim(),
                binding.employeepinEdt.text.toString().trim()
            )
            binding.btnGenerate.isClickable = false
        }

        binding.employeepinEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.employeepinEdt.text.toString().trim().length == 4) {
                    binding.btnGenerate.setBackgroundResource(R.drawable.button_back)
                    binding.btnGenerate.setTextColor(resources.getColor(R.color.white))
                }
            }

            override fun afterTextChanged(p0: Editable?) {
                /*  val stringWithoutSpaces = p0.toString().replace(" ", "")
                  if (p0.toString() != stringWithoutSpaces) {
                      binding.employeepinEdt.setText(stringWithoutSpaces)
                      binding.employeepinEdt.setSelection(stringWithoutSpaces.length) // Move cursor to the end
                  }*/
            }
        })
        binding.validatePin.setOnClickListener {
            if (binding.employeeidEdt.text.toString().length >= 2) {
                binding.employeeidEdt.isClickable = false
                binding.employeeidEdt.isEnabled = false
                validateEmployeeId(binding.employeeidEdt.text.toString().trim())

            }else{
                CustomToast.showToast(this@SignUpWithoutMobile,"Please Enter Employee Id")
            }

        }

        binding.employeeidEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.validatePin.visibility = View.VISIBLE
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

    private fun validateEmployeeId(empId: String) {
        retrofitInstance.validateEmployeeId("sams", empId)
            .enqueue(object : Callback<VerifyOtpResponse?> {
                override fun onResponse(
                    call: Call<VerifyOtpResponse?>,
                    response: Response<VerifyOtpResponse?>
                ) {
                    if (response.isSuccessful) {
                        if (response.body()?.get(0)?.MessageID.toString().toInt() == 1) {

                            binding.employeepinLL.visibility = View.VISIBLE
                            binding.employeepinEdt.inputType = InputType.TYPE_CLASS_NUMBER
                            binding.validatePin.visibility = View.GONE
                            binding.btnGenerate.isEnabled = true

                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.employeeidEdt.isClickable = true
                            binding.employeeidEdt.isEnabled = true
                        }


                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.employeeidEdt.isClickable = true
                        binding.employeeidEdt.isEnabled = true
                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {
                    binding.employeeidEdt.isClickable = true
                    binding.employeeidEdt.isEnabled = true
                }
            })
    }

    private fun pinGenerationByEmployeeId(connectionKey: String, empId: String, pin: String) {

        binding.progressBar.visibility = View.VISIBLE

        retrofitInstance.pinGenerationByEmpId(connectionKey, empId, pin,CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@SignUpWithoutMobile)!!)
            .enqueue(object : Callback<VerifyOtpResponse?> {
                override fun onResponse(
                    call: Call<VerifyOtpResponse?>,
                    response: Response<VerifyOtpResponse?>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()?.get(0)?.MessageID.toString().toInt() == 1) {

                            CustomToast.showToast(
                                this@SignUpWithoutMobile,
                                "Pin generation Successful"
                            )
                            loginByEmployeeId("sams", empId, pin)
                        } else {

                            CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.btnGenerate.isClickable = true
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.btnGenerate.isClickable = true

                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {
                    binding.btnGenerate.isClickable = true

                }
            })
    }

    private fun loginByEmployeeId(connectionKey: String, empId: String, pin: String) {
        SaveUsersInSharedPreference.clearProfileImagePath(this@SignUpWithoutMobile)
        retrofitInstance.loginByemployeeId(connectionKey, empId, pin,CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@SignUpWithoutMobile)!!,CommonClass.getDeviceId(this@SignUpWithoutMobile))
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
                            //    callRunnerSession(runnerUserId,sessionID)
                                SaveUsersInSharedPreference.addUserIfNotExists(
                                    this@SignUpWithoutMobile,
                                    user,
                                    pin,
                                    response.body()?.get(0)?.EmpNumber.toString()
                                )
                                val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                                SaveUsersInSharedPreference.saveCompanyCode(
                                    this@SignUpWithoutMobile,
                                    companyCode
                                )
                                val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                                if (empImageBase64.isNotEmpty()) {
                                    SaveUsersInSharedPreference.saveProfileImage(this@SignUpWithoutMobile, empImageBase64)
                                }

                                val intent =
                                    Intent(this@SignUpWithoutMobile, DashBoardScreen::class.java)
                                intent.putExtra("userPin", pin)
                                intent.putExtra("companycode", companyCode)

                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE

                            } else {


                                SaveUsersInSharedPreference.addUserIfNotExists(
                                    this@SignUpWithoutMobile,
                                    user,
                                    pin,
                                    response.body()?.get(0)?.EmpNumber.toString()
                                )
                                val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                                SaveUsersInSharedPreference.saveCompanyCode(
                                    this@SignUpWithoutMobile,
                                    companyCode
                                )
                                val empImageBase64 = response.body()?.get(0)?.ImageBase64String ?: ""
                                if (empImageBase64.isNotEmpty()) {
                                    SaveUsersInSharedPreference.saveProfileImage(this@SignUpWithoutMobile, empImageBase64)
                                }

                                val intent =
                                    Intent(this@SignUpWithoutMobile, DashBoardScreen::class.java)
                                intent.putExtra("userPin", pin)
                                intent.putExtra("companycode", companyCode)

                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE
                            }

                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.btnGenerate.isClickable = true
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@SignUpWithoutMobile,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.btnGenerate.isClickable = true
                    }
                }

                override fun onFailure(call: Call<LoginByPINResponse?>, t: Throwable) {
                    binding.btnGenerate.isClickable = true
                }
            })
    }

    private fun callRunnerSession(userName:String,sessionToken:String) {
        binding.progressBar.visibility = View.VISIBLE
        val params: MutableMap<String, String> = HashMap()
        params.put("userName", userName)
        params.put("deviceId",CommonClass.getDeviceId(this@SignUpWithoutMobile))
        params.put("deviceToken",SaveUsersInSharedPreference.getFCMToken(this@SignUpWithoutMobile)!!)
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
                                CommonClass.isLogin(this@SignUpWithoutMobile,true)
                                CommonClass.savePreference(this@SignUpWithoutMobile,"token",sessionToken)
                                CommonClass.savePreference(this@SignUpWithoutMobile,"userNameRunner",userName)
                                val intent = Intent(this@SignUpWithoutMobile, DashBoardScreen::class.java)
                                startActivity(intent)
                                binding.progressBar.visibility = View.GONE

                            } else {
                                Toast.makeText(applicationContext,"Not Getting Response", Toast.LENGTH_LONG).show()
                            }

                        }else{
                            try {
                                binding.progressBar.visibility = View.GONE
                                val jsonobject = JSONObject(response.body()!!.toString())
                                val message= jsonobject.getString("message")
                                Toast.makeText(applicationContext,message, Toast.LENGTH_LONG).show()
                            }catch (e: Exception)
                            {
                                binding.progressBar.visibility = View.GONE
                            }
                        }
                    }catch (e: Exception)
                    {
                        binding.progressBar.visibility = View.GONE
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                }
            })

    }

}