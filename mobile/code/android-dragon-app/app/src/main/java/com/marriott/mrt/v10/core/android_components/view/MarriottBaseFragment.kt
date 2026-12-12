package com.marriott.mrt.v10.core.android_components.view

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.CallSuper
import androidx.annotation.StringRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.BaseTransientBottomBar.Duration
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.LifecycleEventTracker
import com.marriott.mrt.v10.core.analytics.tracker.PageTracker
import com.marriott.mrt.v10.core.analytics.tracker.TrackingSurface
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationHost
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Mandatory base class for all new fragments.
 *
 * Supports automatically managing bottom navigation display state in onResume.
 *
 * Leaves Crittercism bread crumbs.
 */

/**
 * Provide this destination ID from getSignInDestinationId() when the screen doesn't require sign in
 */
const val DESTINATION_NO_SIGN_IN_REQUIRED = -1

/**
 * Provide this destination ID from getSignInDestinationId() when on a sign in screen
 */
const val DESTINATION_IS_SIGN_IN = -2

abstract class MarriottBaseFragment : Fragment(), PageTracker {

    private var mrtBottomNavigationView: MRTBottomNavigationHost? = null

    /**
     * Implement to return:
     * [DESTINATION_NO_SIGN_IN_REQUIRED] - if a screen doesn't require authentication
     * [DESTINATION_IS_SIGN_IN] - if this is a sign in screen
     * OR the nav graph ID of the sign in screen the user should be taken to if they're signed out
     */
    protected abstract fun getSignInDestinationId(): Int

    @Inject
    lateinit var trackingService: TrackingService
    private val lifecycleEventTracker by lazy { LifecycleEventTracker(this) }
    override val pageName: String = this.javaClass.name

    @CallSuper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(lifecycleEventTracker)
    }

    @CallSuper
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mrtBottomNavigationView = (activity as? MainActivity)?.mrtBottomNavigationView
    }

    @CallSuper
    override fun onResume() {
        super.onResume()
        handleBottomNavigationDisplay()
        handleNavigationBarInsets()
        handleSystemBarAppearance()
        updateComposeSnackbarBottomPadding()
    }

    @CallSuper
    override fun onPause() {
        super.onPause()
    }

    @CallSuper
    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    /**
     * for CNAPP-224, by default set to HIDE,only 1st layer tab set to SHOW
     * Controls bottom navigation display behavior in [onResume].
     *
     * [BottomNavigationDisplayBehaviour.SHOW] Show bottom navigation.
     * [BottomNavigationDisplayBehaviour.HIDE] Hide bottom navigation.
     * [BottomNavigationDisplayBehaviour.DONT_CHANGE] Don't change current display state. Useful for child fragments etc.
     *
     * @return This default implementation returns [BottomNavigationDisplayBehaviour.SHOW].
     */
    protected open fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.HIDE

    /**
     * Controls the status bar foreground icon colors. Return light if you want the icons to be
     * white (a color that would appear well on a dark background). Return dark if you wish for your
     * icons to be gray/black (a color that would appear well on a light background).
     *
     * By default, this will use the current dark theme status to drive the colors of the status bar
     */
    protected open fun statusBarIconDisplayColor(): StatusIconColors {
        return if (isDarkModeEnabled()) StatusIconColors.LIGHT else StatusIconColors.DARK
    }

    /**
     * When true, content may extend into the system navigation bar area (Spacer hidden).
     * When false (default), the bottom nav host keeps a Spacer for nav bar inset padding.
     */
    protected open fun extendsIntoNavigationBarArea(): Boolean = false

    protected open val composeSnackbarMarginExtra: Dp = 0.dp

    protected open val composeSnackbarBottomPadding: Dp
        get() = resolveDefaultComposeSnackbarBottomPadding()

    protected fun resolveDefaultComposeSnackbarBottomPadding(): Dp {
        val navigationBarBottomPadding = view?.rootView?.let { rootView ->
            with(resources.displayMetrics) {
                EdgeToEdgeUtils.getNavigationBarHeight(rootView).toFloat() / density
            }.dp
        } ?: 0.dp
        val includeNavigationBar = bottomNavigationDisplayBehaviour() != BottomNavigationDisplayBehaviour.SHOW
        return composeSnackbarMarginExtra + if (includeNavigationBar) navigationBarBottomPadding else 0.dp
    }

    private fun updateComposeSnackbarBottomPadding() {
        (activity as? ComposeSnackbarHostProvider)
            ?.setSnackbarBottomPadding(composeSnackbarBottomPadding)
    }

    /**
     * This method should be called whenever we need to navigate directly backwards. This works with
     * the OnBackPressedCallback in [MRTBottomNavigationController] to support deep link backwards
     * navigation between tabs.
     */
    protected fun navigateBack() {
        lifecycleScope.launch(Dispatchers.Main) {
            activity?.takeUnless { it.isFinishing || it.isDestroyed }?.let { activity ->
                activity.supportFragmentManager.run {
                    if (!isStateSaved && !isDestroyed) {
                        activity.onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        }
    }

    /**
     * This method should be called whenever we need to dismiss the soft keyboard and navigate
     * directly backward.
     */
    protected fun dismissKeyboardAndNavigateBack() {
        dismissKeyboard()
        activity?.onBackPressedDispatcher?.onBackPressed()
    }

    /**
     * Enum for controlling bottom navigation display behavior.
     *
     * [BottomNavigationDisplayBehaviour.SHOW] Show bottom navigation.
     * [BottomNavigationDisplayBehaviour.HIDE] Hide bottom navigation.
     * [BottomNavigationDisplayBehaviour.DONT_CHANGE] Don't change current display state. Useful for child fragments etc.
     */
    protected enum class BottomNavigationDisplayBehaviour {
        SHOW,
        HIDE,
        DONT_CHANGE
    }

    protected enum class StatusIconColors {
        DARK,
        LIGHT
    }

    /**
     * Handle bottom navigation display state: show, hide or leave as is.
     */
    private fun handleBottomNavigationDisplay() {
        when (bottomNavigationDisplayBehaviour()) {
            BottomNavigationDisplayBehaviour.SHOW -> showBottomNavigationView()
            BottomNavigationDisplayBehaviour.HIDE -> hideBottomNavigationView()
            BottomNavigationDisplayBehaviour.DONT_CHANGE -> Unit
        }
    }

    private fun handleNavigationBarInsets() {
        mrtBottomNavigationView?.setShowNavigationBarSpacer(!extendsIntoNavigationBarArea())
    }

    protected fun handleSystemBarAppearance() {
        if (activity != null && view != null) {
            val controller = WindowInsetsControllerCompat(requireActivity().window, requireView())
            controller.isAppearanceLightStatusBars =
                statusBarIconDisplayColor() == StatusIconColors.DARK
            controller.isAppearanceLightNavigationBars = !isDarkModeEnabled()
        }
    }

    protected fun setStatusBarIconColor(statusBarIconColor: StatusIconColors) {
        if (activity != null && view != null) {
            WindowInsetsControllerCompat(requireActivity().window, requireView())
                    .isAppearanceLightStatusBars = statusBarIconDisplayColor() == statusBarIconColor
        }
    }

    /**
     * Shows bottom navigation view, if it exists in parent [HomeActivity].
     *
     * This method can be useful for subclasses to directly use.
     */
    protected fun showBottomNavigationView() {
        mrtBottomNavigationView?.show()
    }

    /**
     * Hides bottom navigation view, if it exists in parent [HomeActivity].
     *
     * This method can be useful for subclasses to directly use.
     */
    protected fun hideBottomNavigationView() {
        mrtBottomNavigationView?.hide()
    }

    protected fun isDarkModeEnabled(): Boolean {
        return when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            Configuration.UI_MODE_NIGHT_NO -> false
            Configuration.UI_MODE_NIGHT_UNDEFINED -> false
            else -> false
        }
    }

    /**
     * Displays [errorMessage] in an Alert and, if [navigateBack] is true, will navigate
     * back to the previous screen.
     */
    protected fun displayErrorMessage(
            errorMessage: String,
            @Duration duration: Int = Snackbar.LENGTH_LONG,
            navigateBack: Boolean = false,
            view: View = if (navigateBack) requireActivity().window.decorView else requireView(),
            dismissButtonTextResId: Int = R.string.GENERAL_DISMISS_BUTTON
    ) {
        MRTSnackbar.makeAlertWithUserDismiss(
                view, errorMessage, duration, dismissButtonTextResId = dismissButtonTextResId
        ).apply {
            if (navigateBack) {
                // ignore any anchor tag if we're leaving this screen
                anchorView = null
            }
        }.show()
        if (navigateBack) {
            navigateBack()
        }
    }

    /**
     * Displays [errorMessageResId] in an Alert and, if [navigateBack] is true, will navigate
     * back to the previous screen.
     */
    protected fun displayErrorMessage(
            @StringRes errorMessageResId: Int,
            @Duration duration: Int = Snackbar.LENGTH_LONG,
            navigateBack: Boolean = false,
    ) {
        val view = if (navigateBack) requireActivity().window.decorView else requireView()
        MRTSnackbar.makeAlertWithUserDismiss(view, errorMessageResId, duration).apply {
            if (navigateBack) {
                // ignore any anchor tag if we're leaving this screen
                anchorView = null
            }
        }.show()
        if (navigateBack) {
            navigateBack()
        }
    }

    /**
     * This method displays an error toast message where the user can
     * 1. Go Back
     * 2. If lambda provided for tryAgain, a try again button is displayed
     *
     * @param errorMessageResId - string resource id of the error message
     * @param duration - duration of the error toast
     * @param backCallback - callback to execute when user pressed Go Back, defaults to navigating
     * @param tryAgainCallback - callback to execute when user presses Try Again
     * back.
     */
    protected fun displayErrorMessage(
            @StringRes errorMessageResId: Int = R.string.OOPS_TROUBLE_LOADING_SCREEN,
            @Duration duration: Int = Snackbar.LENGTH_LONG,
            backCallback: (() -> Unit) = { navigateBack() },
            tryAgainCallback: (() -> Unit)? = null
    ) {
        dismissKeyboard()
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessageResId, duration)
                .apply {
                    tryAgainCallback?.let { callBack ->
                        addAction(R.string.TRY_AGAIN_LABEL) {
                            callBack.invoke()
                        }
                    }
                }.show()
    }

    /**
     * Dismiss the soft keyboard.
     */
    protected fun dismissKeyboard() {
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    /**
     * Show or hides a fullscreen progress indicator with text [progressTextRes].
     *
     * @param isVisible whether or not to show or hide the fullscreen progress indicator
     */
    protected fun toggleFullScreenLoaderVisibility(
            isVisible: Boolean,
            @StringRes progressTextRes: Int = R.string.GENERAL_LOADING_BUTTON
    ) {
        if (isVisible) {
            ProgressDialogFragment.show(
                    progressTextRes = progressTextRes,
                    fragmentManager = childFragmentManager
            )
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }

    /**
     * Show or hides a fullscreen progress indicator with text [progressText].
     *
     * @param isVisible whether or not to show or hide the fullscreen progress indicator
     */
    protected fun toggleFullScreenLoaderVisibility(
            isVisible: Boolean,
            progressText: String
    ) {
        if (isVisible) {
            ProgressDialogFragment.show(
                    progressText = progressText,
                    fragmentManager = childFragmentManager
            )
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }

    open fun onTabReselected() {
        // override by child class if need
    }

    final override fun trackPageStart() {
        trackingService.trackPageStartStatus(
            pageName = pageName,
            surface = TrackingSurface.PAGE,
        )
    }

    final override fun trackPageEnd() {
        trackingService.trackPageEndStatus(
            pageName = pageName,
            surface = TrackingSurface.PAGE,
        )
    }
    fun showBottomNavUpIcon(itemId: Int, showUpIcon: Boolean) {
        mrtBottomNavigationView?.showUpIcon(itemId, showUpIcon)
    }

}
