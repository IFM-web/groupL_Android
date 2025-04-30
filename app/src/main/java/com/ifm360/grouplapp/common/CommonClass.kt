package com.ifm360.grouplapp.common

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.graphics.Bitmap
import android.os.Build
import android.provider.Settings
import android.util.Base64
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.task.DataTypeMaster
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone


object CommonClass {
    var LocationAutoID: String? = null
    var AsmtID: String? = null
    var dataTypeMasterModelList: DataTypeMaster? = null


    const val DATA_TYPE_DROP_DOWN = "DropDown"
    const val DATA_TYPE_TEXTVIEW = "TextBox"
    const val DATA_TYPE_DATE = "Date"
    const val DATA_TYPE_TIME = "Time"
    const val CHECKLIST_STATUS_PENDING = "Pending"
    var pendingTasks:Int = 0

//    fun resizeBase64Image(base64image: String): String? {
//        val encodeByte: ByteArray = Base64.decode(base64image.toByteArray(), Base64.DEFAULT)
//        val options = BitmapFactory.Options()
//        options.inPurgeable = true
//        var image = BitmapFactory.decodeByteArray(encodeByte, 0, encodeByte.size, options)
//        if (image.height <= 400 && image.width <= 400) {
//            return base64image
//        }
//        image = Bitmap.createScaledBitmap(image, IMG_WIDTH, IMG_HEIGHT, false)
//        val baos = ByteArrayOutputStream()
//        image.compress(Bitmap.CompressFormat.PNG, 100, baos)
//        val b = baos.toByteArray()
//        System.gc()
//        return Base64.encodeToString(b, Base64.NO_WRAP)
//    }

    fun bitmapToBase64(bitmap: Bitmap?): String {
        var temp: String? = null
        try {
            var baos = ByteArrayOutputStream()
            bitmap?.compress(Bitmap.CompressFormat.JPEG, 65, baos)
            var b = baos.toByteArray()
            try {
                System.gc()
                temp = Base64.encodeToString(b, Base64.DEFAULT)
            } catch (e: OutOfMemoryError) {
                baos = ByteArrayOutputStream()
                bitmap?.compress(Bitmap.CompressFormat.JPEG, 30, baos)
                b = baos.toByteArray()
                temp = Base64.encodeToString(b, Base64.DEFAULT)
                //  Log.e("EWN", "Out of memory error catched")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return temp ?: return ""
    }

    fun tryMessageStringOrCommonErrorMsg(ctx: Context, messageString: String?, defaultMsg: String?) {
        try {
            var msg: String? = messageString
            if (msg.isNullOrEmpty()) {
                msg = if (defaultMsg.isNullOrEmpty())
                    "Response not successful"
                else
                    defaultMsg
            }
            CustomToast.showToast(
                ctx,
                msg
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CustomToast.showToast(
                ctx,
                if (defaultMsg.isNullOrEmpty())
                    "Response not successful"
                else
                    defaultMsg
            )
        }
    }

    fun enterEmptyIfNull(status: String?): String {
        return if (status.isNullOrEmpty() || status == "null") "" else status.trim()
    }

    fun getTwoDigitDate(value: Int): String {
        return if (value < 10) "0$value" else "" + value
    }
    fun get_device_token(ctx: Context?, isForce: Boolean) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                println("getInstanceId failed" + task.exception)
                return@OnCompleteListener
            }

            // Get new Instance ID token
            try {
                val token: String = task.result!!
                // App.prefs!!.fcmToken = token
                SaveUsersInSharedPreference.saveFCMToken(ctx!!,token)
                println("val of fcm token is " + token)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        })
        /*if (isForce) {
            App.prefs!!.fcmToken = "token"

        }*/
    }

    fun getVersionName(ctx: Context?): String {
        var version = ""
        try {
            if (ctx != null) {
                val pInfo: PackageInfo =
                    ctx.packageManager.getPackageInfo(ctx.packageName, 0)
                version = pInfo.versionName
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return version
    }
    fun getVersionCode(ctx: Context?): Long {
        var versionCode: Long = 0
        try {
            if (ctx != null) {
                val pInfo: PackageInfo = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pInfo.longVersionCode // For API 28+
                } else {
                    @Suppress("DEPRECATION")
                    pInfo.versionCode.toLong() // For below API 28
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return versionCode
    }

    fun getDeviceOS(): String {
        val deviceOS = "android_" + Build.VERSION.RELEASE
        return deviceOS
    }

    fun getDeviceId(context: Context): String {
        val android_id = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
        return android_id
    }

    fun savePreference(ctx: Context, key: String, value: String) {
        //var PRIVATE_MODE = 0
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences =
            ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var editor = sharedPref.edit()
        editor.putString(key, value)
        editor.commit()
    }

    fun getPreference(ctx: Context?, key: String): String {
        if (ctx != null) {
            val PREF_NAME = Keys.prefName
            val sharedPref: SharedPreferences =
                ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val result = sharedPref.getString(key, "")
            return result.toString()
        } else {
            return ""
        }
    }

    fun clearPrefrence(ctx: Context, key: String) {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var editor = sharedPref.edit()
        // editor.putString(key, value)
        editor.remove(key)
        editor.apply()

    }
    fun clearAllPrefs(ctx: Context){
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var editor = sharedPref.edit()
        // editor.putString(key, value)
        editor.clear()
        editor.apply()
        //Cm.savePreference(ctx,Cs.isPermissionScreenShown, "1")

    }
    fun isLogin(ctx: Context?,isLogged: Boolean) {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences =
            ctx!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPref.edit().putBoolean(Keys.KEY_LOGIN,isLogged)
            .apply()
    }

    fun checkLogin(ctx: Context?): Boolean {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences =
            ctx!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPref.getBoolean(Keys.KEY_LOGIN,false)
    }

    fun parseDateTimeString(dateString: String): String {
        // Define the format of the input string
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        // Parse the string into a Date object
        val date: Date = inputFormat.parse(dateString)

        // Define the desired output format
        val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)

        // Format the date into a string with the desired format
        return outputFormat.format(date)
    }


}