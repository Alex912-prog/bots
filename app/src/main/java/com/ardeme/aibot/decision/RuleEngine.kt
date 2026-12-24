package com.ardeme.aibot.decision

/**
 * Stage 3 — the simplest possible decision layer: a small ordered list of
 * "if condition then action" rules, checked top to bottom. This is
 * intentionally dumb and predictable so you can verify Stages 1-3 work
 * end-to-end before adding the more complex behavior tree (Stage 7).
 */
class RuleEngine(private val retreatHpThreshold: Float = 0.3f) {

    fun decide(state: GameState): Decision {
        if (state.selfHpFraction < retreatHpThreshold) {
            return Decision.Retreat()
        }
        state.nearestMinion?.let {
            return Decision.AttackMinion(it.x, it.y)
        }
        return Decision.Idle
    }
}
