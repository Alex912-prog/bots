package com.ardeme.aibot.vision

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Stage 2 — the simplest possible perception primitive: sample pixel
 * colors at known screen coordinates. This is enough for things like
 * "is the HP bar red/low" without pulling in a full computer-vision
 * dependency. Coordinates come from [com.ardeme.aibot.config.BotConfig]
 * and must be calibrated against real screenshots from the target device.
 */
object ColorSampler {

    fun colorAt(bitmap: Bitmap, x: Int, y: Int): Int? {
        if (x < 0 || y < 0 || x >= bitmap.width || y >= bitmap.height) return null
        return bitmap.getPixel(x, y)
    }

    /** Average color over a small rectangle, more robust than a single pixel. */
    fun averageColor(bitmap: Bitmap, left: Int, top: Int, right: Int, bottom: Int): Int {
        var r = 0L; var g = 0L; var b = 0L; var count = 0L
        val l = left.coerceIn(0, bitmap.width - 1)
        val t = top.coerceIn(0, bitmap.height - 1)
        val rr = right.coerceIn(0, bitmap.width - 1)
        val bb = bottom.coerceIn(0, bitmap.height - 1)
        for (y in t..bb) {
            for (x in l..rr) {
                val c = bitmap.getPixel(x, y)
                r += Color.red(c); g += Color.green(c); b += Color.blue(c); count++
            }
        }
        if (count == 0L) return Color.BLACK
        return Color.rgb((r / count).toInt(), (g / count).toInt(), (b / count).toInt())
    }

    fun isCloseTo(color: Int, target: Int, tolerance: Int = 30): Boolean {
        return Math.abs(Color.red(color) - Color.red(target)) <= tolerance &&
            Math.abs(Color.green(color) - Color.green(target)) <= tolerance &&
            Math.abs(Color.blue(color) - Color.blue(target)) <= tolerance
    }
}
