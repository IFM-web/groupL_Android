package com.ifm360.grouplapp.menu.eregister

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityAttendRegulStatusBinding
import com.ifm360.grouplapp.databinding.ActivityEregisterBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream

class ERegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEregisterBinding
    private lateinit var siteList: ArrayList<String>
    private var clickedImageBitmap: Bitmap? = null
    private var siteSelect: String? = null
    private lateinit var retrofitInstance: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEregisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        siteList = ArrayList()
        retrofitInstance = RetrofitInstance.apiInstance

        binding.addPhotoTxtBtnLL.setOnClickListener {
            if (checkCameraPermission()) openCamera() else requestCameraPermission()
        }

        binding.btnSubmit.setOnClickListener {
            if (isInputValid()) {
                toggleInputFields(false)
                insertRegisterEntry()
            } else {
                CustomToast.showToast(this@ERegisterActivity, "Please enter all details")
            }
        }

        binding.backIv.setOnClickListener {
            startActivity(Intent(this@ERegisterActivity, MainActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        getSitesFromServer()
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        takePictureLauncher.launch(takePictureIntent)
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            clickedImageBitmap = result.data?.extras?.get("data") as Bitmap?
            binding.addPhotoImage.setImageBitmap(clickedImageBitmap)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        }
    }

    private fun insertRegisterEntry() {
        val base64Image = clickedImageBitmap?.let { bitmapToBase64(it) }
        // Check if the imageBase64 string is empty or null
        if (base64Image.isNullOrEmpty()) {
            CustomToast.showToast(this@ERegisterActivity, "Please capture an image before submitting")
            toggleInputFields(true)
            return
        }
        retrofitInstance.insertRegisterEntry(
            "sams",
            UserObject.userId,
            UserObject.userNames,
            base64Image ?: "",
            UserObject.locationAutoId,
            siteSelect ?: "",
            binding.visitorNameEdittext.text.toString().trim(),
            binding.visitorPurpose.text.toString().trim(),
            binding.visitorContactNumber.text.toString().trim()
        ).enqueue(object : Callback<VerifyOtpResponse?> {
            override fun onResponse(call: Call<VerifyOtpResponse?>, response: Response<VerifyOtpResponse?>) {
                val message = response.body()?.get(0)?.MessageString ?: "Registration failed"
               // CustomToast.showToast(this@ERegisterActivity, message)
                dialog()
                toggleInputFields(true)
            }

            override fun onFailure(call: Call<VerifyOtpResponse?>, t: Throwable) {
                CustomToast.showToast(this@ERegisterActivity, "Error: ${t.localizedMessage}")
                toggleInputFields(true)
            }
        })
    }

    private fun setSiteSelection(userId: String, sites: List<String>) {
        val adapterSelectionShift = ArrayAdapter(
            this,
            com.google.android.material.R.layout.support_simple_spinner_dropdown_item,
            sites
        )
        binding.spinnerSelectSite.adapter = adapterSelectionShift
        binding.spinnerSelectSite.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                siteSelect = parent?.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                siteSelect = parent?.getItemAtPosition(0).toString()
            }
        }
    }

    private fun getSitesFromServer() {
        siteList.clear()
        retrofitInstance.getGeoMappedSites("sams", UserObject.userId, UserObject.locationAutoId).enqueue(object : Callback<GeoMappedResponse?> {
            override fun onResponse(call: Call<GeoMappedResponse?>, response: Response<GeoMappedResponse?>) {
                response.body()?.let { sites ->
                    siteList.addAll(sites.map { it.ClientSiteName })
                    setSiteSelection(UserObject.userId, siteList)
                }
            }

            override fun onFailure(call: Call<GeoMappedResponse?>, t: Throwable) {
                // Handle failure
            }
        })
    }

    private fun isInputValid(): Boolean {
        return siteList.isNotEmpty() &&
                binding.visitorNameEdittext.text.toString().trim().isNotEmpty() &&
                binding.visitorPurpose.text.toString().trim().isNotEmpty() &&
                binding.visitorContactNumber.text.toString().trim().isNotEmpty()
    }

    private fun toggleInputFields(enable: Boolean) {
        binding.visitorNameEdittext.isEnabled = enable
        binding.visitorPurpose.isEnabled = enable
        binding.addPhotoTxtBtnLL.isEnabled = enable
        binding.addPhotoImage.isEnabled = enable
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }

    private fun dialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        val reasonTv: TextView = dialog.findViewById(R.id.reasonTv)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val statusText: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val reasonType: TextView = dialog.findViewById(R.id.reasonForLeave_txt)

        reasonType.visibility = View.GONE
        reasonTv.visibility = View.GONE

        statusText.text = "Successfully Submitted"


        doneBtn.setOnClickListener {
            startActivity(Intent(this@ERegisterActivity, MainActivity::class.java))
            finish()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }
}
