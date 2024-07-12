package com.ifm360.groupL.activities.checklists.checkListFm

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.groupL.R

class ViewImagesAdapter (private val imagesList: List<Bitmap>) : RecyclerView.Adapter<ViewImagesAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.houseKeepingImg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.view_housekeepingphoto_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val image = imagesList[position]
        holder.imageView.setImageBitmap(image)
    }

    override fun getItemCount(): Int {
        return imagesList.size
    }
}