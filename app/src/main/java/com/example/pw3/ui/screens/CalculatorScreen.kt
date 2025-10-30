package com.example.pw3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw3.presentation.viewmodels.CalculatorViewModel
import com.example.pw3.ui.components.*
import kotlin.collections.get

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val inputData by viewModel.inputData.collectAsState()
    val calculationResults by viewModel.calculationResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок
        Text(
            text = "Калькулятор для розрахунку електричних навантажень об'єктів",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        LazyColumn {
            item {
                // Заголовки таблиці
                TableHeaders()
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Рядки з групами приладів
            items(10) { index ->
                DeviceGroupRow(
                    groupIndex = index,
                    inputData = inputData,
                    calculationResults = calculationResults,
                    viewModel = viewModel
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Підсумкові рядки
                SummaryRows(calculationResults)

                Spacer(modifier = Modifier.height(16.dp))

                // Кнопка розрахунку
                CalculateButton(
                    onClick = { viewModel.performCalculations() },
                    isLoading = isLoading
                )
            }
        }
    }
}

@Composable
private fun TableHeaders() {
    val headers = listOf(
        "Найменування ЕП",
        "η",
        "cos φ",
        "Uном, кВ",
        "n, шт",
        "Рном, кВт",
        "n⋅Рном",
        "Кв",
        "tg φ",
        "n⋅Рном⋅Кв, кВт",
        "n⋅Рном⋅Кв⋅tg φ, кВАр",
        "n⋅Р²",
        "nᵉ",
        "Кр",
        "Ррасч, кВт",
        "Qрасч, кВАр",
        "Sрасч, кВА",
        "Iрасч, А"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(headers) { header ->
            Card(
                modifier = Modifier
                    .width(100.dp)
                    .height(50.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = header,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceGroupRow(
    groupIndex: Int,
    inputData: com.example.pw3.data.models.CalculatorInputData,
    calculationResults: Map<String, Any>,
    viewModel: CalculatorViewModel
) {
    val groupNames = listOf(
        "ШР-1\nШліфувальні верстати (1-4)",
        "ШР-1\nСвердлильні верстати (5-6)",
        "ШР-1\nФугувальні верстати (9-12)",
        "ШР-1\nЦиркулярна пила (13)",
        "ШР-1\nПрес (16)",
        "ШР-1\nПолірувальні верстати (24)",
        "ШР-1\nФрезерні верстати (26-27)",
        "ШР-1\nВентилядори (36)",
        "всього ШР 1",
        "всього ШР 2",
        "всього ШР 3"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            // Назва групи
            Card(
                modifier = Modifier
                    .width(150.dp)
                    .height(70.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (groupIndex < groupNames.size) groupNames[groupIndex] else "ШР ${groupIndex + 1}",
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Коефіцієнт ефективності
        item {
            InputField(
                label = "η",
                value = inputData.nominalEfficCoefEp.toString(),
                onValueChange = { value ->
                    value.toDoubleOrNull()?.let {
                        viewModel.updateNominalEfficCoefEp(it)
                    }
                },
                modifier = Modifier.width(100.dp)
            )
        }

        // cos φ
        item {
            InputField(
                label = "cos φ",
                value = inputData.loadPowerCoef.toString(),
                onValueChange = { value ->
                    value.toDoubleOrNull()?.let {
                        viewModel.updateLoadPowerCoef(it)
                    }
                },
                modifier = Modifier.width(100.dp)
            )
        }

        // Напруга
        item {
            InputField(
                label = "Uном, кВ",
                value = inputData.loadVoltage.toString(),
                onValueChange = { value ->
                    value.toDoubleOrNull()?.let {
                        viewModel.updateLoadVoltage(it)
                    }
                },
                modifier = Modifier.width(100.dp)
            )
        }

        // Кількість приладів
        item {
            if (groupIndex < inputData.numberOfEps.size) {
                InputField(
                    label = "n, шт",
                    value = inputData.numberOfEps[groupIndex].toString(),
                    onValueChange = { value ->
                        value.toIntOrNull()?.let {
                            viewModel.updateNumberOfEp(groupIndex, it)
                        }
                    },
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.width(100.dp)
                )
            }
        }

        // Номінальна потужність
        item {
            if (groupIndex < inputData.nominalPowerOfEps.size) {
                InputField(
                    label = "Рном, кВт",
                    value = inputData.nominalPowerOfEps[groupIndex].toString(),
                    onValueChange = { value ->
                        value.toDoubleOrNull()?.let {
                            viewModel.updateNominalPowerOfEp(groupIndex, it)
                        }
                    },
                    modifier = Modifier.width(100.dp)
                )
            }
        }

        // Результат n⋅Рном
        item {
            val result31 = (calculationResults["results_3_1"] as? List<*>)
                ?.getOrNull(groupIndex)?.toString() ?: "-"
            ResultField(
                value = result31,
                modifier = Modifier.width(100.dp)
            )
        }

        // Коефіцієнт використання
        item {
            if (groupIndex < inputData.coefUsings.size) {
                InputField(
                    label = "Кв",
                    value = inputData.coefUsings[groupIndex].toString(),
                    onValueChange = { value ->
                        value.toDoubleOrNull()?.let {
                            viewModel.updateCoefUsing(groupIndex, it)
                        }
                    },
                    modifier = Modifier.width(100.dp)
                )
            }
        }

        // tg φ
        item {
            if (groupIndex < inputData.reactivePowerCoefs.size) {
                InputField(
                    label = "tg φ",
                    value = inputData.reactivePowerCoefs[groupIndex].toString(),
                    onValueChange = { value ->
                        value.toDoubleOrNull()?.let {
                            viewModel.updateReactivePowerCoef(groupIndex, it)
                        }
                    },
                    modifier = Modifier.width(100.dp)
                )
            }
        }

        // Результати розрахунків
        val resultFields = listOf(
            "result_4_1_list",
            "result_mult_on_reactive_power_coefs",
            "result_pow_number_ep_mult_on_nominal_power",
            "result_4_2",
            "result_4_3",
            "result_4_4",
            "result_4_5",
            "result_4_6",
            "result_4_7"
        )

        items(resultFields) { fieldName ->
            val value = when (val result = calculationResults[fieldName]) {
                is List<*> -> result.getOrNull(groupIndex)?.toString() ?: "-"
                is Number -> if (groupIndex == 0) result.toString() else "-"
                else -> "-"
            }

            ResultField(
                value = value,
                modifier = Modifier.width(100.dp)
            )
        }
    }
}

@Composable
private fun SummaryRows(
    calculationResults: Map<String, Any>
) {
    val summaryData = listOf(
        "results_ep_count" to "Кількість приладів:",
        "results_count_3_1_first_8" to "n * Pн, кВт:",
        "results_count_4_1" to "Kв:",
        "result_4_1_sum" to "n * Pн * Kв, кВт:",
        "sum_mult_on_reactive_power" to "n * Pн * Kв * tan, квар:",
        "sum_pow_number_ep_mult_on_nominal_power" to "Сума n⋅P²:",
        "result_6_1" to "Сума Кв:",
        "result_6_2" to "Сума n^e:",
        "result_6_3" to "Сума Кр:",
        "result_6_4" to "Сума Рр:",
        "result_6_5" to "Сума Qр:",
        "result_6_6" to "Сума Sp:",
        "result_6_7" to "Сума Ір:"
    )

    summaryData.forEach { (key, label) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = calculationResults[key]?.toString() ?: "-",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}