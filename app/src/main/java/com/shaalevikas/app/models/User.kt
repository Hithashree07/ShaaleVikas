package com.shaalevikas.app.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val city: String = "",
    val role: String = "Alumni",   // Alumni, Headmaster, Admin
    val totalDonated: Double = 0.0,
    val donationCount: Int = 0,
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
