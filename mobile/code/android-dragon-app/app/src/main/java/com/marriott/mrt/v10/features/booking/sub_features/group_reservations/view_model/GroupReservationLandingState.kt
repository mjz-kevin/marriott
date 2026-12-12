package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

/**
 * View state for the group reservations landing page.
 *
 * @param isLoading - represents whether network calls used to populate the page are still underway
 * @param eventName - the name of the event, in this case used for the header toolbar
 * @param items - the list of [GenericItem]s used to populate the view
 */
data class GroupReservationLandingState(
    val isLoading: Boolean = true,
    val eventName: String? = null,
    val items: List<GenericComposeItem<*>> = emptyList(),
)
