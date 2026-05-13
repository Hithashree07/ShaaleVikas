package com.shaalevikas.app.models

data class Donation(
    val id: String = "",
    val needId: String = "",
    val needTitle: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val donorCity: String = "",
    val amount: Double = 0.0,
    val message: String = "",
    val donationType: String = "Funds",  // Funds, Items, Volunteer
    val status: String = "Pending",    // Pending, Fulfilled
    val createdAt: Long = System.currentTimeMillis()
)
