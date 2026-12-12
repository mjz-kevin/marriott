package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.adapter_items.FeeDetailsInfoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeeDetailsViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<FeeDetailsState, FeeDetailsEvents>() {

    override fun buildInitialState() = FeeDetailsState(feeDetails = null)

    fun onBackClicked() {
        sendEvent(FeeDetailsEvents.NavigateBack)
    }

    /**
     * Initialize Fee Details for property.
     *
     * @param propertyCode property code to display associated fees
     */
    fun initializeFeeDetails(propertyCode: String) {
        viewModelScope.launch {
            val propertyInfoLoadingState = propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty().filterTerminalValues().first()
            propertyInfoLoadingState.value()?.let { propertyInfo ->
                val list = mutableListOf<FeeDetailsInfoItem>()

                if (propertyInfo.hasDestinationFee()) {
                    list.add(
                            FeeDetailsInfoItem(
                                    title = contentResolver.getString(R.string.MANDATORY_FEE_DESTINATION_FEE),
                                    bullets = splitFeeText(propertyInfo.destinationFeeText.getOrDefault())
                            )
                    )
                }

                if (propertyInfo.hasResortFee()) {
                    list.add(
                            FeeDetailsInfoItem(
                                    title = contentResolver.getString(R.string.MANDATORY_FEE_RESORT_FEE),
                                    bullets = splitFeeText(propertyInfo.resortFeeText.getOrDefault())
                            )
                    )
                }

                if (propertyInfo.hasSurchargeOrdinanceCostFee()) {
                    list.add(
                            FeeDetailsInfoItem(
                                    title = contentResolver.getString(R.string.MANDATORY_FEE_SURCHARGE_ORDINANCE_FEE),
                                    description = propertyInfo.surchargeOrdinanceCostText.getOrDefault()
                            )
                    )
                }

                if (list.isEmpty()) {
                    list.add(
                            FeeDetailsInfoItem(
                                    title = null,
                                    description = contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE)
                            )
                    )
                }

                updateState {
                    copy(feeDetails = list)
                }
            }
        }
    }

    fun onCloseButtonClicked() {
        sendEvent(FeeDetailsEvents.NavigateBack)
    }

    /**
     * Split fee text. Currently supported delimiters are commas and pipes (|).
     * This function also removes any bullets (•) that are in the text.
     * Values inside parentheses are ignored.
     */
    private fun splitFeeText(feeText: String): List<BookingFeatureBulletTileItem> {
        return mutableListOf<BookingFeatureBulletTileItem>().apply {
            feeText.split(
                    regex = Regex(pattern = "[,|](?![^()]*\\))\\s*"),
                    0
            ).forEach {
                add(BookingFeatureBulletTileItem(it.replace("•", "").trim()))
            }
        }.toList()
    }
}
