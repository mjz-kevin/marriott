package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardFulfillmentData
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.viewmodel.WalletDetailViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WalletDetailFragment : MarriottBaseViewModelComposableFragmentV2<WalletDetailViewModel>() {

    override val viewModel: WalletDetailViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        WalletDetailUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeEvents()
    }

    private fun observeEvents() {
        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                WalletDetailEvents.OnNavigateBackClick -> navigateBack()
                is WalletDetailEvents.OpenWeb -> openWeb(event.url)
                WalletDetailEvents.OnShowQrCodeClick -> navigateToMemberCard()
                WalletDetailEvents.OnActivitiesClick -> navigateToActivities()
                WalletDetailEvents.OnPaymentsClick -> navigateToPayments()
                WalletDetailEvents.OnRewardsClick -> navigateToRewards()
                WalletDetailEvents.OnGiftCardsClick -> navigateToGiftCards()
                is WalletDetailEvents.NavigateToGiftCardDetails -> navigateToGiftCardDetails(
                    giftCardNumber = event.giftCardNumber,
                    autoRedeem = event.autoRedeem
                )
                is WalletDetailEvents.NavigateToGiftCardFulfillmentFragment -> displayGiftCardFulfillmentFragment(
                    event.newGiftCard
                )
            }
        }
    }

    private fun openWeb(url: String) {
        webController.openWeb(url, this) { url ->
            findNavController().navigateSafe(
                directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToWebViewFragment(url),
            )
        }
    }

    private fun navigateToMemberCard() {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToMemberCardFragment(),
        )
    }

    private fun navigateToActivities() {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToAccountActivityFragment(),
        )
    }

    private fun navigateToPayments() {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToPaymentInformationFragment(),
        )
    }

    private fun navigateToRewards() {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToRewardsHubFragment(),
        )
    }

    private fun navigateToGiftCards() {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToGiftCardsFragment(),
        )
    }

    private fun navigateToGiftCardDetails(giftCardNumber: String, autoRedeem: Boolean) {
        findNavController().navigateSafe(
            directions = WalletDetailFragmentDirections.actionWalletDetailFragmentToGiftCardDetailsFragment(
                giftCardNumber = giftCardNumber,
                autoRedeem = autoRedeem
            ),
        )
    }

    private fun displayGiftCardFulfillmentFragment(newGiftCard: NewGiftCardModel) {
        findNavController().navigateSafe(
            WalletDetailFragmentDirections.actionWalletDetailFragmentToGiftCardFulfillmentFragment(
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
