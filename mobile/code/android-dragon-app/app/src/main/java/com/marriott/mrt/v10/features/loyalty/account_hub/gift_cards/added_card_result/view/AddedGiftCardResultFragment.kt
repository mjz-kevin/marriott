package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model.AddedGiftCardResultEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model.AddedGiftCardResultViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddedGiftCardResultFragment : MarriottBaseComposeBottomSheetDialogFragmentV2<AddedGiftCardResultViewModel>() {

    override val viewModel: AddedGiftCardResultViewModel by viewModels()
    private val args: AddedGiftCardResultFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = false

        viewModel.buildAddedGiftCardResultData(
            giftCardAmount = args.giftCardAmount,
            giftCardCurrency = args.giftCardCurrency,
            giftCardExpiry = args.giftCardExpiry
        )

        viewModel.observeEvents(viewLifecycleOwner) {
            handleEvent(it)
        }
    }

    private fun handleEvent(event: AddedGiftCardResultEvent) {
        when (event) {
            is AddedGiftCardResultEvent.OnNavigateBack -> findNavController().navigateUp()
        }
    }

    @Composable
    override fun Content() {
        val state = viewModel.getCurrentComposeState()
        AddedGiftCardResultUi.BuildUI(state, viewModel::processIntent)
    }
}
