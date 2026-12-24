package com.ardeme.aibot.vision

import android.graphics.Bitmap
import com.ardeme.aibot.config.BotConfig

/**
 * Stage 6 — approximate lane-minion detection.
 *
 * Real minion detection needs a trained object detector to be reliable
 * (skins, particle effects, and camera zoom all change appearance).
 * As a buildable starting point, this scans a lane-shaped region of
 * interest for clusters of the enemy/ally minion team-color tint that
 * MLBB renders under each unit's health bar, and returns the nearest
 * cluster's screen position. Replace with a trained detector for
 * production-quality accuracy.
 */
class MinionDetector(private val config: BotConfig) {

    data class Detection(val x: Int, val y: Int, val isEnemy: Boolean)

    fun findNearestMinion(frame: Bitmap): Detection? {
        val roi = config.laneRegion
        val gridStep = 20
        var best: Detection? = null
        var bestDistance = Double.MAX_VALUE
        val originX = config.heroScreenPosition.first
        val originY = config.heroScreenPosition.second

        var y = roi.top
        while (y < roi.bottom) {
            var x = roi.left
            while (x < roi.right) {
                val color = ColorSampler.colorAt(frame, x, y)
                if (color != null) {
                    val enemyMatch = ColorSampler.isCloseTo(color, config.enemyMinionTint, tolerance = 35)
                    val allyMatch = ColorSampler.isCloseTo(color, config.allyMinionTint, tolerance = 35)
                    if (enemyMatch || allyMatch) {
                        val dx = (x - originX).toDouble()
                        val dy = (y - originY).toDouble()
                        val distance = Math.sqrt(dx * dx + dy * dy)
                        if (distance < bestDistance) {
                            bestDistance = distance
                            best = Detection(x, y, isEnemy = enemyMatch)
                        }
                    }
                }
                x += gridStep
            }
            y += gridStep
        }
        return best
    }
}
