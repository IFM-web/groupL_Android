package com.ifm360.grouplapp.menu.profile

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityProfileScreenBinding
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.home.MainActivity

class ProfileScreen : AppCompatActivity() {
    private lateinit var binding: ActivityProfileScreenBinding
    private var empName:String?=null
    private var empDesignation:String?=null
    private var empDetails:UserListModel?=null
    private var pin:String?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_profile_screen)
binding = DataBindingUtil.setContentView(this,R.layout.activity_profile_screen)

        pin = intent.getStringExtra("mPIN")
       empName  = intent.getStringExtra("empName")


        val usersList = SaveUsersInSharedPreference.getList(this@ProfileScreen)

        for (user in usersList){
            if (user.pin== UserObject.userPin&&user.userName== UserObject.userNames){
                empName = user.userName
                empDesignation = user.designation
                binding.employeeDesignation.text = empDesignation
                binding.employeeName.text = user.userName
            }
        }

    }

    override fun onBackPressed() {
        val intent = Intent(this@ProfileScreen, MainActivity::class.java)
        intent.putExtra("mPIN",pin)
        intent.putExtra("empName",empName)
        startActivity(intent)
        super.onBackPressed()
    }
}