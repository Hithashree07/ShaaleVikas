package com.shaalevikas.app.models

data class Need(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val costEstimate: Double = 0.0,
    val fundsCollected: Double = 0.0,
    val status: String = "Open",       // Open, In Progress, Completed
    val priority: String = "Medium",   // High, Medium, Low
    val imageUrl: String = "",
    val afterImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progressPercent: Int
        get() = if (costEstimate > 0) ((fundsCollected / costEstimate) * 100).toInt().coerceIn(0, 100) else 0
}
