package com.ifm360.grouplapp.menu.report

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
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
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.menu.resgination.ResginationDetailsAdapter
import com.ifm360.grouplapp.menu.resgination.ResignationDetailsList
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportDetailsAdapter (
    private val  context: Context,
    private val list: List<ReportResponse>,

) : RecyclerView.Adapter<ReportDetailsAdapter.ViewHolder>(), Filterable {
    private var filteredList = list.toMutableList()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val sNo: TextView = itemView.findViewById(R.id.serialNo)
        val empName: TextView = itemView.findViewById(R.id.empName)
        val empId: TextView = itemView.findViewById(R.id.empId)
        val customerName:TextView = itemView.findViewById(R.id.customerNameTv)
        val status: TextView = itemView.findViewById(R.id.status)
        val dateTv :TextView = itemView.findViewById(R.id.dateTvR)
        val shift: TextView = itemView.findViewById(R.id.shift)
        val inTime: TextView = itemView.findViewById(R.id.inTime)
        val outTime: TextView = itemView.findViewById(R.id.outTime)
        val workingHours: TextView = itemView.findViewById(R.id.workingHours)
        val companyName: TextView = itemView.findViewById(R.id.companyName)
        val branch: TextView = itemView.findViewById(R.id.branch)
        val region: TextView = itemView.findViewById(R.id.region)
        val siteName: TextView = itemView.findViewById(R.id.siteName)



    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.shortage_empdetails, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shortage = filteredList[position]
        holder.sNo.text = (position + 1).toString()
        if(shortage.Status == "Absent"){
            holder.status.setTextColor(ContextCompat.getColor(context, R.color.clientRed))

        } else if(shortage.Status == "Present"){
            holder.status.setTextColor(ContextCompat.getColor(context, com.regula.common.R.color.dark_green))
        } else if (shortage.Status == "Leave"){
            holder.status.setTextColor(ContextCompat.getColor(context, R.color.purple_200))
        }else if (shortage.Status == "Half Day"){
            holder.status.setTextColor(ContextCompat.getColor(context, com.regula.common.R.color.orange))
        }
        else if (shortage.Status == "Late"){
            holder.status.setTextColor(ContextCompat.getColor(context, R.color.teal_700))
        }
        else if (shortage.Status == "Absent as Working Less than 4.5Hrs"){
            holder.status.setTextColor(ContextCompat.getColor(context, com.regula.common.R.color.yellow))
        } else {
            holder.status.setTextColor(ContextCompat.getColor(context, R.color.blue_task))
        }

        fun setTextOrHide(textView: TextView, label: String, value: String?) {
            if (!value.isNullOrEmpty()) {
                textView.visibility = View.VISIBLE
                textView.text = "$label $value"
            } else {
                textView.visibility = View.GONE
            }
        }

        setTextOrHide(holder.empName, "Employee Name :", shortage.EmployeeName)
        setTextOrHide(holder.empId, "Employee No :", shortage.EmployeeNumber)
        setTextOrHide(holder.companyName, "Company :", shortage.Company)
        setTextOrHide(holder.branch, "Branch :", shortage.Branch)
        setTextOrHide(holder.region, "Region :", shortage.Region)
        setTextOrHide(holder.customerName, "Customer Name :", shortage.CustomerName)
        setTextOrHide(holder.status, "Status :", shortage.Status)
        setTextOrHide(holder.dateTv, "Date :", shortage.Date)
        setTextOrHide(holder.shift, "Shift :", shortage.Shift)
        setTextOrHide(holder.inTime, "In Time :", shortage.InTime)
        setTextOrHide(holder.outTime, "Out Time :", shortage.OutTime)
        setTextOrHide(holder.workingHours, "Working Hours :", shortage.WorkingHours)
        setTextOrHide(holder.siteName, "Site Name :", shortage.SiteName)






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
                                it.EmployeeNumber.lowercase().contains(query) ||
                                it.Branch.lowercase().contains(query) || it.CustomerName.lowercase().contains(query)
                                || it.SiteName.lowercase().contains(query)
                    }
                }

                val filterResults = FilterResults()
                filterResults.values = result
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = (results?.values as List<ReportResponse>).toMutableList()
                notifyDataSetChanged()
            }
        }

    }
    override fun getItemCount(): Int = filteredList.size

}