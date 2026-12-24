# Calibration templates go here

This folder is intentionally empty. `TemplateMatcher` and the coordinate
values in `BotConfig.kt` are placeholders — they will not line up with
your device's actual resolution or MLBB's actual HUD layout.

To calibrate:

1. Take a full-resolution screenshot from the target device while in a
   custom-lobby / vs-AI match (menus, mid-fight, low HP, skills on
   cooldown, etc).
2. Open the screenshot in any image editor and note pixel coordinates for:
   - the HP bar's left/top/right/bottom
   - each skill icon's center
   - the movement joystick's center and max drag radius
   - the basic-attack and recall button centers
3. Update the corresponding fields in `BotConfig.kt`.
4. For icon-based detection (Stage 2/5/6), crop small (40-80px) PNGs of
   the specific UI element (e.g. a ready vs. greyed-out skill icon) and
   drop them here; wire them into `TemplateMatcher.find(...)` calls.

Nothing here is bundled with real game assets — you must supply your own
screenshots from a device you own.
