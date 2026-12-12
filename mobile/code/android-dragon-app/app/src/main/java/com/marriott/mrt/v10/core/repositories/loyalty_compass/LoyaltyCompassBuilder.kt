package com.marriott.mrt.v10.core.repositories.loyalty_compass

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassCategory
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassModel
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassRegion
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassUrlAndLogoAsset
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassUrlAndLogoAssetType
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.RawLoyaltyCompassModel
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.RawLoyaltyCompassUrlAndLogoAsset
import com.marriott.mrt.v10.core.util.ResourceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoyaltyCompassBuilder @Inject constructor(
        @ApplicationContext private val context: Context
) {

    internal fun getLoyaltyCompassItems(customerId: String): List<LoyaltyCompassModel> =
            ResourceUtils.readJsonResourceFile(
                    context = context,
                    resId = R.raw.loyalty_compass_10,
                    classType = RawLoyaltyCompassModel::class.java
            )?.loyaltyCompassItems?.map {
                LoyaltyCompassModel(
                        id = it.id,
                        customerId = customerId,
                        category = LoyaltyCompassCategory.valueOf(it.category),
                        loyaltyCompassKeys = LoyaltyCompassKeys.valueOf(it.title),
                        region = LoyaltyCompassRegion.valueOf(it.region),
                        eligibleLevels = it.eligibleLevels,
                        logoAsset = it.loyaltyCompassLogoAsset.toLoyaltyCompassUrlAndLogoAsset(),
                        destinationUrl = it.loyaltyCompassDestinationUrl.toLoyaltyCompassUrlAndLogoAsset(),
                        isAPIDependent = it.isAPIDependent,
                        isCompleted = false,
                        position = it.position
                )
            } ?: emptyList()

    private fun RawLoyaltyCompassUrlAndLogoAsset.toLoyaltyCompassUrlAndLogoAsset() =
            LoyaltyCompassUrlAndLogoAsset(
                uri = uri.toDefaultBaseUrlIfNeeded(),
                type = LoyaltyCompassUrlAndLogoAssetType.valueOf(type.uppercase())
            )
}
