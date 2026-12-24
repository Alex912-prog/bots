# ARDEME AI Bot — Android screen-read + touch automation scaffold

An Android app scaffold implementing an 8-stage pipeline for reading a
game's screen in real time and driving it back via simulated touch,
**without root** (via [Shizuku](https://github.com/RikkaApps/Shizuku)).

## Scope & usage — read this first

This project is built and intended **only** for:
- Custom lobby matches, or
- "vs AI" / practice matches against in-game bots

It is **not** intended for ranked, classic, or any match with real
opponents — using automation there is unfair to other players and
against the game's terms of service. The code does not enforce this;
that responsibility is on whoever runs it.

## Architecture — the 8 stages

| Stage | What it does | Where |
|---|---|---|
| 1 | Read the screen (MediaProjection) + basic touch (Shizuku) | `capture/`, `input/ShizukuInputController.kt` |
| 2 | Simple state detection: HP bar %, skill cooldown ready/not | `vision/HpBarDetector.kt`, `vision/SkillCooldownDetector.kt` |
| 3 | One simple rule ("HP low -> retreat") | `decision/RuleEngine.kt` |
| 4 | Continuous movement (held-drag joystick simulation) | `input/MovementController.kt` |
| 5 | Basic combat detection (nearest enemy nameplate) | `vision/HeroDetector.kt` |
| 6 | Farming logic (nearest minion detection + move + attack) | `vision/MinionDetector.kt`, `action/ActionExecutor.kt` |
| 7 | Smarter prioritized decisions (behavior tree) | `decision/BehaviorTree.kt` |
| 8 | Optional slow "strategy advisor" hook (LLM-ready interface) | `decision/StrategyAdvisor.kt` |

All 8 stages are wired together in `orchestrator/BotLoopService.kt`,
which runs the capture -> vision -> decision -> action loop on a timer
while a much slower background coroutine polls the Stage 8 advisor.

## What is NOT included (and why)

- **No OpenCV.** Vision uses pure-Kotlin pixel sampling + a small
  template matcher (`vision/TemplateMatcher.kt`) instead, to avoid the
  native-library build risk of OpenCV's Android AAR. Swap it in later
  if you need whole-hero object detection.
- **No trained hero-detection model.** `HeroDetector` uses a nameplate
  color heuristic as a stand-in. Real hero detection (skins, VFX,
  camera motion) needs a trained on-device model — out of scope for this
  scaffold.
- **No calibrated coordinates.** Every pixel coordinate in
  `config/BotConfig.kt` is a placeholder. See "Calibration" below.

## Setup (no-root device)

1. Install [Shizuku](https://shizuku.rikka.app/download/) on the phone.
2. Android 11+: enable Developer Options -> Wireless debugging -> pair,
   then start Shizuku directly from its app (no PC needed).
   Android <11: connect once via `adb` from a PC to start Shizuku.
3. Install this app's debug APK (built by CI — see below, or
   `./gradlew assembleDebug` locally with the Android SDK installed).
4. Open the app -> "Connect Shizuku" -> grant the permission prompt.
5. "Start Screen Capture" -> approve the system screen-recording dialog.
6. "Start Bot Loop" -> switch to MLBB, enter a **custom lobby / vs AI**
   match.

## Calibration (required before Stage 2+ will work correctly)

The placeholder coordinates in `BotConfig.kt` are for a generic
1080x2400 layout and will not match your device/HUD exactly. See
`app/src/main/assets/templates/README.md` for the step-by-step process
to re-measure HP bar bounds, skill icon centers, joystick center/radius,
and action button positions from your own screenshots.

## CI

`.github/workflows/android-build.yml` builds a debug APK on every push
to `main` and uploads it as a workflow artifact (Actions tab -> latest
run -> Artifacts).

## Extending Stage 8 with a real LLM

`decision/StrategyAdvisor.kt` is an interface; `DefaultStrategyAdvisor`
is a no-op rule-based fallback so the app builds and runs without any
API key. Implement `StrategyAdvisor` with an OkHttp call to your LLM of
choice and swap it in inside `BotLoopService.onCreate()`.
