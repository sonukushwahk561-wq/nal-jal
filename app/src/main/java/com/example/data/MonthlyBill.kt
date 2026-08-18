package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_bills")
data class MonthlyBill(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val beneficiaryId: Long,
    val billMonth: String,       // "YYYY-MM" e.g., "2026-06"
    val monthLabel: String,      // "जून 2026"
    val amount: Double,          // e.g., 50.0
    val isPaid: Boolean = false,
    val paidAmount: Double = 0.0,
    val paidDate: Long? = null,
    val receiptNumber: String? = null
)
