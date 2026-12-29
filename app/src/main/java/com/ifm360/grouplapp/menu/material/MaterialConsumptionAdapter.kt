package com.ifm360.grouplapp.menu.material

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.menu.material.response.MaterialConsumptionModel

class MaterialConsumptionAdapter(
    private val list: MutableList<MaterialConsumptionModel>
) : RecyclerView.Adapter<MaterialConsumptionAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val sno = view.findViewById<TextView>(R.id.tvSno)
        val name = view.findViewById<TextView>(R.id.tvName)
        val materialName = view.findViewById<TextView>(R.id.name)
        val available = view.findViewById<TextView>(R.id.tvAvailable)
        val consume = view.findViewById<EditText>(R.id.etConsume)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_material_consumption, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.sno.text = (position + 1).toString()+"."
        holder.name.text = item.availableStock
        holder.available.text = item.availableStock.toString()
        holder.materialName.text = item.materialName

        holder.consume.setText(item.consumption.toString())

        holder.consume.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {}

            override fun afterTextChanged(s: Editable?) {

                val original = item.originalStock.toIntOrNull() ?: 0
                val consumed = s.toString().toIntOrNull() ?: 0
                if (consumed > original) {
                    Toast.makeText(
                        holder.itemView.context,
                        "Consumption cannot be greater than available stock",
                        Toast.LENGTH_SHORT
                    ).show()

                    holder.consume.setText("0")
                    holder.consume.setSelection(1)
                    holder.available.text = original.toString()
                    item.consumption = ""
                    return
                }

                val remaining = original - consumed
                holder.available.text = remaining.toString()
                item.availableStock = remaining.toString()   // Update model
                item.consumption = s.toString()
            }
        })
    }
}