package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "service_bookings")
data class ServiceBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val jobCode: String,
    val serviceCategory: String,
    val serviceTitle: String,
    val urgency: String,
    val preferredDate: String,
    val timeSlot: String,
    val customerName: String,
    val customerPhone: String,
    val address: String,
    val issueNotes: String,
    val estimatedFee: Int,
    val finalAmount: Int? = null,
    val status: String,
    val technicianName: String = "Assigning technician",
    val etaText: String = "Pending confirmation",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quote_requests")
data class QuoteRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val quoteCode: String,
    val projectType: String,
    val propertyType: String,
    val unitCount: Int,
    val budgetPreference: String,
    val timeline: String,
    val customerName: String,
    val customerPhone: String,
    val address: String,
    val scopeDescription: String,
    val estimatedMin: Int,
    val estimatedMax: Int,
    val offeredAmount: Int? = null,
    val ownerNotes: String = "",
    val status: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "status_events",
    foreignKeys = [
        ForeignKey(
            entity = ServiceBookingEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookingId")]
)
data class StatusEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookingId: Long,
    val status: String,
    val message: String,
    val updatedBy: String,
    val timestamp: Long = System.currentTimeMillis()
)
