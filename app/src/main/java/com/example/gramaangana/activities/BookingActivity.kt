package com.example.gramaangana.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gramaangana.databinding.ActivityBookingBinding
import com.example.gramaangana.models.Booking
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class BookingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingBinding
    private val databaseUrl = "https://gramaangana-fec63-default-rtdb.firebaseio.com/"
    private val database = FirebaseDatabase.getInstance(databaseUrl).getReference("bookings")
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Setup Toolbar and Back Button
        setSupportActionBar(binding.toolbarBooking)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarBooking.setNavigationOnClickListener { finish() }

        // 2. Setup Date (Default is Today)
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        selectedDate = sdf.format(Date(binding.calendarView.date))
        loadExistingSlots(selectedDate)

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
            loadExistingSlots(selectedDate)
        }

        // 3. Submit Button Logic
        binding.btnSubmitBooking.setOnClickListener {
            val time = binding.etTime.text.toString().trim()
            val purpose = binding.etPurpose.text.toString().trim()

            if (time.isEmpty() || purpose.isEmpty()) {
                Toast.makeText(this, "Please fill in Time and Purpose", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Start Submission
            binding.btnSubmitBooking.isEnabled = false
            binding.btnSubmitBooking.text = "Submitting..."
            
            val bookingId = database.push().key ?: UUID.randomUUID().toString()
            val newBooking = Booking(bookingId, selectedDate, time, purpose, "Pending")

            database.child(bookingId).setValue(newBooking).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Request Submitted Successfully!", Toast.LENGTH_LONG).show()
                    // SUCCESS: Return to Dashboard (My Bookings section)
                    finish() 
                } else {
                    binding.btnSubmitBooking.isEnabled = true
                    binding.btnSubmitBooking.text = "Submit Request"
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun loadExistingSlots(date: String) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val slots = mutableListOf<String>()
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    if (booking != null && booking.date == date && booking.status == "Approved") {
                        slots.add(booking.time)
                    }
                }
                if (slots.isNotEmpty()) {
                    binding.tvBookedSlotsTitle.visibility = View.VISIBLE
                    binding.tvBookedSlots.visibility = View.VISIBLE
                    binding.tvBookedSlots.text = "Already Booked: " + slots.joinToString(", ")
                } else {
                    binding.tvBookedSlotsTitle.visibility = View.GONE
                    binding.tvBookedSlots.visibility = View.GONE
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}