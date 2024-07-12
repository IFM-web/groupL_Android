package com.ifm360.groupL

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.ifm360.groupL.fragments.MenuFragment
import com.ifm360.groupL.activities.DashBoardScreen
import com.ifm360.groupL.fragments.HomeFragment
import com.ifm360.groupL.fragments.MyTaskFragment


import com.ifm360.groupL.utils.UserObject
import com.ifm360.groupL.databinding.MainActivityBinding
import com.ifm360.groupL.fragments.ERegisterFragment
import com.ifm360.groupL.shared_preference.SaveUsersInSharedPreference

class MainActivity : AppCompatActivity() {
    private lateinit var binding: MainActivityBinding
    private lateinit var dialog: Dialog
    private lateinit var hashMap: HashMap<String, String>
    private lateinit var homeFragment: HomeFragment
    private lateinit var myTaskFragment: MyTaskFragment
    private lateinit var eRegisterFragment: ERegisterFragment
    private lateinit var menuFragment: MenuFragment

    private var otp: String? = null
    private var otpFromLogin: String? = null
    private var otpFromsignUp: String? = null
    private var mOTP: String? = null
    private var mobileNumber: String? = null
    private var empNumber: String? = null
    private var inout: String? = null
    private var locationAutoId: String? = null
    private var pinFromSignin: String? = null
    private var userName: String? = null
    private var companyCode:String?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TAGGGGGGG", "oncreate of main: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}")

        otp = intent.getStringExtra("mPIN")
        otpFromLogin = intent.getStringExtra("mPINFromLogin")
        mobileNumber = intent.getStringExtra("mobileNumber")
        otpFromsignUp = intent.getStringExtra("userPin")
        pinFromSignin = intent.getStringExtra("pinFromSignin")
        empNumber = intent.getStringExtra("empId")
        mOTP = intent.getStringExtra("mOTP")
        userName = intent.getStringExtra("empName")
        companyCode = intent.getStringExtra("companycode")

        println("CompanyCode $companyCode")

        binding = DataBindingUtil.setContentView(this, R.layout.main_activity)
        inout = intent.getStringExtra("INOUTStatus")
        hashMap = HashMap()

        homeFragment = createHomeFragment()
        menuFragment = createMenuFragment()
        myTaskFragment = createTaskFragment()
        eRegisterFragment = createERegisterFragment()

        // Set listener for item clicks
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    addFragment(homeFragment)
                    true
                }
                R.id.navigation_musters -> {
                    if(SaveUsersInSharedPreference.getCompanyCode(this@MainActivity)== "v19" || SaveUsersInSharedPreference.getCompanyCode(this@MainActivity) == "GroupL-InternalN"){
                        addFragment(myTaskFragment)
                        true

                    } else {
                        false
                    }

                }
                R.id.navigation_mydocs -> {
                    addFragment(eRegisterFragment)
                    true
                }
                R.id.navigation_menu -> {
                    addFragment(menuFragment)
                    true
                }
                else -> false
            }
        }

        // Load the initial fragment
        addFragment(homeFragment)
    }

    private fun createHomeFragment(): HomeFragment {
        return when {
            otp != null -> HomeFragment.newInstance(otp.toString(), empNumber.toString(), userName.toString())
            otpFromLogin != null -> HomeFragment.newInstance(otpFromLogin.toString(), empNumber.toString(), userName.toString())
            otpFromsignUp != null -> HomeFragment.newInstance(otpFromsignUp.toString(), empNumber.toString(), userName.toString())
            pinFromSignin != null -> HomeFragment.newInstance(pinFromSignin.toString(), empNumber.toString(), userName.toString())
            else -> HomeFragment.newInstance(UserObject.userPin, UserObject.userId, UserObject.userNames)
        }
    }

    private fun createMenuFragment(): MenuFragment {
        return when {
            otp != null -> MenuFragment.newInstance(otp.toString(), userName.toString(), empNumber.toString())
            otpFromLogin != null -> MenuFragment.newInstance(otpFromLogin.toString(), userName.toString(), empNumber.toString())
            otpFromsignUp != null -> MenuFragment.newInstance(otpFromsignUp.toString(), userName.toString(), empNumber.toString())
            pinFromSignin != null -> MenuFragment.newInstance(pinFromSignin.toString(), userName.toString(), empNumber.toString())
            else -> MenuFragment.newInstance(UserObject.userPin, userName.toString(), UserObject.userId)
        }
    }

    private fun createERegisterFragment(): ERegisterFragment {
        return when {
            otp != null -> ERegisterFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> ERegisterFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null -> ERegisterFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null -> ERegisterFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> ERegisterFragment.newInstance(UserObject.userPin, UserObject.userId)
        }
    }

    private fun createTaskFragment(): MyTaskFragment {
        return when {
            otp != null -> MyTaskFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> MyTaskFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null -> MyTaskFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null -> MyTaskFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> MyTaskFragment.newInstance(UserObject.userPin, UserObject.userId)
        }
    }

    private fun addFragment(fragment: Fragment) {
        Handler().post {
            supportFragmentManager.beginTransaction()
                .replace(R.id.frameLayout_Main, fragment)
                .commit()
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        val fragmentManager: FragmentManager = supportFragmentManager
        val currentFragment: Fragment? = fragmentManager.findFragmentById(R.id.frameLayout_Main)

        when (currentFragment) {
            is HomeFragment -> {
                val dialogBuilder = AlertDialog.Builder(this@MainActivity)
                dialogBuilder.setTitle("GroupL")
                dialogBuilder.setMessage("Are you sure,You want to logout?")
                dialogBuilder.setPositiveButton("Logout") { dialog, _ ->
                    startActivity(Intent(this@MainActivity, DashBoardScreen::class.java))
                    dialog.dismiss()
                }
                dialogBuilder.setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                dialogBuilder.show()
            }

            is MyTaskFragment, is ERegisterFragment, is MenuFragment -> {
                addFragment(homeFragment)
                binding.bottomNavigation.selectedItemId = R.id.navigation_home
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("TAGGGGGGG", "onresume of main: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d("TAGGGGGGG", "onrestart of main: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}")
    }
}

