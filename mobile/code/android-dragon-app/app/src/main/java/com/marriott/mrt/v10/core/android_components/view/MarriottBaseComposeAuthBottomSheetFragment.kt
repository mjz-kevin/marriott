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
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view_models.auth.AuthEvents
import com.marriott.mrt.v10.core.android_components.view_models.auth.AuthViewModel
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.view.SignInDialogFragment.Companion.TAG
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_SIGN_IN_SOURCE_DESTINATION_ID
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment

abstract class MarriottBaseComposeAuthBottomSheetFragment<U : MarriottBaseViewModel<*, *>> :
    MarriottBaseViewModelBottomSheetDialogFragment<U>() {

    // AuthViewModel is held by the Activity ViewModelStore so the same instance is reused for all its fragments
    private val authViewModel: AuthViewModel by viewModels(ownerProducer = { requireActivity() })

    /**
     * Implement to return:
     * [DESTINATION_NO_SIGN_IN_REQUIRED] - if a screen doesn't require authentication
     * [DESTINATION_IS_SIGN_IN] - if this is a sign in screen
     * OR the nav graph ID of the sign in screen the user should be taken to if they're signed out
     */
    protected abstract fun getSignInDestinationId(): Int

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
                    this@MarriottBaseComposeAuthBottomSheetFragment.Content()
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
            ProgressDialogFragment.show(
                    progressTextRes = progressTextRes, fragmentManager = childFragmentManager
            )
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }

    /**
     * SQ Warning :
     * kotlin:S1066 : Merge this "if" statement with the nested one
     * We should suppress the SQ warning because the if statement is written purposefully
     * to avoid some navigation issues.
     */
    @SuppressWarnings("kotlin:S1066")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authViewModel.viewState.observe(viewLifecycleOwner) {
            if (getSignInDestinationId() == DESTINATION_IS_SIGN_IN) {
                if (it.isSignedIn) {
                    navigateToSignedInDestination()
                }
            } else if (getSignInDestinationId() != DESTINATION_NO_SIGN_IN_REQUIRED) {
                if (!it.isSignedIn) {
                    navigateToSignedOutDestination()
                }
            }
        }

        authViewModel.observeEvents(viewLifecycleOwner.lifecycle) {
            when (it) {
                AuthEvents.SignInDialogRequiredEvent -> {
                    displaySignInDialog()
                }

                is AuthEvents.ElevatedTokenRequiredEvent -> {
                    val args = MFAFragmentArgs(hrtRequiredModel = it.hrtRequiredModel)
                    displayElevatedTokenDialog(args.toBundle())
                }

                AuthEvents.SignedOutEvent -> {
                    // User signed out - reset all navigation graphs and remain on the current tab
                    startActivity(
                            MRTNavigationBuilder()
                                    .addGraphIdsToClear(
                                            R.navigation.home_10,
                                            R.navigation.discover_10,
                                            R.navigation.trips_10,
                                            R.navigation.loyalty_account_hub_10
                                    )
                                    .buildIntent(context)
                    )
                }

                is AuthEvents.LoadingIndicatorEvent -> {
                    toggleLoadingIndicator(it.isVisible)
                }
            }
        }

        viewModel.viewState.observe(viewLifecycleOwner) {
            // track DEM/Adobe content that's been added when the viewState is updated
            viewModel.baseAnalytics?.trackDEMTileImpressions()
        }
    }

    private fun displaySignInDialog() {
        // Bring Up SignInDialogFragment if and only if its not current destination of graph
        if (findNavController().currentDestination?.label != TAG) {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.sign_in, resId = R.id.signInDialogFragment
            )
        }
    }

    protected fun displayElevatedTokenDialog(args: Bundle? = null) {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mfa_10,
                resId = R.id.mfaFragment,
                args = args
        )
    }

    protected fun toggleLoadingIndicator(show: Boolean) = when {
        show -> {
            ProgressDialogFragment.show(fragmentManager = childFragmentManager)
        }

        else -> {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }

    private fun navigateToSignedInDestination() {
        val sourceDestinationId = parentFragment?.arguments
                ?.getInt(KEY_SIGN_IN_SOURCE_DESTINATION_ID)
                ?: 0
        // Clear the navigation flags set by navigateToSignedOutDestination()
        parentFragment?.arguments?.putInt(KEY_SIGN_IN_SOURCE_DESTINATION_ID, -1)
        parentFragment?.arguments?.putInt(KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID, -1)

        viewModel.baseAnalytics?.trackSignInSuccessWithSourcePageName(sourceDestinationId)
        if (!findNavController().popBackStack(sourceDestinationId, false)) {
            // Should never happen
            // Not using navigateBack() here to avoid the back press dispatcher
            findNavController().popBackStack()
        }
    }

    private fun navigateToSignedOutDestination() {
        if (parentFragment?.arguments == null) {
            parentFragment?.arguments = Bundle()
        }
        // Provide the current destination id
        // This tells us where to pop the stack back to after a successful sign in
        findNavController().currentDestination?.id?.let {
            parentFragment?.arguments?.putInt(KEY_SIGN_IN_SOURCE_DESTINATION_ID, it)
        }
        // Provide the sign in starting destination id.
        // This tells us when we should intercept back presses to navigate back between tabs or
        // exit the app
        parentFragment?.arguments?.putInt(
                KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID,
                getSignInDestinationId()
        )

        findNavController().navigateSafe(getSignInDestinationId())
    }
}