package com.ardeme.aibot.vision

import android.graphics.Bitmap
import android.graphics.Color
import com.ardeme.aibot.config.BotConfig

/**
 * Stage 2 — reads whether each skill (1, 2, 3, ultimate) is ready.
 *
 * MLBB dims/greys-out a skill icon while it's on cooldown. We approximate
 * "ready" by checking color saturation at the icon's center: a greyed-out
 * icon has low saturation, a ready (full-color) icon does not.
 */
class SkillCooldownDetector(private val config: BotConfig) {

    // MLBB has 3 hero abilities, not 4: Skill 1, Skill 2, and the Ultimate.
    enum class Skill { SKILL_1, SKILL_2, ULTIMATE }

    fun isReady(frame: Bitmap, skill: Skill): Boolean {
        val point = config.skillIconCenters[skill] ?: return false
        val color = ColorSampler.averageColor(
            frame, point.first - 6, point.second - 6, point.first + 6, point.second + 6
        )
        return saturation(color) > config.cooldownSaturationThreshold
    }

    fun readyStates(frame: Bitmap): Map<Skill, Boolean> =
        Skill.entries.associateWith { isReady(frame, it) }

    private fun saturation(color: Int): Float {
        val r = Color.red(color) / 255f
        val g = Color.green(color) / 255f
        val b = Color.blue(color) / 255f
        val maxC = maxOf(r, g, b)
        val minC = minOf(r, g, b)
        if (maxC == 0f) return 0f
        return (maxC - minC) / maxC
    }
}
