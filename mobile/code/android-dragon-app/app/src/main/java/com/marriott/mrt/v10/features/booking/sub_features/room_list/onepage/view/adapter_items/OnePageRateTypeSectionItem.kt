package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateType
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.OnePageRateTypeSectionView
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

/**
 * Section item containing all the associated rates and button to expand.
 * @param rateCategory rate section name
 * @param rateCardList list of rate cards
 * @param expandButtonLabel pair of show label & hide label (only show label is used)
 */
data class OnePageRateTypeSectionItem(
    private val booking: BookingModel,
    val rateCategory: RateType,
    val rateCardList: List<RoomListComposeItem>,
    val roomTypeLowestRate: RoomTypeLowestRate,
    val expandButtonLabel: Pair<String, String>?
) : RoomListComposeItem {

    companion object {
        const val RATE_CARD_DEFAULT_COUNT = 2
    }

    private var uiState by mutableStateOf(buildInitialState())

    private val hasOffer by lazy { rateCategory == RateType.OFFERS }

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        val sectionTitle = if (hasOffer) booking.search.area.offer?.title ?: "" else stringResource(rateCategory.label)
        OnePageRateTypeSectionView(
            modifier = Modifier,
            uiState = uiState,
            sectionTitle = sectionTitle,
            processIntent = processIntent,
            onExpandButtonClick = {
                if (uiState.isExpandButtonVisible) {
                    processIntent(RoomListIntent.OnRateSectionExpanded)
                    onExpandButtonClicked()
                }
            },
        )
    }

    /**
     * By default we are displaying 2 of the lowest rate cards, and the user can expand to see all.
     * Exception is the points section, here rateCardList contains the points & fna tile along with
     * rate cards. Hence taking the first 3 tiles.
     */
    private val rateCardShortList: List<RoomListComposeItem>
        get() = if (rateCardList.any { it is OnePagePointsAndFNAItem }) {
            rateCardList.take(RATE_CARD_DEFAULT_COUNT + 1)
        } else {
            rateCardList.take(RATE_CARD_DEFAULT_COUNT)
        }

    private fun buildInitialState() = OnePageRateTypeSectionState(
        rateCardList = rateCardShortList,
        isExpandButtonVisible = expandButtonLabel != null,
        expandButtonIcon = expandButtonLabel?.let { R.drawable.ic_dropdown_down_10 },
        expandButtonLabel = expandButtonLabel?.first,
    )

    /**
     * Expands the section to show all rate cards and hides the expand button.
     */
    fun onExpandButtonClicked() {
        uiState = uiState.copy(
            rateCardList = rateCardList,
            isExpandButtonVisible = false,
            expandButtonIcon = null,
            expandButtonLabel = null,
        )
    }

    /**
     * Resets section to the initial collapsed state. Called when the parent room card collapses.
     */
    fun resetExpandState() {
        uiState = buildInitialState()
    }
}

data class OnePageRateTypeSectionState(
    val rateCardList: List<RoomListComposeItem>,
    val isExpandButtonVisible: Boolean = false,
    val expandButtonIcon: Int? = null,
    val expandButtonLabel: String? = null
)
