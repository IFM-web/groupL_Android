package com.ifm360.grouplapp.menu.salary

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.RetrofitInstanceC
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityAppoinmentLetterBinding
import com.ifm360.grouplapp.databinding.ActivityMustersDateBinding
import com.ifm360.grouplapp.home.MainActivity
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class AppoinmentLetter : AppCompatActivity() {
    private lateinit var binding: ActivityAppoinmentLetterBinding
    private lateinit var retrofitInstance: ApiInterface
    private lateinit var webView: WebView
    private lateinit var checkBox: CheckBox
    private lateinit var downloadButton: Button
    private var pdfLink: String? = null
    private val STORAGE_PERMISSION_CODE = 1
    var downloadAgain = ""
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAppoinmentLetterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
       // setContentView(R.layout.activity_appoinment_letter)
        retrofitInstance = RetrofitInstance.apiInstance
        // Initialize views
        webView = findViewById(R.id.webViewAppointmentLetter)
        checkBox = findViewById(R.id.checkboxAccept)
        downloadButton = findViewById(R.id.buttonDownload)

        // Get the PDF link from intent
        pdfLink = intent.getStringExtra("PDF_LINK")

        if (pdfLink.isNullOrEmpty()) {
            Toast.makeText(this, "Failed to load document", Toast.LENGTH_SHORT).show()
            finish()
            return
        }


        // Load the PDF in WebView
        loadPdfInWebView(pdfLink!!)


        // Enable the download button only if checkbox is checked
        checkBox.setOnCheckedChangeListener { _, isChecked ->
            if(isChecked) {
                downloadButton.isEnabled = isChecked
                downloadButton.setBackgroundResource(R.drawable.button_back)
                downloadButton.setTextColor(resources.getColor(R.color.white))

            } else {
                downloadButton.isEnabled = false
                downloadButton.setTextColor(resources.getColor(R.color.check_btn))
                downloadButton.setBackgroundResource(R.drawable.button_backwhite)
            }

        }

        // Handle download button click
        downloadButton.setOnClickListener {
            if(downloadAgain == ""){
                approveAppointmentLetter()
            } else {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    // Check for storage permissions for Android 9 and below
                    if (ContextCompat.checkSelfPermission(this@AppoinmentLetter, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this@AppoinmentLetter, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE)
                    } else {
                        downloadPdf(pdfLink!!)
                    }
                } else {
                    // For Android 10 and above, just download without checking permissions
                    downloadPdf(pdfLink!!)
                }

            }

        }
        binding.backIv.setOnClickListener {
            startActivity(Intent(this@AppoinmentLetter, MainActivity::class.java))
            finish()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadPdfInWebView(pdfUrl: String) {
        // Show ProgressBar
        binding.progressBar.visibility = View.VISIBLE

        webView.settings.javaScriptEnabled = true
        webView.settings.builtInZoomControls = true
        webView.settings.displayZoomControls = false

        // Handle WebView loading events
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                // Show loader when the page starts loading
                binding.progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                // Hide loader when the page finishes loading
                webView.visibility = View.VISIBLE
                binding.progressBar.visibility = View.GONE
                getAppointmentLetterStatus()
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                // Handle errors
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@AppoinmentLetter, "Failed to load document", Toast.LENGTH_SHORT).show()
            }
        }

        // Load the PDF in WebView
        val googleDocsUrl = "https://docs.google.com/gview?embedded=true&url=$pdfUrl"
        webView.loadUrl(googleDocsUrl)
    }
    private fun downloadPdf(pdfUrl: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(pdfUrl))
            request.setTitle("Appointment Letter")
            request.setDescription("Downloading appointment letter...")
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "Appointment_Letter.pdf")

            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            Toast.makeText(this, "Download started...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to download the document", Toast.LENGTH_LONG).show()
        }
    }

    private fun getAppointmentLetterStatus() {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.getAppointmentStatus(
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

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val messageId = jsonObject.optString("MessageString")

                                if(messageId == "2"){
                                   checkBox.visibility = View.VISIBLE
                                } else {
                                    checkBox.visibility = View.GONE
                                    downloadAgain = "1"
                                    downloadButton.isEnabled = true
                                    downloadButton.setBackgroundResource(R.drawable.button_back)
                                    downloadButton.setTextColor(resources.getColor(R.color.white))


                                }




                                //ticketAssignedList.add(AssignTicketResponse(clientName,siteName,ticketNo,ticketType,ticketCategory))
                            }


                        } catch (e: JSONException) {
                            CustomToast.showToast(this@AppoinmentLetter, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@AppoinmentLetter, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@AppoinmentLetter, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@AppoinmentLetter, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                // binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@AppoinmentLetter, "Failure: ${t.message}")
            }
        })
    }

    private fun approveAppointmentLetter() {
        binding.progressBar.visibility = View.VISIBLE
        retrofitInstance.approveAppointmentLetter(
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

                            for (i in 0 until jsonArray.length()) {
                                val jsonObject = jsonArray.getJSONObject(i)
                                val messageId = jsonObject.optString("MessageString")
                                val message = jsonObject.optString("MessageString1")

                                if(messageId == "1"){
                                    checkBox.visibility = View.GONE
                                    CustomToast.showToast(this@AppoinmentLetter, message)
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                        // Check for storage permissions for Android 9 and below
                                        if (ContextCompat.checkSelfPermission(this@AppoinmentLetter, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                            != PackageManager.PERMISSION_GRANTED) {
                                            ActivityCompat.requestPermissions(this@AppoinmentLetter, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE)
                                        } else {
                                            downloadPdf(pdfLink!!)
                                        }
                                    } else {
                                        // For Android 10 and above, just download without checking permissions
                                        downloadPdf(pdfLink!!)
                                    }
                                } else {
                                    checkBox.visibility = View.VISIBLE
                                    CustomToast.showToast(this@AppoinmentLetter, message)
                                }




                                //ticketAssignedList.add(AssignTicketResponse(clientName,siteName,ticketNo,ticketType,ticketCategory))
                            }


                        } catch (e: JSONException) {
                            CustomToast.showToast(this@AppoinmentLetter, "Error parsing JSON")
                        } catch (e: IOException) {
                            CustomToast.showToast(this@AppoinmentLetter, "Error reading response")
                        }
                    } else {
                        CustomToast.showToast(this@AppoinmentLetter, "Empty response body")
                    }
                } else {
                    CustomToast.showToast(this@AppoinmentLetter, "Response Unsuccessful")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                // binding.progressBar.visibility = View.GONE // Hide progress bar on failure
                CustomToast.showToast(this@AppoinmentLetter, "Failure: ${t.message}")
            }
        })
    }


}