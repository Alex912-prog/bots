package com.ardeme.aibot.decision

/**
 * Stage 8 default implementation — a no-op / rule-based fallback so the
 * app builds and runs fully offline without any external API key. Wire a
 * real LLM-backed [StrategyAdvisor] later (e.g. calling an internal
 * endpoint via OkHttp) without touching the orchestrator's call sites.
 */
class DefaultStrategyAdvisor : StrategyAdvisor {
    override suspend fun adviseStrategy(recentStates: List<GameState>): String? {
        val lastState = recentStates.lastOrNull() ?: return null
        return when {
            lastState.selfHpFraction < 0.3f -> "regroup_and_recall"
            lastState.nearestEnemy != null -> "cautious_engage"
            else -> "farm_lane"
        }
    }
}
