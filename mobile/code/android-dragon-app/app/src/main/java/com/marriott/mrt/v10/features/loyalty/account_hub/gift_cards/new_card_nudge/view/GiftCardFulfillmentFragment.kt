package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardFulfillmentData
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model.GiftCardFulfillmentEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model.GiftCardFulfillmentViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GiftCardFulfillmentFragment : MarriottBaseComposeBottomSheetDialogFragmentV2<GiftCardFulfillmentViewModel>() {

    override val viewModel: GiftCardFulfillmentViewModel by viewModels()
    private val args: GiftCardFulfillmentFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.buildGiftCardFulfillmentData(
            giftCardAmount = args.giftCardAmount,
            giftCardCurrency = args.giftCardCurrency,
            fulfillmentData = args.fulfillmentData ?: GiftCardFulfillmentData(
                senderName = "",
                message = "",
                expiration = ""
            )
        )

        viewModel.observeEvents(viewLifecycleOwner) {
            handleEvent(it)
        }
    }
    private fun handleEvent(event: GiftCardFulfillmentEvent) {
        when (event) {
            is GiftCardFulfillmentEvent.OnNavigateBack -> findNavController().navigateUp()
        }
    }

    @Composable
    override fun Content() {
        val state = viewModel.getCurrentComposeState()
        GiftCardFulfillmentUi.BuildUI(state, viewModel::processIntent)
    }
}
