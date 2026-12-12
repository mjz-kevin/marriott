package com.marriott.mrt.core.util

/**
 * Common constants for the apps components/UI framework
 */
object Common {
    /**
     * Specify the UI mode for any UI component that supports it.
     */
    enum class UIMode {
        /**
         * Automatically set based on the device's UI mode (light/dark).
         */
        AUTO,

        /**
         * Force Light mode UI.
         */
        LIGHT,

        /**
         * Force Dark mode UI.
         */
        DARK
    }
}
