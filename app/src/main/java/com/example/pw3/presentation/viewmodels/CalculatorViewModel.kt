package com.example.pw3.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw3.data.models.CalculatorInputData
import com.example.pw3.domain.CalculationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel : ViewModel() {

    private val calculationEngine = CalculationEngine()

    // Стан вхідних даних
    private val _inputData = MutableStateFlow(CalculatorInputData())
    val inputData: StateFlow<CalculatorInputData> = _inputData.asStateFlow()

    // Стан результатів обчислень
    private val _calculationResults = MutableStateFlow<Map<String, Any>>(emptyMap())
    val calculationResults: StateFlow<Map<String, Any>> = _calculationResults.asStateFlow()

    // Стан завантаження
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Функції для оновлення базових коефіцієнтів
    fun updateNominalEfficCoefEp(value: Double) {
        _inputData.value = _inputData.value.copy(nominalEfficCoefEp = value)
    }

    fun updateLoadPowerCoef(value: Double) {
        _inputData.value = _inputData.value.copy(loadPowerCoef = value)
    }

    fun updateLoadVoltage(value: Double) {
        _inputData.value = _inputData.value.copy(loadVoltage = value)
    }

    // Функції для оновлення списків
    fun updateNumberOfEp(index: Int, value: Int) {
        val newList = _inputData.value.numberOfEps.toMutableList()
        if (index < newList.size) {
            newList[index] = value
            _inputData.value = _inputData.value.copy(numberOfEps = newList)
        }
    }

    fun updateNominalPowerOfEp(index: Int, value: Double) {
        val newList = _inputData.value.nominalPowerOfEps.toMutableList()
        if (index < newList.size) {
            newList[index] = value
            _inputData.value = _inputData.value.copy(nominalPowerOfEps = newList)
        }
    }

    fun updateCoefUsing(index: Int, value: Double) {
        val newList = _inputData.value.coefUsings.toMutableList()
        if (index < newList.size) {
            newList[index] = value
            _inputData.value = _inputData.value.copy(coefUsings = newList)
        }
    }

    fun updateReactivePowerCoef(index: Int, value: Double) {
        val newList = _inputData.value.reactivePowerCoefs.toMutableList()
        if (index < newList.size) {
            newList[index] = value
            _inputData.value = _inputData.value.copy(reactivePowerCoefs = newList)
        }
    }

    // Функція для виконання розрахунків
    fun performCalculations() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val currentData = _inputData.value
                val results = calculationEngine.performCalculations(
                    nominalEfficCoefEp = currentData.nominalEfficCoefEp,
                    loadPowerCoef = currentData.loadPowerCoef,
                    loadVoltage = currentData.loadVoltage,
                    numberOfEps = currentData.numberOfEps,
                    nominalPowerOfEps = currentData.nominalPowerOfEps,
                    coefUsings = currentData.coefUsings,
                    reactivePowerCoefs = currentData.reactivePowerCoefs
                )

                _calculationResults.value = results
            } catch (e: Exception) {
                // Обробка помилок
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Функція для скидання до початкових значень
    fun resetToDefaults() {
        _inputData.value = CalculatorInputData()
        _calculationResults.value = emptyMap()
    }
}