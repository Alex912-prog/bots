package com.ardeme.aibot.input

/**
 * Executed by Shizuku with shell (ADB) identity — not root, not our app's
 * own uid. This is the process that actually performs the touch injection.
 * The rest of the app talks to this over Binder via [ShizukuInputController].
 */
class UserService : IUserService.Stub() {

    private fun shell(vararg command: String) {
        try {
            val process = ProcessBuilder(*command)
                .redirectErrorStream(true)
                .start()
            process.waitFor()
        } catch (e: Exception) {
            // Swallow: the orchestrator surfaces connectivity issues via
            // ShizukuInputController.isReady(), not exceptions from here.
        }
    }

    override fun tap(x: Int, y: Int) {
        shell("input", "tap", x.toString(), y.toString())
    }

    override fun swipe(x1: Int, y1: Int, x2: Int, y2: Int, durationMs: Int) {
        shell("input", "swipe", x1.toString(), y1.toString(), x2.toString(), y2.toString(), durationMs.toString())
    }

    override fun dragPath(xs: IntArray, ys: IntArray, stepDelayMs: Int) {
        // Simulate a continuously held drag (e.g. MLBB's movement joystick)
        // by chaining short swipes between consecutive points. A single
        // long "input swipe" call is released instantly on some OEM ROMs,
        // so we hop between points instead to keep the finger "down".
        if (xs.size < 2) return
        for (i in 0 until xs.size - 1) {
            shell(
                "input", "swipe",
                xs[i].toString(), ys[i].toString(),
                xs[i + 1].toString(), ys[i + 1].toString(),
                stepDelayMs.toString()
            )
        }
    }

    override fun keyEvent(keyCode: Int) {
        shell("input", "keyevent", keyCode.toString())
    }

    override fun exit() {
        System.exit(0)
    }
}
