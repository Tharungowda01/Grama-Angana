package com.example.gramaangana.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.gramaangana.R
import com.example.gramaangana.models.Booking

class EventAdapter(private var events: List<Booking>) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPurpose: TextView = view.findViewById(R.id.tvEventPurpose)
        val tvTime: TextView = view.findViewById(R.id.tvEventTime)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        holder.tvPurpose.text = event.purpose
        holder.tvTime.text = "${event.date} at ${event.time}"
        holder.tvStatus.text = event.status

        // Status Colors
        when (event.status) {
            "Approved" -> holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            "Pending" -> holder.tvStatus.setTextColor(Color.parseColor("#EF6C00"))
            "Rejected" -> holder.tvStatus.setTextColor(Color.parseColor("#C62828"))
        }

        // Feature: Click to see full data
        holder.itemView.setOnClickListener {
            val info = "Event: ${event.purpose}\nDate: ${event.date}\nTime: ${event.time}\nStatus: ${event.status}"
            Toast.makeText(holder.itemView.context, info, Toast.LENGTH_LONG).show()
        }
    }

    override fun getItemCount() = events.size

    fun updateEvents(newEvents: List<Booking>) {
        this.events = newEvents
        notifyDataSetChanged()
    }
}