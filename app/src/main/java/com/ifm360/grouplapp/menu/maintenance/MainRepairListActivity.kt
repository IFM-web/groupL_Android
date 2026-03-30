package com.ifm360.grouplapp.menu.maintenance

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.databinding.ActivityMainRepairListBinding
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.AtmLobbyNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.BMCabinNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.BranchLobbyNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.BranchOfficeNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.MaleFemWashNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.PantryAreaNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.PreferredLoungeNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.ServerElectRoomNM
import com.ifm360.grouplapp.menu.maintenance.rapairNMaint.StoreRoomDNM
import com.ifm360.grouplapp.menu.maintenance.softService.AtmLobby
import com.ifm360.grouplapp.menu.maintenance.softService.BMCabin
import com.ifm360.grouplapp.menu.maintenance.softService.BranchAndOffice
import com.ifm360.grouplapp.menu.maintenance.softService.BranchLobbyHall
import com.ifm360.grouplapp.menu.maintenance.softService.MaleFemaleWashrooms
import com.ifm360.grouplapp.menu.maintenance.softService.PantryArea
import com.ifm360.grouplapp.menu.maintenance.softService.PreferredLounge
import com.ifm360.grouplapp.menu.maintenance.softService.ServerElectricalRoom
import com.ifm360.grouplapp.menu.maintenance.softService.StoreRoomDGarea

class MainRepairListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainRepairListBinding
    private var type = ""
    private var clientCode = ""
    private var AssmtId = ""
    private var LocationId = ""
    private var CompanyCode = ""
    private var designation = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
      //  setContentView(R.layout.activity_main_repair_list)
        binding = ActivityMainRepairListBinding.inflate(layoutInflater)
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
        if(type=="Maintenance") {
            binding.pageTitle.text = "Repair & Maintenance Activities"
        }

        binding.navIcon.setOnClickListener {
            val intent = Intent(this@MainRepairListActivity, MaintenanceActivity::class.java)
            startActivity(intent)
            finish()

        }


        binding.branchOfficeEntrance.setOnClickListener {
            if(type=="Maintenance") {

                val intent = Intent(this@MainRepairListActivity, BranchOfficeNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, BranchAndOffice::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }


        }
        binding.atmLobby.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, AtmLobbyNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, AtmLobby::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.bmCabin.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, BMCabinNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, BMCabin::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.branchNLobby.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, BranchLobbyNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, BranchLobbyHall::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.maleFemaleWr.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, MaleFemWashNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, MaleFemaleWashrooms::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.pantryArea.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, PantryAreaNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, PantryArea::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.preferedLounge.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, PreferredLoungeNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, PreferredLounge::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.serverElecroom.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, ServerElectRoomNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, ServerElectricalRoom::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            }

        }
        binding.storeRoom.setOnClickListener {
            if(type=="Maintenance") {
                val intent = Intent(this@MainRepairListActivity, StoreRoomDNM::class.java)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",AssmtId)
                intent.putExtra("locationId",LocationId)
                intent.putExtra("companyCode",CompanyCode)
                intent.putExtra("designation",designation)
                startActivity(intent)
                finish()

            } else {
                val intent = Intent(this@MainRepairListActivity, StoreRoomDGarea::class.java)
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

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@MainRepairListActivity, MaintenanceActivity::class.java)
        intent.putExtra("clientCode", clientCode)
        intent.putExtra("asmtID",AssmtId)
        intent.putExtra("locationId",LocationId)
        intent.putExtra("companyCode",CompanyCode)
        intent.putExtra("designation",designation)
        startActivity(intent)
        finish()

    }


}