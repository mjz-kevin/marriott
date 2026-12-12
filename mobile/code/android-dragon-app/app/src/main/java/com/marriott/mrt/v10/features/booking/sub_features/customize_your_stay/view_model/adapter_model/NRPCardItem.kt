package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum

/**
 * The NRPCardItem is for Non-Room Products
 * These field values correspond to the elements on the card view.
 *
 * @param nonRoomProduct - NonRoomProduct model
 * @param actionCallback - what class will handle callback - view Model
 * @param isSelected - used with computed variable to determine button text, border and if should expand
 * @param nonRoomProductType - used to determine which nrp card type to show
 * @param brandCode - used to grab the brand color color of the hotel
 *
 */
open class NRPCardItem(
        open val nonRoomProduct: NonRoomProduct,
        open val actionCallback: NRPCardSelectionCallback,
        open val isSelected: Boolean = false,
        open val nonRoomProductType: NonRoomProductTypeEnum,
        open val brandCode: String? = null,
        open val section: String? = null,
        open val buttonTextRes: Int = R.string.GENERAL_ADD_BUTTON,
        open val borderWidthRes: Int = R.dimen.border_width_thin,
        open val cardElevationRes: Int = R.dimen.shadow_02,
        open val strokeColorRes: Int = R.color.card_border_default,
        open val contentResolver: MRTContentResolver
): GenericItem() {
    open fun getTitle(): String = nonRoomProduct.name.orEmpty()

    @DrawableRes
    fun getCardImage(): Int = nonRoomProduct.getNonRoomProductIcon() ?: R.drawable.ic_crib_10

    fun onNrpClicked() {
        actionCallback.onNRPCardSelectionItemClick(nonRoomProduct)
    }

    /**
     * Using this for when the cost comes back as null when it shouldn't
     */
    fun getFormattedCostText(): String {
        val cost = nonRoomProduct.getNrpRate()
        return cost?.originValue?.let { price ->
            "${price.toInt()}"
        } ?: "\$Free.99"
    }

    /**
     * Using this for when the cost comes back as null when it shouldn't
     */
    fun getFormattedCurrencyText(): String {
        val cost = nonRoomProduct.getNrpRate()
        return cost?.originCurrency?.let { currency ->
            "$currency ${
                contentResolver.getString(
                        R.string.NON_ROOM_PRODUCTS_RATE_PER_STAY
                )
            }"
        } ?: "\$Free.99"
    }

    override fun getLayoutId(): Int {
        return Resources.ID_NULL
    }
}

interface NRPCardSelectionCallback : GenericItemActionCallback {
    fun onNRPCardSelectionItemClick(nonRoomProduct: NonRoomProduct)
    fun onPetLinkClicked()
}
