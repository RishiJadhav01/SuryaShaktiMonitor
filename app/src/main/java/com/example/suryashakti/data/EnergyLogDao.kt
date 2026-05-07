package com.example.suryashakti.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyLogDao {
    @Insert
    suspend fun insertLog(log: EnergyLog)

    @Query("SELECT SUM(netSavings) FROM energy_logs WHERE timestamp >= :thirtyDaysAgo")
    fun getThirtyDaySavings(thirtyDaysAgo: Long): Flow<Float?>
    
    @Query("SELECT * FROM energy_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<EnergyLog>>
}
