package com.example.gramaangana.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gramaangana.R
import com.example.gramaangana.models.MaintenanceItem
import com.google.android.material.progressindicator.LinearProgressIndicator

class MaintenanceAdapter(
    private var items: List<MaintenanceItem>,
    private val onDonate: (MaintenanceItem) -> Unit
) : RecyclerView.Adapter<MaintenanceAdapter.MaintenanceViewHolder>() {

    class MaintenanceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvItemName)
        val pbDonation: LinearProgressIndicator = view.findViewById(R.id.pbDonation)
        val tvStatus: TextView = view.findViewById(R.id.tvDonationStatus)
        val btnDonate: Button = view.findViewById(R.id.btnDonate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaintenanceViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_maintenance, parent, false)
        return MaintenanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: MaintenanceViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        
        val progress = ((item.collectedAmount / item.targetAmount) * 100).toInt()
        holder.pbDonation.progress = progress
        holder.tvStatus.text = "Collected: ₹${item.collectedAmount.toInt()} / ₹${item.targetAmount.toInt()}"

        holder.btnDonate.setOnClickListener {
            onDonate(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<MaintenanceItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}