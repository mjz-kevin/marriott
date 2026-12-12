package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class NUARequestFlowState(
        @StringRes val headerTitle: Int = R.string.SNA_REQUEST_HEADER,
        val upgradeItems: List<GenericItem> = emptyList(),
        val isLoading: Boolean = false
)
