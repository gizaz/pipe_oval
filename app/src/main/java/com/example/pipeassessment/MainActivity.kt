package com.example.pipeassessment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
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
    Calculations,
    Ovality,
    SurfaceDefects,
    Dents
}

private data class HelpContent(val title: String, val body: String)

@Composable
fun PipeAssessmentApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var screen by remember { mutableStateOf(Screen.Methods) }
            when (screen) {
                Screen.Methods -> MethodsScreen(
                    onOvalityClick = { screen = Screen.Ovality },
                    onSurfaceDefectsClick = { screen = Screen.SurfaceDefects },
                    onDentsClick = { screen = Screen.Dents },
                    onCalculationsClick = { screen = Screen.Calculations }
                )
                Screen.Calculations -> CalculationsScreen(onBack = { screen = Screen.Methods })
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
    onDentsClick: () -> Unit,
    onCalculationsClick: () -> Unit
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
                OutlinedButton(onClick = onCalculationsClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Пояснения по расчетам", color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = { showAboutDialog = true }, modifier = Modifier.fillMaxWidth()) {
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
private fun CalculationsScreen(onBack: () -> Unit) {
    MethodPage(title = "Пояснения по расчетам", onBack = onBack) {
        CalculationSection(
            title = "Овальность",
            lines = listOf(
                "Ввод: Dmax, Dmin, tн, tф, Dн, p, Δt и класс прочности.",
                "Постоянные: ν = 0.3, α = 0.000012, a = 1, b = 2, c = 3, E = 206000 МПа, h = 100.",
                "Сначала определяется параметр β, затем кольцевые напряжения σкц и минимальный радиус упругого изгиба ρ.",
                "После этого рассчитываются нормативные напряжения σн+ и σн-, выбирается максимальное σн.",
                "Фактическая овальность: θ = (Dmax - Dmin) / Dн * 100.",
                "Итог: если θ <= θвр, результат Ремонтопригоден, иначе Вырезать.",
                "При ремонтопригодности рекомендуется выправление безударными разжимными устройствами гидравлического типа с местным подогревом."
            )
        )
        CalculationSection(
            title = "Поверхностные дефекты",
            lines = listOf(
                "Ввод: d, L, L1, tн, tф, Dн, p, класс прочности, категория участка, группа диаметра, характеристика трубы и тип дефекта.",
                "В приложении заданы табличные коэффициенты m, kн, k1 и предел текучести по классу прочности.",
                "Параметр сопротивления растяжению: R1т = m * σв / (k1 * kн).",
                "Расчетная толщина стенки: tр = n * p * Dн / (2 * (R1т + n * p)).",
                "Остаточная толщина: tост = tф - d.",
                "Параметр длины дефекта: Q = sqrt(1 + 0.31 * L^2 / (Dн * tр)).",
                "Далее рассчитываются Kф, коэффициент перегрузки kп, допустимый параметр поврежденности [ω]вр и требуемая остаточная толщина.",
                "Итог: если tост >= требуемой остаточной толщины, результат Ремонтопригоден, иначе Замена трубы или вырезка катушки.",
                "При ремонтопригодности рекомендуется провести ремонт путем КШ."
            )
        )
        CalculationSection(
            title = "Вмятины",
            lines = listOf(
                "Ввод: d, L1, L2, tф, Dy, тип вмятины R1 > 0 или R1 < 0, наличие изломов и расположение на сварном шве.",
                "Постоянные: π = 3.1415926, f = 4, a = 1, b = 2, c = 3.",
                "Радиус трубы: R0 = Dy / 2.",
                "Для R1 > 0: R1 = (d^2 + (L1 / 2)^2) / (2 * d), R2 = (d^2 + (L2 / 2)^2) / (2 * d).",
                "Для R1 < 0: R1 = -L1^2 / (d * (3 * π^2 - 4 * (L1 / R0)^2)), R2 = L2^2 / (3 * π^2 * d).",
                "Деформации: e1 = tф / 2 * (1 / R0 - 1 / R1), e2 = tф / 2 * (1 / R2), e3 = 1 / 2 * (d / L2)^2.",
                "Эквивалентная деформация: e = 2 / sqrt(3) * sqrt(e1^2 + e1 * (e2 + e3) + (e2 + e3)^2). В приложении e дополнительно показывается в процентах.",
                "Вырезать сразу: если есть изломы; если вмятина на сварном шве глубже 2% Dy; если не на сварном шве глубже 5% Dy; если глубина не меньше 6 мм.",
                "Итог для сварного шва: если e <= 6%, допустим, иначе Вырезать.",
                "Итог не на сварном шве: если e <= 12%, допустим, иначе Вырезать."
            )
        )
    }
}

@Composable
private fun CalculationSection(title: String, lines: List<String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            lines.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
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

    MethodPage(title = "Овальность", onBack = onBack) { showHelp ->
        OvalityScheme()
        MeasurementGuide(
            title = "Что измерять",
            lines = listOf(
                "Dmax и Dmin измеряются в зоне овальности по максимальному и минимальному диаметрам.",
                "Dн берется как наружный диаметр трубы.",
                "tф вводится по фактическому замеру толщины стенки.",
                "Δt можно оставить -35 °C, если нет другого расчетного перепада."
            )
        )
        NumberField("Dmax, мм", maxDiameter, "Например: 1422.4", { maxDiameter = it }) {
            showHelp("Dmax", "Максимальный измеренный диаметр трубы в зоне дефекта, мм.")
        }
        NumberField("Dmin, мм", minDiameter, "Например: 1416.8", { minDiameter = it }) {
            showHelp("Dmin", "Минимальный измеренный диаметр трубы в той же зоне, мм. Для корректного расчета Dmax должен быть больше Dmin.")
        }
        NumberField("tн, мм", nominalThickness, "Например: 18.0", { nominalThickness = it }) {
            showHelp("tн", "Номинальная толщина стенки трубы по документации, мм.")
        }
        NumberField("tф, мм", actualThickness, "Например: 17.2", { actualThickness = it }) {
            showHelp("tф", "Фактическая толщина стенки трубы по замеру, мм.")
        }
        NumberField("Dн, мм", outsideDiameter, "Например: 1420", { outsideDiameter = it }) {
            showHelp("Dн", "Наружный диаметр трубы, мм.")
        }
        NumberField("p, МПа", pressure, "Например: 7.4", { pressure = it }) {
            showHelp("p", "Рабочее давление трубопровода, МПа.")
        }
        NumberField("Δt, °C", temperatureDelta, "Обычно: -35", { temperatureDelta = it }) {
            showHelp("Δt", "Расчетный температурный перепад. Допускается отрицательное значение.")
        }
        OptionGroup("Класс прочности", StrengthClass.entries, selectedStrength, { it.label }, { selectedStrength = it }) {
            showHelp("Класс прочности", "Выберите класс трубы. Предел текучести подтягивается из встроенной таблицы.")
        }

        Button(
            onClick = {
                val parsed = parseOvalityInput(maxDiameter, minDiameter, nominalThickness, actualThickness, outsideDiameter, pressure, temperatureDelta, selectedStrength)
                if (parsed.error != null) {
                    error = parsed.error
                    result = null
                } else {
                    runCatching { OvalityCalculator.calculate(parsed.input!!) }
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

    MethodPage(title = "Поверхностные дефекты", onBack = onBack) { showHelp ->
        SurfaceDefectScheme()
        MeasurementGuide(
            title = "Что измерять",
            lines = listOf(
                "d измеряется как максимальная глубина потери металла или повреждения.",
                "L измеряется вдоль дефекта, L1 - поперек дефекта.",
                "tф должна быть больше глубины дефекта d.",
                "Категория участка, диаметр и характеристика трубы выбираются по документации."
            )
        )
        NumberField("d, глубина дефекта, мм", depth, "Например: 2.1", { depth = it }) {
            showHelp("d", "Максимальная глубина поверхностного дефекта, мм. Не должна превышать фактическую толщину tф.")
        }
        NumberField("L, длина дефекта, мм", length, "Например: 80", { length = it }) {
            showHelp("L", "Длина дефекта, мм. Используется в параметре Q.")
        }
        NumberField("L1, ширина дефекта, мм", width, "Например: 25", { width = it }) {
            showHelp("L1", "Ширина дефекта, мм. В текущей методике вводится как справочный размер дефекта.")
        }
        NumberField("tн, номинальная толщина, мм", nominalThickness, "Например: 18.0", { nominalThickness = it }) {
            showHelp("tн", "Номинальная толщина стенки трубы по документации, мм.")
        }
        NumberField("tф, фактическая толщина, мм", actualThickness, "Например: 17.2", { actualThickness = it }) {
            showHelp("tф", "Фактическая толщина стенки трубы в зоне контроля, мм.")
        }
        NumberField("Dн, наружный диаметр, мм", outsideDiameter, "Например: 1420", { outsideDiameter = it }) {
            showHelp("Dн", "Наружный диаметр трубы, мм.")
        }
        NumberField("p, рабочее давление, МПа", pressure, "Например: 7.4", { pressure = it }) {
            showHelp("p", "Рабочее давление трубопровода, МПа.")
        }
        OptionGroup("Класс прочности", StrengthClass.entries, strengthClass, { it.label }, { strengthClass = it }) {
            showHelp("Класс прочности", "Выберите класс трубы. Предел текучести подтягивается из встроенной таблицы.")
        }
        OptionGroup("Категория участка", PipelineCategory.entries, category, { it.label }, { category = it }) {
            showHelp("Категория участка", "Определяет коэффициент условий работы m.")
        }
        OptionGroup("Диаметр трубопровода", DiameterGroup.entries, diameterGroup, { it.label }, { diameterGroup = it }) {
            showHelp("Диаметр трубопровода", "Группа диаметра используется для выбора коэффициента надежности kн.")
        }
        OptionGroup("Характеристика трубы", PipeKind.entries, pipeKind, { it.label }, { pipeKind = it }) {
            showHelp("Характеристика трубы", "Выберите вариант изготовления и контроля трубы. От него зависит коэффициент k1.")
        }
        OptionGroup("Тип дефекта", DefectType.entries, defectType, { it.label }, { defectType = it }) {
            showHelp("Тип дефекта", "Выберите вид поверхностного дефекта по результатам обследования.")
        }

        Button(
            onClick = {
                val parsed = parseSurfaceDefectInput(depth, length, width, nominalThickness, actualThickness, outsideDiameter, pressure, strengthClass, category, diameterGroup, pipeKind, defectType)
                if (parsed.error != null) {
                    error = parsed.error
                    result = null
                } else {
                    runCatching { SurfaceDefectCalculator.calculate(parsed.input!!) }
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

    MethodPage(title = "Вмятины", onBack = onBack) { showHelp ->
        DentScheme()
        MeasurementGuide(
            title = "Что измерять",
            lines = listOf(
                "d - максимальная глубина вмятины.",
                "L1 измеряется вдоль оси трубы, L2 - поперек оси трубы.",
                "Тип R1 > 0 / R1 < 0 выбирается по форме поперечного профиля вмятины.",
                "Отметьте изломы и сварной шов, если они есть: это влияет на допустимость."
            )
        )
        NumberField("d, глубина вмятины, мм", depth, "Например: 4.5", { depth = it }) {
            showHelp("d", "Максимальная глубина вмятины, мм. В методике отдельно проверяется порог 6 мм.")
        }
        NumberField("L1, длина вдоль оси трубы, мм", lengthAlongAxis, "Например: 120", { lengthAlongAxis = it }) {
            showHelp("L1", "Размер вмятины вдоль продольной оси трубы, мм.")
        }
        NumberField("L2, ширина поперек оси трубы, мм", widthAcrossAxis, "Например: 90", { widthAcrossAxis = it }) {
            showHelp("L2", "Размер вмятины поперек продольной оси трубы, мм.")
        }
        NumberField("tф, толщина трубы, мм", actualThickness, "Например: 17.2", { actualThickness = it }) {
            showHelp("tф", "Фактическая толщина стенки трубы по замеру, мм.")
        }
        NumberField("Dy, наружный диаметр трубы, мм", outsideDiameter, "Например: 1420", { outsideDiameter = it }) {
            showHelp("Dy", "Наружный диаметр трубы, мм. Используется для R0 и проверки глубины в процентах.")
        }
        OptionGroup("Тип вмятины", DentKind.entries, dentKind, { it.label }, { dentKind = it }) {
            showHelp("Тип вмятины", "R1 > 0 и R1 < 0 соответствуют двум формам профиля из методики. Если сомневаетесь, сверяйтесь с рисунком в исходной логике.")
        }
        CheckboxRow("Внутри контура или на границе имеются изломы", hasKinks, { hasKinks = it }) {
            showHelp("Изломы", "Если есть изломы внутри контура вмятины или на границе сопряжения, вмятина считается недопустимой.")
        }
        CheckboxRow("Вмятина на сварном шве", onWeld, { onWeld = it }) {
            showHelp("Сварной шов", "Для вмятин на сварном шве применяются более жесткие условия: глубина не более 2% Dy и e не более 6%.")
        }

        Button(
            onClick = {
                val parsed = parseDentInput(depth, lengthAlongAxis, widthAcrossAxis, actualThickness, outsideDiameter, dentKind, hasKinks, onWeld)
                if (parsed.error != null) {
                    error = parsed.error
                    result = null
                } else {
                    runCatching { DentCalculator.calculate(parsed.input!!) }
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
private fun MethodPage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.((String, String) -> Unit) -> Unit
) {
    var help by remember { mutableStateOf<HelpContent?>(null) }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content { helpTitle, helpBody -> help = HelpContent(helpTitle, helpBody) }
            }
        }
    }

    help?.let {
        AlertDialog(
            onDismissRequest = { help = null },
            title = { Text(it.title) },
            text = { Text(it.body) },
            confirmButton = {
                TextButton(onClick = { help = null }) {
                    Text("Понятно")
                }
            }
        )
    }
}

@Composable
private fun OvalityScheme() {
    SchemeCard(
        title = "Схема измерения овальности",
        legend = "Dmax - максимальный диаметр, Dmin - минимальный диаметр, Dн - наружный диаметр трубы."
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val stroke = 4.dp.toPx()
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val ovalWidth = size.width * 0.72f
            val ovalHeight = size.height * 0.58f
            val left = center.x - ovalWidth / 2f
            val top = center.y - ovalHeight / 2f
            drawOval(
                color = Color(0xFF0B77B7),
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = androidx.compose.ui.geometry.Size(ovalWidth, ovalHeight),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            drawLine(
                color = Color(0xFFE53935),
                start = androidx.compose.ui.geometry.Offset(left, center.y),
                end = androidx.compose.ui.geometry.Offset(left + ovalWidth, center.y),
                strokeWidth = stroke
            )
            drawLine(
                color = Color(0xFF43A047),
                start = androidx.compose.ui.geometry.Offset(center.x, top),
                end = androidx.compose.ui.geometry.Offset(center.x, top + ovalHeight),
                strokeWidth = stroke
            )
            drawLine(
                color = Color.DarkGray,
                start = androidx.compose.ui.geometry.Offset(left - 18.dp.toPx(), top),
                end = androidx.compose.ui.geometry.Offset(left - 18.dp.toPx(), top + ovalHeight),
                strokeWidth = 2.dp.toPx()
            )
        }
        SchemeLegend(
            listOf(
                "Красная линия: Dmax",
                "Зеленая линия: Dmin",
                "Серая отметка: Dн"
            )
        )
    }
}

@Composable
private fun SurfaceDefectScheme() {
    SchemeCard(
        title = "Схема измерения поверхностного дефекта",
        legend = "L измеряется вдоль дефекта, L1 - поперек, d - максимальная глубина от исходной поверхности."
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val stroke = 4.dp.toPx()
            val pipeTop = size.height * 0.34f
            val pipeHeight = size.height * 0.34f
            val pipeLeft = size.width * 0.08f
            val pipeWidth = size.width * 0.84f
            drawRect(
                color = Color(0xFFB0BEC5),
                topLeft = androidx.compose.ui.geometry.Offset(pipeLeft, pipeTop),
                size = androidx.compose.ui.geometry.Size(pipeWidth, pipeHeight)
            )
            drawRect(
                color = Color(0xFF0B77B7),
                topLeft = androidx.compose.ui.geometry.Offset(pipeLeft, pipeTop),
                size = androidx.compose.ui.geometry.Size(pipeWidth, pipeHeight),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            val defectLeft = size.width * 0.35f
            val defectTop = pipeTop + pipeHeight * 0.18f
            val defectWidth = size.width * 0.3f
            val defectHeight = pipeHeight * 0.48f
            drawRect(
                color = Color(0xFFE53935),
                topLeft = androidx.compose.ui.geometry.Offset(defectLeft, defectTop),
                size = androidx.compose.ui.geometry.Size(defectWidth, defectHeight)
            )
            drawLine(
                color = Color(0xFFE53935),
                start = androidx.compose.ui.geometry.Offset(defectLeft, pipeTop - 20.dp.toPx()),
                end = androidx.compose.ui.geometry.Offset(defectLeft + defectWidth, pipeTop - 20.dp.toPx()),
                strokeWidth = stroke
            )
            drawLine(
                color = Color(0xFF43A047),
                start = androidx.compose.ui.geometry.Offset(defectLeft + defectWidth + 18.dp.toPx(), defectTop),
                end = androidx.compose.ui.geometry.Offset(defectLeft + defectWidth + 18.dp.toPx(), defectTop + defectHeight),
                strokeWidth = stroke
            )
            drawLine(
                color = Color(0xFF6A1B9A),
                start = androidx.compose.ui.geometry.Offset(defectLeft - 18.dp.toPx(), pipeTop),
                end = androidx.compose.ui.geometry.Offset(defectLeft - 18.dp.toPx(), defectTop + defectHeight),
                strokeWidth = stroke
            )
        }
        SchemeLegend(
            listOf(
                "Красная зона: дефект",
                "Красная линия: L",
                "Зеленая линия: L1",
                "Фиолетовая линия: d"
            )
        )
    }
}

@Composable
private fun DentScheme() {
    SchemeCard(
        title = "Схема измерения вмятины",
        legend = "d измеряется по максимальной глубине вмятины, L1 - вдоль оси трубы, L2 - поперек оси трубы."
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val stroke = 4.dp.toPx()
            val pipeY = size.height * 0.42f
            val left = size.width * 0.08f
            val right = size.width * 0.92f
            val dentCenter = size.width * 0.5f
            val dentDepth = size.height * 0.22f
            val dentHalf = size.width * 0.16f
            val path = Path().apply {
                moveTo(left, pipeY)
                lineTo(dentCenter - dentHalf, pipeY)
                quadraticTo(dentCenter, pipeY + dentDepth, dentCenter + dentHalf, pipeY)
                lineTo(right, pipeY)
            }
            drawPath(
                path = path,
                color = Color(0xFF0B77B7),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            drawLine(
                color = Color(0xFFE53935),
                start = androidx.compose.ui.geometry.Offset(dentCenter, pipeY),
                end = androidx.compose.ui.geometry.Offset(dentCenter, pipeY + dentDepth),
                strokeWidth = stroke
            )
            drawLine(
                color = Color(0xFF43A047),
                start = androidx.compose.ui.geometry.Offset(dentCenter - dentHalf, pipeY - 26.dp.toPx()),
                end = androidx.compose.ui.geometry.Offset(dentCenter + dentHalf, pipeY - 26.dp.toPx()),
                strokeWidth = stroke
            )
            drawLine(
                color = Color(0xFF6A1B9A),
                start = androidx.compose.ui.geometry.Offset(dentCenter + dentHalf + 22.dp.toPx(), pipeY),
                end = androidx.compose.ui.geometry.Offset(dentCenter + dentHalf + 22.dp.toPx(), pipeY + dentDepth),
                strokeWidth = stroke
            )
        }
        SchemeLegend(
            listOf(
                "Красная линия: d",
                "Зеленая линия: L1",
                "Фиолетовая линия: L2",
                "Синяя линия: профиль трубы"
            )
        )
    }
}

@Composable
private fun SchemeCard(title: String, legend: String, drawing: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            drawing()
            Text(legend, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SchemeLegend(lines: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun MeasurementGuide(title: String, lines: List<String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            lines.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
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
private fun NumberField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onHelpClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        HelpButton(onHelpClick)
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onHelpClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, modifier = Modifier.weight(1f))
        HelpButton(onHelpClick)
    }
}

@Composable
private fun <T> OptionGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
    onHelpClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        HelpButton(onHelpClick)
    }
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
            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun HelpButton(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Text("?")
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
            if (result.repairable) Text("Рекомендация: провести ремонт путем КШ.")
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

private data class ParseResult<T>(val input: T?, val error: String?)

private fun parseOvalityInput(
    maxDiameter: String,
    minDiameter: String,
    nominalThickness: String,
    actualThickness: String,
    outsideDiameter: String,
    pressure: String,
    temperatureDelta: String,
    selectedStrength: StrengthClass
): ParseResult<OvalityInput> {
    val dMax = maxDiameter.toPositiveNumber("Dmax") ?: return ParseResult(null, "Dmax должен быть положительным числом.")
    val dMin = minDiameter.toPositiveNumber("Dmin") ?: return ParseResult(null, "Dmin должен быть положительным числом.")
    val tNominal = nominalThickness.toPositiveNumber("tн") ?: return ParseResult(null, "tн должен быть положительным числом.")
    val tActual = actualThickness.toPositiveNumber("tф") ?: return ParseResult(null, "tф должен быть положительным числом.")
    val dOutside = outsideDiameter.toPositiveNumber("Dн") ?: return ParseResult(null, "Dн должен быть положительным числом.")
    val p = pressure.toPositiveNumber("p") ?: return ParseResult(null, "p должен быть положительным числом.")
    val dt = temperatureDelta.toNumberOrNull() ?: return ParseResult(null, "Δt должен быть числом, например -35.")

    if (dMax <= dMin) return ParseResult(null, "Dmax должен быть больше Dmin.")
    if (tActual > tNominal * 1.2) return ParseResult(null, "tф выглядит слишком большим относительно tн.")
    if (dMax > dOutside * 1.2 || dMin < dOutside * 0.8) return ParseResult(null, "Dmax/Dmin сильно отличаются от Dн. Проверьте единицы измерения.")

    return ParseResult(
        OvalityInput(dMax, dMin, tNominal, tActual, dOutside, p, dt, selectedStrength.yieldLimitMpa),
        null
    )
}

private fun parseSurfaceDefectInput(
    depth: String,
    length: String,
    width: String,
    nominalThickness: String,
    actualThickness: String,
    outsideDiameter: String,
    pressure: String,
    strengthClass: StrengthClass,
    category: PipelineCategory,
    diameterGroup: DiameterGroup,
    pipeKind: PipeKind,
    defectType: DefectType
): ParseResult<SurfaceDefectInput> {
    val d = depth.toNonNegativeNumber() ?: return ParseResult(null, "d должен быть числом не меньше 0.")
    val l = length.toPositiveNumber("L") ?: return ParseResult(null, "L должен быть положительным числом.")
    val w = width.toPositiveNumber("L1") ?: return ParseResult(null, "L1 должен быть положительным числом.")
    val tNominal = nominalThickness.toPositiveNumber("tн") ?: return ParseResult(null, "tн должен быть положительным числом.")
    val tActual = actualThickness.toPositiveNumber("tф") ?: return ParseResult(null, "tф должен быть положительным числом.")
    val dOutside = outsideDiameter.toPositiveNumber("Dн") ?: return ParseResult(null, "Dн должен быть положительным числом.")
    val p = pressure.toPositiveNumber("p") ?: return ParseResult(null, "p должен быть положительным числом.")

    if (d >= tActual) return ParseResult(null, "Глубина дефекта d должна быть меньше фактической толщины tф.")
    if (tActual > tNominal * 1.2) return ParseResult(null, "tф выглядит слишком большим относительно tн.")
    if (l < w) return ParseResult(null, "Обычно L должен быть не меньше L1. Проверьте длину и ширину дефекта.")

    return ParseResult(
        SurfaceDefectInput(d, l, w, tNominal, tActual, dOutside, p, strengthClass, category, diameterGroup, pipeKind, defectType),
        null
    )
}

private fun parseDentInput(
    depth: String,
    lengthAlongAxis: String,
    widthAcrossAxis: String,
    actualThickness: String,
    outsideDiameter: String,
    dentKind: DentKind,
    hasKinks: Boolean,
    onWeld: Boolean
): ParseResult<DentInput> {
    val d = depth.toPositiveNumber("d") ?: return ParseResult(null, "d должен быть положительным числом.")
    val l1 = lengthAlongAxis.toPositiveNumber("L1") ?: return ParseResult(null, "L1 должен быть положительным числом.")
    val l2 = widthAcrossAxis.toPositiveNumber("L2") ?: return ParseResult(null, "L2 должен быть положительным числом.")
    val tActual = actualThickness.toPositiveNumber("tф") ?: return ParseResult(null, "tф должен быть положительным числом.")
    val dOutside = outsideDiameter.toPositiveNumber("Dy") ?: return ParseResult(null, "Dy должен быть положительным числом.")

    if (d >= dOutside * 0.2) return ParseResult(null, "d слишком велик относительно Dy. Проверьте единицы измерения.")
    if (l1 <= d || l2 <= d) return ParseResult(null, "L1 и L2 должны быть больше глубины d.")
    if (tActual >= dOutside * 0.1) return ParseResult(null, "tф выглядит слишком большим относительно Dy.")

    return ParseResult(
        DentInput(d, l1, l2, tActual, dOutside, dentKind, hasKinks, onWeld),
        null
    )
}

private fun String.toNumberOrNull(): Double? = replace(',', '.').toDoubleOrNull()

private fun String.toPositiveNumber(name: String): Double? {
    val value = toNumberOrNull() ?: return null
    return value.takeIf { it > 0 }
}

private fun String.toNonNegativeNumber(): Double? {
    val value = toNumberOrNull() ?: return null
    return value.takeIf { it >= 0 }
}

private fun Double.format(): String = String.format(Locale.forLanguageTag("ru-RU"), "%.3f", this)
