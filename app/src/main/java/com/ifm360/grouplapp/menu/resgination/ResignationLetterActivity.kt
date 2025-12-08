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
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.itextpdf.text.Chunk
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Font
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
                                managerName = obj["Line Manager Name"]?.asString ?: "HR Manager"
                                proposeDate = obj["Proposed Last Working Day By Line Manager"]?.asString ?: ""
                                designation = obj["DesignationDesc"]?.asString ?: ""
                                departmentName = obj["DepartmentName"]?.asString ?: ""

                                currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                                val letterContent = """
                                Date: $currentDate

                                To,
                                $employeeName
                                Employee ID: $employeeId
                                Designation: $designation
                                Department: $departmentName

                                Dear $employeeName,

                                This is to acknowledge the receipt of your resignation letter dated $resignationDate.Your resignation has been accepted,and your last working day will be $proposeDate, as per the notice period and mutual agreement.

                                We would like to take this opportunity to thank you for your contributions during your tenure with the organization. Please ensure that all handover formalities,documentation,and clearance processes are completed before your final working day.

                                We wish you the very best in your future endeavors and continued success in your professional journey.

                                Best regards,
                                $managerName
                            """.trimIndent()

                                binding.tvLetter.text = letterContent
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
    private fun generateResignationLetterPDF() {
        if (binding.tvLetter.text.isEmpty()) {
            CustomToast.showToast(this, "Letter content is empty")
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                101
            )
            return
        }

        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Resignation_Acceptance_Letter_$employeeId.pdf"
            val file = File(downloadsDir, fileName)

            val document = Document()
            PdfWriter.getInstance(document, FileOutputStream(file))
            document.open()

            // --- Company logo (optional) ---
            try {
                val bmp = BitmapFactory.decodeResource(resources, R.drawable.ifm360)
                val stream = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
                val imageBytes = stream.toByteArray()
                val logo = com.itextpdf.text.Image.getInstance(imageBytes)
                logo.scaleAbsolute(60f, 60f)
                logo.alignment = com.itextpdf.text.Image.ALIGN_LEFT
                document.add(logo)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            document.add(Paragraph("\n"))

            // --- Fonts & styles ---
            val titleFont = Font(Font.FontFamily.TIMES_ROMAN, 16f, Font.BOLD or Font.UNDERLINE)
            val normalFont = Font(Font.FontFamily.TIMES_ROMAN, 12f, Font.NORMAL)
            val boldFont = Font(Font.FontFamily.TIMES_ROMAN, 12f, Font.BOLD)
            val lineSpacing = 14f

            // --- Title ---
            val title = Paragraph("Resignation Acceptance Letter", titleFont)
            title.alignment = Element.ALIGN_CENTER
            document.add(title)
            document.add(Paragraph("\n"))

            // --- Date ---
            val dateParagraph = Paragraph()
            dateParagraph.add(Chunk("Date: ", normalFont))
            dateParagraph.add(Chunk(currentDate, boldFont))
            dateParagraph.alignment = Element.ALIGN_LEFT
            document.add(dateParagraph)
            document.add(Paragraph("\n"))

            // --- Employee details ---
            val toParagraph = Paragraph()
            toParagraph.add(Chunk("To,\n", normalFont))
            toParagraph.add(Chunk("$employeeName\n", boldFont))
            toParagraph.add(Chunk("Employee ID: ", normalFont))
            toParagraph.add(Chunk("$employeeId\n", boldFont))
            toParagraph.add(Chunk("Designation: ", normalFont))
            toParagraph.add(Chunk("$designation\n", boldFont))
            toParagraph.add(Chunk("Department: ", normalFont))
            toParagraph.add(Chunk("$departmentName\n\n", boldFont))
            document.add(toParagraph)

            // --- Greeting ---
            val dearParagraph = Paragraph()
            dearParagraph.add(Chunk("Dear ", normalFont))
            dearParagraph.add(Chunk("$employeeName,\n\n", boldFont))
            document.add(dearParagraph)

            // --- Main content ---
            val bodyParagraph = Paragraph()
            bodyParagraph.add(Chunk("This is to acknowledge the receipt of your resignation letter dated ", normalFont))
            bodyParagraph.add(Chunk(resignationDate, boldFont))
            bodyParagraph.add(Chunk(". Your resignation has been accepted, and your last working day will be ", normalFont))
            bodyParagraph.add(Chunk(proposeDate, boldFont))
            bodyParagraph.add(Chunk(", as per the notice period and mutual agreement.\n\n", normalFont))

            bodyParagraph.add(Chunk("We would like to take this opportunity to thank you for your contributions during your tenure with the organization. Please ensure that all handover formalities, documentation, and clearance processes are completed before your final working day.\n\n", normalFont))
            bodyParagraph.add(Chunk("We wish you the very best in your future endeavors and continued success in your professional journey.\n\n", normalFont))
            bodyParagraph.alignment = Element.ALIGN_JUSTIFIED
            document.add(bodyParagraph)

            // --- Closing ---
            val closing = Paragraph()
            closing.add(Chunk("Best regards,\n", normalFont))
            closing.add(Chunk(managerName, boldFont))
            // Add some spacing after manager name
            closing.add(Chunk("\n\n\n", normalFont))
            document.add(closing)

            // --- Signature image (below 'Best regards,') ---
            try {
                val signatureBitmap = BitmapFactory.decodeResource(resources, R.drawable.signature_image) // your signature file
                val signatureStream = ByteArrayOutputStream()
                signatureBitmap.compress(Bitmap.CompressFormat.PNG, 100, signatureStream)
                val signatureBytes = signatureStream.toByteArray()
                val signatureImage = com.itextpdf.text.Image.getInstance(signatureBytes)
                signatureImage.scaleAbsolute(90f, 40f) // adjust size as needed
                signatureImage.alignment = Element.ALIGN_LEFT
                document.add(signatureImage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            // --- HR Head text below signature ---
            val hrHead = Paragraph()
           // hrHead.add(Chunk("\n")) // optional extra space
            hrHead.add(Chunk("HR Head", boldFont))
            hrHead.alignment = Element.ALIGN_LEFT
            document.add(hrHead)

            document.close()

            CustomToast.showToast(this, "PDF saved in Downloads as $fileName")

            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.addCompletedDownload(
                fileName,
                "Resignation Letter",
                true,
                "application/pdf",
                file.absolutePath,
                file.length(),
                true
            )

        } catch (e: Exception) {
            e.printStackTrace()
            CustomToast.showToast(this, "Error creating PDF: ${e.message}")
        }
    }



}
