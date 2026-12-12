package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.RateTypeSectionListItemView
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateType

/**
 * Section item containing all the associated rates and button to expand/collapse.
 * @param rateCategory rate section name
 * @param rateCardList list of rate cards
 * @param expandButtonLabel pair of show label & hide label
 */
data class RateTypeSectionListItem(
    private val booking: BookingModel,
    val rateCategory: RateType,
    val analytics: RateListAnalytics,
    val rateCardList: List<RateListComposeItem>,
    val roomTypeLowestRate: RoomTypeLowestRate,
    val expandButtonLabel: Pair<String, String>?
) : RateListComposeItem {

    companion object {
        const val RATE_CARD_DEFAULT_COUNT = 2
    }

    private var uiState by mutableStateOf(buildInitialState())

    private val hasOffer by lazy { rateCategory == RateType.OFFERS }

    val isExpandButtonVisible
        get() = expandButtonLabel != null

    @Composable
    override fun Content(processIntent: (RateListIntent) -> Unit) {
        val sectionTitle = if (hasOffer) booking.search.area.offer?.title ?: "" else stringResource(rateCategory.label)
        RateTypeSectionListItemView(
            modifier = Modifier,
            uiState = uiState,
            rateCategory = sectionTitle,
            processIntent = processIntent,
            isExpandButtonVisible = isExpandButtonVisible,
            onExpandButtonClick = ::onExpandButtonClicked,
        )
    }

    /**
     * By default we are displaying 2 of the lowest rate cards, and the user can expand to see all.
     * Exception is the points section, here rateCardList contains the points & fna tile along with
     * rate cards. Hence taking the first 3 tiles.
     */
    private val rateCardShortList
        get() = if (rateCardList.any { it is RateListPointsAndFNAListItem }) {
            rateCardList.take(RATE_CARD_DEFAULT_COUNT + 1)
        } else {
            rateCardList.take(RATE_CARD_DEFAULT_COUNT)
        }

    private fun buildInitialState() = RateTypeSectionState(
            rateCardList = getRateList(),
            expandButtonIcon = getExpandButtonIcon(),
            expandButtonLabel = getExpandButtonLabel()
    )

    /**
     * Changes the expanded/collapsed state of rate section.
     * on expand, all the rate cards will be visible with hide button label and image
     * on collapse, first two rate cards will be visible with show button label and image
     */
    fun onExpandButtonClicked() {
        val isExpanded = !uiState.isExpanded
        if (isExpanded) analytics.trackExpandRateState()

        uiState = uiState.copy(
            isExpanded = isExpanded,
            rateCardList = getRateList(isExpanded),
            expandButtonIcon = getExpandButtonIcon(isExpanded),
            expandButtonLabel = getExpandButtonLabel(isExpanded)
        )
    }

    private fun getRateList(isExpanded: Boolean = false) = if (isExpanded) {
        rateCardList
    } else {
        rateCardShortList
    }

    private fun getExpandButtonLabel(isExpanded: Boolean = false) = if (isExpanded) {
        expandButtonLabel?.second
    } else {
        expandButtonLabel?.first
    }

    private fun getExpandButtonIcon(isExpanded: Boolean = false) = if (isExpanded) {
        R.drawable.ic_button_minus_10
    } else {
        R.drawable.ic_button_plus_10
    }
}

data class RateTypeSectionState(
    val rateCardList: List<RateListComposeItem>,
    val isExpanded: Boolean = false,
    val expandButtonIcon: Int? = null,
    val expandButtonLabel: String? = null
)
