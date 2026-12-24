package com.ardeme.aibot.vision

import android.graphics.Bitmap
import android.graphics.Color
import com.ardeme.aibot.config.BotConfig

/**
 * Stage 2 — reads the local hero's HP percentage.
 *
 * MLBB's HP bar is a horizontal gradient bar with a consistent
 * green -> yellow -> red color ramp. We scan along the bar's width and
 * find where it stops being "filled" (i.e. turns into the empty/background
 * color), which gives an approximate fill percentage.
 */
class HpBarDetector(private val config: BotConfig) {

    /** Returns HP fraction in [0.0, 1.0], or null if the bar wasn't found. */
    fun readSelfHpFraction(frame: Bitmap): Float? {
        val bar = config.selfHpBar
        val y = (bar.top + bar.bottom) / 2
        val totalWidth = bar.right - bar.left
        if (totalWidth <= 0) return null

        var filledWidth = 0
        for (x in bar.left until bar.right) {
            val color = ColorSampler.colorAt(frame, x, y) ?: continue
            if (isFilledHpColor(color)) {
                filledWidth = x - bar.left
            }
        }
        return (filledWidth.toFloat() / totalWidth.toFloat()).coerceIn(0f, 1f)
    }

    private fun isFilledHpColor(color: Int): Boolean {
        // Filled HP is some shade of green/yellow/red/orange with decent
        // saturation; empty/background is dark gray. This is a coarse
        // heuristic meant to be re-tuned once you have real screenshots.
        val r = Color.red(color); val g = Color.green(color); val b = Color.blue(color)
        val maxC = maxOf(r, g, b)
        val minC = minOf(r, g, b)
        val saturationLike = maxC - minC
        return maxC > 60 && saturationLike > 25
    }
}
