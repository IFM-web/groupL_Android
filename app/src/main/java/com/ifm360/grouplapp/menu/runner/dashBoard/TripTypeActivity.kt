package com.ifm360.grouplapp.runner.dashBoard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ifm360.grouplapp.databinding.ActivityTripTypeBinding
import com.ifm360.grouplapp.menu.runner.dashBoard.RunnerDashboard
import com.ifm360.grouplapp.runner.pubTypeTrip.PublicTripActivity
import com.ifm360.grouplapp.runner.vehicleTypeTrip.SelfVehicleActivity

class TripTypeActivity : AppCompatActivity() {
    var binding:ActivityTripTypeBinding?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_trip_type)
        binding = ActivityTripTypeBinding.inflate(layoutInflater)
        var view = binding!!.root
        setContentView(view)

        initlization()

    }
    private fun initlization() {

        binding!!.llSelf.setOnClickListener {

            var intent = Intent(this, SelfVehicleActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding!!.llPublic.setOnClickListener {

            var intent = Intent(this, PublicTripActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding!!.newRBack.setOnClickListener {
            var intent = Intent(this, RunnerDashboard::class.java)
            startActivity(intent)
            finish()

        }
    }
    override fun onBackPressed() {
        super.onBackPressed()
        /*var intent = Intent(this@TripTypeActivity, RunnerDashboard::class.java)
        startActivity(intent)
        finish()*/

    }
}