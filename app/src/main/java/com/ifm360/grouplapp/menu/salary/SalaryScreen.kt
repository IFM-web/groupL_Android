package com.ifm360.grouplapp.menu.salary


import android.Manifest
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
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivitySalaryScreenBinding
import com.ifm360.grouplapp.home.MainActivity
import okhttp3.OkHttpClient
import java.io.File

import androidx.viewbinding.ViewBinding
import okhttp3.*

import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream


class SalaryScreen : AppCompatActivity() {
    private lateinit var binding: ActivitySalaryScreenBinding
    private val STORAGE_PERMISSION_CODE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_salary_screen)

        binding.viewIcon.setOnClickListener {
            val url = "https://drive.google.com/file/d/1sQ8KSmpihIZ4fkjzCRkGOYEfOwghB9eM/view?usp=drive_link"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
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

