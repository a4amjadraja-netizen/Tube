package com.drivedeck.tubedeck.player

import android.app.ActivityManager
import android.content.Context

/** Process-stable hardware tier; never changes a saved quality or theme preference.
 * Physical RAM catches legacy head units whose advertised heap class is misleading. */
internal object DevicePerformancePolicy {
    private const val MIB = 1024L * 1024L
    @Volatile private var cached: Boolean? = null

    fun constrained(lowRam: Boolean, heapMb: Int, physicalMb: Long, cores: Int, car: Boolean): Boolean =
        car || lowRam || heapMb <= 160 ||
            (physicalMb in 1L..2048L) ||
            (cores <= 4 && (heapMb <= 256 || physicalMb in 1L..3072L))

    fun detect(context: Context): Boolean = cached ?: synchronized(this) {
        cached ?: run {
            val app = context.applicationContext
            val manager = runCatching { app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager }.getOrNull()
            val physical = runCatching {
                val info = ActivityManager.MemoryInfo()
                manager?.getMemoryInfo(info)
                info.totalMem / MIB
            }.getOrDefault(0L)
            constrained(
                runCatching { manager?.isLowRamDevice ?: false }.getOrDefault(false),
                runCatching { manager?.memoryClass ?: 256 }.getOrDefault(256),
                physical, Runtime.getRuntime().availableProcessors(),
                runCatching { CarHeadUnitPolicy.isCarHeadUnit(app) }.getOrDefault(false)
            ).also { cached = it }
        }
    }

    fun positionPollMs(constrained: Boolean, controlsVisible: Boolean, hasSponsorSegments: Boolean): Long =
        if (hasSponsorSegments || !constrained) 250L else if (controlsVisible) 500L else 1000L
}
