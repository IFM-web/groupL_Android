package com.ifm360.grouplapp.menu.attendregular

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityAttendRegularisationBinding
import com.ifm360.grouplapp.databinding.ActivityRegularisationBinding

class Regularisation : AppCompatActivity() {
    private lateinit var binding: ActivityRegularisationBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       // setContentView(R.layout.activity_regularisation)
        binding = ActivityRegularisationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.attendRegul.setOnClickListener {
            val intent = Intent(this@Regularisation, AttendRegularisation::class.java)
            startActivity(intent)
            finish()
        }
        binding.attendanceRegulStatus.setOnClickListener {
            val intent = Intent(this@Regularisation, AttendRegulStatus::class.java)
            startActivity(intent)
            finish()

        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }


}