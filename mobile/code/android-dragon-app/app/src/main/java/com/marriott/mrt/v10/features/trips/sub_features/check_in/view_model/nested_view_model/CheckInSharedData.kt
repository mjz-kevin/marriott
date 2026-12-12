package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model

import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel

data class CheckInSharedData(
        val trip: Trip? = null,
        val tripDetailsModel: TripDetailsModel? = null,
        val propertyInfoModel: PropertyInfoModel? = null,
        val propertyPoliciesModel: PropertyPoliciesModel? = null,
        val userRewardsModel: UserRewardsModel? = null,
        val configModel: ConfigModel? = null,
        val userInfoModel: UserInfoModel? = null
)
