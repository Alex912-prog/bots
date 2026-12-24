package com.ardeme.aibot.action

import com.ardeme.aibot.config.BotConfig
import com.ardeme.aibot.decision.Decision
import com.ardeme.aibot.input.MovementController
import com.ardeme.aibot.input.ShizukuInputController
import com.ardeme.aibot.vision.SkillCooldownDetector.Skill

/**
 * Stage 4/6/7 — translates an abstract [Decision] into concrete touches on
 * the screen via [ShizukuInputController]. This is the only class that
 * should know about actual screen coordinates for buttons/skills.
 */
class ActionExecutor(
    private val input: ShizukuInputController,
    private val movement: MovementController,
    private val config: BotConfig
) {

    fun execute(decision: Decision) {
        when (decision) {
            is Decision.Retreat -> retreat()
            is Decision.MoveTowards -> movement.moveTowardsPoint(decision.x, decision.y, durationMs = 250)
            is Decision.AttackMinion -> attackAt(decision.x, decision.y)
            is Decision.EngageEnemy -> engage(decision)
            is Decision.Idle -> Unit
        }
    }

    private fun retreat() {
        val recall = config.recallButton
        input.tap(recall.first, recall.second)
    }

    private fun attackAt(x: Int, y: Int) {
        movement.moveTowardsPoint(x, y, durationMs = 200)
        val attack = config.basicAttackButton
        input.tap(attack.first, attack.second)
    }

    private fun engage(decision: Decision.EngageEnemy) {
        movement.moveTowardsPoint(decision.x, decision.y, durationMs = 200)
        if (decision.useSkill) {
            val skillPoint = config.skillIconCenters[Skill.SKILL_1] ?: config.basicAttackButton
            input.tap(skillPoint.first, skillPoint.second)
        }
        val attack = config.basicAttackButton
        input.tap(attack.first, attack.second)
    }
}
