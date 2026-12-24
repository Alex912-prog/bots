package com.ardeme.aibot.decision

/** What the decision layer wants the action layer to do this tick. */
sealed class Decision {
    data class Retreat(val reason: String = "low_hp") : Decision()
    data class MoveTowards(val x: Int, val y: Int) : Decision()
    data class AttackMinion(val x: Int, val y: Int) : Decision()
    data class EngageEnemy(val x: Int, val y: Int, val useSkill: Boolean) : Decision()
    object Idle : Decision()
}
