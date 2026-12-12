package com.marriott.components.view_extensions

import android.view.ViewGroup

/**
 * Recursively traverse all child views and view groups and invalidates
 * the layout to be remeasured and drawn. This bypasses cached measurements
 * that might prevent the ViewGroup from displaying properly as the
 * previously cached measurements could be invalid.
 *
 * Only call this to force refresh the children when you are experiencing
 * issues with child views not being laid out properly as this bypasses normal
 * layout optimizations.
 */
fun ViewGroup.forceLayoutAllChildren() {
    for (i in 0 until this.childCount) {
        val child = this.getChildAt(i)
        child.forceLayout()
        if (child is ViewGroup) {
            child.forceLayoutAllChildren()
        }
    }
}
