// SYSTIVRA by Brendigo
package com.brendigo.systivra.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MetricValidationTest {
    @Test fun batteryRejectsInvalidPlatformValues() {
        assertNull(validBatteryPercent(-1, 100))
        assertNull(validBatteryPercent(101, 100))
        assertNull(validBatteryPercent(0, 0))
        assertNull(validBatteryPercent(1, -1))
        assertEquals(0.0, validBatteryPercent(0, 100)!!, 0.0)
        assertEquals(50.0, validBatteryPercent(1, 2)!!, 0.0)
        assertEquals(100.0, validBatteryPercent(Int.MAX_VALUE, Int.MAX_VALUE)!!, 0.0)
    }

    @Test fun memoryAndStorageRejectImpossibleCounters() {
        for ((total, available) in listOf(0L to 0L, -1L to 0L, 10L to -1L, 10L to 11L, Long.MAX_VALUE to Long.MIN_VALUE)) {
            assertNull(validAvailableBytes(total, available))
            assertNull(validUsedBytes(total, available))
        }
        assertEquals(0L, validAvailableBytes(10L, 0L))
        assertEquals(10L, validUsedBytes(10L, 0L))
        assertEquals(0L, validUsedBytes(10L, 10L))
        assertEquals(Long.MAX_VALUE - 1L, validUsedBytes(Long.MAX_VALUE, 1L))
    }
}
