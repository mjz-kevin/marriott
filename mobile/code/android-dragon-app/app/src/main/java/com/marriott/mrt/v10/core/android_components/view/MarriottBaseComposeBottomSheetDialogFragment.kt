package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment

/**
 * Base class for [MarriottBaseBottomSheetDialogFragment]s that use a [Composable] and a View Model.
 * View model is handled by superclass.
 */
@Deprecated("use MarriottBaseComposeBottomSheetDialogFragmentV2")
abstract class MarriottBaseComposeBottomSheetDialogFragment<U : MarriottBaseViewModel<*, *>> :
    MarriottBaseViewModelBottomSheetDialogFragment<U>() {

    @Composable
    abstract fun Content()

    @CallSuper
    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                BonvoyTheme {
                    this@MarriottBaseComposeBottomSheetDialogFragment.Content()
                }
            }
        }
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
            ProgressDialogFragment.show(progressTextRes = progressTextRes, fragmentManager = childFragmentManager)
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }
}
