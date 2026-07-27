package com.example.pipeassessment

import kotlin.math.pow
import kotlin.math.sqrt

enum class PipelineCategory(val label: String, val workConditionFactor: Double) {
    B("В", 0.660),
    I("I", 0.825),
    II("II", 0.825),
    III("III", 0.990),
    IV("IV", 0.990)
}

enum class DiameterGroup(val label: String) {
    UpTo500("500 и менее"),
    From600To1000("600-1000"),
    D1200("1200"),
    D1400("1400")
}

enum class PipeKind(val label: String, val materialReliabilityFactor: Double) {
    ControlledRolled("Контролируемая прокатка / термоупрочненные", 1.34),
    FullAutomaticControl("Сварные/бесшовные с контролем 100%", 1.40),
    HighFrequencyWelded("Электроконтактная сварка высокой частоты", 1.47),
    Other("Прочие бесшовные или электросварные", 1.55)
}

enum class DefectType(val label: String) {
    Mechanical("Механическое повреждение"),
    Corrosion("Коррозия"),
    StressCorrosion("КРН"),
    Crack("Трещины")
}

data class SurfaceDefectInput(
    val depthMm: Double,
    val lengthMm: Double,
    val widthMm: Double,
    val nominalThicknessMm: Double,
    val actualThicknessMm: Double,
    val outsideDiameterMm: Double,
    val pressureMpa: Double,
    val strengthClass: StrengthClass,
    val category: PipelineCategory,
    val diameterGroup: DiameterGroup,
    val pipeKind: PipeKind,
    val defectType: DefectType
)

data class SurfaceDefectResult(
    val tensileResistanceMpa: Double,
    val designThicknessMm: Double,
    val residualThicknessMm: Double,
    val defectLengthFactor: Double,
    val defectFreeSafetyFactor: Double,
    val overloadFactor: Double,
    val allowedDamage: Double,
    val requiredResidualThicknessMm: Double,
    val repairable: Boolean
)

object SurfaceDefectCalculator {
    private const val A = 1.0
    private const val B = 2.0
    private const val C2 = 0.31
    private const val C6 = 1.2
    private const val OVERLOAD_N = 1.1

    fun calculate(input: SurfaceDefectInput): SurfaceDefectResult {
        require(input.depthMm >= 0)
        require(input.lengthMm > 0)
        require(input.widthMm > 0)
        require(input.nominalThicknessMm > 0)
        require(input.actualThicknessMm > 0)
        require(input.outsideDiameterMm > 0)
        require(input.pressureMpa > 0)

        val m = input.category.workConditionFactor
        val kH = responsibilityFactor(input.diameterGroup, input.pressureMpa)
        val k1 = input.pipeKind.materialReliabilityFactor
        val sigmaV = input.strengthClass.yieldLimitMpa
        val tensileResistance = m * sigmaV / (k1 * kH)
        val designThickness = OVERLOAD_N * input.pressureMpa * input.outsideDiameterMm /
            (B * (tensileResistance + OVERLOAD_N * input.pressureMpa))
        val residualThickness = input.actualThicknessMm - input.depthMm
        val q = sqrt(A + C2 * input.lengthMm.pow(2) / (input.outsideDiameterMm * designThickness))
        val defectFreeSafetyFactor = B * input.actualThicknessMm * sigmaV /
            (input.pressureMpa * (input.outsideDiameterMm - B * input.actualThicknessMm))
        val overloadFactor = OVERLOAD_N * kH / m
        val allowedDamage = A - k1 * (A + C6 * overloadFactor) /
            (defectFreeSafetyFactor * (k1 + C6))
        val requiredResidualThickness = (A - allowedDamage) * designThickness *
            (q - A) / (q - (A - allowedDamage))

        return SurfaceDefectResult(
            tensileResistanceMpa = tensileResistance,
            designThicknessMm = designThickness,
            residualThicknessMm = residualThickness,
            defectLengthFactor = q,
            defectFreeSafetyFactor = defectFreeSafetyFactor,
            overloadFactor = overloadFactor,
            allowedDamage = allowedDamage,
            requiredResidualThicknessMm = requiredResidualThickness,
            repairable = residualThickness >= requiredResidualThickness
        )
    }

    private fun responsibilityFactor(group: DiameterGroup, pressureMpa: Double): Double {
        return when (group) {
            DiameterGroup.UpTo500 -> 1.100
            DiameterGroup.From600To1000 -> if (pressureMpa < 7.5) 1.100 else 1.155
            DiameterGroup.D1200 -> if (pressureMpa < 7.5) 1.155 else 1.210
            DiameterGroup.D1400 -> when {
                pressureMpa < 5.5 -> 1.155
                pressureMpa < 7.5 -> 1.210
                else -> 1.265
            }
        }
    }
}
