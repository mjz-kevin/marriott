package com.marriott.mrt.v10.features.discovery.inspiration

import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterUiState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardState
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingCardState

sealed class InspirationUiState {
    data class Success(
            val merchandisingStateList: List<MerchandisingCardState> = emptyList(),
            val destinationCardStateList: List<DestinationCardState> = emptyList(),
            val posterStateToday: PosterUiState.Success = PosterUiState.Success(),
            val posterTodayChecked: Boolean = false
    ) : InspirationUiState()
    object Loading: InspirationUiState()
}


