package com.ifm360.grouplapp.menu.resgination

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Filter
import android.widget.Filterable
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ResginationDetailsAdapter (
    private val  context: Context,
    private val list: List<ResignationDetailsList>,
    private val listener: ResignationActionListener

) : RecyclerView.Adapter<ResginationDetailsAdapter.ViewHolder>(), Filterable {
    private var filteredList = list.toMutableList()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val sNo: TextView = itemView.findViewById(R.id.serialNo)
        val empName: TextView = itemView.findViewById(R.id.empName)
        val empId: TextView = itemView.findViewById(R.id.empId)
        val companyName: TextView = itemView.findViewById(R.id.companyName)
        val branch: TextView = itemView.findViewById(R.id.branch)
        val region: TextView = itemView.findViewById(R.id.region)

        val resignationApplyDate: TextView = itemView.findViewById(R.id.date)
        val resignationReason: TextView = itemView.findViewById(R.id.reason)
        val proposedWorkingDate: TextView = itemView.findViewById(R.id.lastWorkingDate)
        val accept: LinearLayout = itemView.findViewById(R.id.acceptLL)
        val reject: LinearLayout = itemView.findViewById(R.id.rejectLL)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.resgination_detalis_view, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val visitor = filteredList[position]
        holder.sNo.text = (position + 1).toString()

        fun setTextOrHide(textView: TextView, label: String, value: String?) {
            if (!value.isNullOrEmpty()) {
                textView.visibility = View.VISIBLE
                textView.text = "$label $value"
            } else {
                textView.visibility = View.GONE
            }
        }

        setTextOrHide(holder.empName, "Employee Name :", visitor.EmployeeName)
        setTextOrHide(holder.empId, "Employee ID :", visitor.EmployeeID)
        setTextOrHide(holder.companyName, "Company :", visitor.Company)
        setTextOrHide(holder.branch, "Branch :", visitor.Branch)
        setTextOrHide(holder.region, "Region :", visitor.Region)
        setTextOrHide(holder.resignationReason, "Resignation Reason :", visitor.ResignationReason)
        setTextOrHide(holder.resignationApplyDate, "Resignation Apply Date :", visitor.ResignationApplyDate)
        setTextOrHide(holder.proposedWorkingDate, "Proposed Last Working Date :", visitor.ProposedLastWorkingDayByEmp)


        holder.reject.setOnClickListener {
            showActionDialog("reject", visitor)


        }
        holder.accept.setOnClickListener {
            showActionDialog("accept", visitor)

        }
    }

    private fun showActionDialog(type: String, visitor: ResignationDetailsList) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_resignation_action, null)
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitle)
        val dateLayout = dialogView.findViewById<LinearLayout>(R.id.dateLayout)
        val etDate = dialogView.findViewById<TextView>(R.id.etDate)
        val etDateLL = dialogView.findViewById<LinearLayout>(R.id.etDateLL)
        val etRemarks = dialogView.findViewById<EditText>(R.id.etRemarks)
        val btnSubmit = dialogView.findViewById<Button>(R.id.btnSubmit)

        // Show different UI based on Accept or Reject
        if (type == "accept") {
            tvTitle.text = "Accept Resignation"
            dateLayout.visibility = View.VISIBLE
            // show proposed date by default
            etDate.setText(visitor.ProposedLastWorkingDayByEmp ?: "")
        } else {
            tvTitle.text = "Reject Resignation"
            dateLayout.visibility = View.GONE
        }

        // Show calendar when clicking date field
        etDateLL.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            // Try to parse existing date (if present)
            val currentDate = visitor.ProposedLastWorkingDayByEmp
            if (!currentDate.isNullOrEmpty()) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val parsedDate = sdf.parse(currentDate)
                    parsedDate?.let {
                        calendar.time = it
                    }
                } catch (_: Exception) { }
            }



            val datePicker = DatePickerDialog(

                context,
                { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                    val selectedDate = "%04d-%02d-%02d".format(year, month + 1, day)
                    val formattedDate = String.format(
                        "%02d %s %04d",
                        selectedDay,
                        getMonthAbbreviation(selectedMonth),
                        selectedYear
                    )
                    etDate.setText(formattedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.show()
        }


        btnSubmit.setOnClickListener {
            val remarks = etRemarks.text.toString().trim()
            val date = etDate.text.toString().trim()

            if (type == "accept") {
                if (remarks.isEmpty() || date.isEmpty()) {
                    Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                listener.onAccept(visitor.ResignationID, date, remarks)
            } else {
                if (remarks.isEmpty()) {
                    Toast.makeText(context, "Please enter remarks", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                listener.onReject(visitor.ResignationID, remarks)
            }

            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getMonthAbbreviation(month: Int): String {
        return SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().apply {
            set(Calendar.MONTH, month)
        }.time)
    }




    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint.toString().lowercase().trim()
                val result = if (query.isEmpty()) {
                    list
                } else {
                    list.filter {
                        it.EmployeeName.lowercase().contains(query) ||
                                it.Company.lowercase().contains(query) ||
                                it.Branch.lowercase().contains(query)
                    }
                }

                val filterResults = FilterResults()
                filterResults.values = result
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = (results?.values as List<ResignationDetailsList>).toMutableList()
                notifyDataSetChanged()
            }
        }

    }
    override fun getItemCount(): Int = filteredList.size

    interface ResignationActionListener {
        fun onAccept(resignationID: String, selectedDate: String, remarks: String)
        fun onReject(resignationID: String, remarks: String)
    }
}