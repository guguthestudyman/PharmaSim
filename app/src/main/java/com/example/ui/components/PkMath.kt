package com.example.ui.components

import com.example.data.model.DrugEntity
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max

/**
 * Computes normalized plasma concentration (0f..1.8f depending on doseFactor)
 * at time tHours using a one-compartment first-order absorption/elimination model
 * (or IV bolus if bioavailability == 100 and route starts with IV).
 */
fun computeNormalizedConcentration(
    drug: DrugEntity,
    tHours: Float,
    doseFactor: Float
): Float {
    if (tHours <= 0f) return 0f
    val tHalf = drug.halfLifeHours.coerceAtLeast(0.25)
    val ke = ln(2.0) / tHalf
    val isIv = drug.route.startsWith("IV", ignoreCase = true) && drug.tmaxHours <= 0.6

    if (isIv) {
        val conc = exp(-ke * tHours.toDouble())
        return (conc * doseFactor).toFloat().coerceAtLeast(0f)
    }

    val tmax = drug.tmaxHours.coerceAtLeast(0.3)
    // Approximate ka so that peak occurs near tmax: ka > ke
    val ka = max(ke * 1.45, (ln(2.0) / tmax) * 1.65)
    val fScale = (drug.bioavailabilityPercent.coerceIn(10, 100) / 100.0).coerceAtLeast(0.25)

    val raw = if (kotlin.math.abs(ka - ke) < 1e-4) {
        tHours * exp(-ke * tHours)
    } else {
        (exp(-ke * tHours) - exp(-ka * tHours)) / (ka - ke)
    }
    val peakRaw = if (kotlin.math.abs(ka - ke) < 1e-4) {
        (1.0 / ke) * exp(-1.0)
    } else {
        val tPeak = ln(ka / ke) / (ka - ke)
        (exp(-ke * tPeak) - exp(-ka * tPeak)) / (ka - ke)
    }
    val normalized = if (peakRaw > 0.0) (raw / peakRaw) else 0.0
    return (normalized * (0.65 + 0.35 * fScale) * doseFactor).toFloat().coerceAtLeast(0f)
}
