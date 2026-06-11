package com.example.pipeassessment

import kotlin.math.max
import kotlin.math.pow

enum class StrengthClass(val label: String, val yieldLimitMpa: Double) {
    K52("К52", 355.0),
    K56("К56", 410.0),
    K60("К60", 485.0),
    K65("К65", 555.0),
    X56("Х56", 390.0),
    X60("Х60", 415.0),
    X65("Х65", 450.0),
    X70("Х70", 485.0),
    X80("Х80", 555.0)
}

data class OvalityInput(
    val maxDiameterMm: Double,
    val minDiameterMm: Double,
    val nominalThicknessMm: Double,
    val actualThicknessMm: Double,
    val outsideDiameterMm: Double,
    val pressureMpa: Double,
    val temperatureDeltaC: Double,
    val yieldLimitMpa: Double
)

data class OvalityResult(
    val beta: Double,
    val hoopStressMpa: Double,
    val bendRadiusCm: Double,
    val normativeStressPlusMpa: Double,
    val normativeStressMinusMpa: Double,
    val normativeStressMpa: Double,
    val damageLimit: Double,
    val allowedOvality: Double,
    val actualOvality: Double,
    val repairable: Boolean
)

object OvalityCalculator {
    private const val POISSON = 0.3
    private const val THERMAL_EXPANSION = 0.000012
    private const val A = 1.0
    private const val B = 2.0
    private const val C = 3.0
    private const val ELASTIC_MODULUS_MPA = 206000.0
    private const val H = 100.0

    fun calculate(input: OvalityInput): OvalityResult {
        require(input.maxDiameterMm > 0)
        require(input.minDiameterMm > 0)
        require(input.nominalThicknessMm > 0)
        require(input.actualThicknessMm > 0)
        require(input.outsideDiameterMm > 0)
        require(input.yieldLimitMpa > 0)

        val beta = A / (A - POISSON.pow(2)) *
            (input.actualThicknessMm / input.outsideDiameterMm).pow(2) *
            (ELASTIC_MODULUS_MPA / input.yieldLimitMpa)

        val hoopStress = input.pressureMpa *
            (input.outsideDiameterMm - B * input.actualThicknessMm) /
            (B * input.actualThicknessMm)

        val bendRadiusCm = 1000.0 * input.outsideDiameterMm / 10.0
        val outsideDiameterCm = input.outsideDiameterMm / 10.0
        val bendStress = ELASTIC_MODULUS_MPA * outsideDiameterCm / (2.0 * bendRadiusCm)
        val thermalStress = THERMAL_EXPANSION * ELASTIC_MODULUS_MPA * input.temperatureDeltaC
        val baseStress = POISSON * hoopStress - thermalStress
        val normativeStressPlus = baseStress + bendStress
        val normativeStressMinus = baseStress - bendStress
        val normativeStress = max(normativeStressPlus, normativeStressMinus)

        val damageLimit = A - normativeStress / input.yieldLimitMpa
        val allowedOvality = B * input.actualThicknessMm / (C * input.outsideDiameterMm) *
            (damageLimit / beta) *
            (A + beta / (A - damageLimit)) *
            H

        val actualOvality = (input.maxDiameterMm - input.minDiameterMm) /
            input.outsideDiameterMm *
            H

        return OvalityResult(
            beta = beta,
            hoopStressMpa = hoopStress,
            bendRadiusCm = bendRadiusCm,
            normativeStressPlusMpa = normativeStressPlus,
            normativeStressMinusMpa = normativeStressMinus,
            normativeStressMpa = normativeStress,
            damageLimit = damageLimit,
            allowedOvality = allowedOvality,
            actualOvality = actualOvality,
            repairable = actualOvality <= allowedOvality
        )
    }
}
