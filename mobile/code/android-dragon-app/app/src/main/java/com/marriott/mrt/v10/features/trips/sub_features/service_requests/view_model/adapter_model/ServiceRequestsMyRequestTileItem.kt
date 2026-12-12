package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.adapter_model

import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem

/**
 * My Requests tile for Service Request
 *
 * @param showBadgeIcon badge icon should be shown if any service requests have been submitted
 * recently or new chat messages arrive.
 */
data class ServiceRequestsMyRequestTileItem(
        val showBadgeIcon: Boolean = false,
        val onItemClick: () -> Unit
) : ServiceRequestItem