package com.ifm360.groupL.activities

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.ifm360.groupL.MainActivity
import com.ifm360.groupL.R
import com.ifm360.groupL.databinding.ActivityLeaveScreen2Binding
import com.ifm360.groupL.databinding.ActivityLeaveScreenBinding
import com.ifm360.groupL.utils.UserObject
import java.util.Calendar

class LeaveScreen : AppCompatActivity() {

    private lateinit var binding: ActivityLeaveScreen2Binding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //    setContentView(R.layout.activity_leave_screen2)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_leave_screen2)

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

    }

    override fun onBackPressed() {
        startActivity(Intent(this@LeaveScreen,MainActivity::class.java))
        super.onBackPressed()
    }





}