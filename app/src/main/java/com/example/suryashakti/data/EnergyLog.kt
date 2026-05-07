package com.example.suryashakti.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "energy_logs")
data class EnergyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val generationKwh: Float,
    val consumptionKwh: Float,
    val netSavings: Float // Based on per-unit rate (generation - consumption) * rate if generation > consumption, else 0 or negative
)
