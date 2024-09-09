package com.ifm360.grouplapp.runner.dashBoard

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CommonClass

import com.ifm360.grouplapp.runner.pubTypeTrip.AddExpenseActivity
import com.ifm360.grouplapp.runner.pubTypeTrip.EndPubTripActivity
import com.ifm360.grouplapp.runner.vehicleTypeTrip.EndSelfTripActivity

class RunnerAdapter(var ctx:Context,var list:List<RunningTripResponse.Data>):RecyclerView.Adapter<RunnerAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.runner_trip_layout,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.dateTime.text = list[position].tripId.toString()+" | "+CommonClass.parseDateTimeString(list[position].startDate)
        holder.sourceAddress.text = list[position].startPoint
        holder.destination.text = list[position].endPoint
        holder.remark.text = list[position].startTripComment
        holder.assignedBy.text = "Assigned By: "+list[position].assignedBy


        holder.endSelfTripButton.setOnClickListener {
            CommonClass.savePreference(ctx,"tripID",list[position].tripId.toString())
            val intent = Intent(ctx, EndSelfTripActivity::class.java)
            intent.putExtra("SelfTripStartKm",list[position].startKilometer)
            println("kmsss" +list[position].startKilometer)
            ctx.startActivity(intent)
        }

        holder.addExpenseButton.setOnClickListener {

            CommonClass.savePreference(ctx,"tripID",list[position].tripId.toString())
            val intent = Intent(ctx, AddExpenseActivity::class.java)
            ctx.startActivity(intent)
        }

        holder.public_end_trip.setOnClickListener {
            CommonClass.savePreference(ctx,"tripID",list[position].tripId.toString())
            val intent = Intent(ctx, EndPubTripActivity::class.java)
            intent.putExtra("totalfare",list[position].totalFare)
            ctx.startActivity(intent)
        }
        holder.tripDetailsButton.setOnClickListener {
            val intent = Intent(ctx, TripDetailsActivity::class.java)
            intent.putExtra("tripId",list[position].tripId)
            ctx.startActivity(intent)


        }

        if (list[position].tripTypeId == 23002)
        {
            holder.ll_public_view.visibility = View.VISIBLE
            holder.endSelfTripButton.visibility = View.GONE
            if (list[position].tripStatus == 2005)
            {
                holder.statusImage.setBackgroundResource(R.drawable.pub_trip)
                holder.tripDetailsButton.visibility = View.GONE
            }
            else{
                if (list[position].tripStatus == 2006)
                {
                    //holder.ll_end_trip.setBackgroundResource(R.drawable.white_ractangle_shape)
                    // holder.ll_end_trip.background.setTint(ContextCompat.getColor(ctx,R.color.lite_white))
                    // holder.endButton.text = "Details"
                    holder.ll_public_view.visibility = View.GONE
                    holder.tripDetailsButton.visibility = View.VISIBLE
                    holder.endSelfTripButton.visibility = View.GONE
                    holder.statusImage.setBackgroundResource(R.drawable.group_2511)

                    holder.ll_public_view.visibility = View.GONE
                    // holder.firstLL.visibility = View.VISIBLE
                }

            }
        }
        if(list[position].tripTypeId == 23001)
        {
            holder.ll_public_view.visibility = View.GONE
            holder.endSelfTripButton.visibility = View.VISIBLE

            if (list[position].tripStatus == 2005)
            {
                holder.statusImage.setBackgroundResource(R.drawable.frame)
                holder.tripDetailsButton.visibility = View.GONE


            } else {
                if (list[position].tripStatus == 2006)
                {
                    //holder.ll_end_trip.setBackgroundResource(R.drawable.white_ractangle_shape)
                    // holder.ll_end_trip.background.setTint(ContextCompat.getColor(ctx,R.color.lite_white))
                    // holder.endButton.text = "Details"
                    holder.ll_public_view.visibility = View.GONE
                    holder.tripDetailsButton.visibility = View.VISIBLE
                    holder.endSelfTripButton.visibility = View.GONE
                    holder.statusImage.setBackgroundResource(R.drawable.group_2511)

                    holder.ll_public_view.visibility = View.GONE
                    // holder.firstLL.visibility = View.VISIBLE
                }
            }
        }






    }

    override fun getItemCount(): Int {
        return list.size
    }

    class ViewHolder(itemview: View):RecyclerView.ViewHolder(itemview) {

            var dateTime:TextView
            var sourceAddress:TextView
            var destination:TextView
            var remark:TextView
            var assignedBy:TextView
            var endSelfTripButton:LinearLayout
            var statusImage:ImageView
            var ll_public_view:LinearLayout
            var addExpenseButton:LinearLayout
            var public_end_trip:LinearLayout
            var tripDetailsButton:LinearLayout


       init {
            dateTime = itemview.findViewById(R.id.dateTv)
           sourceAddress = itemview.findViewById(R.id.sorce_address)
           destination = itemview.findViewById(R.id.destination_address_name)
           remark = itemview.findViewById(R.id.remarksTvv)
           endSelfTripButton= itemview.findViewById(R.id.endSelfTripBv)
           statusImage = itemview.findViewById(R.id.runner_statusImage)
           ll_public_view = itemview.findViewById(R.id.ll_public_view)
           addExpenseButton = itemview.findViewById(R.id.addExpenseBv)
           public_end_trip = itemview.findViewById(R.id.endTripBv)
           tripDetailsButton = itemview.findViewById(R.id.tripDetailsBv)
           assignedBy = itemview.findViewById(R.id.assignedBy)

       }

    }
}