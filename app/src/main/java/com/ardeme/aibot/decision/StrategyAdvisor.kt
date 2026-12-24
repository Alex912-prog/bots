package com.ardeme.aibot.decision

/**
 * Stage 8 — optional hook for a higher-level "strategic" opinion on top
 * of the Stage 7 behavior tree. Implementations are expected to be slow
 * (network calls, LLM inference) and are consulted on a much lower
 * frequency than the main loop — never in the hot reflex path.
 */
interface StrategyAdvisor {
    /**
     * Returns a coarse directive such as "push_top_lane", "group_for_objective",
     * or null if it has nothing useful to add right now. The behavior tree
     * (or a wrapper around it) should treat this as a bias, not an override,
     * since it may be stale by the time it arrives.
     */
    suspend fun adviseStrategy(recentStates: List<GameState>): String?
}
