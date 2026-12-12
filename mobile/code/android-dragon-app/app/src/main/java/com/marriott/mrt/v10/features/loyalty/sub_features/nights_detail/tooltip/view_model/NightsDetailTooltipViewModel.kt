package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BulletTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NightsDetailTooltipViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository,
        private val analytics: NightsDetailsTooltipAnalytics
) : MarriottBaseViewModel<NightsDetailTooltipState, NightsDetailTooltipEvent>() {

    override fun buildInitialState() = NightsDetailTooltipState()

    /**
     * This function responsible to update the state object of HeaderLabel and Tooltip content text
     * based on
     * @param headerLabel checking.
     */
    fun updatingNightsDetailTooltipStateObject(@StringRes headerLabel: Int) {
        updateState {
            copy(
                    shouldDisplayMissingStayReasons = headerLabel == R.string.TRIPS_MISSING_A_PAST_STAY,
                    //Add any missing stay reasons here
                    missingStayReasonsList = listOf(
                            BulletTileItem(
                                    R.string.PAST_STAY_TWO_WEEK_APPEAR
                            ),
                            BulletTileItem(
                                    R.string.BOOKING_CONDITIONS_NOT_ELIGIBLE_FOR_POINTS
                            )
                    )
            )
        }

        val nightsDetailTooltipBodyTextRes = when (headerLabel) {
            R.string.NIGHTS_DETAIL_BONUS_NIGHTS -> R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION
            R.string.NIGHTS_DETAIL_NIGHTS_STAYED -> R.string.NIGHTS_DETAIL_TOOLTIP_NIGHTS_STAYED_DESCRIPTION
            R.string.NIGHTS_DETAIL_TOTAL_QUALIFIED_SPEND_LABEL -> R.string.NIGHTS_DETAIL_TOOLTIP_TOTAL_QUALIFIED_SPEND_DESCRIPTION
            R.string.TRIPS_MISSING_A_PAST_STAY -> R.string.MISSING_TRIP_HAPPY_TO_HELP
            else -> R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION
        }
        updateState {
            copy(
                    nightsDetailTooltipHeaderTitleTextRes = headerLabel,
                    nightsDetailTooltipBodyTextRes = nightsDetailTooltipBodyTextRes
            )
        }

        if (currentState.shouldDisplayMissingStayReasons) {
            analytics.trackStateNightDetailsMissingStayToolTip()
        }
    }

    /**
     * This function will dismiss the Tooltip Dialog
     */
    fun onBackClicked() {
        sendEvent(NightsDetailTooltipEvent.NavigateBack)
    }

    // Function to trigger missing past stay event to show web view
    fun reportMissingStay() = viewModelScope.launch {
        val configModel = configRepository.config().first()
        sendEvent(
                NightsDetailTooltipEvent.NavigateToMissingStayFillForm(
                        url = configModel.getFullMobileNativeAppLink(
                                key = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL,
                                contentResolver = contentResolver
                        )
                )
        )

        analytics.trackMissingStayFormLinkClicked()
    }

}
