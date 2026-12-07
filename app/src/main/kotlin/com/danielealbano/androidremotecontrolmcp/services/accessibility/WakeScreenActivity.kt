package com.danielealbano.androidremotecontrolmcp.services.accessibility

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Invisible [Activity] that turns the display on and then closes itself.
 *
 * A dozing device does not lay out app windows, so no touch or node action can reach an app while
 * the display is off. [Activity.setTurnScreenOn] is the supported way for an app to wake the display
 * (the wake-lock flag `ACQUIRE_CAUSES_WAKEUP` is deprecated since API 33). On Android 13+ it only
 * works while the app holds the "Turn screen on" special app access (`TURN_SCREEN_ON`).
 *
 * Started by [ActionExecutorImpl.wakeScreen]. It does not dismiss a secure lock screen.
 */
class WakeScreenActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        // The flag is applied when the window becomes visible, so the activity must live past onResume.
        handler.postDelayed(::finish, VISIBLE_MS)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private companion object {
        const val VISIBLE_MS = 1_000L
    }
}
