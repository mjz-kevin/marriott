package com.marriott.mrt.v10.core.android_components.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.annotation.DrawableRes
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.doOnNextLayout
import androidx.recyclerview.widget.RecyclerView
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.tracker.PageTracker

/**
 * Base class for [Fragment]s that use [Composable]s and a View Model.
 * View model is handled by superclass.
 */
@Deprecated(
    "use MarriottBaseViewModelComposableFragmentV2",
)
abstract class MarriottBaseComposeFragment<U : MarriottBaseViewModel<*, *>> :
    MarriottBaseViewModelFragment<U>(), PageTracker {

    /**
     * If your fragment requires extra support to restore the scrolling position, provide your
     * RV ID here and this will be managed for you. By default, this is null as most scrolls
     * are handled automatically. However, at times some views with nested scrolling containers
     * have issues restoring. In these scenarios, this should be used.
     */
    protected open val rvRestorationId: Int? = null
    private var rvState: Parcelable? = null

    // Delegate for displaying snackbars on screen
    private var snackbarDelegate: SnackbarDelegate? = null
    fun getSnackbarDelegate(): SnackbarDelegate? = snackbarDelegate

    @Composable
    abstract fun Content()

    @CallSuper
    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ContentScaffold()
            }
        }
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun ContentScaffold() {
        BonvoyTheme {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val delegate: SnackbarDelegate = remember { SnackbarDelegate() }
            delegate.apply {
                this.snackbarHostState = snackbarHostState
                this.coroutineScope = scope
            }
            snackbarDelegate = delegate

            Scaffold(
                    snackbarHost = {
                        SnackbarHost(
                                hostState = snackbarHostState,
                                snackbar = { snackbarData -> delegate.ShowSnackbar() })
                    }) { _ ->
                this@MarriottBaseComposeFragment.Content()
            }
        }
    }

    @CallSuper
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        rvRestorationId?.let { rvRestorationId ->
            (view.findViewById<View>(rvRestorationId) as? RecyclerView)?.let { rv ->
                if (rvState != null) {
                    rv.doOnNextLayout {
                        rv.layoutManager?.onRestoreInstanceState(rvState)
                        rvState = null
                    }
                }
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }

    @CallSuper
    override fun onDestroyView() {
        rvRestorationId?.let { rvRestorationId ->
            (view?.findViewById<View>(rvRestorationId) as? RecyclerView)?.let { rv ->
                rvState = rv.layoutManager?.onSaveInstanceState()
            }
        }
        super.onDestroyView()
    }

    /**
     * Utility method to display a generic snackbar with dismiss via [snackbarDelegate]
     *
     * @param message message to display in snackbar
     */
    internal fun showMessageSnackbarWithUserDismiss(
            message: String,
            duration: SnackbarDuration = SnackbarDuration.Short,
            @DrawableRes icon: Int? = null,
            additionalAction: SnackbarAction? = null
    ) {
        context?.let { ctx ->
            getSnackbarDelegate()?.showDefaultSnackbar(
                    message = message,
                    icon = icon,
                    context = ctx,
                    dismissAction = SnackbarAction(
                            ctx.getString(R.string.GENERAL_DISMISS_BUTTON), action = {}),
                    duration = duration,
                    primaryAction = additionalAction
            )
        }
    }

    /**
     * Utility method to display an alert snackbar with dismiss via [snackbarDelegate]
     *
     * @param message message to display in alert snackbar
     */
    internal fun showAlertSnackbarWithUserDismiss(message: String,
                                                  duration: SnackbarDuration = SnackbarDuration.Long,
                                                  additionalAction: SnackbarAction? = null) {
        context?.let { ctx ->
            getSnackbarDelegate()?.showErrorSnackbar(
                    message = message,
                    context = ctx,
                    dismissAction = SnackbarAction(ctx.getString(
                            R.string.GENERAL_DISMISS_BUTTON
                    ), action = {}),
                    primaryAction = additionalAction,
                    duration = duration
            )

        }
    }
}