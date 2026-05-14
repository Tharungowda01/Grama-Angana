package com.example.gramaangana.models

data class Booking(
    val id: String = "",
    val date: String = "",
    val time: String = "",
    val purpose: String = "",
    val status: String = "Pending" // Pending, Approved, Rejected
)
