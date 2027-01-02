package com.daycue.app.activities

import android.app.Activity
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.abs

/** Keeps the search bar and keyboard together: closing one closes the other. */
object SearchGuard {
    private var field: View? = null
    private var onClose: (() -> Unit)? = null
    private var watcher: ViewTreeObserver.OnPreDrawListener? = null
    private var decor: View? = null
    private var downX = 0f
    private var downY = 0f

    fun attach(activity: Activity, view: SearchView, closed: () -> Unit) {
        detach()
        field = view
        onClose = closed
        val root = activity.window.decorView
        decor = root
        var keyboardSeen = false
        watcher = ViewTreeObserver.OnPreDrawListener {
            val visible = ViewCompat.getRootWindowInsets(root)?.isVisible(WindowInsetsCompat.Type.ime()) == true
            if (visible) {
                keyboardSeen = true
            } else if (keyboardSeen) {
                keyboardSeen = false
                root.post { close() }
            }
            true
        }
        root.viewTreeObserver.addOnPreDrawListener(watcher)
        view.findViewById<View>(androidx.appcompat.R.id.search_close_btn)?.setOnClickListener { close() }
    }

    private fun detach() {
        watcher?.let { decor?.viewTreeObserver?.removeOnPreDrawListener(it) }
        watcher = null
        decor = null
        field = null
        onClose = null
    }

    fun close() {
        val view = field ?: return
        val done = onClose
        view.clearFocus()
        val keyboard = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        keyboard.hideSoftInputFromWindow(view.windowToken, 0)
        detach()
        done?.invoke()
    }

    /** A tap below the search bar closes it, after the tap has done its job. */
    fun touch(event: MotionEvent) {
        val view = field ?: return
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            downX = event.rawX
            downY = event.rawY
        } else if (event.actionMasked == MotionEvent.ACTION_UP) {
            val slop = ViewConfiguration.get(view.context).scaledTouchSlop
            val position = IntArray(2)
            view.getLocationOnScreen(position)
            val outside = event.rawY > position[1] + view.height
            if (outside && abs(event.rawX - downX) < slop && abs(event.rawY - downY) < slop) view.post { close() }
        }
    }
}
