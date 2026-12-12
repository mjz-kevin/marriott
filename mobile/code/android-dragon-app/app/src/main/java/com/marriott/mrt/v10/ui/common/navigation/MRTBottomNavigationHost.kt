package com.marriott.mrt.v10.ui.common.navigation

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.AbstractComposeView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.LiveData
import androidx.navigation.NavController
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

/**
 * Android View host for [MRTBottomNavigation] composable, used in XML layouts and data binding.
 * Exposes the same API surface previously provided by [MRTBottomNavigationView].
 */
class MRTBottomNavigationHost @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AbstractComposeView(context, attrs, defStyleAttr) {

    val controller = MRTBottomNavigationController()

    var selectedItemId: Int
        get() = controller.selectedItemId
        set(value) {
            controller.selectedItemId = value
        }

    fun setupWithNavController(
        selectedItemId: Int?,
        navGraphIds: List<Int>,
        fragmentManager: FragmentManager,
        containerId: Int,
        intent: Intent?,
        activity: FragmentActivity,
    ): LiveData<Pair<NavController, Boolean>> =
        controller.setupWithNavController(
            selectedItemId = selectedItemId,
            navGraphIds = navGraphIds,
            fragmentManager = fragmentManager,
            containerId = containerId,
            intent = intent,
            activity = activity,
        )

    fun handleDeepLinks(intent: Intent) = controller.handleDeepLinks(intent)

    fun hide() = controller.hide()

    fun show() = controller.show()

    fun setShowNavigationBarSpacer(visible: Boolean) =
        controller.setShowNavigationBarSpacer(visible)

    fun toggleBadgeOnItem(itemId: Int, isVisible: Boolean) =
        controller.toggleBadgeOnItem(itemId, isVisible)

    fun showUpIcon(itemId: Int, showUpIcon: Boolean) =
        controller.showUpIcon(itemId, showUpIcon)

    @Composable
    override fun Content() {
        BonvoyTheme {
            MRTBottomNavigation(controller = controller)
        }
    }
}
