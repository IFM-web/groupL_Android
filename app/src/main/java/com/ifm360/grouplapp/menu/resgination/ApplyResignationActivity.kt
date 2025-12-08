package com.ifm360.grouplapp.menu.resgination

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityApplyResignationBinding
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.menu.attendregular.AttendRegulStatus
import com.ifm360.grouplapp.menu.attendregular.AttendRegularisation

class ApplyResignationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityApplyResignationBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityApplyResignationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.applyResignation.setOnClickListener {
            val intent = Intent(this@ApplyResignationActivity, ResginationActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.resginStatus.setOnClickListener {
            val intent = Intent(this@ApplyResignationActivity, ResgRequestActivity::class.java)
            startActivity(intent)
            finish()

        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@ApplyResignationActivity, MainActivity::class.java))
        finish()

    }

}