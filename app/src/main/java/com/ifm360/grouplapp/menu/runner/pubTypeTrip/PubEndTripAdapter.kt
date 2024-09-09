package com.ifm360.grouplapp.runner.pubTypeTrip

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.runner.dashBoard.RunningTripResponse
import com.ifm360.grouplapp.runner.vehicleTypeTrip.VehicleTypeResponse

class PubEndTripAdapter(val ctx:Context,var expenseList:List<RunningTripResponse.Data.Expense>):RecyclerView.Adapter<PubEndTripAdapter.ViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {

        var view = LayoutInflater.from(parent.context).inflate(R.layout.p_endtrip_list,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.vehiNcleame.text = expenseList[position].vehicleName

    }

    override fun getItemCount(): Int {
        return expenseList.size

    }

    class ViewHolder(itemView:View):RecyclerView.ViewHolder(itemView) {
          var vehiNcleame:TextView
          init {
              vehiNcleame = itemView.findViewById(R.id.p_endTrip_vehicleName)
          }
    }
}