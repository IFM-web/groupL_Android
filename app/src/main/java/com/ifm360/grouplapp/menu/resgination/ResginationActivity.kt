package com.ifm360.grouplapp.menu.resgination

import android.Manifest
import android.app.Dialog
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityResginationBinding
import com.itextpdf.text.Chunk
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Font
import com.itextpdf.text.Image
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfWriter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.core.view.isGone

class ResginationActivity : AppCompatActivity() {
    lateinit var binding: ActivityResginationBinding
    private lateinit var retrofitInstance: ApiInterface
 //   private lateinit var resignSignature: SignaturePad

    private var reasonList = mutableListOf<String>()
    private var selectedReason: String? = null

    private var employeeId = ""
    private var employeeName = ""
    private var resignationDate = ""
    private var companyName = ""
    private var proposeDate = ""
    private var designation = ""
    private var clientName = ""
    private var currentDate = ""


    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityResginationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        retrofitInstance = RetrofitInstance.apiInstance
       // resignSignature = binding.signaturePad

     //   setupUI()
     //   getResignationReason()
        getResignationLetterDetails()
        binding.backIv.setOnClickListener {
            onBackPressed()
        }
        binding.btnDownload.setOnClickListener {
            if(binding.cbAcknowledge.isGone){
                generateResignationLetterPDF()

            } else {
                if (binding.cbAcknowledge.isChecked) {
                    applyForResignation()

                } else {
                    CustomToast.showToast(
                        this@ResginationActivity,
                        "Please acknowledge the receipt of the letter"
                    )
                }
            }

        }

    }



    // new code 9 dec 2025
    private fun getResignationLetterDetails() {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.getAppliedResignationDetails("sams", UserObject.userId, UserObject.locationAutoId)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarAr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val obj = jsonArray[0].asJsonObject
                            val message = obj["Message"]?.asString ?: ""
                            if (message == "Invalid Data !!"){
                                binding.cbAcknowledge.visibility = View.VISIBLE
                                proposalLetter()
                            } else {
                                binding.btnDownload.setText("Download")
                                binding.cbAcknowledge.visibility = View.GONE
                                employeeId = obj["EmpID"]?.asString ?: ""
                                employeeName = obj["EmpName"]?.asString ?: ""
                                resignationDate = obj["ResignationApplyDate"]?.asString ?: ""
                                companyName = obj["CompanyName"]?.asString ?: ""
                                proposeDate = obj["ProposedLastworkingDay"]?.asString ?: ""
                                designation = obj["EmpDesignation"]?.asString ?: ""
                                clientName = obj["ClientName"]?.asString ?: ""

                                currentDate = resignationDate


                                val letterContent = """
                                Date: $currentDate

                                To
                                $employeeName
                                Employee Code: $employeeId

                                Subject: Acceptance of Resignation

                                Dear $employeeName,

                                This is to acknowledge receipt of your resignation letter dated $resignationDate, submitted from your position as $designation deployed at $clientName through ${trimHelpfulPeople(companyName)}.

                                Your resignation is accepted, subject to the following conditions:

                                1. Notice Period Compliance:
                                Your last working day shall be $proposeDate, subject to completing the full notice period. Any shortfall will be recovered as notice pay.

                                2. Mandatory Handover:
                                You are required to complete full handover of responsibilities, documents and company/client property. Non-compliance will lead to deduction from Full & Final Settlement as per policy.

                                3. Clearance Requirements:
                                Full & Final Settlement will be processed only after receiving:
                                  • Client site clearance  
                                  • Asset & ID verification  
                                  • Attendance & timesheet confirmation  
                                  • No-dues approval from HR/Operations/Finance  

                                4. Statutory Deductions:
                                All statutory deductions will be applied as per law. Any recoverable amount will be adjusted against your dues.

                                5. Release of Company:
                                Post your relieving date, the company and its client will stand absolved from any further claims except statutory dues legally payable.

                                You are advised to adhere to all company policies during the notice period.

                                Regards,
                                """.trimIndent()

                                binding.tvLetter.text = letterContent
                                binding.tvhead.text = trimHelpfulPeople(companyName)

                            }
                        } else {
                            CustomToast.showToast(this@ResginationActivity, "No data found")
                            onBackPressed()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResginationActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@ResginationActivity, "Network error, please try again")
                }
            })
    }
    private fun proposalLetter() {
        employeeId = UserObject.userId
        employeeName = UserObject.userNames
        resignationDate = ""
        companyName = UserObject.companyName
        proposeDate = ""
        designation = UserObject.designation
        clientName = UserObject.clientName

        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        resignationDate = dateFormat.format(today.time)

        val nextMonth = Calendar.getInstance()
        nextMonth.add(Calendar.MONTH, 1)   // add 1 month
        proposeDate = dateFormat.format(nextMonth.time)

        val letterContent = """
        Date: $resignationDate

        To
        $employeeName
        Employee Code: $employeeId

        Subject: Acceptance of Resignation

        Dear $employeeName,

        This is to acknowledge receipt of your resignation letter dated $resignationDate, submitted from your position as $designation deployed at $clientName through ${trimHelpfulPeople(companyName)}.

        Your resignation is accepted, subject to the following conditions:

        1. Notice Period Compliance:
        Your last working day shall be $proposeDate, subject to completing the full notice period. Any shortfall will be recovered as notice pay.

        2. Mandatory Handover:
        You are required to complete full handover of responsibilities, documents and company/client property. Non-compliance will lead to deduction from Full & Final Settlement as per policy.

        3. Clearance Requirements:
        Full & Final Settlement will be processed only after receiving:
        • Client site clearance  
        • Asset & ID verification  
        • Attendance & timesheet confirmation  
        • No-dues approval from HR/Operations/Finance  

        4. Statutory Deductions:
        All statutory deductions will be applied as per law. Any recoverable amount will be adjusted against your dues.

        5. Release of Company:
        Post your relieving date, the company and its client will stand absolved from any further claims except statutory dues legally payable.

        You are advised to adhere to all company policies during the notice period.

        Regards,
        $companyName
        """.trimIndent()

        binding.tvLetter.text = letterContent
        binding.tvhead.text = trimHelpfulPeople(companyName)
    }


    private fun applyForResignation() {
        println("params ${proposeDate} ${resignationDate}")
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.applyForResignation(
            "sams",
            UserObject.locationAutoId,
            UserObject.userNames,
            UserObject.userId,
            UserObject.designation,
            resignationDate,
            proposeDate,
            UserObject.clientName,
            UserObject.companyName
        )
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarAr.visibility = View.GONE
                    try {
                        val jsonArray = response.body()?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val message = jsonArray[0].asJsonObject["Message"]?.asString
                            ///  CustomToast.showToast(this@ResginationActivity, message ?: "Submitted successfully")
                            applyShowDialog(message.toString())
                        } else {
                            CustomToast.showToast(this@ResginationActivity, "Something went wrong, try again")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResginationActivity, "Something went wrong, try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(this@ResginationActivity, "Failed to submit resignation")
                }
            })
    }
    private fun applyShowDialog(apiMessage:String) {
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
            //onBackPressed()
            getResignationLetterDetails()
            dialog.dismiss()
        }
        /* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*/

        dialog.show()
        dialog.setCancelable(false)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun generateResignationLetterPDF() {



        try {
            val fileName = "Resignation_Acceptance_Letter_$employeeId.pdf"

            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw Exception("Cannot create file")

            val outputStream = contentResolver.openOutputStream(uri)
                ?: throw Exception("Cannot open output stream")


            val document = Document()
            PdfWriter.getInstance(document, outputStream)

            // *** IMPORTANT: REDUCE MARGINS TO FIT ONE PAGE ***
            document.setMargins(25f, 25f, 25f, 25f)

            document.open()



            // -------------------------------------------------------------------
            // Fonts
            val titleFont = Font(Font.FontFamily.TIMES_ROMAN, 15f, Font.BOLD)
            val boldFont = Font(Font.FontFamily.TIMES_ROMAN, 12f, Font.BOLD)
            val normalFont = Font(Font.FontFamily.TIMES_ROMAN, 12f, Font.NORMAL)

            try {
                val bmp = BitmapFactory.decodeResource(resources, R.drawable.ifm360)
                val stream = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
                val imageBytes = stream.toByteArray()

                val logo = com.itextpdf.text.Image.getInstance(imageBytes)
                logo.scaleAbsolute(60f, 50f)      // smaller so it doesn't push content
                logo.alignment = Image.ALIGN_LEFT

                document.add(logo)
                document.add(Paragraph("", normalFont)) // small spacing
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // -------------------------------------------------------------------
            // Title
            val title = Paragraph("Resignation Acceptance Letter", titleFont)
            title.alignment = Element.ALIGN_CENTER
            document.add(title)
            document.add(Paragraph("", normalFont))   // minimal spacing

            // -------------------------------------------------------------------
            // Date
            document.add(Paragraph("\n", normalFont)) // small spacing
            document.add(Paragraph("Date: $currentDate\n\n", normalFont))

            // -------------------------------------------------------------------
            // To Section
            val toPara = Paragraph()
            toPara.add(Chunk("To\n", normalFont))
            toPara.add(Chunk("$employeeName\n", boldFont))
            toPara.add(Chunk("Employee Code: ", normalFont))
            toPara.add(Chunk("$employeeId\n\n", boldFont))
            document.add(toPara)

            // -------------------------------------------------------------------
            // Subject
            val subject = Paragraph("Subject: ", normalFont)
            subject.add(Chunk("Acceptance of Resignation\n\n", boldFont))
            document.add(subject)

            // -------------------------------------------------------------------
            // Greeting
            val paragraph = Paragraph()
            paragraph.add(Chunk("Dear ", normalFont))
            paragraph.add(Chunk("$employeeName,\n", boldFont))

            document.add(paragraph)

            // -------------------------------------------------------------------
            // Main Body (Cleaned + Optimized Spacing)
            val body = Paragraph()
            body.alignment = Element.ALIGN_JUSTIFIED

            body.add(Chunk("This is to acknowledge receipt of your resignation letter dated ", normalFont))
            body.add(Chunk(resignationDate, boldFont))
            body.add(Chunk(", submitted from your position as ", normalFont))
            body.add(Chunk(designation, boldFont))
            body.add(Chunk(" deployed at ", normalFont))
            body.add(Chunk(clientName, boldFont))
            body.add(Chunk(" through ", normalFont))
            body.add(Chunk("${trimHelpfulPeople(companyName)}\n\n",boldFont))

            body.add(Chunk("Your resignation is accepted, subject to the following conditions:\n", boldFont))

            // 1
            body.add(Chunk("1. Notice Period Compliance:\n", boldFont))
            val para = Paragraph().apply {
                add(Chunk("Your last working day shall be ", normalFont))
                add(Chunk(proposeDate, boldFont))   // BOLD DATE
                add(Chunk(", subject to completing the full notice period. Any shortfall will be recovered as notice pay.\n\n", normalFont))
            }

            body.add(para)

            // 2
            body.add(Chunk("2. Mandatory Handover:\n", boldFont))
            body.add(Chunk("You must complete handover of responsibilities, documents and company/client property. Non-compliance will lead to deductions from Full & Final Settlement.\n\n", normalFont))

            // 3
            body.add(Chunk("3. Clearance Requirements:\n", boldFont))
            body.add(Chunk("Full & Final Settlement will be processed only after:\n", normalFont))
            body.add(Chunk("• Client site clearance\n", normalFont))
            body.add(Chunk("• Asset & ID verification\n", normalFont))
            body.add(Chunk("• Attendance & timesheet confirmation\n", normalFont))
            body.add(Chunk("• No-dues approvals\n\n", normalFont))

            // 4
            body.add(Chunk("4. Statutory Deductions:\n", boldFont))
            body.add(Chunk("All statutory deductions will be applied as per law. Any recoverable amount will be adjusted from dues.\n\n", normalFont))

            // 5
            body.add(Chunk("5. Release of Company:\n", boldFont))
            body.add(Chunk("After relieving, the company and its client stand absolved of all claims except statutory dues.\n\n", normalFont))

            body.add(Chunk("You are advised to follow all company policies during the notice period.\n\n", normalFont))



            document.add(body)

            // -------------------------------------------------------------------
// Closing Section
            val closing = Paragraph()
            closing.add(Chunk("Regards,\n", normalFont))
            closing.add(Chunk("" + "\n", boldFont))  // Manager name
            document.add(closing)

// -------------------------------------------------------------------
// Signature BELOW manager name
            try {
                val sigBitmap = BitmapFactory.decodeResource(resources, R.drawable.signature_image)
                val sigStream = ByteArrayOutputStream()
                sigBitmap.compress(Bitmap.CompressFormat.PNG, 100, sigStream)
                val sigBytes = sigStream.toByteArray()
                val sigImage = com.itextpdf.text.Image.getInstance(sigBytes)

                sigImage.scaleAbsolute(80f, 30f) // adjust size
                sigImage.alignment = Image.ALIGN_LEFT

                document.add(sigImage)  // signature added here
            } catch (_: Exception) {}

// -------------------------------------------------------------------
// Company Name BELOW signature
            val companyPara = Paragraph()
            companyPara.add(Chunk("\n${trimHelpfulPeople(companyName)}\n", boldFont))
            document.add(companyPara)



            document.close()

            CustomToast.showToast(this, "PDF saved in Downloads as $fileName")

        } catch (e: Exception) {
            e.printStackTrace()
            CustomToast.showToast(this, "Error creating PDF: ${e.message}")
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@ResginationActivity, ApplyResignationActivity::class.java))
            finish()
    }

    fun trimHelpfulPeople(input: String): String {
        return input.replace(Regex("\\s*-\\s*Helpful People", RegexOption.IGNORE_CASE), "")
            .trim()
    }

}

/* private fun setupUI() {
        // Set today's date
        val currentDate = Calendar.getInstance().time
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
      ///  binding.startDateTv.text = sdf.format(currentDate)

        // Date Picker (with min date = 1 month from today)
        binding.startDateLl.setOnClickListener {
            showDatePickerDialog()
        }

        // Clear signature
        binding.clearSignature.setOnClickListener {
            resignSignature.clear()
        }

        // Submit button validation
        binding.btnContinue.setOnClickListener {
            validateAndSubmit()
        }
        binding.navIcon.setOnClickListener {
            onBackPressed()

        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                val formattedDate = String.format(
                    "%02d %s %04d",
                    selectedDay,
                    getMonthAbbreviation(selectedMonth),
                    selectedYear
                )
                binding.startDateTv.text = formattedDate
            },
            year, month, day
        )

        // Set min date = one month after today
        val minDate = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
        }
        datePickerDialog.datePicker.minDate = minDate.timeInMillis

        datePickerDialog.show()
    }

    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }

    private fun getResignationReason() {
        binding.progressBarAr.visibility = View.VISIBLE
        retrofitInstance.getResignationReason("sams")
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarAr.visibility = View.GONE
                    try {
                        val jsonArray = response.body()?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            reasonList.clear()
                            for (item in jsonArray) {
                                val reason = item.asJsonObject["Reason"]?.asString ?: continue
                                reasonList.add(reason)
                            }

                            setupReasonSpinner()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(
                            this@ResginationActivity,
                            "Some error occurred while loading reasons"
                        )
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarAr.visibility = View.GONE
                    CustomToast.showToast(
                        this@ResginationActivity,
                        "Failed to fetch reasons"
                    )
                }
            })
    }

    private fun setupReasonSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            reasonList
        )
        binding.spinnerSelectReason.adapter = adapter

        binding.spinnerSelectReason.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedReason = reasonList[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedReason = null
                }
            }
    }

    private fun validateAndSubmit() {
        val selectedDate = binding.startDateTv.text.toString()
        val signatureBitmap = resignSignature.signatureBitmap

        when {
            selectedReason.isNullOrEmpty() -> {
                CustomToast.showToast(this, "Please select a resignation reason")
            }

            selectedDate.equals("Select Date", true) -> {
                CustomToast.showToast(this, "Please select a valid date")
            }

            resignSignature.isEmpty -> {
                CustomToast.showToast(this, "Please enter your signature")
            }

            else -> {
                val encodedSignature = encodeToBase64(signatureBitmap)
                applyResignation(selectedReason!!, selectedDate, encodedSignature)
            }
        }
    }

    private fun encodeToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }*/
/*private fun applyResignation(reason: String, date: String, signature: String) {
       binding.progressBarAr.visibility = View.VISIBLE
       retrofitInstance.applyResignation(
           "sams",
           UserObject.locationAutoId,
           UserObject.userId,
           signature,
           reason, date,
       )
           .enqueue(object : Callback<JsonElement?> {
               override fun onResponse(
                   call: Call<JsonElement?>,
                   response: Response<JsonElement?>
               ) {
                   binding.progressBarAr.visibility = View.GONE
                   try {
                       val jsonArray = response.body()?.asJsonArray
                       if (jsonArray != null && jsonArray.size() > 0) {
                           val message = jsonArray[0].asJsonObject["Message"]?.asString
                         ///  CustomToast.showToast(this@ResginationActivity, message ?: "Submitted successfully")
                           dialog(message.toString())
                       }
                   } catch (e: Exception) {
                       e.printStackTrace()
                       CustomToast.showToast(this@ResginationActivity, "Something went wrong, try again")
                   }
               }

               override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                   binding.progressBarAr.visibility = View.GONE
                   CustomToast.showToast(this@ResginationActivity, "Failed to submit resignation")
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
       *//* crossDialog.setOnClickListener {
             dialog.dismiss()
         }*//*

        dialog.show()
        dialog.setCancelable(false)
    }*/
