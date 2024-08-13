package com.ifm360.grouplapp.menu.attendregular

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R

class AttenRegulStatusAdapter(private var ctx: Context, private val leaveList: List<AttendRegulStatusListResponse>) : RecyclerView.Adapter<AttenRegulStatusAdapter.AttenRegulStatusViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttenRegulStatusViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.attendance_regular_items, parent, false)
        return AttenRegulStatusViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttenRegulStatusViewHolder, position: Int) {
        val currentItem = leaveList[position]
        holder.llview.setBackgroundColor(ContextCompat.getColor(ctx, R.color.white))
        holder.dateTv.text = currentItem.Date
        holder.checkInTv.text = currentItem.CheckInTime
        holder.checkOutTv.text = currentItem.CheckoutTime
        holder.shiftTv.text = currentItem.Shift
        holder.remarksTv.text = currentItem.Remarks
        holder.siteNameTv.text = currentItem.SiteName
        holder.approveStatusTv.text = currentItem.ApprovalStatus

        if(currentItem.ApprovalStatus == "Approved"){
            holder.approveStatusTv.setTextColor(ContextCompat.getColor(ctx, R.color.green))
            holder.approveStatusTv.text = currentItem.ApprovalStatus

        }
        if(currentItem.ApprovalStatus == "Pending"){
            holder.approveStatusTv.setTextColor(ContextCompat.getColor(ctx, R.color.blue_task))
            holder.approveStatusTv.text = currentItem.ApprovalStatus
        }
        if(currentItem.ApprovalStatus == "Rejected"){
            holder.approveStatusTv.setTextColor(ContextCompat.getColor(ctx, R.color.clientRed))
            holder.approveStatusTv.text = currentItem.ApprovalStatus
        }


    }

    override fun getItemCount() = leaveList.size

    inner class AttenRegulStatusViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateTv: TextView = itemView.findViewById(R.id.dateTextView)
        val siteNameTv: TextView = itemView.findViewById(R.id.siteNameTv)
        val shiftTv: TextView = itemView.findViewById(R.id.shiftTv)
        val remarksTv: TextView = itemView.findViewById(R.id.remarksTv)
        val llview: LinearLayout = itemView.findViewById(R.id.attRegStatusLl)
        val checkInTv: TextView = itemView.findViewById(R.id.checkInTv)
        val checkOutTv: TextView = itemView.findViewById(R.id.checkOutTv)
        val approveStatusTv: TextView = itemView.findViewById(R.id.approveStatusTv)

    }
}