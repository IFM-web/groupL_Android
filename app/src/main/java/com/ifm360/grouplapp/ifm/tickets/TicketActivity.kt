package com.ifm360.grouplapp.ifm.tickets

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.databinding.ActivityTicketBinding
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.home.MainActivity
import com.ifm360.grouplapp.ifm.IfmActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TicketActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTicketBinding
    private lateinit var retrofitInstance: ApiInterface
    private var ticketType = ""
    private var ticketCategory = ""
    private var companyCode = ""
    private var locationID = ""
    private var clientCode = ""
    private var asmtId = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
       // setContentView(R.layout.activity_ticket)
        binding = ActivityTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        retrofitInstance = RetrofitInstance.apiInstance
        clientCode = intent.getStringExtra("clientCode").toString()
        asmtId = intent.getStringExtra("asmtID").toString()
        locationID = intent.getStringExtra("locationId").toString()
        companyCode = intent.getStringExtra("companyCode").toString()

        binding.createTicket.setOnClickListener {
            showTicketDialog()

        }
        binding.viewAssignTicket.setOnClickListener {
            val intent = Intent(this@TicketActivity, AssignTickets::class.java)
            startActivity(intent)
            finish()
        }

        binding.navIcon.setOnClickListener {
            startActivity(Intent(this@TicketActivity, IfmActivity::class.java))
            finish()
        }


    }

    private fun showTicketDialog() {
        val dialogView = layoutInflater.inflate(R.layout.double_spinner_dialog, null)
        val spinnerTicketType = dialogView.findViewById<Spinner>(R.id.spinnerTicketType)
        val spinnerTicketCategory = dialogView.findViewById<Spinner>(R.id.spinnerTicketCategory)
        val progressBar = dialogView.findViewById<ProgressBar>(R.id.progressBarS)

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
            .setTitle("")
            .setPositiveButton("OK") { dialog, _ ->
                val intent = Intent(this@TicketActivity, TicketGenrationActivity::class.java)
                intent.putExtra("ticketType",ticketType)
                intent.putExtra("ticketCategory",ticketCategory)
                intent.putExtra("clientCode", clientCode)
                intent.putExtra("asmtID",asmtId)
                intent.putExtra("locationId",locationID)
                intent.putExtra("companyCode",companyCode)
                startActivity(intent)
                finish()
            }.create()
            .show()

        progressBar.visibility = View.VISIBLE

        fetchTicketTypes { ticketTypes ->
            progressBar.visibility = View.GONE
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ticketTypes.map { it.TicketType })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerTicketType.adapter = adapter

            spinnerTicketType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                    val selectedTicketType = ticketTypes[position].TicketType
                    ticketType = selectedTicketType
                    progressBar.visibility = View.VISIBLE

                    fetchTicketCategories(selectedTicketType) { ticketCategories ->
                        progressBar.visibility = View.GONE
                        val categoryAdapter = ArrayAdapter(this@TicketActivity, android.R.layout.simple_spinner_item, ticketCategories.map { it.TicketCategory })
                        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerTicketCategory.adapter = categoryAdapter

                        spinnerTicketCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                                ticketCategory = ticketCategories[position].TicketCategory
                            }

                            override fun onNothingSelected(parent: AdapterView<*>) {
                                // Handle the case where no category is selected
                            }
                        }
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {
                    // Handle the case where no ticket type is selected
                }
            }
        }


    }

    private fun fetchTicketTypes(callback: (List<TicketTypeResponse>) -> Unit) {
        retrofitInstance.getTicketType("sams")
            .enqueue(object : Callback<List<TicketTypeResponse>> {
                override fun onResponse(
                    call: Call<List<TicketTypeResponse>>,
                    response: Response<List<TicketTypeResponse>>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let {callback(it)
                        }
                    }
                }

                override fun onFailure(call: Call<List<TicketTypeResponse>>, t: Throwable) {

                    Toast.makeText(this@TicketActivity, "Network Error", Toast.LENGTH_SHORT).show()
                        Log.e("API Error", "Error fetching visit types", t)

                }
            })

    }

    private fun fetchTicketCategories(ticketType: String, callback: (List<TicketCategoryResponse>) -> Unit) {

        retrofitInstance.getTicketCategory("sams",ticketType)
            .enqueue(object : Callback<List<TicketCategoryResponse>> {
                override fun onResponse(
                    call: Call<List<TicketCategoryResponse>>,
                    response: Response<List<TicketCategoryResponse>>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let {callback(it)
                        }
                    }
                }

                override fun onFailure(call: Call<List<TicketCategoryResponse>>, t: Throwable) {

                    Toast.makeText(this@TicketActivity, "Network Error", Toast.LENGTH_SHORT).show()
                    Log.e("API Error", "Error fetching visit types", t)

                }
            })

    }
}

