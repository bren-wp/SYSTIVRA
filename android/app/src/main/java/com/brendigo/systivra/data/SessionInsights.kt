// SYSTIVRA by Brendigo
package com.brendigo.systivra.data

/**
 * Descriptive statistics over real recorded samples. Not a battery-health
 * diagnosis and not an estimate of battery capacity or charging efficiency.
 */
data class SessionInsights(
    val sampleCount: Int,
    val firstAt: Long?,
    val lastAt: Long?,
    val batterySampleCount: Int,
    val batteryMinPercent: Double?,
    val batteryMaxPercent: Double?,
    val batteryMeanPercent: Double?,
    val batteryDeltaPercentPoints: Double?,
    val batteryNetPercentPointsPerHour: Double?,
    val temperatureSampleCount: Int,
    val temperatureMinCelsius: Double?,
    val temperatureMaxCelsius: Double?,
    val temperatureMeanCelsius: Double?,
    val thermalStates: Map<String, Int>,
    val cpuSampleCount: Int = 0,
    val cpuMinPercent: Double? = null,
    val cpuMaxPercent: Double? = null,
    val cpuMeanPercent: Double? = null,
    val ramSampleCount: Int = 0,
    val ramMinMiB: Double? = null,
    val ramMaxMiB: Double? = null,
    val ramMeanMiB: Double? = null
) {
    val elapsedMillis: Long?
        get() = if (firstAt == null || lastAt == null) null
        else (lastAt - firstAt).coerceAtLeast(0L)
}

/**
 * Only accepts values explicitly reported as battery percentage and °C.
 * Missing / invalid readings are skipped rather than converted to zero.
 */
internal fun parseBatteryPercent(text: String?): Double? {
    val value = text?.trim()?.takeIf { it.endsWith("%") }
        ?.dropLast(1)?.trim()?.toDoubleOrNull()
    return value?.takeIf { it.isFinite() && it in 0.0..100.0 }
}

internal fun parseBatteryTemperature(text: String?): Double? {
    val value = text?.trim()?.takeIf { it.endsWith("°C") }
        ?.removeSuffix("°C")?.trim()?.toDoubleOrNull()
    // A deliberately broad numeric sanity range, not a diagnosis.
    return value?.takeIf { it.isFinite() && it in -50.0..100.0 }
}

/** Normalize only the binary units written by DeviceMetrics; never guess unknown units. */
internal fun parseAvailableRamMiB(text: String?): Double? {
    val raw = text?.trim() ?: return null
    val scale = when {
        raw.endsWith(" GiB") -> 1024.0
        raw.endsWith(" MiB") -> 1.0
        else -> return null
    }
    val value = raw.substringBeforeLast(' ').toDoubleOrNull() ?: return null
    return (value * scale).takeIf { it.isFinite() && it >= 0.0 }
}

fun analyzeSessionReadings(samples: List<DeviceSnapshot>): SessionInsights {
    val ordered = samples.asSequence()
        .filter { it.time > 0L }
        .sortedBy { it.time }
        .toList()

    val battery = ordered.mapNotNull { sample ->
        sample.batteryPercentage()
            ?.let { sample.time to it }
    }
    val temperatures = ordered.mapNotNull {
        it.batteryTemperatureCelsius()
    }
    val cpu = ordered.mapNotNull { parseBatteryPercent(it.cpuLoadText()) }
    val ram = ordered.mapNotNull { parseAvailableRamMiB(it.availableRamText()) }
    val states = ordered.mapNotNull {
        it.thermalStatusText()?.trim()?.takeIf(String::isNotEmpty)
    }.groupingBy { it }.eachCount().toSortedMap()

    val delta = if (battery.size >= 2) battery.last().second - battery.first().second
        else null
    val duration = if (battery.size >= 2) battery.last().first - battery.first().first
        else 0L
    // Reporting a rate over tiny or duplicate intervals would be misleading.
    val hourlyRate = if (delta != null && duration >= 60_000L)
        delta * 3_600_000.0 / duration else null

    return SessionInsights(
        sampleCount = ordered.size,
        firstAt = ordered.firstOrNull()?.time,
        lastAt = ordered.lastOrNull()?.time,
        batterySampleCount = battery.size,
        batteryMinPercent = battery.minOfOrNull { it.second },
        batteryMaxPercent = battery.maxOfOrNull { it.second },
        batteryMeanPercent = if (battery.isEmpty()) null else battery.map { it.second }.average(),
        batteryDeltaPercentPoints = delta,
        batteryNetPercentPointsPerHour = hourlyRate,
        temperatureSampleCount = temperatures.size,
        temperatureMinCelsius = temperatures.minOrNull(),
        temperatureMaxCelsius = temperatures.maxOrNull(),
        temperatureMeanCelsius = if (temperatures.isEmpty()) null else temperatures.average(),
        thermalStates = states,
        cpuSampleCount = cpu.size,
        cpuMinPercent = cpu.minOrNull(),
        cpuMaxPercent = cpu.maxOrNull(),
        cpuMeanPercent = if (cpu.isEmpty()) null else cpu.average(),
        ramSampleCount = ram.size,
        ramMinMiB = ram.minOrNull(),
        ramMaxMiB = ram.maxOrNull(),
        ramMeanMiB = if (ram.isEmpty()) null else ram.average()
    )
}
