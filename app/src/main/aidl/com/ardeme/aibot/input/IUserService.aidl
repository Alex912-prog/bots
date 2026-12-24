package com.ardeme.aibot.input;

// Runs with shell (ADB) identity granted by Shizuku. This is what lets us
// inject touch input without root: Shizuku hands this process shell UID,
// and shell UID is allowed to run the "input" binary that talks to
// /dev/input directly.
interface IUserService {
    void tap(int x, int y);
    void swipe(int x1, int y1, int x2, int y2, int durationMs);
    // Sends a sequence of intermediate points to simulate a continuous
    // held drag (used for the movement joystick, Stage 4).
    void dragPath(in int[] xs, in int[] ys, int stepDelayMs);
    void keyEvent(int keyCode);
    void exit();
}
