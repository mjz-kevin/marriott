package com.marriott.mrt.v10.core.persistence.models.loyalty_compass

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.repositories.loyalty_compass.LoyaltyCompassKeys

@Entity
data class LoyaltyCompassModel(
        @PrimaryKey val id: String,
        val customerId: String,
        val category: LoyaltyCompassCategory,
        val loyaltyCompassKeys: LoyaltyCompassKeys,
        val region: LoyaltyCompassRegion,
        val eligibleLevels: List<String>,
        val logoAsset: LoyaltyCompassUrlAndLogoAsset,
        val destinationUrl: LoyaltyCompassUrlAndLogoAsset,
        val isAPIDependent: Boolean,
        val isCompleted: Boolean,
        val position: Int
) : BaseModel(currentModelVersion = 1)

data class RawLoyaltyCompassModel(
        @SerializedName("loyalty_compass_items")
        val loyaltyCompassItems: List<RawLoyaltyCompassItem>
)

data class RawLoyaltyCompassItem(
        @SerializedName("id")
        val id: String,
        @SerializedName("category")
        val category: String,
        @SerializedName("title")
        val title: String,
        @SerializedName("description")
        val description: String,
        @SerializedName("region")
        val region: String,
        @SerializedName("eligibleLevels")
        val eligibleLevels: List<String>,
        @SerializedName("logoAsset")
        val loyaltyCompassLogoAsset: RawLoyaltyCompassUrlAndLogoAsset,
        @SerializedName("destinationUrl")
        val loyaltyCompassDestinationUrl: RawLoyaltyCompassUrlAndLogoAsset,
        @SerializedName("isAPIDependent")
        val isAPIDependent: Boolean,
        @SerializedName("position")
        val position: Int
)

data class RawLoyaltyCompassUrlAndLogoAsset(
        @SerializedName("uri")
        val uri: String,
        @SerializedName("type")
        val type: String
)

data class LoyaltyCompassUrlAndLogoAsset(
        val uri: String,
        val type: LoyaltyCompassUrlAndLogoAssetType
)

enum class LoyaltyCompassUrlAndLogoAssetType {
    LOCAL, // Local image asset
    DEEPLINK, // Deeplink uri
    URL, // Destination url
    DAC, // Dac image url
    KEY // Config key
}

// TODO Most likely move these enums
enum class LoyaltyCompassCategory {
    ELEVATE_YOUR_TRAVEL,
    PERSONALIZE_YOUR_EXPERIENCE,
    CLAIM_YOUR_STATUS_MATCH,
    EARN_MORE_WITH_EASE
}
