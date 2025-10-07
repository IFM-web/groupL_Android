package com.ifm360.grouplapp.shared_preference

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ifm360.grouplapp.modelclasses.usermodel_sharedpreference.UserListModel
import com.ifm360.grouplapp.shared_preference.shared_preference_models.CheckOutModel
import com.ifm360.grouplapp.shared_preference.shared_preference_models.CurrentUserShiftsDetails
import java.io.File
import java.io.FileOutputStream
import java.lang.reflect.Type
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SaveUsersInSharedPreference {

    companion object {
        private const val PREF_NAME = "EMPLOYEES"
        private const val KEY_MY_LIST = "USER_LIST"
        private const val KEY_CURRENT_USER_SHIFT_DETAILS = "Current_User_Shift_Detail"
        private const val KEY_FINAL_CHECKOUT_DETAILS = "Current_User_Final_Checkout_Details"
        private const val KEY_ASMT_ID = "ASMT_ID"
        private const val KEY_PERMISSION = "PERMISSION_CHECK"
        private const val KEY_CompanyCode = "CompanyCode"
        private const val KEY_fcmToken = "FCM_TOKEN"
        private const val KEY_CHECK_IN_TIME = "CHECK_IN_TIME"
        private const val KEY_CHECK_OUT_TIME = "CHECK_OUT_TIME"
        private const val KEY_CHECK_IN_DATE = "KEY_CHECK_IN_DATE"
        private const val KEY_Client_CODE = "ClientCode"
        private const val USER_REGISTERED_IMAGE = "UserImageBase64"
        private const val KEY_PROFILE_IMAGE_PATH = "profile_image_path"


        private fun saveList(context: Context, myList: List<UserListModel>) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()

            val gson = Gson()
            val json: String = gson.toJson(myList)

            editor.putString(KEY_MY_LIST, json)
            editor.apply()
        }

        private fun isPinExists(context: Context, pin: String, userId: String): Boolean {
            val userList: List<UserListModel> = getList(context)

            for (user in userList) {
                if (user.pin == pin && user.empId == userId) {
                    return false
                }
            }
            return true
        }

        fun addUserIfNotExists(context: Context, user: UserListModel, pin: String, userId: String) {
            if (isPinExists(context, pin, userId)) {
                val userList: MutableList<UserListModel> = getList(context).toMutableList()
                userList.add(user)
                saveList(context, userList)
            } else {

            }
        }

        fun getList(context: Context): List<UserListModel> {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json: String? = preferences.getString(KEY_MY_LIST, "")

            val gson = Gson()
            val type: Type = object : TypeToken<List<UserListModel>>() {}.type
            return gson.fromJson(json, type) ?: ArrayList()
        }

        fun getUserByPin(context: Context, pin: String, name: String): UserListModel? {
            val userList: List<UserListModel> = getList(context)

            for (user in userList) {
                if (user.pin == pin && user.userName == name) {
                    return user
                }
            }

            return null
        }

        fun removeUserByPin(context: Context, userId: String) {
            val userList: MutableList<UserListModel> = getList(context).toMutableList()

            val iterator = userList.iterator()
            while (iterator.hasNext()) {
                val user = iterator.next()
                if (user.empId == userId) {
                    iterator.remove()
                    saveList(context, userList)
                    break // Assuming each PIN is unique, we can break after removing the user.
                }
            }
        }

        fun saveCurrentUserShifts(
            context: Context,
            myList: List<CurrentUserShiftsDetails>,
            userid: String
        ) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()

            val gson = Gson()
            val json: String = gson.toJson(myList)

            editor.putString(userid, json)
            editor.apply()
        }

        fun getCurrentUserShifts(context: Context, userId: String): List<CurrentUserShiftsDetails> {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json: String? = preferences.getString(userId, "")

            val gson = Gson()
            val type: Type = object : TypeToken<List<CurrentUserShiftsDetails>>() {}.type
            return gson.fromJson(json, type) ?: ArrayList()
        }

        fun deleteCurrentUserShifts(context: Context, userId: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()

            // Remove the entry for the specified user ID
            editor.remove(userId)

            editor.apply()
        }


        fun saveCurrentUserFinalCheckout(context: Context, myList: List<CheckOutModel>) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()

            val gson = Gson()
            val json: String = gson.toJson(myList)

            editor.putString(KEY_FINAL_CHECKOUT_DETAILS, json)
            editor.apply()
        }

        fun getCurrentUserFinalCheckoutShifts(context: Context): List<CheckOutModel> {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json: String? = preferences.getString(KEY_FINAL_CHECKOUT_DETAILS, "")

            val gson = Gson()
            val type: Type = object : TypeToken<List<CheckOutModel>>() {}.type
            return gson.fromJson(json, type) ?: ArrayList()
        }

        fun setShiftJoiningTime(context: Context, time: String, amPm: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString("shiftStartTime", time)
            editor.apply()

        }

        fun getShiftJoiningTime(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            var setShiftTime = preferences.getString("shiftStartTime", "")
            return setShiftTime
        }

        fun setAttendanceStatus(context: Context, status: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString("attendanceStatus", status)
            editor.apply()

        }

        fun getAttendanceStatus(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val attendanceStatus = preferences.getString("attendanceStatus", "")
            return attendanceStatus
        }

        private val realTimeUserListLiveData = MutableLiveData<List<UserListModel>>()

        fun getRealTimeUsers(context: Context): LiveData<List<UserListModel>> {
            // Retrieve the initial list
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val initialListJson: String? = preferences.getString(KEY_MY_LIST, "")
            val initialList: List<UserListModel> =
                Gson().fromJson(initialListJson, object : TypeToken<List<UserListModel>>() {}.type)
            realTimeUserListLiveData.value = initialList

            // Observe the SharedPreferences for changes
            val listener =
                SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == KEY_MY_LIST) {
                        val userList: List<UserListModel> = getList(context)
                        realTimeUserListLiveData.value = userList
                        // Update the list in SharedPreferences
                        preferences.edit()
                            .putString(KEY_MY_LIST, Gson().toJson(userList)).apply()
                    }
                }
            preferences.registerOnSharedPreferenceChangeListener(listener)

            return realTimeUserListLiveData
        }

        // ... (other existing functions)

        fun setHindiEnglish(context: Context, status: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString("STATUS_HINDI_ENGLISH", status)
            editor.apply()

        }

        fun getHindiEnglish(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val attendanceStatus = preferences.getString("STATUS_HINDI_ENGLISH", "")
            return attendanceStatus
        }

        fun saveAsmtId(context: Context, asmtId: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(KEY_ASMT_ID, asmtId)
            editor.apply()
        }

        fun getAsmtId(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return preferences.getString(KEY_ASMT_ID, null)
        }

        fun clearAsmtId(context: Context) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.remove(KEY_ASMT_ID)
            editor.apply()
        }

        fun savePermissionId(context: Context, pcheck: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(KEY_PERMISSION, pcheck)
            editor.apply()
        }

        fun getPermissionId(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return preferences.getString(KEY_PERMISSION, null)
        }

        fun updateUser(context: Context, updatedUser: UserListModel) {
            val userList: MutableList<UserListModel> = getList(context).toMutableList()

            // Find the user by their unique identifier (e.g., empId)
            for (i in userList.indices) {
                if (userList[i].empId == updatedUser.empId) {
                    // Update the user details
                    userList[i] = updatedUser
                    break
                }
            }

            // Save the updated list back to SharedPreferences
            saveList(context, userList)

            // Update the LiveData with the new list
            realTimeUserListLiveData.value = userList
        }


        fun saveCompanyCode(context: Context, companyCode: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(KEY_CompanyCode, companyCode)
            editor.apply()
        }

        fun getCompanyCode(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return preferences.getString(KEY_CompanyCode, null)
        }

        fun clearCompanyCode(context: Context) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.remove(KEY_CompanyCode)
            editor.apply()
        }

        fun saveFCMToken(context: Context, fcmToken: String) {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(KEY_fcmToken, fcmToken)
            editor.apply()
        }

        fun getFCMToken(context: Context): String? {
            val preferences: SharedPreferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return preferences.getString(KEY_fcmToken, null)
        }

        // Save Check-In Time
        fun saveCheckInTime(context: Context) {
            val currentTime = System.currentTimeMillis()
            val currentDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(currentTime))
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            preferences.edit()
                .putLong(KEY_CHECK_IN_TIME, currentTime)
                .putString(KEY_CHECK_IN_DATE, currentDate) // Save the date
                .apply()
        }

        fun saveCheckOutTime(context: Context) {
            val currentTime = System.currentTimeMillis()
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            preferences.edit()
                .putLong(KEY_CHECK_OUT_TIME, currentTime)
                .apply()
        }

        // Get Check-In Time
        fun formatCheckInTime(context: Context): String {
            /// checkAndRemoveOldCheckInTime(context) // Ensure any old check-ins are removed
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val checkInTimeMillis = preferences.getLong(KEY_CHECK_IN_TIME, -1)

            return if (checkInTimeMillis != -1L) {
                val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault()) // 24-hour format
                dateFormat.format(Date(checkInTimeMillis))
            } else {
                ""
            }
        }

        fun formatCheckOutTime(context: Context): String {
            ///  checkAndRemoveOldCheckInTime(context) // Ensure any old check-outs are removed
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val checkOutTimeMillis = preferences.getLong(KEY_CHECK_OUT_TIME, -1)

            return if (checkOutTimeMillis != -1L) {
                val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault()) // 24-hour format
                dateFormat.format(Date(checkOutTimeMillis))
            } else {
                ""
            }
        }

        fun checkAndRemoveOldCheckInTime(context: Context) {
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val lastDate = preferences.getString(KEY_CHECK_IN_DATE, null)
            val currentDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

            if (lastDate != currentDate) {
                // Clear the check-in and check-out times if the date has changed
                preferences.edit()
                    .remove(KEY_CHECK_IN_TIME)
                    .remove(KEY_CHECK_OUT_TIME) // Remove check-out time as well
                    .remove(KEY_CHECK_IN_DATE)
                    .apply()
            }
        }

        fun saveClientCode(context: Context, clientCode: String) {
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(KEY_Client_CODE, clientCode)
            editor.apply()
        }

        fun getClientCode(context: Context): String? {
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return preferences.getString(KEY_Client_CODE, null)
        }

        fun setUserRegisteredImage(context: Context, registeredImg: String?) {
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = preferences.edit()
            editor.putString(USER_REGISTERED_IMAGE, registeredImg)
            editor.apply()
        }

        fun getUserRegisteredImage(context: Context): String {
            val preferences: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            if (preferences.getString(USER_REGISTERED_IMAGE, "") != null)
                return preferences.getString(USER_REGISTERED_IMAGE, "")!!
            else return ""
        }

        fun saveProfileImage(context: Context, base64String: String) {
            try {
                val imageBytes = Base64.decode(base64String, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                // Save bitmap to internal storage
                val file = File(context.filesDir, "profile_image.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }

                // Save file path in SharedPreferences
                val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                prefs.edit().putString(KEY_PROFILE_IMAGE_PATH, file.absolutePath).apply()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun getProfileImagePath(context: Context): String? {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_PROFILE_IMAGE_PATH, null)
        }
        fun clearProfileImagePath(context: Context) {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val path = prefs.getString(KEY_PROFILE_IMAGE_PATH, null)

            // Delete old file if it exists
            if (path != null) {
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            }

            // Clear only this key from SharedPreferences
            prefs.edit().remove(KEY_PROFILE_IMAGE_PATH).apply()
        }




    }
}


//