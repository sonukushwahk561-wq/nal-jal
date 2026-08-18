package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "beneficiaries")
data class Beneficiary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val consumerNumber: String, // e.g., "NJ-1001"
    val name: String,           // e.g., "रमेश शर्मा"
    val mobileNumber: String,   // e.g., "9876543210"
    val wardOrAddress: String,  // e.g., "वार्ड क्र. 02, नया टोला"
    val monthlyFee: Double = 50.0,
    val registrationDate: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)
