package com.ifm360.groupL.activities.scheduleWork

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.groupL.R
import com.ifm360.groupL.activities.checklists.checkListFm.ViewImagesAdapter
import com.ifm360.groupL.utils.UserObject

class TaskListAdapter(
    private val taskList: List<TaskList>,
    private val listener: OnTaskItemClick,
) : RecyclerView.Adapter<TaskListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.task_list_items_view, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = taskList[position]
        holder.serNo.text = "${(position+1)} ."
        holder.customerName.text = task.clientCodeName
        holder.checklistName.text = task.checklistName
        holder.taskListView.setOnClickListener {
            listener.onItemClick(task)
        }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val serNo:TextView = itemView.findViewById(R.id.sNo)
        val customerName: TextView = itemView.findViewById(R.id.customerNameTv)
        val checklistName: TextView = itemView.findViewById(R.id.checkListNameTv)
        val taskListView: CardView = itemView.findViewById(R.id.taskListCv)
    }
}