package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.view.View
import androidx.annotation.Px
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils.px

/**
 *  Current Tab Empty State UI When List Is Empty.
 */
class EmptyTripsItem(
        val tripsTabPosition: Int,
        @StringRes val headerTextResourceId: Int? = null,
        @StringRes val mainTextResourceId: Int,
        @StringRes val footerTextResourceId: Int? = null,
        @StringRes val subFooterTextResourceId: Int? = null,
        @Px val guidelineMargin: Int = DEFAULT_MARGIN.px(),
        val mainContentVisibility: Int = View.VISIBLE,
        val subFooterVisibility: Int = View.INVISIBLE,
        private val actions: EmptyTripsItemActions
) : GenericItem() {

    val headerVisibility = if (headerTextResourceId == null) {
        View.GONE
    } else {
        mainContentVisibility
    }

    companion object {
        const val DEFAULT_MARGIN = 32
    }

    override fun getLayoutId(): Int = R.layout.list_item_empty_trips_10
    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface EmptyTripsItemActions : GenericItemActionCallback {
    fun onBookTripClicked()
    fun onMissingTripLinkClicked(tripsTabPosition: Int)
}
