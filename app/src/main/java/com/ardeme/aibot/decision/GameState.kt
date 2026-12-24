package com.ardeme.aibot.decision

import com.ardeme.aibot.vision.HeroDetector
import com.ardeme.aibot.vision.MinionDetector
import com.ardeme.aibot.vision.SkillCooldownDetector

/** Plain snapshot of "what the bot currently understands about the game". */
data class GameState(
    val selfHpFraction: Float,
    val skillReady: Map<SkillCooldownDetector.Skill, Boolean>,
    val nearestMinion: MinionDetector.Detection?,
    val nearestEnemy: HeroDetector.EnemyNearby?,
    val timestampMs: Long
)
