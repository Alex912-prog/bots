package com.ardeme.aibot.vision

import android.graphics.Bitmap
import com.ardeme.aibot.config.BotConfig

/**
 * Stage 5 — approximate enemy-hero presence detection.
 *
 * This is the hardest perception problem in the whole pipeline (see the
 * analysis notes in README.md): skins, VFX, and camera motion make
 * classic template matching unreliable for full hero models. This
 * placeholder detects enemy *name-plate health bars* instead (a much
 * more visually consistent UI element: a small red bar with a fixed
 * shape that floats above every enemy unit), which is a reasonable
 * proxy for "is an enemy hero nearby" without needing a trained model.
 *
 * Swap this out for a trained object-detection model (e.g. a small
 * on-device TFLite model) once you have enough calibration screenshots —
 * the interface below is designed so callers don't need to change.
 */
class HeroDetector(private val config: BotConfig) {

    data class EnemyNearby(val x: Int, val y: Int, val confidence: Double)

    fun findNearestEnemy(frame: Bitmap): EnemyNearby? {
        val roi = config.combatRegion
        val step = 16
        var best: EnemyNearby? = null

        var y = roi.top
        while (y < roi.bottom) {
            var x = roi.left
            while (x < roi.right) {
                val color = ColorSampler.colorAt(frame, x, y)
                if (color != null && ColorSampler.isCloseTo(color, config.enemyNameplateColor, tolerance = 28)) {
                    val confidence = 0.6 // heuristic placeholder; a real model would give a proper score
                    if (best == null || confidence > best!!.confidence) {
                        best = EnemyNearby(x, y, confidence)
                    }
                }
                x += step
            }
            y += step
        }
        return best
    }
}
