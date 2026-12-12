package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model.AddGiftCardEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model.AddGiftCardViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddGiftCardFragment : MarriottBaseComposeBottomSheetDialogFragmentV2<AddGiftCardViewModel>() {

    override val viewModel: AddGiftCardViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = false
        viewModel.observeEvents(viewLifecycleOwner) {
            handleEvent(it)
        }
    }

    private fun handleEvent(event: AddGiftCardEvent) {
        when (event) {
            is AddGiftCardEvent.OnCancelClick -> findNavController().navigateUp()
            is AddGiftCardEvent.OnAddGiftCardSuccess -> {
                onAddGiftCardSuccess(
                    giftCardAmount = event.giftCardAmount,
                    giftCardCurrency = event.giftCardCurrency,
                    giftCardExpiry = event.giftCardExpiry
                )
            }
        }
    }

    private fun onAddGiftCardSuccess(giftCardAmount: String, giftCardCurrency: String, giftCardExpiry: String) {
        findNavController().navigateSafe(
            AddGiftCardFragmentDirections.actionAddGiftCardFragmentToAddedGiftCardResultFragment(
                giftCardAmount = giftCardAmount,
                giftCardCurrency = giftCardCurrency,
                giftCardExpiry = giftCardExpiry
            )
        )
    }

    @Composable
    override fun Content() {
        val state = viewModel.getCurrentComposeState()
        AddGiftCardUi.BuildUI(state, viewModel::processIntent)
    }
}
