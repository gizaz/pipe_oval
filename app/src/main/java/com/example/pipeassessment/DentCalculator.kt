package com.example.pipeassessment

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt

enum class DentKind(val label: String) {
    R1Positive("R1 > 0"),
    R1Negative("R1 < 0")
}

data class DentInput(
    val depthMm: Double,
    val lengthAlongAxisMm: Double,
    val widthAcrossAxisMm: Double,
    val actualThicknessMm: Double,
    val outsideDiameterMm: Double,
    val kind: DentKind,
    val hasKinks: Boolean,
    val onWeld: Boolean
)

data class DentResult(
    val r0Mm: Double,
    val r1Mm: Double,
    val r2Mm: Double,
    val e1: Double,
    val e2: Double,
    val e3: Double,
    val equivalentStrain: Double,
    val equivalentStrainPercent: Double,
    val limitPercent: Double,
    val repairable: Boolean,
    val reason: String
)

object DentCalculator {
    private const val A = 1.0
    private const val B = 2.0
    private const val C = 3.0
    private const val F = 4.0

    fun calculate(input: DentInput): DentResult {
        require(input.depthMm > 0)
        require(input.lengthAlongAxisMm > 0)
        require(input.widthAcrossAxisMm > 0)
        require(input.actualThicknessMm > 0)
        require(input.outsideDiameterMm > 0)

        val r0 = input.outsideDiameterMm / B
        val r1 = when (input.kind) {
            DentKind.R1Positive -> (input.depthMm.pow(2) + (input.lengthAlongAxisMm / B).pow(2)) /
                (B * input.depthMm)
            DentKind.R1Negative -> -input.lengthAlongAxisMm.pow(2) /
                (input.depthMm * (C * PI.pow(2) - F * (input.lengthAlongAxisMm / r0).pow(2)))
        }
        val r2 = when (input.kind) {
            DentKind.R1Positive -> (input.depthMm.pow(2) + (input.widthAcrossAxisMm / B).pow(2)) /
                (B * input.depthMm)
            DentKind.R1Negative -> input.widthAcrossAxisMm.pow(2) / (C * PI.pow(2) * input.depthMm)
        }

        val e1 = input.actualThicknessMm / B * (A / r0 - A / r1)
        val e2 = input.actualThicknessMm / B * (A / r2)
        val e3 = A / B * (input.depthMm / input.widthAcrossAxisMm).pow(2)
        val equivalentStrain = B / sqrt(C) *
            sqrt(e1.pow(2) + e1 * (e2 + e3) + (e2 + e3).pow(2))
        val equivalentStrainPercent = equivalentStrain * 100.0

        val depthPercent = input.depthMm / input.outsideDiameterMm * 100.0
        val limitPercent = if (input.onWeld) 6.0 else 12.0
        val repairable = when {
            input.hasKinks -> false
            input.onWeld && depthPercent > 2.0 -> false
            !input.onWeld && depthPercent > 5.0 -> false
            input.depthMm >= 6.0 -> false
            else -> equivalentStrainPercent <= limitPercent
        }
        val reason = when {
            input.hasKinks -> "Вмятина имеет изломы внутри контура или на границе сопряжения."
            input.onWeld && depthPercent > 2.0 -> "Вмятина на сварном шве глубже 2% наружного диаметра."
            !input.onWeld && depthPercent > 5.0 -> "Глубина вмятины больше 5% наружного диаметра."
            input.depthMm >= 6.0 -> "Глубина вмятины не меньше 6 мм."
            equivalentStrainPercent > limitPercent -> "Эквивалентная деформация больше допустимого значения."
            else -> "Условия ремонтопригодности выполняются."
        }

        return DentResult(
            r0Mm = r0,
            r1Mm = r1,
            r2Mm = r2,
            e1 = e1,
            e2 = e2,
            e3 = e3,
            equivalentStrain = equivalentStrain,
            equivalentStrainPercent = equivalentStrainPercent,
            limitPercent = limitPercent,
            repairable = repairable,
            reason = reason
        )
    }
}
