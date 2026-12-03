// SYSTIVRA by Brendigo
package com.brendigo.systivra.data

/** Invalid or unsupported platform measurements must never become plausible values. */
internal fun validBatteryPercent(level: Int, scale: Int): Double? =
    if (scale > 0 && level in 0..scale) level * 100.0 / scale else null

internal fun validAvailableBytes(total: Long, available: Long): Long? =
    available.takeIf { total > 0L && it in 0L..total }

internal fun validUsedBytes(total: Long, available: Long): Long? =
    validAvailableBytes(total, available)?.let { total - it }
