package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model

import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.adapter_model.NRPCardItem
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct

/**
 * Represents the view state for the non room products page
 *
 * @property productCosts - total cost of user's selections
 * @property isAnyProductSelected - flag to determine if a NRP is selected
 * @property productList - NRP generic items (view data classes) to show to the user
 * @property shouldEnableButton - disable if there is a mutual exclusion
 * @property isLoading - used with MProgressButton to determine if to show loading state
 * @constructor Create empty Non room product state
 */
data class CustomizeYourStayState(
        val productCosts: String = "",
        val isAnyProductSelected: Boolean = false,
        val shouldEnableButton: Boolean = true,
        val isLoading: Boolean = false,
        val messageDisplay: String? = null,
        val nrpCardList: List<NRPCardItem> = emptyList(),
        val availableNRPs: List<NonRoomProduct> = emptyList()
)
