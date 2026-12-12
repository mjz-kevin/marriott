package com.marriott.mrt.v10.features.booking.sub_features.dining_details.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A tile used to show amenity information with
 * up to three buttons (phone, visit website, make reservation).
 *
 * @param title - the title
 * @param subtitle - gray text below the title
 * @param brandCode - brand code used to color icons
 * @param description - the overall description of the amenity
 * @param infoHeader - the title for the info section
 * @param info - additional info for the amenity
 * @param secondaryInfoHeader - the title for secondary info
 * @param secondaryInfo - additional info for the amenity
 * @param hours - hours text to be displayed inline (e.g. "Open for breakfast and dinner")
 * @param operationHours - restaurant hours listed out (e.g. Mon - Fri 9:00AM - 10:00 PM)
 * @param phoneTextRes - the phone number button title if available
 * @param websiteTextRes - the website button title if available
 * @param reservationTextRes - the reservation button title if available
 *
 */
data class AmenityDetailsTileItem(
        val title: String,
        val subtitle: String? = null,
        val brandCode: String? = null,
        val description: String? = null,
        @StringRes val infoHeader: Int? = null,
        val info: String? = null,
        @StringRes val secondaryInfoHeader: Int? = null,
        val secondaryInfo: String? = null,
        val hours: String? = null,
        val operationHours: List<OperationHoursTileItem>? = null,
        @StringRes val phoneTextRes: Int? = null,
        @StringRes val websiteTextRes: Int? = null,
        @StringRes val reservationTextRes: Int? = null,
        private val action: AmenityDetailsTileActions
) : GenericItem() {
    override fun getLayoutId() =
            R.layout.layout_amenity_details_10

    override fun getItemActionCallback(): GenericItemActionCallback = action
}

interface AmenityDetailsTileActions : GenericItemActionCallback {
    fun onAmenityActionClicked(@StringRes title: Int)
}
