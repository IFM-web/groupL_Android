package com.ifm360.grouplapp.menu.tour

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityInsertTourBinding
import com.ifm360.grouplapp.home.MainActivity
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File

class InsertTour : AppCompatActivity() {
    lateinit var binding: ActivityInsertTourBinding
    private lateinit var tourImageFile: File
    private lateinit var selfieImageFile: File

    private val TOUR_IMAGE = 100
    private val SELFIE_IMAGE = 200
    private var companyCode = ""
    private var tourDes = ""
    private var routeName = ""
    private var shiftCode = ""
    private lateinit var retrofitInstance: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityInsertTourBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->

            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, imeInsets.bottom)
            )

            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        routeName = intent.getStringExtra("routeName").toString()
        tourDes = intent.getStringExtra("routeDes").toString()
        companyCode = intent.getStringExtra("companyCode").toString()
        shiftCode = intent.getStringExtra("shiftCode").toString()
        println("shiftCode$shiftCode")
        println("shiftCode$routeName")
        println("shiftCode$tourDes")
        binding.btnTourImage.setOnClickListener {
            checkCameraPermission(TOUR_IMAGE)
        }

        binding.btnSelfie.setOnClickListener {
            checkCameraPermission(SELFIE_IMAGE)
        }

        binding.btnSubmitTour.setOnClickListener {
            uploadTour()
        }
        binding.backIv.setOnClickListener {
            val intent = Intent(this@InsertTour, GetTour::class.java)
            intent.putExtra("companyCode", companyCode)
            startActivity(intent)
            finish()

        }



    }
    private fun checkCameraPermission(requestCode: Int) {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                requestCode
            )

        } else {
            openCamera(requestCode)
        }
    }
    private fun openCamera(requestCode: Int) {

        val photoFile = File.createTempFile(
            "IMG_",
            ".jpg",
            externalCacheDir
        )

        val photoURI = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            photoFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

        if (requestCode == TOUR_IMAGE) {
            tourImageFile = photoFile
        } else {
            selfieImageFile = photoFile

            // 🔹 Hint to open front camera
            intent.putExtra("android.intent.extras.CAMERA_FACING", 1)
            intent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1)
            intent.putExtra("android.intent.extra.USE_FRONT_CAMERA", true)
        }

        startActivityForResult(intent, requestCode)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {

            if (requestCode == TOUR_IMAGE) {
                binding.tourImage.setImageURI(Uri.fromFile(tourImageFile))
            }

            if (requestCode == SELFIE_IMAGE) {
                binding.selfieImage.setImageURI(Uri.fromFile(selfieImageFile))
            }
        }
    }
    private fun compressAndConvertToBase64(file: File): String {
        val options = BitmapFactory.Options()
        options.inSampleSize = 2
        val bitmap = BitmapFactory.decodeFile(file.path, options)

        val maxWidth = 800
        val maxHeight = 800

        val ratioBitmap = Math.min(
            maxWidth.toFloat() / bitmap.width,
            maxHeight.toFloat() / bitmap.height
        )

        val width = (bitmap.width * ratioBitmap).toInt()
        val height = (bitmap.height * ratioBitmap).toInt()

        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true)

        val stream = ByteArrayOutputStream()

        // 60 = good compression without losing much quality
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, stream)

        val bytes = stream.toByteArray()

        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
    private fun uploadTour() {

        if (!::tourImageFile.isInitialized) {
            CustomToast.showToast(this@InsertTour,"Capture Tour Image")
            return
        }

        if (!::selfieImageFile.isInitialized) {
            CustomToast.showToast(this@InsertTour,"Capture Selfie Image")
            return
        }
        binding.progressBarLr.visibility = View.VISIBLE

        val remarks = binding.etRemarks.text.toString()

        val tourBase64 = compressAndConvertToBase64(tourImageFile)
        val selfieBase64 = compressAndConvertToBase64(selfieImageFile)

        // call API here
        lifecycleScope.launch {
            try {

                val result = retrofitInstance.insertTour(
                    "sams",
                    UserObject.clientCode,
                    UserObject.asmtId,
                    companyCode,
                    UserObject.locationAutoId,
                    shiftCode,
                    UserObject.userId,
                    routeName,
                    tourDes,
                    selfieBase64,
                    tourBase64,
                    remarks

                )

                binding.progressBarLr.visibility = View.GONE
                dialog()









            } catch (e: Exception) {
                binding.progressBarLr.visibility = View.GONE
                CustomToast.showToast(this@InsertTour, "Failure: ${e.message}")
            }
        }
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
            dialog.dismiss()
            val intent = Intent(this@InsertTour, GetTour::class.java)
            intent.putExtra("companyCode", companyCode)
            startActivity(intent)
            finish()

        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@InsertTour, GetTour::class.java)
        intent.putExtra("companyCode", companyCode)
        startActivity(intent)
        finish()
    }
}