package com.example.pw3.data.models

data class CalculatorInputData(
    // Базові коефіцієнти
    val nominalEfficCoefEp: Double = 0.92,
    val loadPowerCoef: Double = 0.9,
    val loadVoltage: Double = 0.38,

    // Кількість приладів для кожної групи (EP1-EP10)
    val numberOfEps: List<Int> = listOf(4, 2, 4, 1, 1, 1, 2, 1, 2, 2),

    // Номінальна потужність для кожної групи
    val nominalPowerOfEps: List<Double> = listOf(
        20.0, 14.0, 42.0, 36.0, 20.0, 40.0, 32.0, 20.0, 100.0, 120.0
    ),

    // Коефіцієнти використання
    val coefUsings: List<Double> = listOf(
        0.15, 0.12, 0.15, 0.3, 0.5, 0.2, 0.2, 0.65, 0.2, 0.8
    ),

    // Коефіцієнти реактивної потужності
    val reactivePowerCoefs: List<Double> = listOf(
        1.33, 1.0, 1.33, 1.52, 0.75, 1.0, 1.0, 0.75, 3.0
    )
)

data class CalculationResults(
    // Результати розрахунку 3.1 (n * P)
    val results31: List<Double> = emptyList(),

    // Результати розрахунку 3.2
    val resultList32: List<Double> = emptyList(),

    // Кількість приладів в групі ШР1
    val resultsEpCount: Int = 0,

    // Сума перших 8 результатів 3.1
    val resultsCount31First8: Double = 0.0,

    // Результат 4.1
    val resultsCount41: Double = 0.0,

    // Список результатів 4.1 для кожної групи
    val result41List: List<Double> = emptyList(),

    // Сума результатів 4.1
    val result41Sum: Double = 0.0,

    // Результати множення на коефіцієнти реактивної потужності
    val resultMultOnReactivePowerCoefs: List<Double> = emptyList(),

    // Сума реактивних потужностей
    val sumMultOnReactivePower: Double = 0.0,

    // Результат n * P^2
    val resultPowNumberEpMultOnNominalPower: List<Double> = emptyList(),

    // Сума n * P^2
    val sumPowNumberEpMultOnNominalPower: Double = 0.0,

    // Результати 4.2 - 4.7
    val result42: Double = 0.0, // Ne
    val result43: Double = 1.25, // Kp
    val result44: Double = 0.0,
    val result45: Double = 0.0,
    val result46: Double = 0.0,
    val result47: Double = 0.0,

    // Результати 6.1 - 6.7
    val result61: Double = 0.0,
    val result62: Double = 0.0,
    val result63: Double = 0.7,
    val result64: Double = 0.0,
    val result65: Double = 0.0,
    val result66: Double = 0.0,
    val result67: Double = 0.0
)