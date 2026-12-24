package com.ardeme.aibot.vision

import android.graphics.Bitmap
import com.ardeme.aibot.config.BotConfig
import com.ardeme.aibot.decision.GameState

/**
 * Stage 2/5/6 aggregator — turns one raw frame into a [GameState] the
 * decision layer (Stage 3/7/8) can reason about without touching pixels.
 */
class GameStateReader(config: BotConfig) {

    private val hpDetector = HpBarDetector(config)
    private val skillDetector = SkillCooldownDetector(config)
    private val minionDetector = MinionDetector(config)
    private val heroDetector = HeroDetector(config)

    fun read(frame: Bitmap): GameState {
        return GameState(
            selfHpFraction = hpDetector.readSelfHpFraction(frame) ?: 1f,
            skillReady = skillDetector.readyStates(frame),
            nearestMinion = minionDetector.findNearestMinion(frame),
            nearestEnemy = heroDetector.findNearestEnemy(frame),
            timestampMs = System.currentTimeMillis()
        )
    }
}
