package com.ifm360.grouplapp.menu.maintenance

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityMainRepairListBinding
import com.ifm360.grouplapp.databinding.ActivityValueAddedServicesListBinding
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.BranchOfficeNM
import com.ifm360.grouplapp.menu.maintenance.valueAddedServices.EarthingTesting
import com.ifm360.grouplapp.menu.maintenance.valueAddedServices.ElectricalHealth
import com.ifm360.grouplapp.menu.maintenance.valueAddedServices.LuxLevel
import com.ifm360.grouplapp.menu.maintenance.valueAddedServices.Thermography

class ValueAddedServicesList : AppCompatActivity() {
    private lateinit var binding: ActivityValueAddedServicesListBinding
    private var type = ""
    private var clientCode = ""
    private var AssmtId = ""
    private var LocationId = ""
    private var CompanyCode = ""
    private var designation = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_value_added_services_list)
        binding = ActivityValueAddedServicesListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        type = intent.getStringExtra("type").toString()
        clientCode = intent.getStringExtra("clientCode").toString()
        AssmtId = intent.getStringExtra("asmtID").toString()
        LocationId = intent.getStringExtra("locationId").toString()
        CompanyCode = intent.getStringExtra("companyCode").toString()
        designation = intent.getStringExtra("designation").toString()

        binding.navIcon.setOnClickListener {
            val intent = Intent(this@ValueAddedServicesList, MaintenanceActivity::class.java)
            startActivity(intent)
            finish()

        }
        binding.thermo.setOnClickListener {
            val intent = Intent(this@ValueAddedServicesList, Thermography::class.java)
            intent.putExtra("clientCode", clientCode)
            intent.putExtra("asmtID",AssmtId)
            intent.putExtra("locationId",LocationId)
            intent.putExtra("companyCode",CompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()
        }
        binding.earthing.setOnClickListener {
            val intent = Intent(this@ValueAddedServicesList, EarthingTesting::class.java)
            intent.putExtra("clientCode", clientCode)
            intent.putExtra("asmtID",AssmtId)
            intent.putExtra("locationId",LocationId)
            intent.putExtra("companyCode",CompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()
        }
        binding.electricHealth.setOnClickListener {
            val intent = Intent(this@ValueAddedServicesList,ElectricalHealth::class.java)
            intent.putExtra("clientCode", clientCode)
            intent.putExtra("asmtID",AssmtId)
            intent.putExtra("locationId",LocationId)
            intent.putExtra("companyCode",CompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()
        }
        binding.luxLevel.setOnClickListener {
            val intent = Intent(this@ValueAddedServicesList,LuxLevel::class.java)
            intent.putExtra("clientCode", clientCode)
            intent.putExtra("asmtID",AssmtId)
            intent.putExtra("locationId",LocationId)
            intent.putExtra("companyCode",CompanyCode)
            intent.putExtra("designation",designation)
            startActivity(intent)
            finish()
        }

    }
}