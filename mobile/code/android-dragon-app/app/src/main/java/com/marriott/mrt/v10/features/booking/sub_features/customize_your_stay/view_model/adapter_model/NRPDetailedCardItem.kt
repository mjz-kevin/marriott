package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.features.booking.adapter_model.RateSplitTileItem
import java.text.DecimalFormat

/**
 * The NRPDetailedCardItem is a sub generic item class of detailed cards for Non-Room Products
 * These field values correspond to the elements on the card view.
 *
 * @param nonRoomProduct - NonRoomProduct model - the original NRP if there is only one, or the combined NRP
 *                          in cases where there are multiple NRPs of the same type (currently pets)
 * @param actionCallback - what class will handle callback - view Model
 * @param isSelected - used with computed variable to determine button text, border and if should expand
 * @param nonRoomProductType - used to determine which nrp card type to show
 * @param brandCode - used to grab the brand color color of the hotel
 * @param originalNRPs - the original NRP before combining logic for multiple NRPs (pets), could be
 *                      the same as the nonRoomProduct if only one
 *
 */
data class NRPDetailedCardItem(
        override val nonRoomProduct: NonRoomProduct,
        override val actionCallback: NRPCardSelectionCallback,
        override val isSelected: Boolean = false,
        override val nonRoomProductType: NonRoomProductTypeEnum,
        override val brandCode: String?,
        override val contentResolver: MRTContentResolver,
        override val section: String?,
        private val originalNRPs: List<NonRoomProduct>
) : NRPCardItem(
        nonRoomProduct = nonRoomProduct,
        actionCallback = actionCallback,
        isSelected = isSelected,
        nonRoomProductType = nonRoomProductType,
        brandCode = brandCode,
        contentResolver = contentResolver,
        buttonTextRes = if (isSelected) R.string.GENERAL_REMOVE_BUTTON else R.string.GENERAL_ADD_BUTTON,
        strokeColorRes = if (isSelected) R.color.action_border else R.color.card_border_default,
        borderWidthRes = if (isSelected) R.dimen.border_width_medium else R.dimen.border_width_thin,
        cardElevationRes = if (isSelected) R.dimen.shadow_none else R.dimen.shadow_02,
        section = section
) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }
    val description: String = nonRoomProduct.descriptions.joinToString(separator = ", ")
    override fun getTitle() = getTitleFromTypeCode(nonRoomProduct.inventoryTypeCode)

    val notableText: String? = when (nonRoomProductType) {
        NonRoomProductTypeEnum.PET -> contentResolver.getString(R.string.NON_ROOM_PRODUCTS_PET_NOTE)
        else -> null
    }
    val shouldExpandPet: Boolean =
            isSelected && nonRoomProductType == NonRoomProductTypeEnum.PET

    val nrpFeeCharges: List<RateSplitTileItem> = originalNRPs.map {
        // Calculate rate if nonRoomProduct cost is greater than 0, otherwise display 'Included' text
        val nrpRate = if (it.getNrpRate()?.originValue.isGreaterThan(0.0) == true) {
            it.getNrpRate()?.getFormattedDisplay(
                    currencyFormatter = decimalFormatter
            )
        } else {
            contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
        }

        // create rate/label item
        RateSplitTileItem(
                label = it.name.orEmpty(),
                rate = nrpRate.orEmpty()
        )
    }

    /**
     * Helper function to get titles for NRPs when not using the name returned from the backend
     * Example: combined Pet NRP card is titled "Bring a Pet"
     * @param typeCode The inventoryTypeCode used to retrieve and NRPs title
     */
    private fun getTitleFromTypeCode(typeCode: String): String {
        val titleResId = NonRoomProductTypeEnum.getByInventoryTypeCode(typeCode)?.titleResId
        return contentResolver.getString(titleResId.getOrDefault())
    }
}
