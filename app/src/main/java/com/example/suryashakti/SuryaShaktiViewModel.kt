package com.example.suryashakti

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.suryashakti.data.AppDatabase
import com.example.suryashakti.data.EnergyLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.random.Random

class SuryaShaktiViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).energyLogDao()

    private val _thirtyDaySavings = MutableStateFlow(0f)
    val thirtyDaySavings: StateFlow<Float> = _thirtyDaySavings.asStateFlow()

    private val _currentSolarRatio = MutableStateFlow(0f)
    val currentSolarRatio: StateFlow<Float> = _currentSolarRatio.asStateFlow()

    private val _peakSuggestion = MutableStateFlow<String?>(null)
    val peakSuggestion: StateFlow<String?> = _peakSuggestion.asStateFlow()

    private val RATE_PER_UNIT = 8.0f // ₹8 per kWh

    init {
        viewModelScope.launch {
            val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            dao.getThirtyDaySavings(thirtyDaysAgo).collectLatest { savings ->
                _thirtyDaySavings.value = savings ?: 0f
            }
        }
    }

    fun submitLog(generationText: String, consumptionText: String) {
        val generation = generationText.toFloatOrNull() ?: 0f
        val consumption = consumptionText.toFloatOrNull() ?: 0f

        if (generation == 0f && consumption == 0f) return

        val netSavings = if (generation > 0) {
             // Over-generation scenarios: Export to grid
             // Assuming total generation reduces the bill directly by RATE_PER_UNIT
             generation * RATE_PER_UNIT
        } else {
             0f
        }

        // Calculate Solar vs Grid Ratio
        val totalEnergy = generation + consumption
        val ratio = if (totalEnergy > 0) generation / totalEnergy else 0f
        _currentSolarRatio.value = ratio

        // Check for peak suggestion
        if (generation > 15f) { // Arbitrary high generation threshold
            _peakSuggestion.value = "High Sun: Ideal time for heavy appliances."
        } else {
            _peakSuggestion.value = null
        }

        viewModelScope.launch {
            dao.insertLog(
                EnergyLog(
                    timestamp = System.currentTimeMillis(),
                    generationKwh = generation,
                    consumptionKwh = consumption,
                    netSavings = netSavings
                )
            )
        }
    }

    fun simulateWeather(isSunny: Boolean): String {
        return if (isSunny) {
            String.format("%.1f", Random.nextFloat() * 10 + 15) // 15-25 kWh
        } else {
            String.format("%.1f", Random.nextFloat() * 5 + 2) // 2-7 kWh
        }
    }
}
