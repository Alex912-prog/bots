package com.ardeme.aibot.vision

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.sqrt

/**
 * Stage 2/5/6 — a small, dependency-free template matcher.
 *
 * This is deliberately NOT OpenCV: pulling in OpenCV's native Android
 * AAR adds a lot of build risk (large binaries, native ABI matrices) for
 * a scaffold stage. This pure-Kotlin normalized cross-correlation search
 * is slower on large search areas but is enough for matching small,
 * fixed-size icons (skill buttons, minimap markers) within a cropped
 * region of interest. Swap in OpenCV later if you need whole-hero
 * detection at full-frame scale.
 */
object TemplateMatcher {

    data class MatchResult(val x: Int, val y: Int, val score: Double)

    /**
     * Slides [template] over [haystack] restricted to [searchLeft]..[searchRight] /
     * [searchTop]..[searchBottom], returning the best match if its score
     * clears [minScore] (0..1, higher = more similar).
     */
    fun find(
        haystack: Bitmap,
        template: Bitmap,
        searchLeft: Int, searchTop: Int, searchRight: Int, searchBottom: Int,
        step: Int = 2,
        minScore: Double = 0.85
    ): MatchResult? {
        val tw = template.width
        val th = template.height
        var best: MatchResult? = null

        val left = searchLeft.coerceIn(0, haystack.width - tw)
        val top = searchTop.coerceIn(0, haystack.height - th)
        val right = (searchRight - tw).coerceIn(left, haystack.width - tw)
        val bottom = (searchBottom - th).coerceIn(top, haystack.height - th)

        var y = top
        while (y <= bottom) {
            var x = left
            while (x <= right) {
                val score = similarity(haystack, template, x, y)
                if (score >= minScore && (best == null || score > best!!.score)) {
                    best = MatchResult(x + tw / 2, y + th / 2, score)
                }
                x += step
            }
            y += step
        }
        return best
    }

    /** Grayscale normalized similarity in [0,1], sampled on a coarse grid for speed. */
    private fun similarity(haystack: Bitmap, template: Bitmap, offsetX: Int, offsetY: Int): Double {
        val sampleStep = 3
        var diffSum = 0.0
        var samples = 0
        var ty = 0
        while (ty < template.height) {
            var tx = 0
            while (tx < template.width) {
                val hx = offsetX + tx
                val hy = offsetY + ty
                if (hx < haystack.width && hy < haystack.height) {
                    val a = luminance(template.getPixel(tx, ty))
                    val b = luminance(haystack.getPixel(hx, hy))
                    diffSum += (a - b) * (a - b)
                    samples++
                }
                tx += sampleStep
            }
            ty += sampleStep
        }
        if (samples == 0) return 0.0
        val rmse = sqrt(diffSum / samples)
        return (1.0 - rmse / 255.0).coerceIn(0.0, 1.0)
    }

    private fun luminance(color: Int): Double =
        0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)
}
