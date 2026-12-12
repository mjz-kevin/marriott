package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.persistence.models.config.PartnerPointsProgramModel

/**
 * Data class to hold values for items that consist of an icon, title and optional subtitle
 * This data class will be implemented by the enum classes and can be mapped to the corresponding generic items
 * Usages: Rewards Within Reach, From your wishlist, shopping, Hotel earn tertiary items, More section
 */
open class EarnRedeemBasicTileItemData(
        @DrawableRes open val iconResId: Int? = null,
        @DrawableRes open val iconTint: Int? = null,
        open val imageUrl: String? = null,
        open val destinationUrl: String? = null,
        @StringRes open val titleResId: Int? = Resources.ID_NULL,
        open val title: String? = null,
        @StringRes open val subTitleResId: Int? = Resources.ID_NULL,
        open val subTitle: String? = null,
        open val isDividerVisible: Boolean = true,
        open val isHeaderDividerVisible: Boolean = false
)

data class EarnRedeemExperiencesDetailsItem(
        override val iconResId: Int?,
        override val iconTint: Int?,
        override val destinationUrl: String? = null,
        override val titleResId: Int?,
        override val subTitleResId: Int?,
        override val isDividerVisible: Boolean = false,
        val earningPoints: Int = -1,
        val requiredSpendAmount: Int = -1,
) : EarnRedeemBasicTileItemData()

data class EarnRedeemStaysHeroItem(
        @SerializedName("offerTag") val offerTag: String? = null,
        @SerializedName("imageURL") val imageURL: String? = null,
        @SerializedName("imageRes") val imageRes: String? = null,
        @SerializedName("headlineTextRes") val headlineTextRes: String? = null,
        @SerializedName("bodyTextRes") val bodyTextRes: String? = null,
        @SerializedName("destinationURL") val destinationURL: String? = null,
        @SerializedName("bannerTextRes") val bannerTextRes: String? = null,
        @SerializedName("analyticsCategory") val analyticsCategory: String? = null,
        @SerializedName("analyticsName") val analyticsName: String? = null,
        @SerializedName("metaTags") val metaTags: String? = null,
        @SerializedName("offerExpirationDate") val offerExpirationDate: String? = null,
        @SerializedName(
                "hotelHeroActions"
        ) val staysHeroActions: EarnRedeemStaysHeroItemActions? = null
)

data class EarnRedeemStaysHeroItemActions(
        @SerializedName("primaryActionRes") val primaryActionRes: String? = null,
        @SerializedName("secondaryActionRes") val secondaryActionRes: String? = null
)

data class EarnRedeemStaysResponse(
        @SerializedName("lineupItems") val lineupItems: List<EarnRedeemStaysLineupItem>
)

data class EarnRedeemStaysLineupItem(
        @SerializedName("source") val source: List<String>,
        @SerializedName("sourceContent") val sourceContent: List<EarnRedeemStaysHeroItem>
)

/**
 * Data wrapper for Earn or Redeem Quick Horizontal Action tile item
 * @property imageUrl - Logo url for Earn or Redeem quick action tile item
 * @property title - Title for Earn or Redeem quick action tile item
 * @property subtitle - Sub title for Earn or Redeem quick action tile item
 * @property isDividerVisible - Flag to show divider or not
 * @property forUSMemberOnly - Flag for US or Non-US member
 */
data class QuickWaysToEarnOrRedeemRewardsInReachItemData(
        override val imageUrl: String,
        override val titleResId: Int,
        override val subTitleResId: Int,
        override val isDividerVisible: Boolean = false,
        val forUSMemberOnly: Boolean = true,
        val pointsProgramModel: PartnerPointsProgramModel? = null
) : EarnRedeemBasicTileItemData()

data class EarnRedeemMoreTravelItemData(
        @StringRes val title: Int,
        @StringRes val subtitle: Int,
        val imageUrl: String
)

/**
 * This data class will be for scroll header item
 */
data class EarnRedeemHeaderData(
        val title: String = "",
        val position: Int = 0,
)

data class RedeemMoreShoppingItemData(
        override val iconResId: Int?,
        override val iconTint: Int?,
        override val destinationUrl: String?,
        override val titleResId: Int?,
        override val subTitleResId: Int?,
        override val isDividerVisible: Boolean
) : EarnRedeemBasicTileItemData()
