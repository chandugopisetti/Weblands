package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object PlotStatus {
    const val APPROVED = "APPROVED"
    const val PENDING = "PENDING"
    const val SOLD = "SOLD"
    const val REJECTED = "REJECTED"
}

@Entity(tableName = "plots")
data class PlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val plotCode: String,
    val title: String,
    val locality: String,
    val city: String,
    val areaSqYards: Double,
    val pricePerSqYard: Double,
    val dimensions: String,
    val facing: String,
    val roadWidthFt: Int,
    val approvalType: String,
    val plotCategory: String,
    val isCornerPlot: Boolean,
    val isFeatured: Boolean,
    val isSaved: Boolean = false,
    val status: String = PlotStatus.APPROVED,
    val description: String,
    val amenities: String,
    val ownerName: String,
    val ownerPhone: String,
    val ownerEmail: String,
    val imageKey: String,
    val mapX: Float,
    val mapY: Float,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val totalPrice: Double
        get() = areaSqYards * pricePerSqYard

    val areaSqFeet: Double
        get() = areaSqYards * 9.0

    val amenityList: List<String>
        get() = amenities.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
