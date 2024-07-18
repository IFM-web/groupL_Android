package com.ifm360.grouplapp.ifm.tickets

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ifm360.grouplapp.R

class TicketsImageAdapter (private val images: MutableList<ImageData>) : RecyclerView.Adapter<TicketsImageAdapter.ImageViewHolder>() {
    class ImageViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.houseKeepingImg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.view_housekeepingphoto_item, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val image = images[position]
        val imageBytes = Base64.decode(image.base64String, Base64.DEFAULT)
        Glide.with(holder.view).load(imageBytes).into(holder.imageView)
    }

    override fun getItemCount() = images.size

    fun addImage(image: ImageData) {
        images.add(image)
        notifyItemInserted(images.size - 1)
    }
}