package com.marriott.mrt.v10.core.android_components.view

import android.content.res.Resources
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

object EdgeToEdgeUtils {

    fun setupNavigationBarEdgeToEdge(window: Window, rootView: View) {
        // Disable the system contrast scrim (always fully transparent).
        window.isNavigationBarContrastEnforced = false

        val controller = WindowCompat.getInsetsController(window, rootView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    fun setupNavigationBarEdgeToEdgeForDialog(window: Window, lightNavigationBarIcons: Boolean) {
        // Disable the system contrast scrim (always fully transparent).
        window.isNavigationBarContrastEnforced = false

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightNavigationBars = lightNavigationBarIcons
    }

    fun getStatusBarHeight(view: View?): Int {
        view ?: return 0

        return ViewCompat.getRootWindowInsets(view)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top
            ?: 0
    }

    fun getNavigationBarHeight(view: View?): Int {
        view ?: return 0

        return ViewCompat.getRootWindowInsets(view)
            ?.getInsets(WindowInsetsCompat.Type.navigationBars())
            ?.bottom
            ?: 0
    }

    fun getWindowHeight(windowManager: WindowManager?): Int {
        val fallbackHeight = Resources.getSystem().displayMetrics.heightPixels
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager?.currentWindowMetrics?.bounds?.height() ?: fallbackHeight
        } else {
            fallbackHeight
        }
    }
}

/**
 * Returns the system navigation bar bottom inset as [Dp].
 *
 * Prefer this over [androidx.compose.foundation.layout.WindowInsets.navigationBars] inside
 * fragments hosted below the app bottom navigation, where window insets may already be consumed
 * upstream and report 0.
 */
@Composable
fun rememberNavigationBarBottomPadding(): Dp {
    val rootView = LocalView.current.rootView
    val density = LocalDensity.current
    return produceState(
        initialValue = resolveNavigationBarHeight(density, rootView),
        key1 = rootView,
        key2 = density,
    ) {
        fun update() {
            value = resolveNavigationBarHeight(density, rootView)
        }

        val layoutListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            update()
        }

        rootView.addOnLayoutChangeListener(layoutListener)
        update()

        awaitDispose {
            rootView.removeOnLayoutChangeListener(layoutListener)
        }
    }.value
}

private fun resolveNavigationBarHeight(density: Density, rootView: View): Dp {
    return with(density) { EdgeToEdgeUtils.getNavigationBarHeight(rootView).toDp() }
}
