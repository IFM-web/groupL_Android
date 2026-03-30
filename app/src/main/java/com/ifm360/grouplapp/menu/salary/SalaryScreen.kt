package com.ifm360.grouplapp.menu.salary


import android.Manifest
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivitySalaryScreenBinding
import com.ifm360.grouplapp.home.MainActivity
import okhttp3.OkHttpClient
import java.io.File

import androidx.viewbinding.ViewBinding
import com.google.gson.JsonElement
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceB
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceC
import com.ifm360.grouplapp.common.CommonClass
import com.ifm360.grouplapp.common.UserObject
import okhttp3.*
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.Calendar


class SalaryScreen : AppCompatActivity() {
    private lateinit var binding: ActivitySalaryScreenBinding
    private val STORAGE_PERMISSION_CODE = 1

    private var selectedMonth: String? = null
    private var selectedYear: String? = null
    private lateinit var retrofitInstance: ApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_salary_screen)
        ViewCompat.setOnApplyWindowInsetsListener(binding.leavetxtCL) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())

            view.setPadding(
                view.paddingLeft,
                statusBar.top,
                view.paddingRight,
                view.paddingBottom
            )

            insets
        }
        retrofitInstance = RetrofitInstanceC.apiInstance

        populateMonthAndYearSpinners()

        binding.viewIcon.setOnClickListener {
            val url = "https://drive.google.com/file/d/1sQ8KSmpihIZ4fkjzCRkGOYEfOwghB9eM/view?usp=drive_link"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }

        binding.submit.setOnClickListener {
            getWebToken()
        }
        binding.backIv.setOnClickListener {
            startActivity(Intent(this@SalaryScreen, MainActivity::class.java))
            finish()
        }

        binding.btnContinue.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                // Check for storage permissions for Android 9 and below
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE)
                } else {
                    downloadFile("https://drive.google.com/uc?id=1sQ8KSmpihIZ4fkjzCRkGOYEfOwghB9eM")
                }
            } else {
                // For Android 10 and above, just download without checking permissions
                downloadFile("https://drive.google.com/uc?id=1sQ8KSmpihIZ4fkjzCRkGOYEfOwghB9eM")
            }
        }
    }

    private fun populateMonthAndYearSpinners() {
        val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val monthAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.month.adapter = monthAdapter

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear-1..currentYear + 1).map { it.toString() }
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years)
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.year.adapter = yearAdapter
        binding.year.setSelection(1)

        binding.month.setSelection(Calendar.getInstance().get(Calendar.MONTH))



        binding.month.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedMonthName = parent?.getItemAtPosition(position).toString()
                selectedMonth = selectedMonthName
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.year.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedYear = parent?.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }



    private fun getWebToken() {
        binding.progressBarLr.visibility = View.VISIBLE
        val params: MutableMap<String, String> = HashMap()
        params["UserName"] = "grouplprod"
        params["Password"] = "Z3JvdXBsYWRtaW4yMDI0"
        params["AppId"] = "Ng=="

        retrofitInstance.getAuthWebToken(params).enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                binding.progressBarLr.visibility = View.GONE
                try {
                    if (response.isSuccessful && response.body() != null) {
                        val jsonResponse = JSONObject(response.body().toString())

                        val authToken = jsonResponse.getString("Auth_token_no") // Extract Auth_token_no
                        val errorCode = jsonResponse.getString("Error_Code")
                        val errorMessage = jsonResponse.getString("Error_Message")

                        if (errorCode == "01") { // Check if the response indicates success
                          //  Toast.makeText(applicationContext, "Token Retrieved: $authToken", Toast.LENGTH_LONG).show()

                            // Call the next API using the retrieved authToken
                            getSalarySlipLink(authToken)
                        } else {
                            Toast.makeText(applicationContext, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        // Handle error when the response is not successful
                        val errorJson = JSONObject(response.errorBody()?.string() ?: "")
                        val errorMessage = errorJson.optString("Error_Message", "Unknown error")
                        Toast.makeText(applicationContext, errorMessage, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(applicationContext, "Error parsing response", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                binding.progressBarLr.visibility = View.GONE
                Toast.makeText(applicationContext, "Failed to connect to API: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun getSalarySlipLink(AuthToken: String) {
        binding.progressBarLr.visibility = View.VISIBLE

        // Extract numeric part from UserObject.userId
        val userId = UserObject.userId // Assuming you have this in your object
        val empCode = userId.filter { it.isDigit() } // Extract only digits from the string

        val params: MutableMap<String, String> = HashMap()
        params["EmpCode"] = empCode
        params["EmployeeType"] = "Front"
        params["Month"] = selectedMonth!!
        params["Year"] = selectedYear!!
        params["Username"] = "grouplprod"
        params["Password"] = "Z3JvdXBsYWRtaW4yMDI0"
        params["AppId"] = "Ng=="
        params["Auth_token_no"] = AuthToken


        retrofitInstance.getSalarySlip(params).enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                binding.progressBarLr.visibility = View.GONE
                try {
                    if (response.isSuccessful && response.body() != null) {
                        val jsonResponse = JSONObject(response.body().toString())
                        val statusCode = jsonResponse.getString("StatusCode")
                        val message = jsonResponse.getString("Message")

                        if (statusCode == "01") { // Check if the response indicates success
                            val pdfLink = jsonResponse.getString("SalarySlipPdfLink") // Extract PDF link
                            openPdfLink(pdfLink)
                        } else {
                            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        val errorJson = JSONObject(response.errorBody()?.string() ?: "")
                        val errorMessage = errorJson.optString("Message", "Unknown error")
                        Toast.makeText(applicationContext, errorMessage, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(applicationContext, "Error parsing response", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                binding.progressBarLr.visibility = View.GONE
                Toast.makeText(applicationContext, "Failed to connect to API: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // Function to open the PDF link
    private fun openPdfLink(pdfLink: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(pdfLink)
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(applicationContext, "No application found to open the PDF", Toast.LENGTH_LONG).show()
        }
    }









    private fun downloadFile(url: String) {
        val request = DownloadManager.Request(Uri.parse(url))
        request.setTitle("groupL Salary Slip")
        request.setDescription("Downloading Salary Slip PDF file...")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "groupL_Salary_Slip.pdf")

        val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)

        Toast.makeText(this, "Download started!", Toast.LENGTH_SHORT).show()
    }

    // Handle permission results
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                downloadFile("https://drive.google.com/uc?id=1sQ8KSmpihIZ4fkjzCRkGOYEfOwghB9eM")
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

