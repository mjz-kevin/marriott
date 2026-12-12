package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityControlActionType
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsViewModel.Companion.REDEEM_GIFT_CARD_CONTINUE_WITH_GET_GIFT_CARD_INFO
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardsFragment.Companion.RESULT_KEY_GIFT_CARD
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardsFragment.Companion.RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GiftCardDetailsFragment :
    MarriottBaseViewModelComposableFragmentV2<GiftCardDetailsViewModel>() {

    override val viewModel: GiftCardDetailsViewModel by viewModels()

    private val args: GiftCardDetailsFragmentArgs by navArgs()
    override fun bottomNavigationDisplayBehaviour(): BottomNavigationDisplayBehaviour {
        return BottomNavigationDisplayBehaviour.HIDE
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        GiftCardDetailsUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setFragmentResultListener(
            REDEEM_GIFT_CARD_CONTINUE_WITH_GET_GIFT_CARD_INFO
        ) { _, _ ->
            viewModel.getGiftCardInfo()
        }

        viewModel.fetchGiftCardDetails(args.giftCardNumber)
        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                is GiftCardDetailsEvent.OnNavigateBack -> {
                    setFragmentResult(
                        RESULT_KEY_GIFT_CARD,
                        bundleOf(
                            RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT to it.isCardRemoved,
                        )
                    )

                    findNavController().navigateUp()
                }

                GiftCardDetailsEvent.NavigateToReportLostDialog -> launchGiftCardActionDialog(
                    GiftCardSecurityControlActionType.REPORT_LOST
                )

                GiftCardDetailsEvent.NavigateToLockCardDialog -> launchGiftCardActionDialog(
                    GiftCardSecurityControlActionType.LOCK_CARD
                )

                GiftCardDetailsEvent.OnRemoveCardClicked -> launchGiftCardActionDialog(
                    GiftCardSecurityControlActionType.REMOVE_CARD
                )

                GiftCardDetailsEvent.NavigateToRedeemGiftCardDialogFragment -> {
                    navigateToRedeemGiftCardDialogFragment()
                }

                is GiftCardDetailsEvent.OnErrorShowMessage -> displayErrorMessage(it.errorMessage)

                is GiftCardDetailsEvent.OnHRTAPIFailShowMessage -> displayAlertErrorMessage(it.errorMessage)
            }
        }
    }

    private fun launchGiftCardActionDialog(actionType: GiftCardSecurityControlActionType) {
        var titleTextResId: Int
        var bodyTextResId: Int
        var positiveButtonLabelResId: Int
        when (actionType) {
            GiftCardSecurityControlActionType.LOCK_CARD -> {
                titleTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_LOCK_CARD_DIALOG_TITLE
                bodyTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_LOCK_CARD_DIALOG_SUB_TITLE
                positiveButtonLabelResId = R.string.DIGITAL_WALLET_GIFT_CARD_LOCK_CARD_DIALOG_POSITIVE_BUTTON_LABEL
            }

            GiftCardSecurityControlActionType.REPORT_LOST -> {
                titleTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_DETAILS_REPORT_LOST_TITLE_DIALOG
                bodyTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_DETAILS_REMOVE_CARD_SUBTITLE
                positiveButtonLabelResId = R.string.DIGITAL_WALLET_GIFT_CARD_DETAILS_REPORT
            }

            GiftCardSecurityControlActionType.REMOVE_CARD -> {
                titleTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_DETAILS_REMOVE_CARD_DIALOG_CONFIRMATION_TITLE
                bodyTextResId = R.string.DIGITAL_WALLET_GIFT_CARD_DETAILS_REMOVE_CARD_DIALOG_CONFIRMATION_MESSAGE
                positiveButtonLabelResId = R.string.CONFIRM_BUTTON_TITLE
            }
        }

        context?.simpleDialog(
            title = titleTextResId,
            body = bodyTextResId,
            positive = positiveButtonLabelResId,
            negative = R.string.CANCEL_BUTTON_TITLE,
            cancelable = false
        ) { selection ->
            when (selection) {
                is DialogSelection.Positive -> {
                    viewModel.giftCardSecurityActionConfirmed(actionType)
                }

                else -> {
                    // Negative or Cancel
                    if (actionType == GiftCardSecurityControlActionType.LOCK_CARD) {
                        viewModel.revertLockToggle()
                    }
                }
            }
        }

    }

    private fun navigateToRedeemGiftCardDialogFragment() {
        findNavController().navigateSafe(
            GiftCardDetailsFragmentDirections.actionGiftCardDetailsFragmentToGiftCardRedemptionFragment()
        )
    }

    private fun displayErrorMessage(errorMessage: String) {
        MRTSnackbar.makeMessageWithUserDismiss(
            view = requireView(),
            message = errorMessage,
            duration = Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun displayAlertErrorMessage(@StringRes errorMessageResId: Int) {
        MRTSnackbar.makeAlertWithUserDismiss(
            view = requireView(),
            messageResId = errorMessageResId,
            duration = Snackbar.LENGTH_SHORT
        ).show()
    }

}
