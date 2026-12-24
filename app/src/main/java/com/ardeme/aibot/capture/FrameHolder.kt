package com.ardeme.aibot.capture

import android.graphics.Bitmap
import java.util.concurrent.atomic.AtomicReference

/**
 * Stage 1 — the single shared "latest frame" the whole pipeline reads from.
 * Capture writes here as fast as MediaProjection delivers frames; the
 * vision layer (Stage 2+) reads whatever the latest snapshot is on each
 * loop tick. We intentionally drop frames rather than queue them: for a
 * real-time bot, an old frame is worse than a missing one.
 */
object FrameHolder {
    private val latest = AtomicReference<Bitmap?>(null)

    fun publish(bitmap: Bitmap) {
        latest.getAndSet(bitmap)?.recycle()
    }

    fun current(): Bitmap? = latest.get()

    fun clear() {
        latest.getAndSet(null)?.recycle()
    }
}
