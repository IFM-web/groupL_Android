package com.ifm360.grouplapp.home


import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.common.UtilModel
import com.ifm360.grouplapp.databinding.ActivityGetTourBinding
import com.ifm360.grouplapp.databinding.MainActivityBinding
import com.ifm360.grouplapp.ifm.MyTaskFragment
import com.ifm360.grouplapp.menu.MenuFragment
import com.ifm360.grouplapp.menu.attendregular.AttenRegulFragment
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation
import com.ifm360.grouplapp.menu.eregister.ERegisterFragment
import com.ifm360.grouplapp.menu.leaves.LeaveFragment
import com.ifm360.grouplapp.menu.musters.MusterFragment
import com.ifm360.grouplapp.menu.musters.MustersDate
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.task.OldTaskFragment
import com.regula.facesdk.FaceSDK

class MainActivity : AppCompatActivity() {

    private lateinit var dialog: Dialog
    private lateinit var hashMap: HashMap<String, String>
    private lateinit var homeFragment: HomeFragment
    private lateinit var myTaskFragment: MyTaskFragment
    private lateinit var oldTaskFragment: OldTaskFragment
    private lateinit var menuFragment: MenuFragment
    private lateinit var runnerFragment:RunnerDashboard
    private lateinit var onDutyFragment: OnDutyFragment
    private lateinit var attenRegulFragment:AttenRegulFragment
    private lateinit var musterFragment: MusterFragment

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



    private val REQUEST_CODE_END_PUB_TRIP = 1
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null
    lateinit var binding: MainActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = MainActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.topIconsCL) { view, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top

            view.setPadding(
                view.paddingLeft,
                topInset,
                view.paddingRight,
                view.paddingBottom
            )

            insets
        }

        FaceSDK.Instance().initialize(this) { status, e ->
            if (!status) {
                Toast.makeText(this,
                    "Init finished with error: " + (if (e != null) e.message else ""),
                    Toast.LENGTH_LONG).show()
                return@initialize
            }
            Log.d("MainActivity", "FaceSDK init completed successfully")
        }
        Log.d("TAGGGGGGG", "oncreate of main: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}")
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        requestLocationUpdates()

        otp = intent.getStringExtra("mPIN")
        otpFromLogin = intent.getStringExtra("mPINFromLogin")
        mobileNumber = intent.getStringExtra("mobileNumber")
        otpFromsignUp = intent.getStringExtra("userPin")
        pinFromSignin = intent.getStringExtra("pinFromSignin")
        empNumber = intent.getStringExtra("empId")
        mOTP = intent.getStringExtra("mOTP")
        userName = intent.getStringExtra("empName")
        companyCode = intent.getStringExtra("companyCode")

        println("CompanyCode $companyCode")

      ///  binding = DataBindingUtil.setContentView(this, R.layout.main_activity)
        inout = intent.getStringExtra("INOUTStatus")
        hashMap = HashMap()

        homeFragment = createHomeFragment()
        menuFragment = createMenuFragment()
        myTaskFragment = createTaskFragment()
        oldTaskFragment = createOldTaskFragment()
        runnerFragment = createRunnerDashBoardFragment()
        onDutyFragment = createOnDutyFragment()
        attenRegulFragment = createAttenRegulFragment()
        musterFragment = createMusterFragment()



        // Set listener for item clicks
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    addFragment(homeFragment)
                    true
                }
                R.id.navigation_leaves -> {
                    addFragment(onDutyFragment)
                    true
                }
                R.id.navigation_muster -> {
                    addFragment(musterFragment)
                   /* val intent = Intent(this@MainActivity, MustersDate::class.java)
                    startActivity(intent)*/
                    true
                }
                R.id.navigation_attRegu -> {
                  addFragment(attenRegulFragment)
                    true
                }
                /*R.id.navigation_musters -> {
                    if(SaveUsersInSharedPreference.getCompanyCode(this@MainActivity)== "v19" || SaveUsersInSharedPreference.getCompanyCode(this@MainActivity) == "GroupL-InternalN"){
                        addFragment(myTaskFragment)
                        true

                    } else {
                        false
                    }

                }*/
               /* R.id.navigation_mydocs -> {
                    ///if(SaveUsersInSharedPreference.getCompanyCode(this@MainActivity) != "GroupL-InternalN"){
                        addFragment(oldTaskFragment)
                        true

                   *//* } else {
                        false
                    }*//*
                }*/
                R.id.navigation_menu -> {
                    addFragment(menuFragment)
                    true
                }
               /* R.id.navigation_goCrew-> {
                    if(CommonClass.checkLogin(this@MainActivity)){
                        addFragment(runnerFragment)
                        true
                    } else{
                        false
                    }

                }*/
                else -> false
            }
        }

        // Load the initial fragment
        addFragment(homeFragment)


    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_END_PUB_TRIP && resultCode == Activity.RESULT_OK) {
            // Refresh the RunnerDashboard fragment
            val fragment = supportFragmentManager.findFragmentById(R.id.frameLayout_Main) as? RunnerDashboard
            fragment?.refreshData()  // Implement this method in your fragment to refresh its data
        }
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
            otp != null -> MenuFragment.newInstance(otp.toString(), userName.toString(), empNumber.toString(),companyCode.toString())
            otpFromLogin != null -> MenuFragment.newInstance(otpFromLogin.toString(), userName.toString(), empNumber.toString(),companyCode.toString())
            otpFromsignUp != null -> MenuFragment.newInstance(otpFromsignUp.toString(), userName.toString(), empNumber.toString(),companyCode.toString())
            pinFromSignin != null -> MenuFragment.newInstance(pinFromSignin.toString(), userName.toString(), empNumber.toString(),companyCode.toString())
            else -> MenuFragment.newInstance(UserObject.userPin, userName.toString(), UserObject.userId,companyCode.toString())
        }
    }

    private fun createOldTaskFragment(): OldTaskFragment {
        return when {
            otp != null -> OldTaskFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> OldTaskFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null -> OldTaskFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null -> OldTaskFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else ->OldTaskFragment.newInstance(UserObject.userPin, UserObject.userId)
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



    private fun createRunnerDashBoardFragment(): RunnerDashboard {
        return when {
            otp != null -> RunnerDashboard.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> RunnerDashboard.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null -> RunnerDashboard.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null -> RunnerDashboard.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> RunnerDashboard.newInstance(UserObject.userPin, UserObject.userId)
        }
    }
    private fun createOnDutyFragment(): OnDutyFragment {
        return when {
            otp != null -> OnDutyFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> OnDutyFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null -> OnDutyFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null -> OnDutyFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> OnDutyFragment.newInstance(UserObject.userPin, UserObject.userId)
        }
    }

    private fun createAttenRegulFragment(): AttenRegulFragment {
        return when {
            otp != null -> AttenRegulFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> AttenRegulFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null ->AttenRegulFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null ->AttenRegulFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> AttenRegulFragment.newInstance(UserObject.userPin, UserObject.userId)
        }
    }
    private fun createMusterFragment(): MusterFragment {
        return when {
            otp != null -> MusterFragment.newInstance(otp.toString(), empNumber.toString())
            otpFromLogin != null -> MusterFragment.newInstance(otpFromLogin.toString(), empNumber.toString())
            otpFromsignUp != null ->MusterFragment.newInstance(otpFromsignUp.toString(), empNumber.toString())
            pinFromSignin != null ->MusterFragment.newInstance(pinFromSignin.toString(), empNumber.toString())
            else -> MusterFragment.newInstance(UserObject.userPin, UserObject.userId)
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

            is MyTaskFragment, is ERegisterFragment, is MenuFragment ,is RunnerDashboard , is AttenRegulFragment,is MusterFragment , is OnDutyFragment-> {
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
    private fun requestLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 2000 // 10 seconds
            fastestInterval = 2000 // 5 seconds
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        mFusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                // Handle the new location
                currentLocation = location // Store the current location
                println("currentLocEndSelf$currentLocation")
                GlobalLocation.location = UtilModel(
                    latitude = location.latitude.toString(),
                    longitude = location.longitude.toString(),
                    altitude = location.altitude.toString()
                )

            }
        }
    }

    private fun stopLocationUpdate(){
        mFusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopLocationUpdate()
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdate()
    }
}

