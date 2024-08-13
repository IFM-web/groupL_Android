package com.ifm360.grouplapp.login

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.common.TransparentProgressDialog
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivitySignUpScreenBinding
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.CommonClass
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignInScreen : AppCompatActivity() {

    private lateinit var retrofitInstance: ApiInterface
    private lateinit var binding: ActivitySignUpScreenBinding
    lateinit var transparentProgressDialog: TransparentProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up_screen)
        transparentProgressDialog = TransparentProgressDialog(this, R.drawable.loader, "")
        transparentProgressDialog.dismiss()
        retrofitInstance = RetrofitInstance.apiInstance
        CommonClass.get_device_token(this@SignInScreen,true)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up_screen)
        binding.progressBar.visibility = View.GONE
        binding.btnContinue.isEnabled = false

        binding.btnContinue.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE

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
        transparentProgressDialog.show()
        retrofitInstance.loginByemployeeId("sams", empId, pin,CommonClass.getDeviceOS(),SaveUsersInSharedPreference.getFCMToken(this@SignInScreen)!!)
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
                                response.body()?.get(0)?.Designation.toString()

                            )

                            SaveUsersInSharedPreference.addUserIfNotExists(
                                this@SignInScreen,
                                user,
                                pin,
                                response.body()?.get(0)?.EmpNumber.toString()
                            )
                            val companyCode = response.body()?.get(0)?.CompanyCode.toString()
                            SaveUsersInSharedPreference.saveCompanyCode(this@SignInScreen,companyCode)

                            val intent =
                                Intent(
                                    this@SignInScreen,
                                    MainActivity::class.java
                                )
                            intent.putExtra("pinFromSignin", pin)
                            intent.putExtra("empId", response.body()?.get(0)?.EmpNumber)
                            intent.putExtra("empName", response.body()?.get(0)?.EmpName)
                            intent.putExtra("companycode",companyCode)
                            startActivity(intent)
                            binding.progressBar.visibility = View.GONE

                        } else {
                            CommonClass.tryMessageStringOrCommonErrorMsg(this@SignInScreen,
                                response.body()?.get(0)?.MessageString, defaultMsg = null)
                            binding.progressBar.visibility = View.GONE
                        }
                    } else {
                        CommonClass.tryMessageStringOrCommonErrorMsg(this@SignInScreen,
                            response.body()?.get(0)?.MessageString, defaultMsg = null)
                        binding.progressBar.visibility = View.GONE

                    }
                    transparentProgressDialog.dismiss()
                }

                override fun onFailure(call: Call<LoginByPINResponse?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    transparentProgressDialog.dismiss()
                }
            })


    }


}
