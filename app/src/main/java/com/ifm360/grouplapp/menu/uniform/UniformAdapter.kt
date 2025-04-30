package com.ifm360.grouplapp.menu.uniform

import android.opengl.Visibility
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R

class UniformAdapter(
    private val itemList: List<UniformItems>,
    private val onAddPhotoClicked: (UniformItems, Int) -> Unit
) : RecyclerView.Adapter<UniformAdapter.UniformViewHolder>() {

    inner class UniformViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSno: TextView = itemView.findViewById(R.id.sNo)
        val tvItemName: TextView = itemView.findViewById(R.id.work_txt)
        val rbYes: RadioButton = itemView.findViewById(R.id.rbYes)
        val rbNo: RadioButton = itemView.findViewById(R.id.rbNo)
        val btnAddPhoto: Button = itemView.findViewById(R.id.btn_addPhoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UniformViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.uniform_item_view, parent, false)
        return UniformViewHolder(view)
    }

    override fun onBindViewHolder(holder: UniformViewHolder, position: Int) {
        val item = itemList[position]

        holder.tvItemName.text = item.UniformItem
        holder.tvSno.text = "${item.UniformID}."

        // Initial UI setup based on status & photo submission
     ///   holder.rbYes.isChecked = item.Status == "Yes"
       // holder.rbNo.isChecked = item.Status == "No"
       // holder.rbYes.isEnabled = !item.isPhotoSubmitted
       // holder.rbNo.isEnabled = !item.isPhotoSubmitted
        if(item.Status == "Yes"){
            holder.rbYes.isChecked = true
            holder.rbYes.isEnabled = false
            holder.rbNo.isEnabled = false
            holder.btnAddPhoto.visibility = View.GONE
        } else {
            holder.rbNo.isChecked = true
            holder.btnAddPhoto.visibility = View.GONE

        }

        //holder.btnAddPhoto.visibility = if (item.Status == "Yes" && !item.isPhotoSubmitted) View.VISIBLE else View.GONE

        // Radio button listeners
        holder.rbYes.setOnClickListener {
            if (holder.rbYes.isChecked) {
                item.Status = "Yes"
                holder.btnAddPhoto.visibility = View.VISIBLE
                holder.rbNo.isEnabled = true
            }
        }

        holder.rbNo.setOnClickListener {
            if (holder.rbNo.isChecked) {
                item.Status = "No"
                holder.btnAddPhoto.visibility = View.GONE
                holder.rbYes.isEnabled = true
            }
        }

        // Add Photo button click
        holder.btnAddPhoto.setOnClickListener {
            onAddPhotoClicked(item, position)
        }
    }

    fun updatePhotoSubmissionStatus(position: Int) {
        itemList[position].isPhotoSubmitted = true
        notifyItemChanged(position)
    }

    override fun getItemCount(): Int = itemList.size
}



