package com.ifm360.grouplapp.common

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.Base64
import android.util.Log
import androidx.core.content.FileProvider
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import com.ifm360.grouplapp.task.DataTypeMaster
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone


object CommonClass {
    const val isDemo = false
    var LocationAutoID: String? = null
    var AsmtID: String? = null
    var dataTypeMasterModelList: DataTypeMaster? = null
    var image_back_cam: Bitmap? = null


    const val DATA_TYPE_DROP_DOWN = "DropDown"
    const val DATA_TYPE_TEXTVIEW = "TextBox"
    const val DATA_TYPE_DATE = "Date"
    const val DATA_TYPE_TIME = "Time"
    const val CHECKLIST_STATUS_PENDING = "Pending"
    var pendingTasks: Int = 0
    var PHOTO_MATCHING_PERCENTAGE = 0.75 // Set an appropriate threshold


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


    fun getBase64FromUri(context: Context, uri: Uri): String {
        var bitmap: Bitmap? = null

        return try {

            Log.d("IMAGE_ERROR", "URI = $uri")

            // Step 1: Read image bytes
            val imageBytes = context.contentResolver
                .openInputStream(uri)?.use {
                    it.readBytes()
                }

            if (imageBytes == null || imageBytes.isEmpty()) {
                Log.e("IMAGE_ERROR", "Image file is EMPTY or cannot be opened")
                return ""
            }

            Log.d("IMAGE_ERROR", "Image bytes = ${imageBytes.size}")

            // Step 2: Read dimensions
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            BitmapFactory.decodeByteArray(
                imageBytes, 0, imageBytes.size, options
            )

            Log.d(
                "IMAGE_ERROR",
                "Width = ${options.outWidth}, Height = ${options.outHeight}"
            )

            if (options.outWidth <= 0 || options.outHeight <= 0) {
                Log.e("IMAGE_ERROR", "Invalid image dimensions")
                return ""
            }

            // Step 3: Resize
            val maxSize = 1920
            var sampleSize = 1

            while (
                options.outWidth / sampleSize > maxSize ||
                options.outHeight / sampleSize > maxSize
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }

            bitmap = BitmapFactory.decodeByteArray(
                imageBytes,
                0,
                imageBytes.size,
                decodeOptions
            )

            if (bitmap == null) {
                Log.e("IMAGE_ERROR", "Bitmap decoding FAILED")
                return ""
            }

            Log.d(
                "IMAGE_ERROR",
                "Bitmap decoded: ${bitmap.width} x ${bitmap.height}"
            )

            // Step 4: Compress
            val outputStream = ByteArrayOutputStream()

            val compressed = bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                70,
                outputStream
            )

            if (!compressed) {
                Log.e("IMAGE_ERROR", "Bitmap compression FAILED")
                return ""
            }

            // Step 5: Base64
            val base64 = Base64.encodeToString(
                outputStream.toByteArray(),
                Base64.NO_WRAP
            )

            Log.d("IMAGE_ERROR", "Base64 generated = ${base64.length}")

            base64

        } catch (e: Exception) {
            Log.e("IMAGE_ERROR", "Image conversion failed", e)
            ""
        } finally {
            bitmap?.recycle()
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
                SaveUsersInSharedPreference.saveFCMToken(ctx!!, token)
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
                version = pInfo.versionName.toString()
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

    fun clearAllPrefs(ctx: Context) {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var editor = sharedPref.edit()
        // editor.putString(key, value)
        editor.clear()
        editor.apply()
        //Cm.savePreference(ctx,Cs.isPermissionScreenShown, "1")

    }

    fun isLogin(ctx: Context?, isLogged: Boolean) {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences =
            ctx!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPref.edit().putBoolean(Keys.KEY_LOGIN, isLogged)
            .apply()
    }

    fun checkLogin(ctx: Context?): Boolean {
        val PREF_NAME = Keys.prefName
        val sharedPref: SharedPreferences =
            ctx!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPref.getBoolean(Keys.KEY_LOGIN, false)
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

//    fun getBase64FromBitmap(bitmap: Bitmap?): String? {
//        var img: String? = null
//
//        try {
//            val byteArrayOutputStream = ByteArrayOutputStream()
//            bitmap?.compress(Bitmap.CompressFormat.PNG, 50, byteArrayOutputStream)
//            val byteArray = byteArrayOutputStream.toByteArray()
//            img = Base64.encodeToString(byteArray, Base64.DEFAULT)
//        } catch (e: java.lang.Exception) {
//            e.printStackTrace()
//        }
//
//        return img
//    }

    fun getBase64FromBitmap(bitmap: Bitmap?, maxWidth: Int = 480, maxHeight: Int = 640): String? {
        if (bitmap == null) return null
        return try {
            // Scale down before encoding
            val scaledBitmap = Bitmap.createScaledBitmap(
                bitmap,
                maxWidth.coerceAtMost(bitmap.width),
                maxHeight.coerceAtMost(bitmap.height),
                true
            )

            val byteArrayOutputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 75, byteArrayOutputStream)

            val byteArray = byteArrayOutputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    fun sop(ctx: Context, temp_msg: String) {
        var msg: String? = null
        try {
            val temp = (ctx as Activity).javaClass.toString().split("\\.".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()
            if (temp != null) {
                if (temp.size > 0) {
                    msg = "val of " + temp[(temp.size - 1)] + " is " + temp_msg
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            msg = "val of $temp_msg"
        }
        println(msg)
    }

    fun enterEmptyStringIfNull(status: String?): String {
        var `val` = ""
        try {
            if (status != null) {
                if (!status.equals("null", ignoreCase = true)) `val` = status.trim { it <= ' ' }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            `val` = ""
        }
        return `val`
    }

//    fun getBitmapFromBase64(input: String?): Bitmap? {
//        var bp: Bitmap? = null
//        try {
//            val decodedBytes = Base64.decode(input, Base64.DEFAULT)
//            bp = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
//        } catch (e: java.lang.Exception) {
//            e.printStackTrace()
//        }
//        return bp
//    }

    fun getBitmapFromBase64(input: String?, reqWidth: Int = 480, reqHeight: Int = 640): Bitmap? {
        if (input.isNullOrEmpty()) return null
        return try {
            val decodedBytes = Base64.decode(input, Base64.DEFAULT)

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size, this)

                // Calculate sample size (power of 2)
                inSampleSize = calculateInSampleSize(this, reqWidth, reqHeight)

                inJustDecodeBounds = false
                inPreferredConfig = Bitmap.Config.RGB_565 // lighter than ARGB_8888
            }

            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size, options)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }


    fun uriToBitmap(context: Context, uri: Uri?): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT < 28) {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } else {
                if (uri != null) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                } else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun bitmapToUri(context: Context, bitmap: Bitmap): Uri? {
        return try {
            val filename = "temp_image_${System.currentTimeMillis()}.jpg"
            val fos: OutputStream?
            val uri: Uri?

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Use MediaStore for Android 10+
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TempImages")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                uri = context.contentResolver.insert(collection, values)

                fos = uri?.let { context.contentResolver.openOutputStream(it) }

                // Mark as not pending
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                if (uri != null) {
                    context.contentResolver.update(uri, values, null, null)
                }
            } else {
                // For Android 9 and below, save to cache
                val imagesDir = File(context.cacheDir, "images")
                imagesDir.mkdirs()
                val imageFile = File(imagesDir, filename)
                fos = FileOutputStream(imageFile)
                uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    imageFile
                )
            }

            fos?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
            }

            uri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


}