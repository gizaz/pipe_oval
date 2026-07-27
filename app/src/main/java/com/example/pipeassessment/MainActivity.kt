package com.example.pipeassessment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PipeAssessmentApp() }
    }
}

private enum class Screen {
    Methods,
    Ovality,
    SurfaceDefects,
    Dents
}

@Composable
fun PipeAssessmentApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var screen by remember { mutableStateOf(Screen.Methods) }

            when (screen) {
                Screen.Methods -> MethodsScreen(
                    onOvalityClick = { screen = Screen.Ovality },
                    onSurfaceDefectsClick = { screen = Screen.SurfaceDefects },
                    onDentsClick = { screen = Screen.Dents }
                )
                Screen.Ovality -> OvalityScreen(onBack = { screen = Screen.Methods })
                Screen.SurfaceDefects -> SurfaceDefectsScreen(onBack = { screen = Screen.Methods })
                Screen.Dents -> DentsScreen(onBack = { screen = Screen.Methods })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MethodsScreen(
    onOvalityClick: () -> Unit,
    onSurfaceDefectsClick: () -> Unit,
    onDentsClick: () -> Unit
) {
    var showAboutDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.methods_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
        )
        PageLogo(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            alpha = 0.55f
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Методы оценки") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.35f),
                        titleContentColor = Color.White
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Button(onClick = onOvalityClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Овальность")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onSurfaceDefectsClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Поверхностные дефекты")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onDentsClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Вмятины")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showAboutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("О приложении", color = Color.White)
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("О приложении") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Авторы:")
                    Text("Курган К.А., телефон 53-010")
                    Text("Гиззатуллин И.З., телефон 53-069")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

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

    MethodPage(title = "Овальность", onBack = onBack) {
        NumberField("Dmax, мм", maxDiameter) { maxDiameter = it }
        NumberField("Dmin, мм", minDiameter) { minDiameter = it }
        NumberField("tн, мм", nominalThickness) { nominalThickness = it }
        NumberField("tф, мм", actualThickness) { actualThickness = it }
        NumberField("Dн, мм", outsideDiameter) { outsideDiameter = it }
        NumberField("p, МПа", pressure) { pressure = it }
        NumberField("Δt, °C", temperatureDelta) { temperatureDelta = it }
        OptionGroup("Класс прочности", StrengthClass.entries, selectedStrength, { it.label }) { selectedStrength = it }

        Button(
            onClick = {
                val input = parseOvalityInput(maxDiameter, minDiameter, nominalThickness, actualThickness, outsideDiameter, pressure, temperatureDelta, selectedStrength)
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

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { OvalityResultCard(it) }
    }
}

@Composable
private fun SurfaceDefectsScreen(onBack: () -> Unit) {
    var depth by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var nominalThickness by remember { mutableStateOf("") }
    var actualThickness by remember { mutableStateOf("") }
    var outsideDiameter by remember { mutableStateOf("") }
    var pressure by remember { mutableStateOf("") }
    var strengthClass by remember { mutableStateOf(StrengthClass.K52) }
    var category by remember { mutableStateOf(PipelineCategory.I) }
    var diameterGroup by remember { mutableStateOf(DiameterGroup.From600To1000) }
    var pipeKind by remember { mutableStateOf(PipeKind.FullAutomaticControl) }
    var defectType by remember { mutableStateOf(DefectType.Corrosion) }
    var result by remember { mutableStateOf<SurfaceDefectResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    MethodPage(title = "Поверхностные дефекты", onBack = onBack) {
        NumberField("d, глубина дефекта, мм", depth) { depth = it }
        NumberField("L, длина дефекта, мм", length) { length = it }
        NumberField("L1, ширина дефекта, мм", width) { width = it }
        NumberField("tн, номинальная толщина, мм", nominalThickness) { nominalThickness = it }
        NumberField("tф, фактическая толщина, мм", actualThickness) { actualThickness = it }
        NumberField("Dн, наружный диаметр, мм", outsideDiameter) { outsideDiameter = it }
        NumberField("p, рабочее давление, МПа", pressure) { pressure = it }
        OptionGroup("Класс прочности", StrengthClass.entries, strengthClass, { it.label }) { strengthClass = it }
        OptionGroup("Категория участка", PipelineCategory.entries, category, { it.label }) { category = it }
        OptionGroup("Диаметр трубопровода", DiameterGroup.entries, diameterGroup, { it.label }) { diameterGroup = it }
        OptionGroup("Характеристика трубы", PipeKind.entries, pipeKind, { it.label }) { pipeKind = it }
        OptionGroup("Тип дефекта", DefectType.entries, defectType, { it.label }) { defectType = it }

        Button(
            onClick = {
                val input = parseSurfaceDefectInput(depth, length, width, nominalThickness, actualThickness, outsideDiameter, pressure, strengthClass, category, diameterGroup, pipeKind, defectType)
                if (input == null) {
                    error = "Заполните все поля корректными числами."
                    result = null
                } else {
                    runCatching { SurfaceDefectCalculator.calculate(input) }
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

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { SurfaceDefectResultCard(it) }
    }
}

@Composable
private fun DentsScreen(onBack: () -> Unit) {
    var depth by remember { mutableStateOf("") }
    var lengthAlongAxis by remember { mutableStateOf("") }
    var widthAcrossAxis by remember { mutableStateOf("") }
    var actualThickness by remember { mutableStateOf("") }
    var outsideDiameter by remember { mutableStateOf("") }
    var dentKind by remember { mutableStateOf(DentKind.R1Positive) }
    var hasKinks by remember { mutableStateOf(false) }
    var onWeld by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DentResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    MethodPage(title = "Вмятины", onBack = onBack) {
        NumberField("d, глубина вмятины, мм", depth) { depth = it }
        NumberField("L1, длина вдоль оси трубы, мм", lengthAlongAxis) { lengthAlongAxis = it }
        NumberField("L2, ширина поперек оси трубы, мм", widthAcrossAxis) { widthAcrossAxis = it }
        NumberField("tф, толщина трубы, мм", actualThickness) { actualThickness = it }
        NumberField("Dy, наружный диаметр трубы, мм", outsideDiameter) { outsideDiameter = it }
        OptionGroup("Тип вмятины", DentKind.entries, dentKind, { it.label }) { dentKind = it }
        CheckboxRow("Внутри контура или на границе имеются изломы", hasKinks) { hasKinks = it }
        CheckboxRow("Вмятина на сварном шве", onWeld) { onWeld = it }

        Button(
            onClick = {
                val input = parseDentInput(depth, lengthAlongAxis, widthAcrossAxis, actualThickness, outsideDiameter, dentKind, hasKinks, onWeld)
                if (input == null) {
                    error = "Заполните все поля положительными числами."
                    result = null
                } else {
                    runCatching { DentCalculator.calculate(input) }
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

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { DentResultCard(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MethodPage(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        PageLogo(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            alpha = 0.12f
        )
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(title) },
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun PageLogo(modifier: Modifier = Modifier, alpha: Float) {
    Image(
        painter = painterResource(R.drawable.gazprom_logo),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        alpha = alpha,
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    )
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
private fun CheckboxRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label)
    }
}

@Composable
private fun <T> OptionGroup(title: String, options: List<T>, selected: T, label: (T) -> String, onSelected: (T) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    options.chunked(2).forEach { rowItems ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rowItems.forEach { option ->
                if (option == selected) {
                    Button(onClick = { onSelected(option) }, modifier = Modifier.weight(1f)) {
                        Text(label(option))
                    }
                } else {
                    OutlinedButton(onClick = { onSelected(option) }, modifier = Modifier.weight(1f)) {
                        Text(label(option))
                    }
                }
            }
            if (rowItems.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun OvalityResultCard(result: OvalityResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val verdict = if (result.repairable) "Ремонтопригоден" else "Вырезать"
            Text(verdict, style = MaterialTheme.typography.headlineSmall)
            Text("Фактическая овальность: ${result.actualOvality.format()} %")
            Text("Допустимая овальность: ${result.allowedOvality.format()} %")
            Text("β: ${result.beta.format()}")
            Text("σкц: ${result.hoopStressMpa.format()} МПа")
            Text("σн: ${result.normativeStressMpa.format()} МПа")
            if (result.repairable) {
                Text("Ремонт: выправление безударными разжимными устройствами гидравлического типа с обязательным местным подогревом.")
            }
        }
    }
}

@Composable
private fun SurfaceDefectResultCard(result: SurfaceDefectResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val verdict = if (result.repairable) "Ремонтопригоден" else "Замена трубы или вырезка катушки"
            Text(verdict, style = MaterialTheme.typography.headlineSmall)
            Text("tост: ${result.residualThicknessMm.format()} мм")
            Text("Требуемая остаточная толщина: ${result.requiredResidualThicknessMm.format()} мм")
            Text("tр: ${result.designThicknessMm.format()} мм")
            Text("Q: ${result.defectLengthFactor.format()}")
            Text("Kф: ${result.defectFreeSafetyFactor.format()}")
            Text("[ω]вр: ${result.allowedDamage.format()}")
            if (result.repairable) {
                Text("Рекомендация: провести ремонт путем КШ.")
            }
        }
    }
}

@Composable
private fun DentResultCard(result: DentResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val verdict = if (result.repairable) "Допустим" else "Вырезать"
            Text(verdict, style = MaterialTheme.typography.headlineSmall)
            Text(result.reason)
            Text("e: ${result.equivalentStrainPercent.format()} %")
            Text("Допустимое e: ${result.limitPercent.format()} %")
            Text("R0: ${result.r0Mm.format()} мм")
            Text("R1: ${result.r1Mm.format()} мм")
            Text("R2: ${result.r2Mm.format()} мм")
            Text("e1: ${result.e1.format()}")
            Text("e2: ${result.e2.format()}")
            Text("e3: ${result.e3.format()}")
        }
    }
}

private fun parseOvalityInput(maxDiameter: String, minDiameter: String, nominalThickness: String, actualThickness: String, outsideDiameter: String, pressure: String, temperatureDelta: String, selectedStrength: StrengthClass): OvalityInput? {
    fun String.toPositiveNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
    return OvalityInput(
        maxDiameterMm = maxDiameter.toPositiveNumber() ?: return null,
        minDiameterMm = minDiameter.toPositiveNumber() ?: return null,
        nominalThicknessMm = nominalThickness.toPositiveNumber() ?: return null,
        actualThicknessMm = actualThickness.toPositiveNumber() ?: return null,
        outsideDiameterMm = outsideDiameter.toPositiveNumber() ?: return null,
        pressureMpa = pressure.toPositiveNumber() ?: return null,
        temperatureDeltaC = temperatureDelta.replace(',', '.').toDoubleOrNull() ?: return null,
        yieldLimitMpa = selectedStrength.yieldLimitMpa
    )
}

private fun parseSurfaceDefectInput(depth: String, length: String, width: String, nominalThickness: String, actualThickness: String, outsideDiameter: String, pressure: String, strengthClass: StrengthClass, category: PipelineCategory, diameterGroup: DiameterGroup, pipeKind: PipeKind, defectType: DefectType): SurfaceDefectInput? {
    fun String.toPositiveNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
    val depthValue = depth.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 } ?: return null
    return SurfaceDefectInput(
        depthMm = depthValue,
        lengthMm = length.toPositiveNumber() ?: return null,
        widthMm = width.toPositiveNumber() ?: return null,
        nominalThicknessMm = nominalThickness.toPositiveNumber() ?: return null,
        actualThicknessMm = actualThickness.toPositiveNumber() ?: return null,
        outsideDiameterMm = outsideDiameter.toPositiveNumber() ?: return null,
        pressureMpa = pressure.toPositiveNumber() ?: return null,
        strengthClass = strengthClass,
        category = category,
        diameterGroup = diameterGroup,
        pipeKind = pipeKind,
        defectType = defectType
    )
}

private fun parseDentInput(depth: String, lengthAlongAxis: String, widthAcrossAxis: String, actualThickness: String, outsideDiameter: String, dentKind: DentKind, hasKinks: Boolean, onWeld: Boolean): DentInput? {
    fun String.toPositiveNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
    return DentInput(
        depthMm = depth.toPositiveNumber() ?: return null,
        lengthAlongAxisMm = lengthAlongAxis.toPositiveNumber() ?: return null,
        widthAcrossAxisMm = widthAcrossAxis.toPositiveNumber() ?: return null,
        actualThicknessMm = actualThickness.toPositiveNumber() ?: return null,
        outsideDiameterMm = outsideDiameter.toPositiveNumber() ?: return null,
        kind = dentKind,
        hasKinks = hasKinks,
        onWeld = onWeld
    )
}

private fun Double.format(): String = String.format(Locale.forLanguageTag("ru-RU"), "%.3f", this)
