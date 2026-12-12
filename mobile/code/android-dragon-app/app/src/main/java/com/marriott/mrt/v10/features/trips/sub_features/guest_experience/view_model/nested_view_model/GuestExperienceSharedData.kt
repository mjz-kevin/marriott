package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model

import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel

data class GuestExperienceSharedData(
        val trip: Trip? = null,
        val tripDetailsModel: TripDetailsModel? = null,
        val propertyInfoModel: PropertyInfoModel? = null,
        val userRewardsModel: UserRewardsModel? = null,
        val nuaTripStatusModel: NUATripStatusModel? = null,
        val planYourStayUrl: String? = null,
        val promotionsModel: UserPromotionsModel? = null
)
