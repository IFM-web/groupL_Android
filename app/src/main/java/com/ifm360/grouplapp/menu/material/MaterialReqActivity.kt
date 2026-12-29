package com.ifm360.grouplapp.menu.material

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.graphics.Color
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityMaterialReqBinding
import com.ifm360.grouplapp.databinding.ActivityTicketBinding
import com.ifm360.grouplapp.ifm.tickets.TicketTypeResponse
import com.ifm360.grouplapp.menu.material.response.MaterialListResponse
import com.ifm360.grouplapp.menu.material.response.MaterialNameResponse
import com.ifm360.grouplapp.menu.material.response.MaterialPriceResponse
import com.ifm360.grouplapp.menu.material.response.MaterialUnitResponse
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MaterialReqActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMaterialReqBinding
    private lateinit var retrofitInstance: ApiInterface
    private val quantityList = (1..20).map { it.toString() }
    private lateinit var cartAdapter: CartAdapter

    private var materialName = ""

    private var unitName = ""
    private var price = ""
    private var totalCartValue = 0.0
    var selctedClientCode = ""
    var selectedAssmtId= ""
    var selectedCompanyCode = ""
    var selectedLocationId = ""
    var designation = ""
    var totalBudget = 0.0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMaterialReqBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        retrofitInstance = RetrofitInstance.apiInstance


        selctedClientCode = intent.getStringExtra("clientCode").toString()
        selectedAssmtId = intent.getStringExtra("asmtID").toString()
      //  selectedLocationId = intent.getStringExtra("locationId").toString()
        selectedCompanyCode = intent.getStringExtra("companyCode").toString()

        println("clientCodeM $selctedClientCode, asmtID $selectedAssmtId, companyCode $selectedCompanyCode")
        getBudgetValue()

        // Quantity spinner
  /*      val qtyAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, quantityList)
        qtyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.quantity.adapter = qtyAdapter

        binding.quantity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                quantity = quantityList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }*/



        binding.backIv.setOnClickListener {
            val intent = Intent(this@MaterialReqActivity, MaterialHome::class.java)
            startActivity(intent)
            finish()

        }

     ////   fetchMaterialName()
     ////   fetchMaterialUnit()

        fetchMaterialList()

        // RecyclerView
        val cartList = mutableListOf<CartItem>()
        cartAdapter = CartAdapter(this, cartList) { position ->
            if (position >= 0 && position < cartList.size) {
                cartList.removeAt(position)
                cartAdapter.notifyItemRemoved(position)
                cartAdapter.notifyItemRangeChanged(position, cartList.size) // update serial numbers
                calculateTotal(cartList)
            }
        }


        binding.cartRcv.layoutManager = LinearLayoutManager(this@MaterialReqActivity)
        binding.cartRcv.adapter = cartAdapter

        // Add to Cart button
        binding.addToCart.setOnClickListener {
            if (materialName.isEmpty() || unitName.isEmpty() || binding.quantity.text.toString().isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Please select material, unit, quantity", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newItem = CartItem(
                userId = UserObject.userId,
                materialName = materialName,
                materialUnit = unitName,
                materialQuantity = binding.quantity.text.toString(),
                branch = selectedAssmtId,
                zone = selectedCompanyCode,
                clientCode = selctedClientCode,
                locationAutoID = UserObject.locationAutoId,
                materialPrice = price,
                totalCartValue = (price.toDouble() * binding.quantity.text.toString().toDouble()).toString()
            )
            cartList.add(newItem)
            cartAdapter.notifyItemInserted(cartList.size - 1)
            calculateTotal(cartList)

           // Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show()
        }
        binding.submitBtn.setOnClickListener {
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (totalBudget<totalCartValue){
                Toast.makeText(this, "Your Cart Value is greater than assigned budget!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener

            }

            val jsonArray = JSONArray()

            for (item in cartList) {
                val jsonObject = JSONObject().apply {
                    put("UserId", item.userId)
                    put("MaterialName", item.materialName)
                    put("MaterialUnit", item.materialUnit)
                    put("MaterialQuantity", item.materialQuantity)
                    put("Branch", item.branch)
                    put("Zone", item.zone)
                    put("ClientCode", item.clientCode)
                    put("LocationAutoID", item.locationAutoID)
                    put("MaterialPrice", item.totalCartValue)
                    put("TotalCartValue", totalCartValue)
                }
                jsonArray.put(jsonObject)
            }

            // ✅ At this point you have your array
            Log.d("MaterialReqActivity", "Generated JSON: $jsonArray")
            insertMaterial(jsonArray.toString())

            // If you need to pass it to API
            // retrofitInstance.submitCart(jsonArray.toString())
            // Or send inside a request body
        }

    }

    private fun fetchMaterialList() {

        retrofitInstance.getMaterialList("sams", selctedClientCode)
            .enqueue(object : Callback<List<MaterialListResponse>> {

                override fun onResponse(
                    call: Call<List<MaterialListResponse>>,
                    response: Response<List<MaterialListResponse>>
                ) {

                    if (response.isSuccessful && response.body() != null) {

                        val materialList = response.body()!!

                        // Do NOT set AutoCompleteTextView adapter here

                        // Initially just show selected material
                        binding.materialName.isFocusable = false
                        binding.materialName.isClickable = true

                        // Open popup only when user taps material field
                        binding.materialName.setOnClickListener {

                            if (materialList.isNotEmpty()) {
                                showMaterialPopup(materialList)
                            } else {
                                Toast.makeText(
                                    this@MaterialReqActivity,
                                    "No materials available",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                    } else {

                        Toast.makeText(
                            this@MaterialReqActivity,
                            "Failed to load materials",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<MaterialListResponse>>,
                    t: Throwable
                ) {

                    Toast.makeText(
                        this@MaterialReqActivity,
                        "Failed to load materials",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
    private fun showMaterialPopup(
        materialList: List<MaterialListResponse>
    ) {

        val dialog = Dialog(this)

        val dialogView = layoutInflater.inflate(
            R.layout.material_name_search,
            null
        )

        dialog.setContentView(dialogView)



        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        val searchMaterial =
            dialogView.findViewById<EditText>(
                R.id.searchMaterial
            )

        val materialRecycler =
            dialogView.findViewById<RecyclerView>(
                R.id.materialRecycler
            )

        materialRecycler.layoutManager =
            LinearLayoutManager(this)

        val adapter = MaterialNameAdapter(
            materialList
        ) { selectedMaterial ->

            // Selected material
            binding.materialName.setText(
                selectedMaterial.MaterialName
            )

            materialName =
                selectedMaterial.MaterialName

            price =
                selectedMaterial.Price

            unitName =
                selectedMaterial.MaterialUnit

            // Price
            binding.unitPrice.text =
                selectedMaterial.Price

            // Clear quantity
            binding.quantity.setText("")

            // Unit
            val unitAdapter = ArrayAdapter(
                this@MaterialReqActivity,
                android.R.layout.simple_spinner_item,
                listOf(selectedMaterial.MaterialUnit)
            )

            unitAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            binding.unitName.adapter = unitAdapter

            // Close dialog
            dialog.dismiss()
        }

        materialRecycler.adapter = adapter


        // Search
        searchMaterial.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val searchText =
                        s?.toString()
                            ?.trim()
                            ?.lowercase()
                            ?: ""

                    val filteredList =
                        materialList.filter {
                            it.MaterialName
                                .lowercase()
                                .contains(searchText)
                        }

                    adapter.updateList(filteredList)
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )


        // Show dialog
        dialog.show()

        // Set dialog width AFTER show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )


        // Keyboard opens only here
        searchMaterial.requestFocus()

        searchMaterial.post {

            val imm =
                getSystemService(
                    Context.INPUT_METHOD_SERVICE
                ) as InputMethodManager

            imm.showSoftInput(
                searchMaterial,
                InputMethodManager.SHOW_IMPLICIT
            )
        }
    }

/*

    private fun fetchMaterialList() {
        retrofitInstance.getMaterialList("sams", selctedClientCode)
            .enqueue(object : Callback<List<MaterialListResponse>> {

                override fun onResponse(
                    call: Call<List<MaterialListResponse>>,
                    response: Response<List<MaterialListResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        val materialList = response.body()!!

                        val names = materialList.map { it.MaterialName }

                        val adapter = ArrayAdapter(
                            this@MaterialReqActivity,
                            android.R.layout.simple_spinner_item,
                            names
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.materialName.adapter = adapter

                        binding.materialName.onItemSelectedListener =
                            object : AdapterView.OnItemSelectedListener {

                                override fun onItemSelected(
                                    parent: AdapterView<*>,
                                    view: View?,
                                    position: Int,
                                    id: Long
                                ) {

                                    val material = materialList[position]

                                    materialName = material.MaterialName
                                    price = material.Price
                                    unitName = material.MaterialUnit

                                    binding.unitPrice.text = material.Price
                                    binding.quantity.setText("")

                                    // Optional: If unit is also a Spinner
                                    val unitAdapter = ArrayAdapter(
                                        this@MaterialReqActivity,
                                        android.R.layout.simple_spinner_item,
                                        listOf(material.MaterialUnit)
                                    )
                                    unitAdapter.setDropDownViewResource(
                                        android.R.layout.simple_spinner_dropdown_item
                                    )
                                    binding.unitName.adapter = unitAdapter

                                    // Or if unitName is a TextView
                                    // binding.unitName.text = material.MaterialUnit
                                }

                                override fun onNothingSelected(parent: AdapterView<*>) {}
                            }
                    }
                }

                override fun onFailure(call: Call<List<MaterialListResponse>>, t: Throwable) {
                    Toast.makeText(
                        this@MaterialReqActivity,
                        "Failed to load materials",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
*/

    private fun fetchMaterialName() {
        retrofitInstance.getMaterialName("sams")
            .enqueue(object : Callback<List<MaterialNameResponse>> {
                override fun onResponse(
                    call: Call<List<MaterialNameResponse>>,
                    response: Response<List<MaterialNameResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val materialList = response.body()!!
                        val names = materialList.map { it.MaterialName }

                        val adapter = ArrayAdapter(
                            this@MaterialReqActivity,
                            android.R.layout.simple_spinner_item,
                            names
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        ///binding.materialName.adapter = adapter

                    ///    binding.materialName.onItemSelectedListener =
                            object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(
                                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                                ) {
                                    val selectedMaterial = materialList[position]
                                    materialName = selectedMaterial.MaterialName
                                   /// fetchMaterialPrice(selectedMaterial.SNo)
                                }

                                override fun onNothingSelected(parent: AdapterView<*>) {

                                }
                            }
                    }
                }

                override fun onFailure(call: Call<List<MaterialNameResponse>>, t: Throwable) {
                    Toast.makeText(this@MaterialReqActivity, "Failed to load materials", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun fetchMaterialPrice(materialId: String) {
        retrofitInstance.getMaterialPrice("sams", materialId)
            .enqueue(object : Callback<List<MaterialPriceResponse>> {
                override fun onResponse(
                    call: Call<List<MaterialPriceResponse>>,
                    response: Response<List<MaterialPriceResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val priceList = response.body()!!
                        if (priceList.isNotEmpty()) {
                            price = priceList[0].Price
                            binding.unitPrice.text = price

                        }
                    }
                }

                override fun onFailure(call: Call<List<MaterialPriceResponse>>, t: Throwable) {
                    Toast.makeText(this@MaterialReqActivity, "Failed to load price", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun fetchMaterialUnit() {
        retrofitInstance.getMaterialUnit("sams")
            .enqueue(object : Callback<List<MaterialUnitResponse>> {
                override fun onResponse(
                    call: Call<List<MaterialUnitResponse>>,
                    response: Response<List<MaterialUnitResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val unitList = response.body()!!
                        val units = unitList.map { it.MaterialUnit }

                        val adapter = ArrayAdapter(
                            this@MaterialReqActivity,
                            android.R.layout.simple_spinner_item,
                            units
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.unitName.adapter = adapter

                        binding.unitName.onItemSelectedListener =
                            object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(
                                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                                ) {
                                    unitName = units[position]
                                }

                                override fun onNothingSelected(parent: AdapterView<*>) {}
                            }
                    }
                }

                override fun onFailure(call: Call<List<MaterialUnitResponse>>, t: Throwable) {
                    Toast.makeText(this@MaterialReqActivity, "Failed to load units", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun calculateTotal(cartList: List<CartItem>) {
        val grandTotal = cartList.sumOf { it.materialPrice.toDouble() * it.materialQuantity.toDouble() }
        binding.tvCartValue.text = grandTotal.toString()
        totalCartValue = grandTotal
    }

    private fun getBudgetValue() {
        retrofitInstance.getMaterialBudget(
            "sams",
            selctedClientCode,
            selectedAssmtId,
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val obj = jsonArray[0].asJsonObject

                            // Try to get Amount
                            val amount = if (obj.has("Amount")) obj["Amount"].asString else null

                            if (amount != null) {
                                // ✅ Amount found
                                binding.tvGivenCartValue.text = amount
                                totalBudget = amount.toDouble()
                            } else {
                                // No amount, show message dialog
                                val message = obj["Message"]?.asString ?: "Unknown error"
                                showMessageDialog(message)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(
                            this@MaterialReqActivity,
                            "Some error occurred. Budget value not retrieved."
                        )
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    CustomToast.showToast(
                        this@MaterialReqActivity,
                        "Some error occurred. Budget value not retrieved."
                    )
                }
            })
    }

    // 🔹 Dialog function
    private fun showMessageDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Budget Info")
            .setMessage(message).setCancelable(false)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                val intent = Intent(this@MaterialReqActivity, MaterialHome::class.java)
                startActivity(intent)
                finish()
            }
            .show()
    }


    private fun insertMaterial(jsonArray: String) {
        binding.progressBarLr.visibility = View.VISIBLE
        retrofitInstance.insertMaterialRequisition(
            "sams",
            jsonArray
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            binding.progressBarLr.visibility = View.GONE
                            val message = jsonArray[0].asJsonObject["Message"]?.asString
                            dialog(message!!)
                           // CustomToast.showToast(this@MaterialReqActivity, message.toString())


                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        binding.progressBarLr.visibility = View.GONE
                        CustomToast.showToast(this@MaterialReqActivity, "Some error occured please submit again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@MaterialReqActivity, "Some error occured please submit again")
                }
            })
    }

    private fun dialog(apiMessage:String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.leave_approve_dialog)

        val doneBtn: Button = dialog.findViewById(R.id.done_btn)
        // val crossDialog: ImageView = dialog.findViewById(R.id.cross_leaveDialog)
        val reasonText: TextView = dialog.findViewById(R.id.reasonForLeave_txt)
        // val dateTextView: TextView = dialog.findViewById(R.id.dateText)
        val message: TextView = dialog.findViewById(R.id.no_of_daysLeave)
        val otherTv: TextView = dialog.findViewById(R.id.reasonTv)

        otherTv.visibility = View.GONE

        // dateTextView.text = dateTxt
        reasonText.visibility = View.GONE
        message.text = apiMessage


        doneBtn.setOnClickListener {
            onBackPressed()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@MaterialReqActivity, MaterialHome::class.java)
        startActivity(intent)
        finish()
    }
}
