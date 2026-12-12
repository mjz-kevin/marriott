package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardFulfillmentData
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class GiftCardsFragment : MarriottBaseViewModelComposableFragmentV2<GiftCardsViewModel>() {

    override val viewModel: GiftCardsViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    companion object {
        const val RESULT_KEY_GIFT_CARD =
            "RESULT_KEY_GIFT_CARD"
        const val RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT =
            "RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT"
        const val GIFT_CARD_NUMBER_ARGS_KEY = "giftCardNumber"
        const val GIFT_CARD_ARGS_DEEP_LINK = "isFromDeeplink"
    }

    @Composable
    override fun Content() {
        GiftCardsUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun bottomNavigationDisplayBehaviour(): BottomNavigationDisplayBehaviour {
        return BottomNavigationDisplayBehaviour.HIDE
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        manageFragmentResultListener()
        viewModel.observeEvents(viewLifecycleOwner) {
            handleEvents(it)
        }

        if (savedInstanceState == null) {
            val giftCardNumber = arguments?.getString(GIFT_CARD_NUMBER_ARGS_KEY).getOrDefault()
            val isFromDeeplink = arguments?.getBoolean(GIFT_CARD_ARGS_DEEP_LINK, false)

            viewModel.buildGiftCardsItem(giftCardNumber, isFromDeeplink == true)
            arguments?.clear()
        }
    }

    private fun handleEvents(event: GiftCardsEvent) {
        when (event) {
            is GiftCardsEvent.OnBackClicked -> {
                findNavController().navigateUp()
            }

            is GiftCardsEvent.NavigateToWebView -> navigateToWebViewFragment(event.url)
            is GiftCardsEvent.NavigateToGiftCardDetailsPage -> navigateToGiftCardDetailsPage(
                event.giftCardNumber
            )

            is GiftCardsEvent.NavigateToAddCard -> navigateToAddCard()
            GiftCardsEvent.NavigateToSetupEmail -> navigateToSetupEmail()
            is GiftCardsEvent.NavigateToGiftCardFulfillmentFragment -> displayGiftCardFulfillmentFragment(
                event.newGiftCard
            )
        }
    }

    /**
     * Sets the FragmentResultListener for a given requestKey from bundle
     * results set by setFragmentResult using the same requestKey will be delivered to the FragmentResultListener.onFragmentResult.
     * showing remove card success message by filtering key 'RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT'
     * */
    private fun manageFragmentResultListener() {
        setFragmentResultListener(RESULT_KEY_GIFT_CARD) { _, bundle ->
            if (bundle.getBoolean(RESULT_KEY_NAVIGATE_FROM_GIFT_CARD_REMOVE_SUCCESS_EVENT)) {
                MRTSnackbar.makeMessageWithUserDismiss(
                    view = requireView(),
                    messageResId = R.string.DIGITAL_WALLET_GIFT_CARD_REMOVE_CARD_SUCCESS_SNACKBAR_MESSAGE
                ).show()
            }
        }
    }

    private fun navigateToWebViewFragment(webViewUrl: String) {
        webController.openWeb(webViewUrl, this) {
            findNavController().navigateSafe(
                GiftCardsFragmentDirections.actionGiftCardsFragmentToWebViewFragment(it)
            )
        }
    }

    private fun navigateToAddCard() {
        findNavController().navigateSafe(
            GiftCardsFragmentDirections.actionGiftCardsFragmentToAddGiftCardFragment()
        )
    }

    private fun navigateToSetupEmail() {
        findNavController().navigateSafe(
            GiftCardsFragmentDirections.actionGiftCardsFragmentToEditPersonalInformationFragment()
        )
    }

    private fun navigateToGiftCardDetailsPage(cardNumber: String) {
        findNavController().navigateSafe(
            GiftCardsFragmentDirections.actionGiftCardsFragmentToGiftCardDetailsFragment(
                cardNumber
            )
        )
    }

    /**
     * Navigates to gift card fulfillment bottom sheet dialog
     * Shows details of latest new card (if there are multiple new cards)
     * on the bottom sheet.
     */
    private fun displayGiftCardFulfillmentFragment(newGiftCard: NewGiftCardModel) {
        findNavController().navigateSafe(
            GiftCardsFragmentDirections.actionGiftCardsFragmentToGiftCardFulfillmentFragment(
                giftCardAmount = newGiftCard.certificateBalance.getOrDefault().toString(),
                giftCardCurrency = newGiftCard.cardCurrency.getOrDefault(),
                fulfillmentData = GiftCardFulfillmentData(
                    newGiftCard.senderName.getOrDefault(),
                    newGiftCard.message,
                    newGiftCard.certificateExpirationDate.getOrDefault()
                )
            )
        )
    }
}
