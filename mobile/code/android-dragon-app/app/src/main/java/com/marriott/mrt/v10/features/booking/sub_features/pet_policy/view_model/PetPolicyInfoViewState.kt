package com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model

import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem

data class PetPolicyInfoViewState(
        val petPolicies: List<BookingFeatureBulletTileItem> = emptyList(),
        val isPetPolicyLoaded: Boolean = false
)
