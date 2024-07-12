package com.ifm360.groupL.activities

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.ifm360.groupL.R
import com.ifm360.groupL.databinding.ActivityDashBoardScreenBinding
import com.ifm360.groupL.databinding.ActivityLeaveStatusBinding
import com.ifm360.groupL.databinding.ActivityPermissionBinding
import com.ifm360.groupL.shared_preference.SaveUsersInSharedPreference

class PermissionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPermissionBinding
    var ctx: Context? = null
    var askPermission = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_permission)
        binding = ActivityPermissionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ctx = this@PermissionActivity
        binding.continueTv.setOnClickListener {
            askPermission = true
            //requestPermissions()
            SaveUsersInSharedPreference.savePermissionId(ctx!!,"1")
            val intent = Intent(this@PermissionActivity, RegistrationScreen::class.java)
            startActivity(intent)
            finish()

        }


        binding.cancelTv.setOnClickListener {
            finish()
        }


    }
}