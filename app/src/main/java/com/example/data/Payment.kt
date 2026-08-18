package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val receiptNumber: String,      // "REC-20260808-1001"
    val beneficiaryId: Long,
    val beneficiaryName: String,
    val consumerNumber: String,
    val amountPaid: Double,
    val monthsPaidCount: Int,
    val coveredMonthsText: String,  // e.g., "जून 2026, जुलाई 2026"
    val paymentDate: Long = System.currentTimeMillis(),
    val paymentMethod: String = "CASH", // "CASH", "UPI", "QR"
    val collectorName: String = "कलेक्टर संतोष",
    val collectorRole: String = "COLLECTOR",
    val remainingDuesAfterPayment: Double = 0.0,
    val notes: String? = null
)
