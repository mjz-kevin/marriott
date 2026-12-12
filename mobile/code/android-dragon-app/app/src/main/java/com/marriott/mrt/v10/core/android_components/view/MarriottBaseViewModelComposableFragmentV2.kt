package com.marriott.mrt.v10.core.android_components.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.MarriottBaseViewModelV2

/**
 * Base fragment class for building UI with Jetpack Compose, extending [MarriottBaseViewModelFragmentV2].
 *
 * Compose snackbars are shown via the Activity-scoped [ComposeSnackbarHostProvider].
 * Override [composeSnackbarBottomPadding] to offset snackbars above screen bottom bars.
 */
abstract class MarriottBaseViewModelComposableFragmentV2<T : MarriottBaseViewModelV2<*, *, *>> :
    MarriottBaseViewModelFragmentV2<T>() {

    private var pendingSnackbarDismissOnDestroy = false

    @Composable
    abstract fun Content()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                BonvoyTheme {
                    this@MarriottBaseViewModelComposableFragmentV2.Content()
                }
            }
        }
    }

    @CallSuper
    override fun onDestroyView() {
        if (pendingSnackbarDismissOnDestroy) {
            getActivitySnackbarDelegate()?.dismissCurrentSnackbar()
            pendingSnackbarDismissOnDestroy = false
        }
        super.onDestroyView()
    }

    protected fun getActivitySnackbarDelegate(): SnackbarDelegate? =
        (activity as? ComposeSnackbarHostProvider)?.getActivitySnackbarDelegate()

    protected fun applyComposeSnackbarOptions(
        surviveNavigation: Boolean = false,
        bottomPadding: Dp? = null,
    ) {
        if (!surviveNavigation) {
            pendingSnackbarDismissOnDestroy = true
        }
        bottomPadding?.let { padding ->
            (activity as? ComposeSnackbarHostProvider)?.setSnackbarBottomPadding(padding)
        }
    }

    protected fun showMessageSnackbarWithUserDismiss(
        @StringRes messageResId: Int,
        duration: SnackbarDuration = SnackbarDuration.Long,
        @DrawableRes icon: Int? = null,
        additionalAction: SnackbarAction? = null,
        surviveNavigation: Boolean = false,
        bottomPadding: Dp? = null,
    ) {
        context?.let { ctx ->
            showMessageSnackbarWithUserDismiss(
                message = ctx.getString(messageResId),
                duration = duration,
                icon = icon,
                additionalAction = additionalAction,
                surviveNavigation = surviveNavigation,
                bottomPadding = bottomPadding,
            )
        }
    }

    protected fun showMessageSnackbarWithUserDismiss(
        message: String,
        duration: SnackbarDuration = SnackbarDuration.Long,
        @DrawableRes icon: Int? = null,
        additionalAction: SnackbarAction? = null,
        surviveNavigation: Boolean = false,
        bottomPadding: Dp? = null,
    ) {
        context?.let { ctx ->
            applyComposeSnackbarOptions(
                surviveNavigation = surviveNavigation,
                bottomPadding = bottomPadding,
            )
            getActivitySnackbarDelegate()?.showDefaultSnackbar(
                message = message,
                icon = icon,
                context = ctx,
                dismissAction = SnackbarAction(
                    text = ctx.getString(R.string.GENERAL_DISMISS_BUTTON),
                    action = {},
                ),
                duration = duration,
                primaryAction = additionalAction,
            )
        }
    }

    protected fun showAlertSnackbarWithUserDismiss(
        @StringRes messageResId: Int,
        duration: SnackbarDuration = SnackbarDuration.Long,
        additionalAction: SnackbarAction? = null,
        surviveNavigation: Boolean = false,
        bottomPadding: Dp? = null,
    ) {
        context?.let { ctx ->
            showAlertSnackbarWithUserDismiss(
                message = ctx.getString(messageResId),
                duration = duration,
                additionalAction = additionalAction,
                surviveNavigation = surviveNavigation,
                bottomPadding = bottomPadding,
            )
        }
    }

    protected fun showAlertSnackbarWithUserDismiss(
        message: String,
        duration: SnackbarDuration = SnackbarDuration.Long,
        additionalAction: SnackbarAction? = null,
        surviveNavigation: Boolean = false,
        bottomPadding: Dp? = null,
    ) {
        context?.let { ctx ->
            applyComposeSnackbarOptions(
                surviveNavigation = surviveNavigation,
                bottomPadding = bottomPadding,
            )
            getActivitySnackbarDelegate()?.showErrorSnackbar(
                message = message,
                context = ctx,
                dismissAction = SnackbarAction(
                    text = ctx.getString(R.string.GENERAL_DISMISS_BUTTON),
                    action = {},
                ),
                primaryAction = additionalAction,
                duration = duration,
            )
        }
    }
}
