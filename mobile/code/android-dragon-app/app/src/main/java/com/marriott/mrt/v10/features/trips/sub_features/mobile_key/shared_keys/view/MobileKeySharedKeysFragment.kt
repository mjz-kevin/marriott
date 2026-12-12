package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view

import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.extensions.startSmsShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentMobileKeySharedKeys10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.MobileKeySharedKeysEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.MobileKeySharedKeysViewModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MobileKeySharedKeysFragment :
    MarriottBaseViewDataBindingFragment<NomadFragmentMobileKeySharedKeys10Binding, MobileKeySharedKeysViewModel>() {

    private val args: MobileKeySharedKeysFragmentArgs by navArgs()
    override val viewModel: MobileKeySharedKeysViewModel by viewModels()
    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment
    override fun bindingInflater(): Inflater<NomadFragmentMobileKeySharedKeys10Binding> =
            NomadFragmentMobileKeySharedKeys10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.tripId, args.shareToken, DeepLinkUtils.fidForIntent(activity?.intent))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeActionDialogResult()

        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                MobileKeySharedKeysEvents.NavigateBack -> navigateBack()
                MobileKeySharedKeysEvents.NavigateUp -> findNavController().navigateUp()
                MobileKeySharedKeysEvents.NavigateToEducationScreen -> navigateToEducationScreen()
                is MobileKeySharedKeysEvents.ShowShareYourKey -> showShareYourKey(event.tripId)
                is MobileKeySharedKeysEvents.ShowDeleteInvitationConfirmationDialog -> showMobileKeyDeleteInvitationDialog {
                    viewModel.deleteInvitation(event.sharedKeyToken)
                }

                is MobileKeySharedKeysEvents.ShowDenyConfirmationDialog -> showMobileKeyDenyConfirmationDialog {
                    viewModel.denyInvitation(event.sharedKeyToken)
                }

                is MobileKeySharedKeysEvents.NavigateToShare -> requireContext().startSmsShareIntent(
                        body = event.shareKeyContent,
                        broadcastReceiver = ActionableShareReceiver()
                )

                is MobileKeySharedKeysEvents.NavigateToSharedMobileKeyMenu -> navigateToSharedMobileKeyMenu(
                        event.keyStatus,
                        event.sharedKeyToken
                )

                is MobileKeySharedKeysEvents.ShowActionDialog -> navigateToActionDialog(
                        icon = event.icon,
                        title = event.title,
                        titleString = event.titleString,
                        titleStyle = event.titleStyle,
                        subtitle = event.subtitle,
                        button = event.button,
                        negativeButton = event.negativeButton,
                        dialogId = event.dialogId,
                        brandCode = event.brandCode
                )

                is MobileKeySharedKeysEvents.DisplayToast -> MRTSnackbar.makeMessageWithUserDismiss(
                        requireView(),
                        event.message
                ).show()

                is MobileKeySharedKeysEvents.DisplayErrorMessage -> displayErrorMessage(errorMessage = event.message)
                is MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        event.isVisible
                )

                is MobileKeySharedKeysEvents.OnUpdate -> binding.mobileSharedKeysSwipeRefreshLayout.isRefreshing = false
            }
        }

        binding.sharedKeysRecyclerView.addItemDecoration(
                GenericDividerItemDecoration(binding.root.context, R.drawable.divider_horizontal_thin_10)
        )

    }

    override fun onDestroyView() {
        if (args.isFromMKBottomSheet) {
            // If the calling page is mobileKeyBottomSheet, set the fragment result so the
            // previous fragment can relaunch mobileKeyBottomSheet.
            setFragmentResult(
                    MobileKeyBottomSheetFragment.MOBILE_KEY_DIALOG_REQUEST,
                    bundleOf(
                            MobileKeyBottomSheetFragment.MOBILE_KEY_CONFIRMATION_NUMBER to args.tripId
                    )
            )
        }
        super.onDestroyView()
    }

    private fun navigateToSharedMobileKeyMenu(keyStatus: SharedKeyStatus, sharedKeyToken: String) {
        val navBackStackEntry = findNavController().getBackStackEntry(R.id.mobileKeySharedKeysFragment)

        navBackStackEntry.lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                if (event == Lifecycle.Event.ON_RESUME) {
                    navBackStackEntry.savedStateHandle.get<Int>(
                            SharedMobileKeysMenuFragment.SHARED_KEY_MENU_SELECTED_TITLE_RES
                    )?.let { titleRes ->
                        viewModel.handleMenuSelection(
                                titleRes,
                                navBackStackEntry.savedStateHandle.get<String>(
                                        SharedMobileKeysMenuFragment.SHARED_KEY_MENU_TOKEN
                                ).orEmpty()
                        )
                    }
                    navBackStackEntry.savedStateHandle.apply {
                        set(SharedMobileKeysMenuFragment.SHARED_KEY_MENU_SELECTED_TITLE_RES, null)
                    }
                }
            }
        })

        findNavController().navigateSafe(
                MobileKeySharedKeysFragmentDirections.actionMobileKeySharedKeysFragmentToSharedMobileKeysMenuFragment(
                        keyStatus,
                        sharedKeyToken
                )
        )
    }

    private fun navigateToEducationScreen() {
        findNavController().navigateSafe(
                R.id.action_mobileKeySharedKeysFragment_to_mobileKeySharingEducationDialogFragment
        )
    }

    /**
     * Shows delete invitation dialog.
     */
    private fun showMobileKeyDeleteInvitationDialog(deleteConfirmedAction: () -> Unit) {
        context?.simpleDialog(
                title = R.string.MOBILE_KEY_SHARING_DELETE_INVITATION_DIALOG_TITLE,
                body = R.string.MOBILE_KEY_SHARING_DELETE_INVITATION_DIALOG_MESSAGE,
                positive = R.string.MOBILE_KEY_SHARING_DELETE_INVITATION_BUTTON_DELETE,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    deleteConfirmedAction()

                else -> {}
            }
        }
    }

    /**
     * Shows deny confirmation dialog.
     */
    private fun showMobileKeyDenyConfirmationDialog(denyConfirmedAction: () -> Unit) {
        context?.simpleDialog(
                title = R.string.MOBILE_KEY_SHARING_DENY_CONFIRMATION_DIALOG_TITLE,
                body = R.string.MOBILE_KEY_SHARING_DENY_CONFIRMATION_DIALOG_MESSAGE,
                positive = R.string.LABEL_DONT_ALLOW_OPT_IN,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    denyConfirmedAction()

                else -> {}
            }
        }
    }

    /**
     * Show share mobile key dialog
     */
    private fun showShareYourKey(tripId: String) {
        findNavController().navigateSafe(
                MobileKeySharedKeysFragmentDirections.actionMobileKeySharedKeysFragmentToShareYourKeyFragment(
                        tripId = tripId
                )
        )
    }

    private fun navigateToActionDialog(
            @DrawableRes icon: Int,
            @StringRes title: Int?,
            titleString: String?,
            @StyleRes titleStyle: Int?,
            @StringRes subtitle: Int,
            @StringRes button: Int,
            @StringRes negativeButton: Int?,
            dialogId: String,
            brandCode: String
    ) {
        ActionDialogFragmentArgs(
                brandCode = brandCode,
                iconRes = icon,
                titleRes = title.getOrDefault(),
                titleString = titleString,
                titleStyle = titleStyle.getOrDefault(),
                subtitleRes = subtitle,
                buttonRes = button,
                dialogId = dialogId,
                negativeButtonRes = negativeButton.getOrDefault()
        ).let {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }

    private fun observeActionDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(ActionDialogFragment.ACTION_DIALOG_RESULT)
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            viewModel.handleAction(
                                    dialogId = result.dialogId,
                                    isPositivePress = result.positivePressed
                            )
                            findNavController().setNavigationResult(ActionDialogFragment.ACTION_DIALOG_RESULT, null)
                        }
                    }

}
