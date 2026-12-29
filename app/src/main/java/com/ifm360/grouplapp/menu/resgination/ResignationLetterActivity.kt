package com.ifm360.grouplapp.menu.resgination

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonElement
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.apiinterface.ApiInterface
import com.ifm360.grouplapp.apiinterface.RetrofitInstance
import com.ifm360.grouplapp.common.CustomToast
import com.ifm360.grouplapp.common.UserObject
import com.ifm360.grouplapp.databinding.ActivityResignationLetterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Date
import java.util.Locale
import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.itextpdf.text.Chunk
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Font
import com.itextpdf.text.Image
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class ResignationLetterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResignationLetterBinding
    private lateinit var retrofitInstance: ApiInterface
    private var employeeId = ""
    private var employeeName = ""
    private var resignationDate = ""
    private var managerName = ""
    private var proposeDate = ""
    private var designation = ""
    private var departmentName = ""
    private var currentDate = ""
    private var autoId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResignationLetterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        retrofitInstance = RetrofitInstance.apiInstance
        autoId = intent.getStringExtra("autoId").toString()

        // Back button
        binding.backIv.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.btnDownload.setOnClickListener {
            getResignationApproval()

        }
        binding.cbAcknowledge.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                insertResignationApproval()
            }
        }

        // Fetch and show the resignation letter
        getResignationLetterDetails()
    }

    private fun getResignationLetterDetails() {
        binding.progressBarLr.visibility = View.VISIBLE

        retrofitInstance.getResignationLetterDetails("sams", autoId)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val obj = jsonArray[0].asJsonObject
                            val message = obj["Message"]?.asString ?: ""
                            if (message == "Invalid Data !!"){
                                onBackPressed()
                            } else {

                                employeeId = obj["Employee ID"]?.asString ?: ""
                                employeeName = obj["Employee Name"]?.asString ?: ""
                                resignationDate = obj["Resignation Apply Date"]?.asString ?: ""
                                managerName = obj["Line Manager Name"]?.asString ?: "VP-HR"
                                proposeDate = obj["Proposed Last Working Day By Line Manager"]?.asString ?: ""
                                designation = obj["DesignationDesc"]?.asString ?: ""
                                departmentName = obj["DepartmentName"]?.asString ?: ""

                                currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                                val letterContent = """
                                Date: $resignationDate

                                To
                                $employeeName
                                Employee Code: $employeeId

                                Subject: Acceptance of Resignation

                                Dear $employeeName,

                                This is to acknowledge receipt of your resignation letter dated $resignationDate, submitted from your position as $designation deployed at ${UserObject.clientName} through ${trimHelpfulPeople(UserObject.companyName)}.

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
                                binding.tvhead.text = trimHelpfulPeople(UserObject.companyName)

                            }
                        } else {
                            CustomToast.showToast(this@ResignationLetterActivity, "No data found")
                            onBackPressed()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResignationLetterActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ResignationLetterActivity, "Network error, please try again")
                }
            })
    }

    private fun getResignationApproval() {
        binding.progressBarLr.visibility = View.VISIBLE

        retrofitInstance.getResignationApproval("sams", UserObject.locationAutoId, UserObject.userId)
            .enqueue(object : Callback<JsonElement?> {
                @RequiresApi(Build.VERSION_CODES.Q)
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val obj = jsonArray[0].asJsonObject

                            val messageString = obj["MessageString"]?.asString ?: ""
                            val messageType = obj["MessageString1"]?.asString ?: ""
                            if(messageString == "1"){
                                // start the or activate the download the pdf
                                generateResignationLetterPDF()



                            } else {
                                // tick check box and hit api for insertApprovel
                                // Ask user to acknowledge first
                                CustomToast.showToast(this@ResignationLetterActivity, "Please acknowledge before downloading")
                                binding.cbAcknowledge.isChecked = false
                                binding.cbAcknowledge.visibility = View.VISIBLE

                            }


                        } else {
                            CustomToast.showToast(this@ResignationLetterActivity, "No data found")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResignationLetterActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ResignationLetterActivity, "Network error, please try again")
                }
            })
    }

    private fun insertResignationApproval() {
        binding.progressBarLr.visibility = View.VISIBLE

        retrofitInstance.insertResignationApproval("sams", UserObject.locationAutoId, UserObject.userId)
            .enqueue(object : Callback<JsonElement?> {
                override fun onResponse(
                    call: Call<JsonElement?>,
                    response: Response<JsonElement?>
                ) {
                    binding.progressBarLr.visibility = View.GONE
                    try {
                        val jsonResponse = response.body()
                        val jsonArray = jsonResponse?.asJsonArray
                        if (jsonArray != null && jsonArray.size() > 0) {
                            val obj = jsonArray[0].asJsonObject

                            val messageString = obj["MessageString"]?.asString ?: ""
                            val messageType = obj["MessageString1"]?.asString ?: ""
                            if(messageString == "1"){
                                // start the or activate the download the pdf



                            } else {
                                // disable download if the not insert approval
                                CustomToast.showToast(this@ResignationLetterActivity, "Approval is not accepted")
                                binding.cbAcknowledge.isChecked = false

                            }


                        } else {
                            CustomToast.showToast(this@ResignationLetterActivity, "No data found")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        CustomToast.showToast(this@ResignationLetterActivity, "Error occurred, please try again")
                    }
                }

                override fun onFailure(call: Call<JsonElement?>, t: Throwable) {
                    binding.progressBarLr.visibility = View.GONE
                    CustomToast.showToast(this@ResignationLetterActivity, "Network error, please try again")
                }
            })
    }


    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@ResignationLetterActivity, ResgRequestActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)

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
            document.add(Paragraph("Date: $resignationDate\n\n", normalFont))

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
            body.add(Chunk(UserObject.clientName, boldFont))
            body.add(Chunk(" through ", normalFont))
            body.add(Chunk("${trimHelpfulPeople(UserObject.companyName)}.\n\n",boldFont))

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
            closing.add(Chunk("Regards,\n\n", normalFont))
        ///    closing.add(Chunk("" + "\n", boldFont))  // Manager name
            document.add(closing)

// -------------------------------------------------------------------
// Signature BELOW manager name
            try {
                val sigBitmap = BitmapFactory.decodeResource(resources, R.drawable.new_sign)
                val sigStream = ByteArrayOutputStream()
                sigBitmap.compress(Bitmap.CompressFormat.PNG, 100, sigStream)
                val sigBytes = sigStream.toByteArray()
                val sigImage = com.itextpdf.text.Image.getInstance(sigBytes)

                sigImage.scaleAbsolute(80f, 25f) // adjust size
                sigImage.alignment = Image.ALIGN_LEFT

                document.add(sigImage)  // signature added here
            } catch (_: Exception) {}

// -------------------------------------------------------------------


            document.add(Chunk("Arun Deep Pant\n", boldFont))
            document.add(Chunk("VP-HR\n\n", boldFont))



// Company Name BELOW signature
      ///      val companyPara = Paragraph()
           document.add(Chunk("${trimHelpfulPeople(UserObject.companyName)}", boldFont))
        ///    document.add(companyPara)



            document.close()

            CustomToast.showToast(this, "PDF saved in Downloads as $fileName")

        } catch (e: Exception) {
            e.printStackTrace()
            CustomToast.showToast(this, "Error creating PDF: ${e.message}")
        }
    }

    fun trimHelpfulPeople(input: String): String {
        return input.replace(Regex("\\s*-\\s*Helpful People", RegexOption.IGNORE_CASE), "")
            .trim()
    }





}
