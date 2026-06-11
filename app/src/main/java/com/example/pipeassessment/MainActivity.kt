package com.example.pipeassessment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PipeAssessmentApp()
        }
    }
}

private enum class Screen {
    Methods,
    Ovality
}

@Composable
fun PipeAssessmentApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var screen by remember { mutableStateOf(Screen.Methods) }

            when (screen) {
                Screen.Methods -> MethodsScreen(onOvalityClick = { screen = Screen.Ovality })
                Screen.Ovality -> OvalityScreen(onBack = { screen = Screen.Methods })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MethodsScreen(onOvalityClick: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Методы оценки") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onOvalityClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Овальность")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OvalityScreen(onBack: () -> Unit) {
    var maxDiameter by remember { mutableStateOf("") }
    var minDiameter by remember { mutableStateOf("") }
    var nominalThickness by remember { mutableStateOf("") }
    var actualThickness by remember { mutableStateOf("") }
    var outsideDiameter by remember { mutableStateOf("") }
    var pressure by remember { mutableStateOf("") }
    var temperatureDelta by remember { mutableStateOf("-35") }
    var selectedStrength by remember { mutableStateOf(StrengthClass.K52) }
    var result by remember { mutableStateOf<OvalityResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Овальность") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp)) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NumberField("Dmax, мм", maxDiameter) { maxDiameter = it }
            NumberField("Dmin, мм", minDiameter) { minDiameter = it }
            NumberField("tн, мм", nominalThickness) { nominalThickness = it }
            NumberField("tф, мм", actualThickness) { actualThickness = it }
            NumberField("Dн, мм", outsideDiameter) { outsideDiameter = it }
            NumberField("p, МПа", pressure) { pressure = it }
            NumberField("Δt, °C", temperatureDelta) { temperatureDelta = it }

            Text("Класс прочности", style = MaterialTheme.typography.titleMedium)
            StrengthClass.entries.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { strength ->
                        val selected = strength == selectedStrength
                        if (selected) {
                            Button(onClick = { selectedStrength = strength }) {
                                Text(strength.label)
                            }
                        } else {
                            OutlinedButton(onClick = { selectedStrength = strength }) {
                                Text(strength.label)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val input = parseInput(
                        maxDiameter = maxDiameter,
                        minDiameter = minDiameter,
                        nominalThickness = nominalThickness,
                        actualThickness = actualThickness,
                        outsideDiameter = outsideDiameter,
                        pressure = pressure,
                        temperatureDelta = temperatureDelta,
                        selectedStrength = selectedStrength
                    )

                    if (input == null) {
                        error = "Заполните все поля положительными числами."
                        result = null
                    } else {
                        runCatching { OvalityCalculator.calculate(input) }
                            .onSuccess {
                                error = null
                                result = it
                            }
                            .onFailure {
                                error = "Проверьте исходные данные."
                                result = null
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Рассчитать")
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            result?.let { OvalityResultCard(it) }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun OvalityResultCard(result: OvalityResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val verdict = if (result.repairable) "Ремонтопригоден" else "Вырезать"
            Text(verdict, style = MaterialTheme.typography.headlineSmall)
            Text("Фактическая овальность: ${result.actualOvality.format()} %")
            Text("Допустимая овальность: ${result.allowedOvality.format()} %")
            Text("β: ${result.beta.format()}")
            Text("σкц: ${result.hoopStressMpa.format()} МПа")
            Text("σн: ${result.normativeStressMpa.format()} МПа")
            if (result.repairable) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Ремонт: выправление безударными разжимными устройствами гидравлического типа с обязательным местным подогревом.")
            }
        }
    }
}

private fun parseInput(
    maxDiameter: String,
    minDiameter: String,
    nominalThickness: String,
    actualThickness: String,
    outsideDiameter: String,
    pressure: String,
    temperatureDelta: String,
    selectedStrength: StrengthClass
): OvalityInput? {
    fun String.toNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
    val maxDiameterValue = maxDiameter.toNumber() ?: return null
    val minDiameterValue = minDiameter.toNumber() ?: return null
    val nominalThicknessValue = nominalThickness.toNumber() ?: return null
    val actualThicknessValue = actualThickness.toNumber() ?: return null
    val outsideDiameterValue = outsideDiameter.toNumber() ?: return null
    val pressureValue = pressure.toNumber() ?: return null
    val temperatureDeltaValue = temperatureDelta.replace(',', '.').toDoubleOrNull() ?: return null

    return OvalityInput(
        maxDiameterMm = maxDiameterValue,
        minDiameterMm = minDiameterValue,
        nominalThicknessMm = nominalThicknessValue,
        actualThicknessMm = actualThicknessValue,
        outsideDiameterMm = outsideDiameterValue,
        pressureMpa = pressureValue,
        temperatureDeltaC = temperatureDeltaValue,
        yieldLimitMpa = selectedStrength.yieldLimitMpa
    )
}

private fun Double.format(): String = String.format(Locale.forLanguageTag("ru-RU"), "%.3f", this)
