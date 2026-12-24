package com.ardeme.aibot.input

import com.ardeme.aibot.config.BotConfig
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stage 4 — continuous movement.
 *
 * MLBB's movement joystick needs a *held* drag, not an instant swipe.
 * We approximate "hold and steer" by streaming a path of nearby points
 * through [ShizukuInputController.dragPath], which chains short swipes
 * with small delays so the OS never sees the finger fully lift.
 */
class MovementController(private val input: ShizukuInputController, private val config: BotConfig) {

    /** Move in [angleDegrees] (0 = right, 90 = up) for [durationMs]. */
    fun moveInDirection(angleDegrees: Double, durationMs: Int) {
        val origin = config.joystickCenter
        val radius = config.joystickRadius
        val rad = Math.toRadians(angleDegrees)
        val target = Pair(
            origin.first + (radius * cos(rad)).toInt(),
            origin.second - (radius * sin(rad)).toInt()
        )

        val steps = (durationMs / 40).coerceAtLeast(1)
        val path = buildList {
            add(origin)
            repeat(steps) { add(target) } // re-assert the held position
        }
        input.dragPath(path, stepDelayMs = 40)
    }

    /** Release the joystick back to its neutral center. */
    fun stopMoving() {
        input.tap(config.joystickCenter.first, config.joystickCenter.second)
    }

    /** Move towards an absolute screen point (e.g. a detected minion or lane waypoint). */
    fun moveTowardsPoint(targetX: Int, targetY: Int, durationMs: Int) {
        val origin = config.joystickCenter
        val dx = (targetX - origin.first).toDouble()
        val dy = (origin.second - targetY).toDouble()
        val angle = Math.toDegrees(Math.atan2(dy, dx))
        moveInDirection(angle, durationMs)
    }
}
