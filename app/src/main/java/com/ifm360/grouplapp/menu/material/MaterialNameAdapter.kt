package com.ifm360.grouplapp.menu.material

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.menu.material.response.MaterialListResponse

class MaterialNameAdapter(
    private var list: List<MaterialListResponse>,
    private val onClick: (MaterialListResponse) -> Unit
) : RecyclerView.Adapter<MaterialNameAdapter.ViewHolder>() {

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val material = list[position]

        holder.name.text =
            material.MaterialName

        holder.itemView.setOnClickListener {
            onClick(material)
        }
    }

    fun updateList(
        newList: List<MaterialListResponse>
    ) {
        list = newList
        notifyDataSetChanged()
    }

    override fun getItemCount() = list.size

    class ViewHolder(
        view: View
    ) : RecyclerView.ViewHolder(view) {

        val name: TextView = view.findViewById(R.id.material_name)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.material_item,
                parent,
                false
            )

        return ViewHolder(view)
    }
}