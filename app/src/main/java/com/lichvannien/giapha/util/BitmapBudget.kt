package com.lichvannien.giapha.util

import kotlin.math.sqrt

/**
 * Caps the pixel budget of bitmaps rendered off-screen (family tree chart, prayer card)
 * so very large content never allocates tens of megabytes and fails with OutOfMemory.
 * Drawing code keeps working in its logical coordinate space and scales the canvas instead.
 */
object BitmapBudget {
    const val MAX_PIXELS = 12_000_000.0
    const val MAX_SIDE = 12_000f

    fun fitScale(
        width: Int,
        height: Int,
        maxPixels: Double = MAX_PIXELS,
        maxSide: Float = MAX_SIDE
    ): Float {
        if (width <= 0 || height <= 0) return 1f
        val pixelScale = sqrt(maxPixels / (width.toDouble() * height.toDouble())).toFloat()
        val sideScale = maxSide / maxOf(width, height).toFloat()
        return minOf(1f, pixelScale, sideScale).coerceAtLeast(0.05f)
    }
}
