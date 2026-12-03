package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object LeadStatus {
    const val NEW = "NEW"
    const val CONTACTED = "CONTACTED"
    const val VISIT_SCHEDULED = "VISIT_SCHEDULED"
    const val CLOSED = "CLOSED"
}

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val plotId: Long,
    val plotTitle: String,
    val plotCode: String,
    val buyerName: String,
    val buyerPhone: String,
    val buyerEmail: String,
    val purpose: String,
    val budgetNote: String,
    val status: String = LeadStatus.NEW,
    val unlockedContact: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
