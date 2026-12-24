package com.ardeme.aibot.decision

import com.ardeme.aibot.vision.SkillCooldownDetector.Skill

/**
 * Stage 7 — a priority-ordered behavior tree replacing the flat rules of
 * Stage 3. Each node is tried in order; the first one that "succeeds"
 * (returns a non-null Decision) wins for this tick. This is the same
 * idea as Stage 3's RuleEngine but structured so priorities are easy to
 * re-order and each condition is testable on its own.
 */
class BehaviorTree {

    private val nodes: List<(GameState) -> Decision?> = listOf(
        ::retreatIfCritical,
        ::engageIfEnemyInRangeWithSkill,
        ::engageIfEnemyInRange,
        ::farmNearestMinion
    )

    fun decide(state: GameState): Decision {
        for (node in nodes) {
            node(state)?.let { return it }
        }
        return Decision.Idle
    }

    private fun retreatIfCritical(state: GameState): Decision? =
        if (state.selfHpFraction < 0.25f) Decision.Retreat("critical_hp") else null

    private fun engageIfEnemyInRangeWithSkill(state: GameState): Decision? {
        val enemy = state.nearestEnemy ?: return null
        val skillReady = state.skillReady[Skill.SKILL_1] == true
        return if (skillReady) Decision.EngageEnemy(enemy.x, enemy.y, useSkill = true) else null
    }

    private fun engageIfEnemyInRange(state: GameState): Decision? {
        val enemy = state.nearestEnemy ?: return null
        // Don't engage without HP margin and without at least a basic attack option.
        return if (state.selfHpFraction > 0.4f) Decision.EngageEnemy(enemy.x, enemy.y, useSkill = false) else null
    }

    private fun farmNearestMinion(state: GameState): Decision? =
        state.nearestMinion?.let { Decision.AttackMinion(it.x, it.y) }
}
