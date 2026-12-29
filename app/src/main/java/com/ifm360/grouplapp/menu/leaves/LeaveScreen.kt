package com.ifm360.grouplapp.menu.leaves

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.databinding.ActivityLeaveScreen2Binding
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LeaveScreen : AppCompatActivity() {
    private lateinit var binding: ActivityLeaveScreen2Binding
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //    setContentView(R.layout.activity_leave_screen2)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_leave_screen2)
        ViewCompat.setOnApplyWindowInsetsListener(binding.leavetxtCL) { view, insets ->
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

        Log.d("TAGGGGGGG", "onResume: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}")


        binding.applyLeaveCl.setOnClickListener {
            val intent = Intent(this, LeaveReasonScreen::class.java)
            intent.putExtra("leave", "Apply For Leave")
            startActivity(intent)
        }
        binding.leaveStatusCl.setOnClickListener {
            val intent = Intent(this, LeaveStatusActivity::class.java)
            intent.putExtra("leave", "Leave Application Status")
            startActivity(intent)
        }

        binding.leaveRecordsCl.setOnClickListener {
            val intent = Intent(this, LeaveRecordAcitivity::class.java)
            intent.putExtra("leave", "Leave Records")
            startActivity(intent)
        }
        binding.attendanceCl.setOnClickListener {
            val intent = Intent(this, AttendRegularisation::class.java)
            intent.putExtra("leave", "Leave Records")
            startActivity(intent)

        }
        if (SaveUsersInSharedPreference.getCompanyCode(this@LeaveScreen) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                this@LeaveScreen) == "MMPL"){
            binding.leaveBalanceCard.visibility = View.VISIBLE
            leaveBalance()

        } else {
            binding.leaveBalanceCard.visibility = View.GONE
        }


    }

    private fun leaveBalance() {

        binding.progressBarLr.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val result = retrofitInstance.getLeaveBalance(
                    "sams",
                    UserObject.userId,
                    UserObject.locationAutoId
                )

                binding.progressBarLr.visibility = View.GONE

                val jsonArray = result.asJsonArray
                val obj = jsonArray[0].asJsonObject

                val elBalance = obj.get("Available EL Balance").asString
                val clBalance = obj.get("Available CL Balance").asString
                val totalBalance = obj.get("Total Leave Balance").asString

                binding.tvELBalance.text = "Available EL Balance: $elBalance"
                binding.tvCLBalance.text = "Available CL Balance: $clBalance"
                binding.tvTotalBalance.text = "Total Leave Balance: $totalBalance"

            } catch (e: Exception) {
                binding.progressBarLr.visibility = View.GONE
                CustomToast.showToast(this@LeaveScreen, "Failure: ${e.message}")
            }
        }
    }

    override fun onBackPressed() {
       // startActivity(Intent(this@LeaveScreen, MainActivity::class.java))
        super.onBackPressed()
    }





}