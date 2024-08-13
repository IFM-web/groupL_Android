package com.ifm360.grouplapp.menu.leaves

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.modelclasses.LeaveRecordResponseItem
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.ifm.visits.CheckListFm

class LeaveRecordAdapter (private var ctx: Context, private val leaveList: List<LeaveRecordResponseItem> , private var type:String,private val onCancelButton: (LeaveRecordResponseItem) -> Unit) : RecyclerView.Adapter<LeaveRecordAdapter.LeaveViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaveViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.leave_record_items, parent, false)
        return LeaveViewHolder(view)
    }

    override fun onBindViewHolder(holder: LeaveViewHolder, position: Int) {
        val currentItem = leaveList[position]
        holder.currentItem = currentItem // Set the current item

        if(type == "1"){
            holder.statusTxt.visibility = View.GONE
           // val currentItem = leaveList[position]
            holder.llview.setBackgroundColor(ContextCompat.getColor(ctx, R.color.white))
            holder.leaveTypeTextView.text = currentItem.LeaveType
            holder.leaveReasonTextView.text = currentItem.LeaveReason
            holder.fromDateTextView.text = currentItem.FromDate
            // holder.toDateTextView.text = currentItem.ToDate
            holder.applyDateTextView.text = currentItem.ApplyDate

        } else {
            //val currentItem = leaveList[position]
            holder.statusTxt.visibility = View.VISIBLE
            holder.llview.setBackgroundColor(ContextCompat.getColor(ctx, R.color.white))
            holder.leaveTypeTextView.text = currentItem.LeaveType
            holder.leaveReasonTextView.text = currentItem.LeaveReason
            holder.fromDateTextView.text = currentItem.FromDate
            // holder.toDateTextView.text = currentItem.ToDate
            holder.applyDateTextView.text = currentItem.ApplyDate


            if(currentItem.LeaveStatus == "Pending"){
                holder.statusTxt.setTextColor(ContextCompat.getColor(ctx, R.color.blue_task))
                holder.statusTxt.text = currentItem.LeaveStatus
                holder.cancelButton.visibility = View.VISIBLE
            }
            if(currentItem.LeaveStatus == "Approved"){
                holder.statusTxt.setTextColor(ContextCompat.getColor(ctx, R.color.green))
                holder.statusTxt.text = currentItem.LeaveStatus
                holder.cancelButton.visibility = View.INVISIBLE
            }
            if(currentItem.LeaveStatus == "Rejected"){
                holder.statusTxt.setTextColor(ContextCompat.getColor(ctx, R.color.clientRed))
                holder.statusTxt.text = currentItem.LeaveStatus
                holder.cancelButton.visibility = View.INVISIBLE
            }
        }
    }

    override fun getItemCount() = leaveList.size

    inner class LeaveViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val leaveTypeTextView: TextView = itemView.findViewById(R.id.leaveTypeTextView)
        val leaveReasonTextView: TextView = itemView.findViewById(R.id.leaveReasonTextView)
        val fromDateTextView: TextView = itemView.findViewById(R.id.fromDateTextView)
        // val toDateTextView: TextView = itemView.findViewById(R.id.toDateTextView)
        val llview:LinearLayout = itemView.findViewById(R.id.llleaveRecords)
        val applyDateTextView: TextView = itemView.findViewById(R.id.applyDateTextView)
        val statusTxt:TextView = itemView.findViewById(R.id.statusTxt)
        val cancelButton:ImageView = itemView.findViewById(R.id.cancelButton)
        var currentItem: LeaveRecordResponseItem? = null

        init {
            cancelButton.setOnClickListener {
                currentItem?.let {
                    onCancelButton(it)
                }
            }
        }
    }
}