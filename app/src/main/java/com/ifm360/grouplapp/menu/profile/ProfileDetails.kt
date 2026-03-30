package com.ifm360.grouplapp.menu.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.Camera
import android.media.ExifInterface
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityAttendRegulStatusBinding
import com.ifm360.grouplapp.databinding.ActivityProfileDetailsBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.ifm.tickets.AssignTicketResponse
import com.ifm360.grouplapp.modelclasses.EmployeeDetails
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileDetails : AppCompatActivity() {
    private lateinit var binding: ActivityProfileDetailsBinding
    private lateinit var retrofitInstance: ApiInterface
    private val CAMERA_REQUEST_CODE = 1001
    private var imageFilePath: String? = null
    var base64Image = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfileDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        getProfileDetails()

        binding.backIv.setOnClickListener {
            startActivity(Intent(this@ProfileDetails, MainActivity::class.java))
            finish()
        }

        binding.btnRetake.setOnClickListener {
            base64Image = ""
            openFrontCamera()

        }
        binding.btnSubmit.setOnClickListener {
            if (base64Image == ""){
                CustomToast.showToast(this@ProfileDetails,"Add Profile photo")
            } else {
                updateProfilePic(base64Image)

            }


        }


    }

    private fun getProfileDetails() {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getEmpProfile(
            "sams",
            UserObject.userId,UserObject.locationAutoId

            ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        try {
                            val jsonString = responseBody.string()
                            val jsonArray = JSONArray(jsonString)
                            binding.progressBar.visibility = View.GONE
                            binding.cardviewCheckin.visibility = View.VISIBLE

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val empId = jsonObject.optString("EmpID")


                                val empName = jsonObject.optString("EmpName")
                                val designation = jsonObject.optString("Designation")
                                val contactNo = jsonObject.optString("ContactNo")
                                val clientName = jsonObject.optString("ClientName")
                                val asmtAddress = jsonObject.optString("AsmtAddress")
                                val empImage = jsonObject.optString("ImageBase64String")
                                val uanNo = jsonObject.optString("UAN No.")
                                val esicNo = jsonObject.optString("ESIC No.")
                                val registeredImage = jsonObject.optString("FaceArray")
                                if(empImage.isNotEmpty()){
                                    decodeBase64AndSetImage(empImage,binding.bigProfile)
                                    binding.addProfilePic.visibility = View.GONE
                                } else {
                                    binding.addProfilePic.visibility = View.VISIBLE
                                }
                                if(registeredImage.isNotEmpty()){
                                    decodeBase64AndSetImage(registeredImage,binding.registeredImage)
                                } else {
                                    binding.registeredImage.visibility = View.GONE
                                    binding.regiImageTV.visibility = View.GONE
                                }



                                binding.empName.text = empName
                                binding.designation.text = designation
                                binding.emplCode.text = empId
                                binding.clientName.text = clientName
                                binding.contactNo.text = contactNo
                                binding.siteName.text = asmtAddress
                                binding.uANNo.text = uanNo
                                binding.eSICNo.text = esicNo



                                //ticketAssignedList.add(AssignTicketResponse(clientName,siteName,ticketNo,ticketType,ticketCategory))
                            }


                        } catch (e: JSONException) {
                            CustomToast.showToast(this@ProfileDetails, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@ProfileDetails, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@ProfileDetails, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@ProfileDetails, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                // binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@ProfileDetails, "Failure: ${t.message}")
            }
        })
    }

    private fun decodeBase64AndSetImage(base64Str: String, imageView: ImageView) {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        imageView.setImageBitmap(bitmap)

    }

    // Open the front camera
    private fun openFrontCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_REQUEST_CODE)
        } else {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            intent.putExtra("android.intent.extras.CAMERA_FACING", Camera.CameraInfo.CAMERA_FACING_FRONT)

            val photoFile = createImageFile()
            if (photoFile != null) {
                val photoURI = FileProvider.getUriForFile(this, "${packageName}.provider", photoFile)
                imageFilePath = photoFile.absolutePath
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                startActivityForResult(intent, CAMERA_REQUEST_CODE)
            }
        }
    }
    // Create a temporary file to store the captured image
    private fun createImageFile(): File? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_$timestamp", ".jpg", storageDir)
    }

    // Handle the result of the camera intent
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            var bitmap = BitmapFactory.decodeFile(imageFilePath)
            bitmap = adjustImageOrientation(imageFilePath!!, bitmap) // Adjust orientation

            base64Image = convertBitmapToBase64(bitmap)

            // Display the image
            binding.bigProfile.setImageBitmap(bitmap)


        }
    }

    // Convert Bitmap to Base64
    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun updateProfilePic(base64Image: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.cardviewCheckin.visibility = View.GONE
       /// binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.updateProfileImage(
            "sams",
            UserObject.locationAutoId,UserObject.userId,base64Image

        ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        try {

                            if (response.isSuccessful) {
                                binding.addProfilePic.visibility = View.GONE
                                binding.progressBar.visibility = View.GONE
                                binding.cardviewCheckin.visibility = View.VISIBLE
                                CustomToast.showToast(this@ProfileDetails, "Profile picture updated successfully")
                            } else {
                                binding.addProfilePic.visibility = View.VISIBLE
                                binding.progressBar.visibility = View.GONE
                                binding.cardviewCheckin.visibility = View.VISIBLE
                                CustomToast.showToast(this@ProfileDetails, "Failed to update profile picture")
                            }


                        } catch (e: JSONException) {
                            CustomToast.showToast(this@ProfileDetails, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@ProfileDetails, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@ProfileDetails, "Empty response body")
                    }
                } else {
                    binding.addProfilePic.visibility = View.VISIBLE
                    binding.progressBar.visibility = View.GONE
                    binding.cardviewCheckin.visibility = View.VISIBLE
                    CustomToast.showToast(this@ProfileDetails, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                // binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@ProfileDetails, "Failure: ${t.message}")
            }
        })
    }
    private fun adjustImageOrientation(filePath: String, bitmap: Bitmap): Bitmap {
        val exif = ExifInterface(filePath)
        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        }

        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }


}