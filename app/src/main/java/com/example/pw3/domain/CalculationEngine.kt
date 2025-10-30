package com.example.pw3.domain

import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.sqrt

class CalculationEngine {

    /**
     * Основна функція для виконання всіх розрахунків
     */
    fun performCalculations(
        nominalEfficCoefEp: Double,
        loadPowerCoef: Double,
        loadVoltage: Double,
        numberOfEps: List<Int>,
        nominalPowerOfEps: List<Double>,
        coefUsings: List<Double>,
        reactivePowerCoefs: List<Double>
    ): Map<String, Any> {

        // Результати розрахунку 3.1 (n * P)
        val results31 = mutableListOf<Double>()

        // Розрахунок 3.1 для кожної групи
        for (i in numberOfEps.indices) {
            val result = calculate31(numberOfEps[i], nominalPowerOfEps[i])
            results31.add(result)
        }

        // Сума перших 8 результатів 3.1
        val resultsCount31First8 = results31.take(8).sum()

        // Розрахунок 3.2
        val resultList32 = results31.map { result ->
            val calculate = result / (sqrt(3.0) * loadVoltage * loadPowerCoef * nominalEfficCoefEp)
            String.format("%.1f", calculate).toDouble()
        }

        // Розрахунок списку 4.1 (n * P * kв)
        val result41List = mutableListOf<Double>()
        for (i in results31.indices) {
            if (i < coefUsings.size) {
                result41List.add(String.format("%.1f", results31[i] * coefUsings[i]).toDouble())
            }
        }

        // Сума n * P * kв для перших 8
        val result41Sum = result41List.take(8).sum()

        // Розрахунок множення на коефіцієнти реактивної потужності
        val resultMultOnReactivePowerCoefs = mutableListOf<Double>()
        for (i in 0 until minOf(reactivePowerCoefs.size, result41List.size)) {
            resultMultOnReactivePowerCoefs.add(
                String.format("%.2f", reactivePowerCoefs[i] * result41List[i]).toDouble()
            )
        }

        // Сума реактивних потужностей для перших 8
        val sumMultOnReactivePower = resultMultOnReactivePowerCoefs.take(8).sum()

        // Розрахунок n * P^2
        val resultPowNumberEpMultOnNominalPower = mutableListOf<Double>()
        for (i in numberOfEps.indices) {
            resultPowNumberEpMultOnNominalPower.add(numberOfEps[i] * nominalPowerOfEps[i].pow(2))
        }

        // Сума n * P^2 для перших 8
        val sumPowNumberEpMultOnNominalPower = resultPowNumberEpMultOnNominalPower.take(8).sum()

        // Розрахунки 4.2 - 4.7
        val result42 = ceil(resultsCount31First8.pow(2) / sumPowNumberEpMultOnNominalPower)
        val result43 = 1.25
        val result44 = result43 * result41Sum
        val result45 = result43 * String.format("%.3f", sumMultOnReactivePower).toDouble()
        val result46 = sqrt(result44.pow(2) + result45.pow(2))
        val result47 = result44 / loadVoltage

        // Кількість приладів в ШР1
        val resultsEpCount = numberOfEps.take(8).sum()

        // Розрахунки 6.1 - 6.7
        val result61 = 752.0 / 2330.0
        val result62 = 2330.0.pow(2) / 96388.0
        val result63 = 0.7
        val result64 = result63 * 752.0
        val result65 = result63 * 657.0
        val result66 = sqrt(result64.pow(2) + result65.pow(2))
        val result67 = result64 / loadVoltage

        // Результат count_4_1
        val resultsCount41 = result41Sum / resultsCount31First8

        return mapOf(
            "results_3_1" to results31,
            "results_ep_count" to resultsEpCount,
            "results_count_3_1_first_8" to resultsCount31First8,
            "results_count_4_1" to String.format("%.2f", resultsCount41).toDouble(),
            "result_4_1_list" to result41List,
            "result_4_1_sum" to String.format("%.2f", result41Sum).toDouble(),
            "result_mult_on_reactive_power_coefs" to resultMultOnReactivePowerCoefs,
            "sum_mult_on_reactive_power" to sumMultOnReactivePower.toInt(),
            "result_pow_number_ep_mult_on_nominal_power" to resultPowNumberEpMultOnNominalPower,
            "sum_pow_number_ep_mult_on_nominal_power" to sumPowNumberEpMultOnNominalPower,
            "result_4_2" to result42.toInt(),
            "result_4_3" to result43,
            "result_4_4" to String.format("%.2f", result44).toDouble(),
            "result_4_5" to String.format("%.2f", result45).toDouble(),
            "result_4_6" to String.format("%.2f", result46).toDouble(),
            "result_4_7" to String.format("%.2f", result47).toDouble(),
            "result_list_3_2" to resultList32,
            "result_6_1" to String.format("%.2f", result61).toDouble(),
            "result_6_2" to String.format("%.2f", result62).toDouble(),
            "result_6_3" to String.format("%.2f", result63).toDouble(),
            "result_6_4" to String.format("%.2f", result64).toDouble(),
            "result_6_5" to String.format("%.2f", result65).toDouble(),
            "result_6_6" to String.format("%.2f", result66).toDouble(),
            "result_6_7" to String.format("%.2f", result67).toDouble()
        )
    }

    /**
     * Розрахунок 3.1: n * P
     */
    private fun calculate31(numberOfEp: Int, nominalPowerOfEp: Double): Double {
        return numberOfEp * nominalPowerOfEp
    }
}