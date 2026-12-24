package com.ardeme.aibot.config

import android.graphics.Rect
import com.ardeme.aibot.vision.SkillCooldownDetector.Skill

/**
 * Screen-specific numbers the pipeline needs.
 *
 * Calibrated from real gameplay screenshots (2408x1080 landscape, the
 * device's actual capture resolution — MLBB always runs landscape, so if
 * your device reports a different resolution, rescale every value here
 * proportionally). Measured with a pixel grid against 3 screenshots from
 * a live custom/vs-AI match; see README.md "Calibration" for the method.
 *
 * Still approximate / needs live-match verification:
 *  - [selfHpBar]: none of the calibration screenshots showed the local
 *    hero's own HP bar in frame (MLBB only floats HP bars above *other*
 *    units' heads; your own hero's HP/mana lives in the bottom-left
 *    portrait HUD instead). Placeholder region kept below — capture a
 *    screenshot showing that portrait HUD and re-measure before relying
 *    on [HpBarDetector].
 *  - [enemyMinionTint] / [enemyNameplateColor]: only an *ally* creep
 *    nameplate (bright green, confirmed) was visible in the samples; the
 *    enemy/red equivalent is a reasonable estimate, not a direct
 *    pixel measurement — re-verify against a screenshot with a visible
 *    enemy minion or hero nameplate.
 */
data class BotConfig(
    val screenWidth: Int = 2408,
    val screenHeight: Int = 1080,

    // Stage 2: HP bar bounding box (left, top, right, bottom) in pixels.
    // NOT YET CONFIRMED — see class doc above.
    val selfHpBar: Rect = Rect(1110, 410, 1290, 430),

    // Stage 2: center point of each skill icon. Confirmed against the
    // 3-skill circular cluster to the upper-left of the basic-attack button.
    val skillIconCenters: Map<Skill, Pair<Int, Int>> = mapOf(
        Skill.SKILL_1 to (1695 to 925),
        Skill.SKILL_2 to (1820 to 730),
        Skill.ULTIMATE to (2015 to 610)
    ),
    val cooldownSaturationThreshold: Float = 0.25f,

    // Stage 4: movement joystick center + max drag radius. Confirmed.
    val joystickCenter: Pair<Int, Int> = 460 to 860,
    val joystickRadius: Int = 160,

    // Stage 4/6/7: fixed action buttons. Confirmed against the battle-spell row.
    val basicAttackButton: Pair<Int, Int> = 2020 to 880,
    val recallButton: Pair<Int, Int> = 1210 to 955,
    val regenButton: Pair<Int, Int> = 1350 to 955,
    val battleSpellButton: Pair<Int, Int> = 1490 to 955,

    // Stage 6: lane region of interest + minion tint colors.
    // Ally tint confirmed (bright green creep-vs-creep nameplate bar);
    // enemy tint is an estimate — re-verify (see class doc above).
    val laneRegion: Rect = Rect(700, 150, 2200, 1000),
    val enemyMinionTint: Int = android.graphics.Color.rgb(220, 50, 50),
    val allyMinionTint: Int = android.graphics.Color.rgb(87, 186, 5),

    // Stage 5: combat region of interest + enemy nameplate color estimate.
    val combatRegion: Rect = Rect(500, 100, 2300, 1000),
    val enemyNameplateColor: Int = android.graphics.Color.rgb(220, 50, 50),

    // Stage 5/6: approximate on-screen position of the player's own hero
    // (screen center, since the camera generally follows the hero).
    val heroScreenPosition: Pair<Int, Int> = 1204 to 540
)
