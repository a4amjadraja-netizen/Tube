package com.drivedeck.tubedeck.player

import org.junit.Assert.*
import org.junit.Test

class DevicePerformancePolicyTest {
    @Test fun legacyDevicesAreConstrainedEvenWithInflatedHeap() {
        assertTrue(DevicePerformancePolicy.constrained(false, 512, 1024, 8, false))
        assertTrue(DevicePerformancePolicy.constrained(false, 512, 8192, 8, true))
        assertTrue(DevicePerformancePolicy.constrained(false, 256, 3072, 4, false))
        assertTrue(DevicePerformancePolicy.constrained(true, 512, 8192, 8, false))
        assertFalse(DevicePerformancePolicy.constrained(false, 512, 8192, 8, false))
    }
    @Test fun pollingRetainsSponsorPrecisionAndSlowsHiddenControls() {
        assertEquals(250L, DevicePerformancePolicy.positionPollMs(true, false, true))
        assertEquals(250L, DevicePerformancePolicy.positionPollMs(false, false, false))
        assertEquals(500L, DevicePerformancePolicy.positionPollMs(true, true, false))
        assertEquals(1000L, DevicePerformancePolicy.positionPollMs(true, false, false))
    }
}
