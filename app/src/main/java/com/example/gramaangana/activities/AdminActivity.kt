package com.example.gramaangana.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gramaangana.adapters.PendingBookingAdapter
import com.example.gramaangana.databinding.ActivityAdminBinding
import com.example.gramaangana.models.Booking
import com.google.firebase.database.*

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private val databaseUrl = "https://gramaangana-fec63-default-rtdb.firebaseio.com/"
    private val database = FirebaseDatabase.getInstance(databaseUrl).getReference("bookings")
    private lateinit var adapter: PendingBookingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAdmin)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAdmin.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        loadPendingBookings()
    }

    private fun setupRecyclerView() {
        adapter = PendingBookingAdapter(emptyList()) { booking, status ->
            updateBookingStatus(booking, status)
        }
        binding.rvPendingBookings.layoutManager = LinearLayoutManager(this)
        binding.rvPendingBookings.adapter = adapter
    }

    private fun loadPendingBookings() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pendingList = mutableListOf<Booking>()
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    if (booking != null && booking.status == "Pending") {
                        pendingList.add(booking)
                    }
                }
                adapter.updateList(pendingList)
                binding.tvSubTitle.text = if (pendingList.isEmpty()) "No requests found." else "Manage Pending Requests"
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AdminActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateBookingStatus(booking: Booking, status: String) {
        database.child(booking.id).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "Success: $status", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Update Failed.", Toast.LENGTH_SHORT).show()
            }
    }
}