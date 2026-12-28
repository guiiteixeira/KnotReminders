package com.example.knot

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Pads this view by the system-bar insets (status bar on top, navigation
 * bar at the bottom).
 *
 * At targetSdk 35 Android 15 enforces edge-to-edge: content is drawn
 * behind the system bars unless the app handles the insets itself, which
 * hid the first field of the reminder form behind the top bar. When the
 * decor already consumed the insets (older Android versions), this
 * receives zero insets and adds no padding, so there is no double gap.
 */
fun View.applySystemBarInsetsPadding() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
    }
}
