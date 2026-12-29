package com.ifm360.grouplapp.home


import ShiftSelectionResponse
import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import com.bumptech.glide.Glide
import com.google.android.datatransport.runtime.scheduling.persistence.EventStoreModule_PackageNameFactory.packageName
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CheckInternetConnection
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.GlobalLocation
import com.ifm360.grouplapp.common.Keys
import com.ifm360.grouplapp.common.ShiftDetailsObject
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.common.UtilModel
import com.ifm360.grouplapp.databinding.FragmentHomeBinding
import com.ifm360.grouplapp.modelclasses.InOutTimeModel
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GetGeoMappedSmartFm
import com.ifm360.grouplapp.modelclasses.postmodel.PostModel
import com.ifm360.grouplapp.modelclasses.postmodel.PostModelItem
import com.ifm360.grouplapp.modelclasses.shiftwithtime_model.ShiftWithTimeResponse
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.grouplapp.services.CoM
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.shared_preference.shared_preference_models.CurrentUserShiftsDetails
import com.regula.facesdk.FaceSDK
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {
    private var base64: String? = null
    private lateinit var binding: FragmentHomeBinding
    private lateinit var context: Context
    private var otp: String? = null
    private var empNumber: String? = null
    private var userName: String? = null
    private var retrofitInstance: ApiInterface = RetrofitInstance.apiInstance
    private lateinit var addAccountAdapter: AddAccountAdapter
    private lateinit var shiftListInPref: ArrayList<String>
    private lateinit var siteListInPref: ArrayList<String>
    private lateinit var shiftList: ArrayList<String>
    private lateinit var siteList: ArrayList<String>
    private lateinit var postList: ArrayList<PostModelItem>
    private lateinit var inOutTimeList: ArrayList<InOutTimeModel>
    private lateinit var siteNamesList: ArrayList<Pair<String, String>>
    private lateinit var siteAsmtList: ArrayList<Pair<String, String>>
    private lateinit var locationIdList: ArrayList<String>
    private lateinit var shiftListTiming: ArrayList<String>
    private var shiftSelect: String? = ""
    private var postSelect: String? = ""
    private var shiftSelectFromSF: String? = null
    private var siteSelect: String? = ""
    private lateinit var currentShiftActualLiveData: MutableLiveData<String>
    private lateinit var currentShiftServerLiveData: MutableLiveData<InOutTimeModel>
    private var locationRequest: LocationRequest? = null
    private var mLongitude: String? = null
    private var mAltitude: String? = null
    private var currentUser: UserListModel? = null
    private var empDesignation: String? = null
    private var asmtId: String? = null
    private var empName: String? = null
    private var locationAutoId: String? = null
    private var inTime: String? = null
    private var outTime: String? = null
    private var isSiteAttendanceExist: Boolean = false
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private lateinit var notificationManager: NotificationManagerCompat



    companion object {
        private const val ARG_OTP = "otp"
        private const val ARG_EMP_NUMBER = "empNumber"
        private const val ARG_USER_NAME = "userName"

        fun newInstance(otp: String, empNumber: String, userName: String): HomeFragment {
            val fragment = HomeFragment()
            val args = Bundle()
            args.putString(ARG_OTP, otp)
            args.putString(ARG_EMP_NUMBER, empNumber)
            args.putString(ARG_USER_NAME, userName)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            otp = it.getString(ARG_OTP)
            empNumber = it.getString(ARG_EMP_NUMBER)
            userName = it.getString(ARG_USER_NAME)
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context
    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_home, container, false)
        currentUser = SaveUsersInSharedPreference.getUserByPin(requireContext(), otp!!, userName!!)
        locationAutoId = currentUser?.LocationAutoId.toString()
        empName = currentUser?.userName
        UserObject.userNames = currentUser?.userName.toString()
        UserObject.userId = currentUser?.empId.toString()
        UserObject.userPin = currentUser?.pin.toString()
        UserObject.designation = currentUser?.designation.toString()
        UserObject.locationAutoId = currentUser?.LocationAutoId.toString()
        UserObject.companyName = currentUser?.companyName.toString()
        UserObject.clientName = currentUser?.clientCode.toString()

        empNumber = currentUser?.empId.toString()
        empDesignation = currentUser?.designation
        val allUsers = SaveUsersInSharedPreference.getList(requireContext())
        notificationManager = NotificationManagerCompat.from(requireContext())


        binding.userName.text = currentUser?.userName
        binding.userId.text = empNumber
        binding.designation.text = currentUser?.designation
        binding.versionName.text = CommonClass.getVersionName(requireContext())

        binding.shiftStartdateText.text = getFormattedDate()
        binding.shiftEnddateText.text = getFormattedDate()
        binding.join.text = getFormattedDate()
        binding.out.text = getFormattedDate()
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        requestLocationUpdates()

        GlobalLocation.location = UtilModel(
            CheckInternetConnection().GetLocation(requireContext())?.latitude.toString(),
            CheckInternetConnection().GetLocation(requireContext())?.longitude.toString(),
            CheckInternetConnection().GetLocation(requireContext())?.altitude.toString()
        )



        binding.checkoutBtn.isEnabled = false
        binding.btnLogout.setOnClickListener {
            SaveUsersInSharedPreference.checkAndRemoveOldCheckInTime(context)
            startActivity(Intent(requireContext(), DashBoardScreen::class.java))

            Keys.InExist = true
            CoM.stopNewOrderServiceIfRunning(requireContext())
        }
        shiftListTiming = ArrayList()
        siteListInPref = ArrayList()
        shiftListInPref = ArrayList()
        siteList = ArrayList()
        inOutTimeList = ArrayList()
        shiftList = ArrayList()
        postList = ArrayList()
        siteNamesList = ArrayList()
        siteAsmtList = ArrayList()
        locationIdList = ArrayList()
        currentShiftActualLiveData = MutableLiveData()
        currentShiftServerLiveData = MutableLiveData()

        val imagePath = SaveUsersInSharedPreference.getProfileImagePath(requireContext())
        if (!imagePath.isNullOrEmpty()) {
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.profilePic.setImageBitmap(bitmap)

            }
        }



        /* CoroutineScope(Dispatchers.IO).launch {
             getLastLocation()
         }*/
        /// SaveUsersInSharedPreference.clearCheckInOutTimesIfNeeded(requireContext())

        binding.checkInBtn.setOnClickListener {
            Log.d(
                "TAAAAAAAAAA",
                "onCreateView:outside $siteSelect $shiftSelect $postList ...................."
            )
         ////   if (SaveUsersInSharedPreference.getUserRegisteredImage(context).trim() == "") {
      ////          getImageArray();
       ////     } else {

            getImageArray { success ->

                if (success) {

                    if (siteSelect!!.isNotEmpty() && shiftSelect!!.isNotEmpty()) {
                        if (postList.size == 1) {
                            val post = postList[0]
                            if (post != null && post.PostAutoId != null) {
                                binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
                                binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
                                binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                                binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                                ShiftDetailsObject.inOut = "IN"
                                ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                                ShiftDetailsObject.siteSElect = siteSelect.toString()
                                ShiftDetailsObject.postSelect = ""
                                ShiftDetailsObject.post = post.PostAutoId
                                checkPostWithSite(post.PostAutoId)
                            } else {
                                CustomToast.showToast(requireContext(), "Invalid Data")
                            }
                        } else if (postList.size > 1) {
                            ShiftDetailsObject.inOut = "IN"
                            ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                            ShiftDetailsObject.siteSElect = siteSelect.toString()
                            ShiftDetailsObject.postSelect = ""
                            binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
                            binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
                            binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                            binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                            val intent = Intent(requireContext(), ScannerScreen::class.java)
                            intent.putExtra("INOUTStatus", "IN")
                            intent.putExtra("mPIN", otp)
                            intent.putExtra("empName", userName)
                            intent.putExtra("shiftSelect", shiftSelect)
                            intent.putExtra("siteSelect", siteSelect)
                            startActivity(intent)
                        } else {
                            CustomToast.showToast(requireContext(), "Please select Shift and Site")
                        }
                    } else {
                        CustomToast.showToast(requireContext(), "Please select Shift and Site")
                    }

                } else {

                    CustomToast.showToast(
                        requireContext(),
                        "Image not available"
                    )
                }
            }

        ////    }
        }

        binding.registerBtn.setOnClickListener {
            if (CheckInternetConnection().isInternetAvailable(requireContext())) {
                startFaceCaptureActivity()
            } else {
                CustomToast.showToast(requireContext(), "Please connect to internet")
            }
        }

        binding.checkoutBtn.setOnClickListener {
            /////if (SaveUsersInSharedPreference.getUserRegisteredImage(context).trim() == "") {
           ////     println("ImageCheckOut ${SaveUsersInSharedPreference.getUserRegisteredImage(context).trim()}")
        ////    getImageArray()
        ///    } else {
            getImageArray { success ->

                if (success) {

                    if (siteSelect!!.isNotEmpty() && shiftSelect!!.isNotEmpty()) {
                        if (postList.size == 1) {
                            val post = postList[0]
                            if (post != null && post.PostAutoId != null) {
                                binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
                                binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
                                binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                                binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                                ShiftDetailsObject.inOut = "IN"
                                ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                                ShiftDetailsObject.siteSElect = siteSelect.toString()
                                ShiftDetailsObject.postSelect = ""
                                ShiftDetailsObject.post = post.PostAutoId
                                checkPostWithSite(post.PostAutoId)
                            } else {
                                CustomToast.showToast(requireContext(), "Invalid Data")
                            }
                        } else if (postList.size > 1) {
                            ShiftDetailsObject.inOut = "IN"
                            ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                            ShiftDetailsObject.siteSElect = siteSelect.toString()
                            ShiftDetailsObject.postSelect = ""
                            binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
                            binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
                            binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                            binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                            val intent = Intent(requireContext(), ScannerScreen::class.java)
                            intent.putExtra("INOUTStatus", "IN")
                            intent.putExtra("mPIN", otp)
                            intent.putExtra("empName", userName)
                            intent.putExtra("shiftSelect", shiftSelect)
                            intent.putExtra("siteSelect", siteSelect)
                            startActivity(intent)
                        } else {
                            CustomToast.showToast(requireContext(), "Please select Shift and Site")
                        }
                    } else {
                        CustomToast.showToast(requireContext(), "Please select Shift and Site")
                    }

                    if (siteSelect!!.isNotEmpty() && shiftSelect!!.isNotEmpty() && postList.size == 1) {
                        println("ImageCheckOut ${SaveUsersInSharedPreference.getUserRegisteredImage(context).trim()}")
                        val post = postList[0]
                        binding.checkoutBtn.isEnabled = false
                        binding.checkInBtn.setTextColor(resources.getColor(R.color.check_btn))
                        binding.checkInBtn.setBackgroundResource(R.drawable.button_backwhite)
                        binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
                        binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
                        ShiftDetailsObject.inOut = "OUT"
                        ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                        ShiftDetailsObject.siteSElect = siteSelect.toString()
                        ShiftDetailsObject.post = postList[0].PostAutoId
                        checkPostWithSite(post.PostAutoId)
                        /*  val intent = Intent(requireContext(), CheckInScreen::class.java)
                          intent.putExtra("INOUTStatus", "OUT")
                          intent.putExtra("mPIN", otp)
                          intent.putExtra("empName", userName)
                          intent.putExtra("shiftSelect", shiftSelect)
                          intent.putExtra("siteSelect", siteSelect)
                          startActivity(intent)*/
                    } else if (siteSelect!!.isNotEmpty() && shiftSelect!!.isNotEmpty() && postList.size > 1) {
                        binding.checkoutBtn.isEnabled = false
                        binding.checkInBtn.setTextColor(resources.getColor(R.color.check_btn))
                        binding.checkInBtn.setBackgroundResource(R.drawable.button_backwhite)
                        binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
                        binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
                        ShiftDetailsObject.inOut = "OUT"
                        ShiftDetailsObject.shiftSelect = shiftSelect.toString()
                        ShiftDetailsObject.siteSElect = siteSelect.toString()
                        ShiftDetailsObject.post = postList[0].PostAutoId
                        val intent = Intent(requireContext(), ScannerScreen::class.java)
                        intent.putExtra("INOUTStatus", "OUT")
                        intent.putExtra("mPIN", otp)
                        intent.putExtra("empName", userName)
                        intent.putExtra("shiftSelect", shiftSelect)
                        intent.putExtra("siteSelect", siteSelect)
                        startActivity(intent)
                    }

                } else {

                    CustomToast.showToast(
                        requireContext(),
                        "Image not available"
                    )
                }
            }


        }
     ////   }
        checkNotificationEnabled()


        return binding.root
    }

    private fun checkNotificationEnabled() {
        val areNotificationsEnabled = notificationManager.areNotificationsEnabled()

        if (areNotificationsEnabled) {
            // Notifications are allowed for your app
            //Toast.makeText(this,"Notification Enabled",Toast.LENGTH_SHORT).show()
            println("Notification Enabled")
        } else {
            // Notifications are not allowed for your app

            val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            builder.setCancelable(false)

            builder.setTitle("Notification")
            builder.setMessage("Please Enable Notification For GroupL")

            builder.setPositiveButton("Ok") { dialog, which ->
                try {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName(requireContext()))
                    startActivity(intent)
                } catch (exception: java.lang.Exception) {
                    exception.message
                }
            }
            builder.show()

        }

    }

    private fun startFaceCaptureActivity() {
        if (CheckInternetConnection().isCameraPermissionExistsAndRequest(requireActivity(), true)) {
            FaceSDK.Instance().presentFaceCaptureActivity(context) { faceCaptureResponse ->
                if (faceCaptureResponse.getException() == null) {
                    if (faceCaptureResponse.getImage() != null) {
                        CommonClass.image_back_cam = faceCaptureResponse.getImage()!!.getBitmap()
                        if (CommonClass.image_back_cam != null) {
                            base64 = CommonClass.getBase64FromBitmap(CommonClass.image_back_cam!!)
                            if (base64 != null) {
                                sendImageArray(base64!!)
                            } else {
                                CustomToast.showToast(context, "Unable to load image")
                            }
                        }
                    } else {
                        CustomToast.showToast(context, "Unable to load image")
                    }
                } else {
                    CommonClass.sop(context, "val of IMAGE EXCEPTION->" + faceCaptureResponse.getException())
                    CustomToast.showToast(context, "Unable to load image")
                }
            }
        }
    }



    /*private fun getImageArray() {
        retrofitInstance.getEmployeeFaceArray(
            "sams",
            UserObject.userId,
            UserObject.locationAutoId
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    if (response.isSuccessful) {
                        CommonClass.sop(context, "val of getImageArray Response->${response.body()}")
                        SaveUsersInSharedPreference.setUserRegisteredImage(context, (if (response.body() != null) response.body().toString() else ""))
                    } else {
                        CustomToast.showToast(context, "Failed to get Image, Register First")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(context, "Failed to get Image, Register First")
                }
            })
    }*/
    private fun getImageArray(onComplete: (Boolean) -> Unit) {

        retrofitInstance.getEmployeeFaceArray(
            "sams",
            UserObject.userId,
            UserObject.locationAutoId
        ).enqueue(object : Callback<ResponseBody> {

            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {

                if (response.isSuccessful && response.body() != null) {

                    val base64 = response.body()!!.string()

                    SaveUsersInSharedPreference.setUserRegisteredImage(
                        context,
                        base64
                    )

                    CommonClass.sop(
                        context,
                        "val of getImageArray Response->$base64"
                    )

                    onComplete(true)

                } else {

                    CustomToast.showToast(
                        context,
                        "Failed to get Image, Register First"
                    )

                    onComplete(false)
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {

                CustomToast.showToast(
                    context,
                    "Failed to get Image, Register First"
                )

                onComplete(false)
            }
        })
    }




    private fun sendImageArray(imageString: String) {
        retrofitInstance.insertEmployeeFace(
            "sams",
            UserObject.userId,
            UserObject.locationAutoId,
            imageString
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val message = jsonArray[0].asJsonObject["MessageString"]?.asString
                            CustomToast.showToast(context, "" + message)
                            SaveUsersInSharedPreference.setUserRegisteredImage(context, imageString);
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(context, "Some error occured please register again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(context, "Some error occured please register again")
                }
            })
    }

    private fun requestLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 2000 // 10 seconds
            fastestInterval = 2000 // 5 seconds
        }

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireContext(),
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

    private
    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                // Handle the new location
                GlobalLocation.location = UtilModel(
                    latitude = location.latitude.toString(),
                    longitude = location.longitude.toString(),
                    altitude = location.altitude.toString()
                )
            }
        }
    }


    /*private fun schedulePeriodicWork(context: Context) {
        val workRequest = PeriodicWorkRequest.Builder(
            BackgroundWork::class.java,
            15, TimeUnit.MINUTES // Set the repeat interval to 5 seconds
        ).build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }*/


    private fun removeLocationUpdates() {
        /* locationCallback.let {
             if (it != null) {
                 fusedLocationProviderClient?.removeLocationUpdates(it)
             }
         }*/
        mFusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onDestroy() {
        super.onDestroy()
        removeLocationUpdates()
    }
    /*  @SuppressLint("MissingPermission")
      override fun onclick(employeeModel: UserListModel, position: Int) {

      }*/

    private fun getFormattedDate(): String {
        val currentDate = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("EEE d MMM", Locale.getDefault())
        return dateFormat.format(currentDate)
    }

    fun getCurrentTime(): String {
        val currentTime = Calendar.getInstance().time
        val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        return dateFormat.format(currentTime)
    }

    private fun setAmPm(time: String, joinOut: TextView) {
        if (time.isNotEmpty()) {
            if (time.substring(0, 2).toInt() < 12) {
                joinOut.text = "AM"
            } else {
                joinOut.text = "PM"
            }
        }
    }

    override fun onResume() {
        super.onResume()
      ////  CoM.addAutoStartup(context)

        Log.d("GLOBAL", "home: ${GlobalLocation.location}")
        binding.progressBar.visibility = View.VISIBLE

        currentShiftActualLiveData.observe(requireActivity()) {
            for (timing in shiftListTiming) {
                if (timing.substring(0, 1) == it) {
                    binding.shiftStartTime.text = timing.substring(4, 9)
                    setAmPm(timing.substring(4, 9), binding.startAm)
                    binding.shiftEndTime.text = timing.substring(10, 15)
                    setAmPm(timing.substring(4, 9), binding.endPm)
                }
            }
            for (time in inOutTimeList) {
                if (it == time.shift) {
                    if (time.inTime.isEmpty() && time.outTime.isEmpty()) {
                        userNoExists(time.inTime, time.outTime, time.checkInEnable, time.checkOutEnable)
                    } else if (time.inTime.isNotEmpty() && time.outTime.isEmpty()) {
                        userInExists(time.inTime, time.outTime, time.checkInEnable, time.checkOutEnable)
                    } else {
                        userInOutExists(
                            time.inTime,
                            time.outTime,
                            locationAutoId.toString(),
                            empNumber!!, time.checkInEnable, time.checkOutEnable
                        )
                    }
                }
            }
        }
        Log.d(
            "TAGGGGGGG",
            "onResume: this is user details ${UserObject.userNames} ${UserObject.userId} ${UserObject.designation} ${UserObject.userPin}"
        )
        binding.userName.text = UserObject.userNames
        binding.userId.text = UserObject.userId

        binding.designation.text = UserObject.designation
        if (SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                context) == "MMPL") {
            getGeoMappedSitesSmartFm(UserObject.locationAutoId,
                empNumber!!,
                GlobalLocation.location.latitude,
                GlobalLocation.location.longitude)


        } else {
            //site list called//site list called
            getSitesFromServer(
                UserObject.locationAutoId,
                empNumber!!
            )

        }

    }

    fun setShiftSelection(
        locationAutoid: String,
        userId: String,
        asmtId: String,
        shiftList: ArrayList<String>
    ) {
        // Filter shifts based on condition
        val filteredShifts = inOutTimeList.filter {
            it.checkInEnable == "0" && it.checkOutEnable == "1"
        }

        // Extract the shift codes for the filtered shifts
        val filteredShiftCodes = filteredShifts.map { it.shift }

        // Check if any shifts match the condition
        if (filteredShiftCodes.isNotEmpty()) {
            // Display only the filtered shifts
            val adapterSelectionShift = ArrayAdapter(
                requireContext(),
                com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
                filteredShiftCodes
            )

            // Set the adapter to the spinner
            binding.spinnerSelectShift.adapter = adapterSelectionShift

            // Auto-select the shift if there's only one option
            if (filteredShiftCodes.size == 1) {
                binding.spinnerSelectShift.setSelection(0)
                shiftSelect = filteredShiftCodes[0]
            }

            // Handle spinner item selection
            binding.spinnerSelectShift.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val selectedItem = parent?.getItemAtPosition(position)
                        if (selectedItem != null) {
                            currentShiftActualLiveData.postValue(selectedItem.toString())
                            shiftSelect = selectedItem.toString()
                            UserObject.shiftCode = shiftSelect!!
                            // Check the selected shift to freeze spinners if needed
                            val selectedShift = inOutTimeList.find { it.shift == shiftSelect }
                            selectedShift?.let {
                                if (SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                                        context) == "MMPL") {
                                    binding.spinnerSelectShift.isEnabled = true
                                    binding.spinnerSelectSite.isEnabled = true
                                    println("yesss")
                                } else {
                                    if (it.checkInEnable == "0" && it.checkOutEnable == "1") {
                                        binding.spinnerSelectShift.isEnabled = false
                                        binding.spinnerSelectSite.isEnabled = false
                                        println("Noo")
                                    }
                                }
                            }
                        } else {
                            shiftSelect = ""
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        parent?.let {
                            if (it.count > 0) {
                                // Handle nothing selected scenario if needed
                            }
                        }
                    }
                }
        } else {
            // Display all shifts if none match the condition
            val allShiftCodes = inOutTimeList.map { it.shift }
            val adapterSelectionShift = ArrayAdapter(
                requireContext(),
                com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
                allShiftCodes
            )

            // Set the adapter to the spinner
            binding.spinnerSelectShift.adapter = adapterSelectionShift

            // Handle spinner item selection
            binding.spinnerSelectShift.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val selectedItem = parent?.getItemAtPosition(position)
                        if (selectedItem != null) {
                            currentShiftActualLiveData.postValue(selectedItem.toString())
                            shiftSelect = selectedItem.toString()
                            println("NoChecks")
                        } else {
                            shiftSelect = ""
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        parent?.let {
                            if (it.count > 0) {
                                // Handle nothing selected scenario if needed
                            }
                        }
                    }
                }
        }
    }

    fun setDefaultSelection(locationAutoid: String,
        userId: String,
        asmtId: String,
        shiftList: ArrayList<String>) {
        // Log the size of shiftList
        Log.d("ShiftListSize", "Shift List Size: ${shiftList.size}")

        // Check if shiftList is empty
        if (shiftList.isEmpty()) {
            Log.e("Error", "Shift list is empty. Unable to populate spinner.")
            return // Exit the function if there are no shifts
        }

        // Set up the spinner adapter
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, shiftList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectShift.adapter = adapter // Replace 'yourSpinnerId' with your actual spinner ID

        // Set the OnItemSelectedListener
        binding.spinnerSelectShift.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val selectedShiftCode = parent.getItemAtPosition(position) as String
                shiftSelect = selectedShiftCode
                currentShiftActualLiveData.postValue(selectedShiftCode)
                Log.d("SelectedShiftCode", "Selected Shift Code: $selectedShiftCode")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Handle case when nothing is selected if necessary
            }
        }
    }


    fun setSiteSelection(
        locationAutoid: String,
        userId: String,
        asmtId: String,
        sites: ArrayList<String>
    ) {
        val _SiteList = ArrayList<String>()
        _SiteList.clear()
        _SiteList.addAll(sites)

        val adapterSelectionShift = ArrayAdapter(
            context,
            com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
            ArrayList<String>()
        )

        for (site in SaveUsersInSharedPreference.getCurrentUserShifts(context, userId)) {
            //      println("val of site in homefrag pref is ${Gson().toJson(site)}")
            if (sites.contains(site.site)) {
                _SiteList.clear()
                _SiteList.add(site.site)
            }
        }
        adapterSelectionShift.addAll(_SiteList)

        adapterSelectionShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSelectSite.adapter = adapterSelectionShift

        // Auto-select the spinner item based on saved AsmtId
        /*val savedAsmtId = SaveUsersInSharedPreference.getAsmtId(context)
        println("saveAsmtid $savedAsmtId")
        if (savedAsmtId != null) {
            val savedSiteIndex = siteAsmtList.indexOfFirst { it.second == savedAsmtId }
            if (savedSiteIndex != -1) {
                binding.spinnerSelectSite.setSelection(savedSiteIndex)
                // Disable the spinner if a matching AsmtId is found
                binding.spinnerSelectSite.isEnabled = false
                binding.spinnerSelectSite.isClickable = false
                binding.spinnerSelectShift.isEnabled = false
                binding.spinnerSelectShift.isClickable = false

            }
        }*/

        binding.spinnerSelectSite.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                @SuppressLint("SuspiciousIndentation")
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedItem = parent?.getItemAtPosition(position)
                    if (selectedItem != null) {
                        val mSelectedSite = getClientCodeBySiteName(selectedItem.toString())
                        val masmt = getClientasmtBySiteName(selectedItem.toString())
                        SaveUsersInSharedPreference.saveClientCode(context, mSelectedSite!!)

                        if (locationIdList.isEmpty()) {
                            if (SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                                    context) == "MMPL") {
                                ShiftDetailsObject.asmtId = masmt!!
                                siteSelect = mSelectedSite
                                getStandardShifts(userId, locationAutoid)

                                CommonClass.AsmtID = masmt
                                CommonClass.LocationAutoID = locationAutoid
                                postList.clear()
                                getPosts(locationAutoid, mSelectedSite!!, masmt)
                                Log.d("TAGGGGG", "onItemSelected: this condition $mSelectedSite")
                            } else {
                                ShiftDetailsObject.asmtId = masmt!!
                                siteSelect = mSelectedSite
                                // Save the AsmtId using SharedPreferences


                                /// if(!isSiteAttendanceExist){
                                getShiftsFromServer(
                                    locationAutoid,
                                    userId,
                                    mSelectedSite!!,
                                    masmt
                                )
                                println("timeino")
                                CommonClass.AsmtID = masmt
                                CommonClass.LocationAutoID = locationAutoid
                                postList.clear()
                                getPosts(locationAutoid, mSelectedSite!!, masmt)
                                Log.d("TAGGGGG", "onItemSelected: this condition $mSelectedSite")

                            }


                        } else {
                            if (SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                                    context) == "MMPL") {
                                val selectedLocationId =
                                    locationIdList[position] // Get corresponding location ID
                                ShiftDetailsObject.asmtId = masmt!!
                                siteSelect = mSelectedSite
                                getStandardShifts(
                                    userId, selectedLocationId
                                )

                                CommonClass.AsmtID = masmt
                                CommonClass.LocationAutoID = selectedLocationId
                                postList.clear()
                                getPosts(selectedLocationId, mSelectedSite!!, masmt)

                            } else {

                                val selectedLocationId =
                                    locationIdList[position] // Get corresponding location ID

                                println("Selected Location ID: $selectedLocationId")

                                println("asmt id $masmt")

                                ShiftDetailsObject.asmtId = masmt!!
                                siteSelect = mSelectedSite
                                // Save the AsmtId using SharedPreferences


                                /// if(!isSiteAttendanceExist){
                                getShiftsFromServer(
                                    selectedLocationId,
                                    userId,
                                    mSelectedSite!!,
                                    masmt
                                )
                                println("timeinooo")
                                CommonClass.AsmtID = masmt
                                CommonClass.LocationAutoID = selectedLocationId
                                postList.clear()
                                getPosts(selectedLocationId, mSelectedSite!!, masmt)
                                Log.d("TAGGGGG", "onItemSelected: this condition $mSelectedSite")
                            }
                        }
                    } else {
                        Log.d("TAGGGGG", "onItemSelected: this condition null")
                        siteSelect == ""
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    parent?.let {
                        if (it.count > 0) {

                        }
                    }
                }
            }
    }

    // Function to retrieve shifts from SharedPreferences
    fun getClientCodeBySiteName(clientSiteName: String): String? {
        for (pair in siteNamesList) {
            if (pair.first == clientSiteName) {
                return pair.second // Return ClientCode if ClientSiteName matches
            }
        }
        return null // Return null if no match is found
    }

    fun getClientasmtBySiteName(clientSiteName: String): String? {
        for (pair in siteAsmtList) {
            if (pair.first == clientSiteName) {
                return pair.second // Return ClientCode if ClientSiteName matches
            }
        }
        return null // Return null if no match is found
    }

    private fun getGeoMappedSitesSmartFm(
        locationAutoid: String, userId: String, latitude: String, longitude: String
    ) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            siteList.clear()
            retrofitInstance.getGeoMappedSitesName(
                "sams", locationAutoid, latitude, longitude
            ).enqueue(object : Callback<GetGeoMappedSmartFm?> {
                override fun onResponse(
                    call: Call<GetGeoMappedSmartFm?>,
                    response: Response<GetGeoMappedSmartFm?>
                ) {
                    if (response.isSuccessful) {
                        Log.d("TZZZZZZZZZ", "onResponse: this is here 2")
                        if (response.body()!![0].MessageID.toInt() == 1) {
                            val sizes = response.body()?.size?.minus(1)
                            for (i in 0..sizes!!) {
                                siteList.add(response.body()!!.get(i).SiteName)
                                val locationId = response.body()!!.get(i).LocationAutoID
                                locationIdList.add(locationId)
                                siteNamesList.add(
                                    response.body()?.get(i)!!.SiteName to response.body()
                                        ?.get(i)!!.ClientCode
                                )
                                siteAsmtList.add(
                                    response.body()?.get(i)!!.SiteName to response.body()
                                        ?.get(i)!!.AsmtId
                                )
                            }
                            Log.d("TZZZZZZZZZ", "onResponse: this is sitelist $siteList")
                            Log.d("TZZZZZZZZZ", "onResponse: this is sitelist $siteNamesList")

                            asmtId = response.body()?.get(0)?.AsmtId.toString()
                            Log.d(
                                "TAGGGGGGGGGGGGG",
                                "onResponse: this is site list..............$siteList"
                            )
                            binding.progressBar.visibility = View.GONE
                            setSiteSelection(locationAutoid, userId, asmtId.toString(), siteList)
                            //fetchAllShiftsForSites(locationAutoid, userId, siteList)
                        } else {
                            CustomToast.showToast(requireContext(),
                                response.body()?.get(0)?.MessageString.toString())
                            /*val dialogBuilder = AlertDialog.Builder(requireContext())
                            dialogBuilder.setTitle("GroupL")
                            dialogBuilder.setMessage("Employee Site mapping not exists!!")
                            dialogBuilder.show()*/
                            binding.progressBar.visibility = View.GONE
                            /*val delayMillis = 600L
                            Handler().postDelayed({
                                startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                            }, delayMillis)*/
                        }
                    } else {
                        binding.progressBar.visibility = View.GONE
                        CustomToast.showToast(requireContext(), "Server Not Responding")
                        ///startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    }
                }

                override fun onFailure(
                    call: Call<GetGeoMappedSmartFm?>,
                    t: Throwable
                ) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(requireContext(), "Server Not Responding")
                    ///startActivity(Intent(requireContext(), DashBoardScreen::class.java))

                }
            })
        }

    }

    private fun getSitesFromServer(
        locationAutoid: String,
        userId: String
    ) {
        if (locationAutoid.isNotEmpty() && userId.isNotEmpty()) {
            siteList.clear()
            retrofitInstance.getGeoMappedSites(
                "sams", userId, locationAutoid
            ).enqueue(object : Callback<GeoMappedResponse?> {
                override fun onResponse(
                    call: Call<GeoMappedResponse?>,
                    response: Response<GeoMappedResponse?>
                ) {
                    if (response.isSuccessful) {
                        Log.d("TZZZZZZZZZ", "onResponse: this is here 2")
                        if (response.body()!![0].MessageID.toInt() == 1) {
                            val sizes = response.body()?.size?.minus(1)
                            for (i in 0..sizes!!) {
                                siteList.add(response.body()!!.get(i).ClientSiteName)
                                siteNamesList.add(
                                    response.body()?.get(i)!!.ClientSiteName to response.body()
                                        ?.get(i)!!.ClientCode
                                )
                                siteAsmtList.add(
                                    response.body()?.get(i)!!.ClientSiteName to response.body()
                                        ?.get(i)!!.AsmtId
                                )

                            }
                            Log.d("TZZZZZZZZZ", "onResponse: this is sitelist $siteList")
                            Log.d("TZZZZZZZZZ", "onResponse: this is sitelist $siteNamesList")

                            asmtId = response.body()?.get(0)?.AsmtId.toString()
                            Log.d(
                                "TAGGGGGGGGGGGGG",
                                "onResponse: this is site list..............$siteList"
                            )
                            setSiteSelection(locationAutoid, userId, asmtId.toString(), siteList)
                            //fetchAllShiftsForSites(locationAutoid, userId, siteList)
                        } else {
                            /* val dialogBuilder = AlertDialog.Builder(requireContext())
                             dialogBuilder.setTitle("GroupL")
                             dialogBuilder.setMessage("Employee Site mapping not exists!!")
                             dialogBuilder.show()
                             binding.progressBar.visibility = View.GONE
                             val delayMillis = 600L
                             Handler().postDelayed({
                                 startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                             }, delayMillis)*/
                            CustomToast.showToast(requireContext(),
                                "No Site available within the current location !!")
                            binding.progressBar.visibility = View.GONE
                        }
                    } else {
                        ///startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                        CustomToast.showToast(requireContext(),
                            "No Site available within the current location !!")
                        binding.progressBar.visibility = View.GONE
                    }
                }

                override fun onFailure(
                    call: Call<GeoMappedResponse?>,
                    t: Throwable
                ) {
                    /// startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(requireContext(),
                        "No Site available within the current location !!")

                }
            })
        }

    }

    private fun getShiftsFromServer(
        locationAutoid: String,
        userId: String,
        siteSelect: String,
        asmtId: String
    ) {
        Log.d(
            "TAGGGGGGGGGGGG",
            "getShiftsFromServer: $locationAutoid ${UserObject.userId} $siteSelect ${ShiftDetailsObject.asmtId}"
        )
        if (siteSelect.isNotEmpty() && userId.isNotEmpty() && locationAutoid.isNotEmpty() && asmtId.isNotEmpty()) {
            retrofitInstance.getAttendancDailyWithShift(
                "sams",
                siteSelect, ShiftDetailsObject.asmtId,
                locationAutoid, UserObject.userId
            ).enqueue(object : Callback<ShiftWithTimeResponse?> {
                override fun onResponse(
                    call: Call<ShiftWithTimeResponse?>,
                    response: Response<ShiftWithTimeResponse?>
                ) {
                    if (response.isSuccessful) {

                        if (response.body()?.get(0)?.ShiftCode != null) {

                            val checkInEnable = response.body()?.get(0)?.CheckInEnable
                            val checkOutEnable = response.body()?.get(0)?.CheckOutEnable
                            inOutTimeList.clear()
                            shiftList.clear()

                            if (SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(
                                    context) == "MMPL") {
                                var size = response.body()?.size
                                for (shifts in response.body()!!) {
                                    Log.d("TAGGGGGGGGGGGG", "getShiftsFromServer:${shifts.ShiftDetails}")


                                    shiftList.add(shifts.ShiftCode.toString())
                                    binding.progressBar.visibility = View.VISIBLE
                                    inOutTimeList.add(
                                        InOutTimeModel(
                                            shifts.InTime.toString(),
                                            shifts.OutTime.toString(),
                                            shifts.ShiftCode.toString(),
                                            shifts.CheckInEnable.toString(),
                                            shifts.CheckOutEnable.toString()
                                        )
                                    )
                                    println("timeinout")
                                    shifts.ShiftDetails?.let { shiftListTiming.add(it) }

                                }
                                ///  setDefaultSelection(locationAutoid, userId, asmtId, shiftList)
                                setShiftSelection(locationAutoid, userId, asmtId, shiftList)


                            } else {
                                if (checkInEnable == "0" && checkOutEnable == "1") {
                                    binding.spinnerSelectShift.isEnabled = false
                                    binding.spinnerSelectSite.isEnabled = false
                                }

                                var size = response.body()?.size
                                for (shifts in response.body()!!) {
                                    Log.d("TAGGGGGGGGGGGG", "getShiftsFromServer:${shifts.ShiftDetails}")


                                    shiftList.add(shifts.ShiftCode.toString())
                                    binding.progressBar.visibility = View.VISIBLE
                                    inOutTimeList.add(
                                        InOutTimeModel(
                                            shifts.InTime.toString(),
                                            shifts.OutTime.toString(),
                                            shifts.ShiftCode.toString(),
                                            shifts.CheckInEnable.toString(),
                                            shifts.CheckOutEnable.toString()
                                        )
                                    )
                                    println("timeinoutt")
                                    shifts.ShiftDetails?.let { shiftListTiming.add(it) }

                                }
                                setShiftSelection(locationAutoid, userId, asmtId, shiftList)
                                // shiftList.clear()

                            }


                        } else {
                            /*val dialogBuilder = AlertDialog.Builder(requireContext())
                            dialogBuilder.setTitle("GroupL")
                            dialogBuilder.setMessage("Employee Site mapping not exists!!")
                            dialogBuilder.show()
                            binding.progressBar.visibility = View.GONE
                            val delayMillis = 600L
                            Handler().postDelayed({
                                startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                            }, delayMillis)*/
                            CustomToast.showToast(requireContext(), "Shifts Not Found")
                            startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                        }

                    } else {
                        CustomToast.showToast(requireContext(), "Shifts Not Found")
                        startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    }
                }

                override fun onFailure(call: Call<ShiftWithTimeResponse?>, t: Throwable) {
                    startActivity(Intent(requireContext(), DashBoardScreen::class.java))

                }
            })
        }


    }

    private fun getStandardShifts(
        userId: String,
        locationAutoid: String
    ) {

        retrofitInstance.shiftSelectionApi(
            "sams",
            locationAutoid
        ).enqueue(object : Callback<ShiftSelectionResponse?> {
            override fun onResponse(
                call: Call<ShiftSelectionResponse?>,
                response: Response<ShiftSelectionResponse?>
            ) {
                if (response.isSuccessful) {
                    binding.progressBar.visibility = View.GONE

                    if (response.body()?.get(0)?.ShiftCode != null) {

                        inOutTimeList.clear()
                        shiftList.clear()

                        var size = response.body()?.size
                        for (shifts in response.body()!!) {
                            Log.d("TAGGGGGGGGGGGG", "getShiftsFromServer:${shifts.ShiftDetails}")
                            shiftList.add(shifts.ShiftCode.toString())

                            println("timeinout")
                            shifts.ShiftDetails?.let { shiftListTiming.add(it) }

                        }


                        setDefaultSelection(locationAutoid, userId, "", shiftList)
                        getInternalTime(userId)


                        ////setShiftSelection(locationAutoid, userId, "", shiftList)


                        // shiftList.clear()
                    } else {
                        /*val dialogBuilder = AlertDialog.Builder(requireContext())
                        dialogBuilder.setTitle("GroupL")
                        dialogBuilder.setMessage("Employee Site mapping not exists!!")
                        dialogBuilder.show()
                        binding.progressBar.visibility = View.GONE
                        val delayMillis = 600L
                        Handler().postDelayed({
                            startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                        }, delayMillis)*/
                        CustomToast.showToast(requireContext(), "Shifts Not Found")
                        startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                        binding.progressBar.visibility = View.GONE
                    }

                } else {
                    CustomToast.showToast(requireContext(), "Shifts Not Found")
                    startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    binding.progressBar.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<ShiftSelectionResponse?>, t: Throwable) {
                startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                binding.progressBar.visibility = View.GONE

            }
        })


    }

    private fun getInternalTime(
        userId: String
    ) {
        retrofitInstance.getEmployeeAttendanceDailyInternal(
            "sams",
            userId
        ).enqueue(object : Callback<ShiftWithTimeResponse?> {
            override fun onResponse(
                call: Call<ShiftWithTimeResponse?>,
                response: Response<ShiftWithTimeResponse?>
            ) {
                if (response.isSuccessful) {

                    inOutTimeList.clear()


                    response.body()?.forEach { shift ->
                        Log.d("TAG_SHIFT_DETAILS", "ShiftDetails: ${shift.InTime}")

                        //   shiftList.add(shift.ShiftCode.orEmpty())

                        val inOutTime = InOutTimeModel(
                            inTime = shift.InTime.orEmpty(),
                            outTime = shift.OutTime.orEmpty(),
                            shift = shiftSelect!!,
                            checkInEnable = shift.CheckInEnable.orEmpty(),
                            checkOutEnable = shift.CheckOutEnable.orEmpty()
                        )
                        inOutTimeList.add(inOutTime)
                    }
                    println("in time added $inOutTimeList")

                    for (time in inOutTimeList) {
                        if (shiftSelect == time.shift) {
                            if (time.inTime.isEmpty() && time.outTime.isEmpty()) {
                                userNoExists(time.inTime,
                                    time.outTime,
                                    time.checkInEnable,
                                    time.checkOutEnable)
                            } else if (time.inTime.isNotEmpty() && time.outTime.isEmpty()) {
                                userInExists(time.inTime,
                                    time.outTime,
                                    time.checkInEnable,
                                    time.checkOutEnable)
                            } else {
                                userInOutExists(
                                    time.inTime,
                                    time.outTime,
                                    locationAutoId.toString(),
                                    empNumber!!, time.checkInEnable, time.checkOutEnable
                                )
                            }
                        }
                    }

                    binding.progressBar.visibility = View.GONE


                } else {
                    CustomToast.showToast(requireContext(), "Shifts Not Found")
                    startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                }
            }

            override fun onFailure(call: Call<ShiftWithTimeResponse?>, t: Throwable) {
                startActivity(Intent(requireContext(), DashBoardScreen::class.java))

            }
        })


    }


    private fun userNoExists(inTime: String,
        outTime: String,
        checkInEnable: String,
        checkOutEnable: String) {
        /*  if((SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(context) == "MMPL")){
              if(Keys.InExist != true || SaveUsersInSharedPreference.formatCheckInTime(context) != "" ){
                  val checkInTime = SaveUsersInSharedPreference.formatCheckInTime(requireContext())
                  val checkOutTime = SaveUsersInSharedPreference.formatCheckOutTime(requireContext())
                  println("getSavedTime$checkInTime checkOutTime" )
                  binding.joiningTime.text = SaveUsersInSharedPreference.formatCheckInTime(requireContext())
                  binding.outTime.text = SaveUsersInSharedPreference.formatCheckOutTime(requireContext())
                  binding.checkInBtn.isClickable = true
                  binding.checkInBtn.isEnabled = true
                  binding.checkoutBtn.isEnabled = true
                  binding.checkoutBtn.isClickable = true
                  binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                  binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                  binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
                  binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
                  binding.progressBar.visibility = View.GONE
                  println("innn")

              } else {

                  /// binding.joiningTime.text = inTime
                  /// binding.outTime.text = outTime
                  binding.joiningTime.text = inTime
                  setAmPm(inTime, binding.joiningAm)
                  binding.outTime.text = outTime
                  binding.outPm.text = ""
                  binding.checkInBtn.isClickable = true
                  binding.checkInBtn.isEnabled = true
                  binding.checkoutBtn.isEnabled = false
                  binding.checkoutBtn.isClickable = false
                  binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
                  binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
                  binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
                  binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
                  binding.progressBar.visibility = View.GONE
                  println("innned")
              }

          } else {*/
        binding.joiningTime.text = inTime
        setAmPm(inTime, binding.joiningAm)
        binding.outTime.text = outTime
        binding.outPm.text = ""
        binding.checkInBtn.isClickable = true
        binding.checkInBtn.isEnabled = true
        binding.checkoutBtn.isEnabled = false
        binding.checkoutBtn.isClickable = false
        binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
        binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
        binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
        binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
        binding.progressBar.visibility = View.GONE

        ///   }


    }

    private fun formatTime(timeInMillis: Long): String {
        val dateFormat = SimpleDateFormat("hh:mm", Locale.getDefault())
        return dateFormat.format(Date(timeInMillis))
    }

    private fun checkOrUpdateListInSharedPref() {
        var sharedPrefContains = false
        val sharedPrefShiftListModel =
            SaveUsersInSharedPreference.getCurrentUserShifts(requireActivity(), empNumber!!)
        for (shift in sharedPrefShiftListModel) {
            if (shift.shiftDetails.equals(shiftSelect)) {
                sharedPrefContains = true
                break
            }
        }
        if (!sharedPrefContains) {
            saveUserIntoShaPref()
            onResume()
        }
    }

    private fun userInExists(inTime: String,
        outTime: String,
        checkInEnable: String,
        checkOutEnable: String) {

        /* if(SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(context) == "MMPL"){
             binding.joiningTime.text = SaveUsersInSharedPreference.formatCheckInTime(requireContext())
             binding.outTime.text = SaveUsersInSharedPreference.formatCheckOutTime(requireContext())

            /// setAmPm(inTime, binding.joiningAm)
           ///  binding.outTime.text = outTime
             binding.outPm.text = ""
             binding.checkInBtn.isClickable = true
             binding.checkInBtn.isEnabled = true
             binding.checkoutBtn.isEnabled = true
             binding.checkoutBtn.isClickable = true
             binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
             binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
             binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
             binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
             binding.progressBar.visibility = View.GONE
             Keys.InExist = false

         } else {*/
        if (checkInEnable == "0") {
            binding.joiningTime.text = inTime
            setAmPm(inTime, binding.joiningAm)
            binding.outTime.text = outTime
            binding.outPm.text = ""
            binding.checkInBtn.isClickable = false
            binding.checkInBtn.isEnabled = false
            binding.checkoutBtn.isEnabled = true
            binding.checkoutBtn.isClickable = true
            binding.checkInBtn.setTextColor(resources.getColor(R.color.check_btn))
            binding.checkInBtn.setBackgroundResource(R.drawable.button_backwhite)
            binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
            binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
            binding.progressBar.visibility = View.GONE
            Keys.InExist = true

        } else {
            binding.joiningTime.text = inTime
            setAmPm(inTime, binding.joiningAm)
            binding.outTime.text = outTime
            binding.outPm.text = ""
            binding.checkInBtn.isClickable = true
            binding.checkInBtn.isEnabled = true
            binding.checkoutBtn.isEnabled = true
            binding.checkoutBtn.isClickable = true
            binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
            binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
            binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
            binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
            binding.progressBar.visibility = View.GONE
            Keys.InExist = true

        }


        ////  }


        // binding.spinnerSelectSite.isEnabled = false
        // binding.spinnerSelectSite.isClickable = false
        // binding.spinnerSelectShift.isEnabled = false
        // binding.spinnerSelectShift.isClickable =false

        //      checkOrUpdateListInSharedPref()
    }

    private fun saveUserIntoShaPref() {
        val currentUserShiftList = ArrayList<CurrentUserShiftsDetails>()
        val currentUserShift = CurrentUserShiftsDetails(
            shiftSelect.toString(),
            siteSelect.toString(),
            empNumber!!, asmtId.toString()
        )
        currentUserShiftList.add(currentUserShift)
        SaveUsersInSharedPreference.saveCurrentUserShifts(
            context,
            currentUserShiftList, empNumber!!
        )
    }

    private fun userInOutExists(
        inTime: String,
        outTime: String,
        locationAutoid: String,
        userId: String,
        checkInEnable: String, checkOutEnable: String
    ) {
        //// if(SaveUsersInSharedPreference.getCompanyCode(context) == "GroupL-InternalN" || SaveUsersInSharedPreference.getCompanyCode(context) == "MMPL"){
        ///  binding.joiningTime.text = inTime
        /// setAmPm(inTime, binding.joiningAm)
        ///  binding.outTime.text = outTime
        /*  binding.joiningTime.text = SaveUsersInSharedPreference.formatCheckInTime(requireContext())
          binding.outTime.text = SaveUsersInSharedPreference.formatCheckOutTime(requireContext())
          println("getInTime ${SaveUsersInSharedPreference.formatCheckInTime(requireContext())}")
         /// setAmPm(outTime, binding.outPm)
          binding.checkInBtn.isClickable = true
          binding.checkInBtn.isEnabled = true
          binding.checkoutBtn.isEnabled = true
          binding.checkoutBtn.isClickable = true
          binding.joiningAm.text = ""
          binding.outPm.text = ""
          binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
          binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
          binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
          binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
          binding.progressBar.visibility = View.GONE
          Keys.InExist = false


      } else {*/
        if (checkInEnable == "1") {
            binding.joiningTime.text = inTime
            setAmPm(inTime, binding.joiningAm)
            binding.outTime.text = outTime
            setAmPm(outTime, binding.outPm)
            binding.checkInBtn.isClickable = true
            binding.checkInBtn.isEnabled = true
            binding.checkoutBtn.isEnabled = false
            binding.checkoutBtn.isClickable = false
            binding.joiningAm.text = ""
            binding.outPm.text = ""
            binding.checkInBtn.setTextColor(resources.getColor(R.color.white))
            binding.checkInBtn.setBackgroundResource(R.drawable.button_back)
            binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
            binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
            binding.progressBar.visibility = View.GONE
            Keys.InExist = true


        } else if (checkOutEnable == "1") {
            binding.joiningTime.text = inTime
            setAmPm(inTime, binding.joiningAm)
            binding.outTime.text = outTime
            setAmPm(outTime, binding.outPm)
            binding.checkInBtn.isClickable = false
            binding.checkInBtn.isEnabled = false
            binding.checkoutBtn.isEnabled = true
            binding.checkoutBtn.isClickable = true
            binding.joiningAm.text = ""
            binding.outPm.text = ""
            binding.checkInBtn.setTextColor(resources.getColor(R.color.check_btn))
            binding.checkInBtn.setBackgroundResource(R.drawable.button_backwhite)
            binding.checkoutBtn.setTextColor(resources.getColor(R.color.white))
            binding.checkoutBtn.setBackgroundResource(R.drawable.button_back)
            binding.progressBar.visibility = View.GONE
            Keys.InExist = true


        } else {
            binding.joiningTime.text = inTime
            setAmPm(inTime, binding.joiningAm)
            binding.outTime.text = outTime
            setAmPm(outTime, binding.outPm)
            binding.checkInBtn.isClickable = false
            binding.checkInBtn.isEnabled = false
            binding.checkoutBtn.isEnabled = false
            binding.checkoutBtn.isClickable = false
            binding.joiningAm.text = ""
            binding.outPm.text = ""
            binding.checkInBtn.setTextColor(resources.getColor(R.color.check_btn))
            binding.checkInBtn.setBackgroundResource(R.drawable.button_backwhite)
            binding.checkoutBtn.setTextColor(resources.getColor(R.color.check_btn))
            binding.checkoutBtn.setBackgroundResource(R.drawable.button_backwhite)
            binding.progressBar.visibility = View.GONE
            Keys.InExist = true

        }


        ////  }

        //  binding.spinnerSelectSite.isEnabled = true
        //  binding.spinnerSelectSite.isClickable = true
        // binding.spinnerSelectShift.isEnabled = true
        // binding.spinnerSelectShift.isClickable =true
        //shiftList.clear()
        //siteList.clear()
        //   checkOrUpdateListInSharedPref()

    }

    fun getPosts(locationAutoid: String, siteSelect: String, asmtId: String) {
        UserObject.asmtId = asmtId
        UserObject.clientCode = siteSelect
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getSitesPost("sams", locationAutoid, siteSelect, asmtId)
            .enqueue(object : Callback<PostModel?> {
                override fun onResponse(
                    call: Call<PostModel?>,
                    response: Response<PostModel?>
                ) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val posts = response.body()
                        if (posts.isNullOrEmpty()) {
                            CustomToast.showToast(requireContext(), "No Posts Available!!")
                        } else {
                            postList.clear()
                            postList.addAll(posts)
                            println("size ${postList.size}")
                        }
                    } else {
                        CustomToast.showToast(requireContext(), "No Posts Available!!")
                    }
                }

                override fun onFailure(call: Call<PostModel?>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    CustomToast.showToast(requireContext(), "Failed to retrieve posts: ${t.message}")
                }
            })
    }

    private fun checkPostWithSite(postId: String) {
        val location = GlobalLocation.location
        val latitude = location?.latitude
        val longitude = location?.longitude

        // Add detailed debug logging to ensure we can trace the values of location, latitude, and longitude
        Log.d("DEBUG", "Location: $location, Latitude: $latitude, Longitude: $longitude")
        if (latitude == "" || longitude == "") {
            CustomToast.showToast(requireContext(), "Unable To Get Geo Location Please Try Again")
        } else {
            Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.siteSElect}")
            Log.d("SITE", "checkPostWithSite: ${ShiftDetailsObject.asmtId}")
            retrofitInstance.getGeoMappedSitesBasisOfPost(
                "sams",
                UserObject.locationAutoId,
                GlobalLocation.location.latitude,
                GlobalLocation.location.longitude,
                ShiftDetailsObject.siteSElect,
                ShiftDetailsObject.asmtId,
                postId
            )
                .enqueue(object : Callback<VerifyOtpResponse?> {
                    override fun onResponse(
                        call: Call<VerifyOtpResponse?>,
                        response: Response<VerifyOtpResponse?>
                    ) {
                        if (response.isSuccessful) {
                            if (response.body()?.get(0)!!.MessageID.toInt() == 1) {
                                ShiftDetailsObject.post = postId
                                val intent = Intent(requireContext(), CheckInScreen::class.java)
                                intent.putExtra("INOUTStatus", "IN")
                                intent.putExtra("mPIN", otp)
                                intent.putExtra("empName", userName)
                                intent.putExtra("shiftSelect", shiftSelect.toString())
                                intent.putExtra("siteSelect", siteSelect.toString())
                                intent.putExtra("shiftTimingList", shiftListTiming)
                                intent.putExtra("postAutoId", postId)
                                CoM.savePreference(context, "postAutoId", postId)
                                startActivity(intent)
                            } else {
                                CustomToast.showToast(
                                    requireContext(),
                                    response.body()?.get(0)!!.MessageString
                                )
                               /* if (CommonClass.isDemo) {
                                    ShiftDetailsObject.post = postId
                                    val intent = Intent(requireContext(), CheckInScreen::class.java)
                                    intent.putExtra("INOUTStatus", "IN")
                                    intent.putExtra("mPIN", otp)
                                    intent.putExtra("empName", userName)
                                    intent.putExtra("shiftSelect", shiftSelect.toString())
                                    intent.putExtra("siteSelect", siteSelect.toString())
                                    intent.putExtra("shiftTimingList", shiftListTiming)
                                    intent.putExtra("postAutoId", postId)
                                    CoM.savePreference(context, "postAutoId", postId)
                                    startActivity(intent)
                                }*/
                            }
                        } else {
                            CustomToast.showToast(requireContext(),
                                "Unable To Get Geo Location Please Try Again")
                        }
                    }

                    override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {
                        startActivity(Intent(requireContext(), DashBoardScreen::class.java))
                    }
                })


        }
    }
}



