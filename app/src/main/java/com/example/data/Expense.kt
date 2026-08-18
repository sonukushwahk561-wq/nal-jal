package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String,       // "PIPE_REPAIR", "ELECTRICITY_BILL", "MOTOR_MAINTENANCE", "MISC"
    val categoryLabel: String,  // "पाइप मरम्मत", "बिजली बिल", "मोटर रख-रखाव", "अन्य खर्च"
    val title: String,          // e.g., "मुख्य लाइन लीकेज मरम्मत"
    val amount: Double,
    val expenseDate: Long = System.currentTimeMillis(),
    val paidTo: String = "",    // "राजू प्लंबर"
    val notes: String? = null
)
