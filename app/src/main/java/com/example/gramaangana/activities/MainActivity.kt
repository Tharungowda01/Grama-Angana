package com.example.gramaangana.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gramaangana.adapters.EventAdapter
import com.example.gramaangana.adapters.MaintenanceAdapter
import com.example.gramaangana.database.AppDatabase
import com.example.gramaangana.databinding.ActivityMainBinding
import com.example.gramaangana.models.Booking
import com.example.gramaangana.models.MaintenanceItem
import com.google.firebase.database.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var eventAdapter: EventAdapter
    private lateinit var myRequestsAdapter: EventAdapter
    private lateinit var maintenanceAdapter: MaintenanceAdapter
    
    private val databaseUrl = "https://gramaangana-fec63-default-rtdb.firebaseio.com/"
    private val database = FirebaseDatabase.getInstance(databaseUrl).getReference("bookings")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)

        setupRecyclerViews()
        loadEvents()
        loadMyRequests()
        loadMaintenanceItems()
        prepopulateDatabaseIfNeeded()
        
        // Ensures dummy data is always available for your demo
        seedFirebaseDummyData() 

        binding.btnBookNow.setOnClickListener {
            startActivity(Intent(this, BookingActivity::class.java))
        }

        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }
    }

    private fun setupRecyclerViews() {
        eventAdapter = EventAdapter(emptyList())
        binding.rvEvents.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvEvents.adapter = eventAdapter

        myRequestsAdapter = EventAdapter(emptyList())
        binding.rvMyRequests.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvMyRequests.adapter = myRequestsAdapter

        maintenanceAdapter = MaintenanceAdapter(emptyList()) { item ->
            donateToItem(item)
        }
        binding.rvMaintenance.layoutManager = LinearLayoutManager(this)
        binding.rvMaintenance.adapter = maintenanceAdapter
    }

    private fun loadEvents() {
        val todayDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = mutableListOf<Booking>()
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    if (booking != null && booking.status == "Approved" && booking.date == todayDate) {
                        events.add(booking)
                    }
                }
                eventAdapter.updateEvents(events)
                binding.tvEventBoardTitle.text = if (events.isEmpty()) "Today's Events (None Scheduled)" else "Today's Events"
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun loadMyRequests() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val myRequests = mutableListOf<Booking>()
                for (postSnapshot in snapshot.children) {
                    val booking = postSnapshot.getValue(Booking::class.java)
                    if (booking != null) {
                        myRequests.add(booking)
                    }
                }
                // Sort newest on top
                myRequests.reverse()
                myRequestsAdapter.updateEvents(myRequests)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun seedFirebaseDummyData() {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // If database has very few items, add 4 standard demo items
                if (snapshot.childrenCount < 2) {
                    val d1 = Booking(database.push().key!!, today, "09:00 AM", "Morning Yoga", "Approved")
                    val d2 = Booking(database.push().key!!, today, "01:00 PM", "Community Lunch", "Pending")
                    val d3 = Booking(database.push().key!!, today, "04:00 PM", "Dance Rehearsal", "Rejected")
                    val d4 = Booking(database.push().key!!, "25/12/2024", "10:00 AM", "Christmas Event", "Approved")
                    
                    database.child(d1.id).setValue(d1)
                    database.child(d2.id).setValue(d2)
                    database.child(d3.id).setValue(d3)
                    database.child(d4.id).setValue(d4)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun loadMaintenanceItems() {
        val dao = AppDatabase.getDatabase(this).maintenanceDao()
        lifecycleScope.launch {
            val items = dao.getAllItems()
            maintenanceAdapter.updateItems(items)
        }
    }

    private fun donateToItem(item: MaintenanceItem) {
        val dao = AppDatabase.getDatabase(this).maintenanceDao()
        val updatedItem = item.copy(collectedAmount = item.collectedAmount + 100)
        lifecycleScope.launch {
            dao.updateItem(updatedItem)
            loadMaintenanceItems()
        }
    }

    private fun prepopulateDatabaseIfNeeded() {
        val dao = AppDatabase.getDatabase(this).maintenanceDao()
        lifecycleScope.launch {
            val items = dao.getAllItems()
            if (items.isEmpty()) {
                dao.insertItem(MaintenanceItem(name = "Ceiling Fan", targetAmount = 2500.0, collectedAmount = 900.0))
                dao.insertItem(MaintenanceItem(name = "LED Bulbs (10x)", targetAmount = 1500.0, collectedAmount = 600.0))
                dao.insertItem(MaintenanceItem(name = "Wall Paint", targetAmount = 5000.0, collectedAmount = 1800.0))
                loadMaintenanceItems()
            }
        }
    }
}