package com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct

/**
 * Represents the view state for the non room products page
 *
 * @property productCosts - total cost of user's selections
 * @property isAnyProductSelected - used to determine if any NRPs are selected
 * @property shouldEnableButton - disable if there is a mutual exclusion
 * @property isLoading - used with MProgressButton to determine if to show loading state
 * @property messageDisplay - message displayed above button
 * @property nrpCardList - NRP generic items (view data classes) to show to the user
 * @property availableNRPs - list of NRPs available for reservation
 * @property showSaveChangesCTA - used to determine if the "Save Changes" CTA should be shown
 * @property showAddToStayCTA - used to determine if the "Add to Stay" CTA should be shown
 * @constructor Create empty Non room product state
 */
data class CustomizeYourStayState(
        val productCosts: String = "",
        val isAnyProductSelected: Boolean = false,
        val shouldEnableButton: Boolean = true,
        val isLoading: Boolean = false,
        val messageDisplay: String? = null,
        val nrpCardList: List<GenericItem> = emptyList(),
        val availableNRPs: List<NonRoomProduct> = emptyList(),
        val showSaveChangesCTA: Boolean = false,
        val showAddToStayCTA: Boolean = false
)
