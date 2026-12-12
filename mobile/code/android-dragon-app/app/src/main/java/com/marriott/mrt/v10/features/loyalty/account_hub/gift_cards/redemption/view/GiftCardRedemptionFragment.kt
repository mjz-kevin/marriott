package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsViewModel.Companion.REDEEM_GIFT_CARD_CONTINUE_WITH_GET_GIFT_CARD_INFO
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel.GiftCardRedemptionEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel.GiftCardRedemptionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GiftCardRedemptionFragment :
    MarriottBaseComposeBottomSheetDialogFragmentV2<GiftCardRedemptionViewModel>() {

    override val viewModel: GiftCardRedemptionViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = true
        viewModel.observeEvents(viewLifecycleOwner) {
            handleEvent(it)
        }
    }

    private fun handleEvent(event: GiftCardRedemptionEvent) {
        when (event) {
            GiftCardRedemptionEvent.OnContinueClicked -> {
                setFragmentResult(REDEEM_GIFT_CARD_CONTINUE_WITH_GET_GIFT_CARD_INFO, Bundle())
                findNavController().navigateUp()
            }
        }
    }

    @Composable
    override fun Content() {
        val state = viewModel.getCurrentComposeState()
        GiftCardRedemptionUI().BuildUI(state, viewModel::processIntent)
    }
}
