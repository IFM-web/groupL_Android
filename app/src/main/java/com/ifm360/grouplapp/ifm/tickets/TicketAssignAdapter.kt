package com.ifm360.grouplapp.ifm.tickets

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.ifm.scheduleWork.OnTaskItemClick
import com.ifm360.grouplapp.ifm.scheduleWork.TaskList

class TicketAssignAdapter( private val assignTicketList: List<AssignTicketResponse>,
) : RecyclerView.Adapter<TicketAssignAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.ticket_assignlist_view, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ticketList = assignTicketList[position]
        holder.serNo.text = "${(position+1)} ."
        holder.clientName.text = ticketList.ClientName
        holder.siteName.text = ticketList.SiteName
        holder.ticketNo.text = ticketList.TicketNo
        holder.ticketType.text = ticketList.TicketType
        holder.ticketCategory.text = ticketList.TicketCategory
        holder.ticketAssignDate.text = ticketList.AssignmentDate

        holder.taskListView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, TicketDetail::class.java)
            intent.putExtra("ticket_no", ticketList.TicketNo)
            context.startActivity(intent)


        }
    }

    override fun getItemCount(): Int {
        return assignTicketList.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val serNo: TextView = itemView.findViewById(R.id.sNo)
        val clientName: TextView = itemView.findViewById(R.id.clientName)
        val siteName: TextView = itemView.findViewById(R.id.siteName)
        val ticketNo:TextView = itemView.findViewById(R.id.ticketNo)
        val ticketType:TextView = itemView.findViewById(R.id.ticketType)
        val ticketCategory:TextView = itemView.findViewById(R.id.ticketCategory)
        val taskListView: CardView = itemView.findViewById(R.id.taskListCv)
        val ticketAssignDate:TextView = itemView.findViewById(R.id.ticketAssignDate)


    }
}