package com.ifm360.grouplapp.login


import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.MutableLiveData
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.databinding.ActivityGnereratePinCodeScreenBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GnereratePinCodeScreen : AppCompatActivity() {
    private lateinit var edtPincodeLiveData: MutableLiveData<Int>
    private lateinit var binding: ActivityGnereratePinCodeScreenBinding
    private var mobileNumber: String? = null
    private lateinit var retrofitInstance: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_enter_pin_code_screen)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_gnererate_pin_code_screen)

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
        edtPincodeLiveData = MutableLiveData()
        retrofitInstance = RetrofitInstance.apiInstance
        CommonClass.get_device_token(this@GnereratePinCodeScreen,true)
        mobileNumber = intent.getStringExtra("mobileNumber")

binding.progressBar.visibility = View.GONE

        edtPincodeLiveData.observe(this) {
            if (it == 4) {
                binding.btnGenerate.setBackgroundResource(R.drawable.button_back)
                binding.btnGenerate.setTextColor(resources.getColor(R.color.white))
            } else {
                binding.btnGenerate.setBackgroundResource(R.drawable.site_selection_back)
                binding.btnGenerate.setTextColor(resources.getColor(R.color.btn_continue))
            }
        }

        binding.btnGenerate.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            binding.edtEnterPinCode.isEnabled = false
            generatePIN()

        }

        binding.edtEnterPinCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val currentLength = s?.length ?: 0
                edtPincodeLiveData.postValue(currentLength)
            }
            override fun afterTextChanged(s: Editable?) {
            }
        })
    }
    private fun generatePIN() {
        if (binding.edtEnterPinCode.text != null) {


            retrofitInstance.pinGeneraton(
                "sams",
                mobileNumber ?: "",
                binding.edtEnterPinCode.text.toString().trim(),CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@GnereratePinCodeScreen)!!
            ).enqueue(object : Callback<VerifyOtpResponse?> {
                override fun onResponse(
                    call: Call<VerifyOtpResponse?>,
                    response: Response<VerifyOtpResponse?>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()?.get(0)?.MessageID?.toInt() == 1) {

                            retrofitInstance.loginByPIN(
                                "sams",
                                mobileNumber.toString(),
                                binding.edtEnterPinCode.text.toString().trim(),CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@GnereratePinCodeScreen)!!,
                                CommonClass.getDeviceId(this@GnereratePinCodeScreen)
                            ).enqueue(object : Callback<LoginByPINResponse?> {
                                override fun onResponse(
                                    call: Call<LoginByPINResponse?>,
                                    response: Response<LoginByPINResponse?>
                                ) {
                                    if (response.isSuccessful && response.body() != null) {
                                        if (response.body()?.get(0)?.MessageID?.toInt() == 1) {
                                            val user = UserListModel(
                                                response.body()?.get(0)?.EmpName.toString(),
                                                binding.edtEnterPinCode.text.toString().trim(),
                                                response.body()?.get(0)?.EmpNumber.toString(),
                                                response.body()?.get(0)?.LocationAutoID.toString(),
                                                response.body()?.get(0)?.Designation.toString(),
                                                response.body()?.get(0)?.DesignationCode.toString(),
                                                response.body()?.get(0)?.CompanyDesc.toString(),
                                                response.body()?.get(0)?.ClientName.toString(),
                                            )

                                            SaveUsersInSharedPreference.addUserIfNotExists(
                                                this@GnereratePinCodeScreen,
                                                user,
                                                binding.edtEnterPinCode.text.toString().trim(),
                                                response.body()?.get(0)?.EmpNumber.toString()
                                            )
                                            var intent =
                                                Intent(
                                                    this@GnereratePinCodeScreen,
                                                    DashBoardScreen::class.java

                                            )
                                            intent.putExtra(
                                                "userPin",
                                                binding.edtEnterPinCode.text.toString().trim()
                                            )
                                           /* intent.putExtra(
                                                "mMobileFromLogin",
                                                binding.employeeMobileEdt.text.toString().trim()
                                            )*/
                                            startActivity(intent)

                                            binding.progressBar.visibility = View.GONE



                                            Log.d(
                                                "TAGGGGGG",
                                                "onResponse: data called and saved successful"
                                            )

                                        } else {
                                            CommonClass.tryMessageStringOrCommonErrorMsg(this@GnereratePinCodeScreen,
                                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                                            binding.progressBar.visibility = View.GONE

                                        }


                                    }
                                }

                                override fun onFailure(
                                    call: Call<LoginByPINResponse?>,
                                    t: Throwable
                                ) {
                                    binding.progressBar.visibility = View.GONE

                                }
                            })
                            val intent = Intent(
                                this@GnereratePinCodeScreen,
                                DashBoardScreen::class.java
                            )

                            startActivity(intent)
                            Log.d("TAGGGGGG", "onResponse: response is successful")
                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@GnereratePinCodeScreen,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.progressBar.visibility = View.GONE
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@GnereratePinCodeScreen,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.edtEnterPinCode.isEnabled = true
                        Log.d("TAGGGGGG", "onResponse: response is not successful")
                        binding.progressBar.visibility = View.GONE

                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {
                    binding.edtEnterPinCode.isEnabled = true
                    Log.d("TAGGGGGGGG", "onFailure: pin generation failed")
                    binding.progressBar.visibility = View.GONE

                }
            })
        } else {
            CustomToast.showToast(this@GnereratePinCodeScreen, "Please enter 4 digit pin")
            binding.progressBar.visibility = View.GONE

        }
    }

}