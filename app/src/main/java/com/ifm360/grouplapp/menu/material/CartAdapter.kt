package com.ifm360.grouplapp.menu.material

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R

class CartAdapter(
    private val ctx:Context,
    private val items: MutableList<CartItem>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSerialNo: TextView = itemView.findViewById(R.id.sNo)
        val tvMaterialName: TextView = itemView.findViewById(R.id.materialName)
        val tvUnit: TextView = itemView.findViewById(R.id.unit)
        val tvPricePerUnit: TextView = itemView.findViewById(R.id.pricePerUnit)
        val tvQuantity: TextView = itemView.findViewById(R.id.quantity)
        val tvTotalPrice: TextView = itemView.findViewById(R.id.totalprice)
        val ivDelete: ImageView = itemView.findViewById(R.id.cancelButton)
        val llview: LinearLayout = itemView.findViewById(R.id.llleaveRecords)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.material_record_items, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.llview.setBackgroundColor(ContextCompat.getColor(ctx, R.color.white))
        holder.ivDelete.visibility = View.VISIBLE
        val item = items[position]
        holder.tvSerialNo.text = (position + 1).toString()
        holder.tvMaterialName.text = item.materialName
        holder.tvUnit.text = item.materialUnit
        holder.tvPricePerUnit.text = item.materialPrice
        holder.tvQuantity.text = item.materialQuantity
        holder.tvTotalPrice.text = item.totalCartValue

        holder.ivDelete.setOnClickListener {
            onDeleteClick(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
