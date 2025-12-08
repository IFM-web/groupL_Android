package com.ifm360.grouplapp.menu.resgination

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.UserObject
import java.io.File
import java.io.FileOutputStream
import android.content.ContentValues
import android.graphics.Paint
import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.util.Date


class ResgnReqAdapter(
    private var ctx: Context,
    private val leaveList: List<ResgnRecordsResponse>,
    private var type: String,
    private val onCancelButton: (ResgnRecordsResponse) -> Unit
) : RecyclerView.Adapter<ResgnReqAdapter.ResgnReqViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResgnReqViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.resgination_requests_items, parent, false)
        return ResgnReqViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResgnReqViewHolder, position: Int) {
        val currentItem = leaveList[position]
        holder.sNo.text = (position + 1).toString()
        holder.resnDateTime.text = currentItem.ResignationApplyDate
        holder.status.text = currentItem.Status
        if (currentItem.Status.equals("Accepted", ignoreCase = true)) {
            // ✅ Style like a clickable link
            holder.status.setTextColor(ContextCompat.getColor(ctx, R.color.green))
            holder.status.paintFlags = holder.status.paintFlags or Paint.UNDERLINE_TEXT_FLAG
            holder.status.isClickable = true

            holder.status.setOnClickListener {
                val intent = Intent(ctx, ResignationLetterActivity::class.java)
                intent.putExtra("autoId", currentItem.ID)
                ctx.startActivity(intent)

            }
        } else {
            holder.status.setTextColor(ContextCompat.getColor(ctx, R.color.clientRed))
            holder.status.isClickable = false
        }


        holder.llview.setBackgroundColor(ContextCompat.getColor(ctx, R.color.white))
    }

    override fun getItemCount() = leaveList.size

    inner class ResgnReqViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val sNo: TextView = itemView.findViewById(R.id.sNo)
        val resnDateTime: TextView = itemView.findViewById(R.id.resgnDateTime)
        val status: TextView = itemView.findViewById(R.id.status)
        val llview: LinearLayout = itemView.findViewById(R.id.llresgnRecords)
    }

}
