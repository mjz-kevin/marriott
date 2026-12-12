package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.StringConstants.EMPTY_STRING

// TODO Remove generic item once this class is not used in TripsListItemHotelDetailsFeatureCompactTile anymore
/**
 * A tile that displays a title, description, and icon. This can be used for
 * general messages with title/description or clickable tiles with icon, title, description
 */
data class HotelDetailsFeatureTileItem(
        @StringRes val titleRes: Int? = null,
        @StringRes val descriptionRes: Int? = null,
        val descriptionString: String? = null,
        val brandCode: String? = null,
        @DrawableRes val featureImageRes: Int? = null,
        val isDividerVisible: Boolean = true,
        val isCaretVisible: Boolean = true,
        val isCompact: Boolean = false,
        val sectionMatcher: Int? = null,
        val contentResolver: MRTContentResolver,
        private val action: HotelDetailsFeatureTileActions? = null
) : GenericItem() {
    private val isTitleOnlyTile = descriptionRes == null && descriptionString.isNullOrEmpty()
    private val isPlanYourStayTile = titleRes == R.string.PLAN_YOUR_STAY_TITLE

    val isClickable = action != null

    val titleViewAdaRole = if (isTitleOnlyTile) {
        contentResolver.getString(R.string.BUTTON_ADA)
    } else {
        EMPTY_STRING
    }

    val bodyViewAdaRole = if (isPlanYourStayTile) {
        contentResolver.getString(R.string.LINK_ROLE_ADA)
    } else {
        EMPTY_STRING
    }

    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
        R.layout.platform_item_divider_header_10
    }

    override fun getItemActionCallback(): GenericItemActionCallback? = action
    override fun sectionMatcher(): Int = sectionMatcher.getOrDefault(super.sectionMatcher())
    override fun getLayoutId() =
            if (isCompact) R.layout.trips_list_item_hotel_details_feature_compact_tile_10 else R.layout.trips_list_item_hotel_details_feature_tile_10
}

interface HotelDetailsFeatureTileActions : GenericItemActionCallback {
    fun onFeatureTileClicked(@StringRes title: Int, brandCode: String?)
}
