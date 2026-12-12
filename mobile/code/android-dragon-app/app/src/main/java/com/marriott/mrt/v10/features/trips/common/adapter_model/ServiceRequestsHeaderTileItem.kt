package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.StringRes

/**
 * Header tile for Service Request
 *
 * @param sectionHeaderTitleText header text
 */
data class ServiceRequestsHeaderTileItem(
        @StringRes val sectionHeaderTitleText: Int
) : ServiceRequestItem
