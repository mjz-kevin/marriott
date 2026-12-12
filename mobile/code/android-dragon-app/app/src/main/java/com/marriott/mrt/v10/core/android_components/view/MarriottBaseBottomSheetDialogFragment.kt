package com.marriott.mrt.v10.core.android_components.view

import android.app.Dialog
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.CallSuper
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.core.view.ViewCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
import com.google.android.material.snackbar.BaseTransientBottomBar.Duration
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.LifecycleEventTracker
import com.marriott.mrt.v10.core.analytics.tracker.PageTracker
import com.marriott.mrt.v10.core.analytics.tracker.TrackingSurface
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Base class for all new [BottomSheetDialogFragment]s.
 *
 * Can optionally maintaining a shape appearance overlay in expanded state depending on what is
 * provided by getExpandedShape(). Can also optionally skip the peekHeight/half expanded state based
 * on the style provided by getTheme().
 */
abstract class MarriottBaseBottomSheetDialogFragment : BottomSheetDialogFragment(), PageTracker {

    @Inject
    lateinit var trackingService: TrackingService

    private val lifecycleEventTracker by lazy { LifecycleEventTracker(this) }

    override val pageName: String = this.javaClass.name

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(lifecycleEventTracker)
    }

    @CallSuper
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val bottomSheetDialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        // Prevent BottomSheet from removing shape when fully expanded
        // https://github.com/material-components/material-components-android/issues/1278
        getExpandedShape()?.let { shapeAppearanceOverlayResId ->
            bottomSheetDialog.behavior.addBottomSheetCallback(object : BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                        createMaterialShapeDrawable(bottomSheet, shapeAppearanceOverlayResId)?.let {
                            ViewCompat.setBackground(bottomSheet, it)
                        }
                    }
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    // Empty intentionally.
                }
            })
        }

        bottomSheetDialog.setOnShowListener {
            onDialogShow(bottomSheetDialog)
        }

        return bottomSheetDialog
    }

    @CallSuper
    open fun onDialogShow(bottomSheetDialog: BottomSheetDialog) {
        // Under edge-to-edge, screenHeight alone lets the sheet slide behind the status bar.
        if (bottomSheetDialog.behavior.peekHeight == 0) {
            val windowHeight = EdgeToEdgeUtils.getWindowHeight(bottomSheetDialog.window?.windowManager)
            val statusBarHeight = EdgeToEdgeUtils.getStatusBarHeight(bottomSheetDialog.window?.decorView)
            bottomSheetDialog.behavior.peekHeight = windowHeight - statusBarHeight
            bottomSheetDialog.behavior.maxHeight = windowHeight - statusBarHeight
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.let {
            EdgeToEdgeUtils.setupNavigationBarEdgeToEdgeForDialog(it, !isDarkModeEnabled())
        }
    }

    /**
     * Provide the style that this dialog should use. By default this uses the rounded full height style.
     */
    @StyleRes
    override fun getTheme(): Int = R.style.BottomSheetDialog_Rounded

    /**
     * Provide the shape appearance overlay that should be used when the bottom sheet is fully expanded.
     * By default this uses the rounded shape. Override and return null if we want the shape to be removed
     * when fully expanded.
     */
    @StyleRes
    protected open fun getExpandedShape(): Int? = R.style.ShapeAppearanceOverlay_BottomSheet_Rounded

    /**
     * This method should be called whenever we need to navigate directly backwards. This will work
     * with any OnBackPressedCallback if we need to intercept the back event first and can also
     * dismiss the dialog if there is no backstack.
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
     * This method should be called whenever we need to navigate directly upwards.
     *
     * This should be used for DialogFragments instead of dismiss() - since dismiss() is
     * an asynchronous operation the NavController.getCurrentDestination() may still show the
     * dialog, despite its dismissal, which leads to navigation issues.
     */
    protected fun navigateUp() {
        findNavController().navigateUp()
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
     * Displays [errorMessage] in an Alert and, if [navigateBack] is true, will navigate
     * back to the previous screen.
     */
    protected fun displayErrorMessage(
            errorMessage: String,
            @Duration duration: Int = Snackbar.LENGTH_LONG,
            navigateBack: Boolean = false,
            overrideInsets: Boolean = true
    ) {
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessage, duration, overrideInsets = overrideInsets).show()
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
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessageResId, duration).show()
        if (navigateBack) {
            navigateBack()
        }
    }

    /**
     * Dismiss the soft keyboard.
     */
    protected fun dismissKeyboard() {
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    /**
     * Bottom Sheets remove any ShapeAppearanceOverlay when fully expanded.
     * https://github.com/material-components/material-components-android/issues/1278
     * To prevent this behavior, this method re-creates the MaterialShapeDrawable that is used to
     * create the shape so it can be applied to the dialog in the expanded state.
     */
    private fun createMaterialShapeDrawable(
            bottomSheet: View,
            shapeAppearanceOverlyResId: Int
    ): MaterialShapeDrawable? {
        val shapeAppearanceModel = ShapeAppearanceModel.builder(
                context,
                0,
                shapeAppearanceOverlyResId
        ).build()

        // create a new MaterialShapeDrawable (can't reuse the original MaterialShapeDrawable)
        return (bottomSheet.background as? MaterialShapeDrawable)?.let { currentMaterialShapeDrawable ->
            MaterialShapeDrawable(shapeAppearanceModel).apply {
                initializeElevationOverlay(context)
                fillColor = currentMaterialShapeDrawable.fillColor
                tintList = currentMaterialShapeDrawable.tintList
                elevation = currentMaterialShapeDrawable.elevation
                strokeWidth = currentMaterialShapeDrawable.strokeWidth
                strokeColor = currentMaterialShapeDrawable.strokeColor
            }
        }
    }

    /**
     * Fetching dark mode inability
     * @return isDarkModeEnabled
     */
    protected fun isDarkModeEnabled(): Boolean {
        return when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            Configuration.UI_MODE_NIGHT_NO -> false
            Configuration.UI_MODE_NIGHT_UNDEFINED -> false
            else -> false
        }
    }

    final override fun trackPageStart() {
        trackingService.trackPageStartStatus(
            pageName = pageName,
            surface = TrackingSurface.DIALOG,
        )
    }

    final override fun trackPageEnd() {
        trackingService.trackPageEndStatus(
            pageName = pageName,
            surface = TrackingSurface.DIALOG,
        )
    }

}
