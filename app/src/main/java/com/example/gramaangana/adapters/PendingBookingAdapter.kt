package com.example.gramaangana.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gramaangana.R
import com.example.gramaangana.models.Booking

class PendingBookingAdapter(
    private var bookings: List<Booking>,
    private val onAction: (Booking, String) -> Unit
) : RecyclerView.Adapter<PendingBookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPurpose: TextView = view.findViewById(R.id.tvPurpose)
        val tvDateTime: TextView = view.findViewById(R.id.tvDateTime)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnReject: Button = view.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pending_booking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val booking = bookings[position]
        holder.tvPurpose.text = booking.purpose
        // Show Date and Time clearly for the Admin
        holder.tvDateTime.text = "${booking.date} | ${booking.time}"

        holder.btnApprove.setOnClickListener { onAction(booking, "Approved") }
        holder.btnReject.setOnClickListener { onAction(booking, "Rejected") }
    }

    override fun getItemCount() = bookings.size

    fun updateList(newList: List<Booking>) {
        bookings = newList
        notifyDataSetChanged()
    }
}