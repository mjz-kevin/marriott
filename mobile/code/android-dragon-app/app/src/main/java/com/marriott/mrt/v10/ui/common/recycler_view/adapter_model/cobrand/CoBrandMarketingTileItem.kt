package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import android.view.View
import androidx.annotation.DimenRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CoBrandBaseDEMTileItem

/**
 * A title, subheader, image, and link to learn more for the [CoBrandMarketingTileItem].
 */
data class CoBrandMarketingTileItem(
        override val adobeTargetKey: String,
        override val analyticsName: String? = null,
        override val category: String,
        override val metaTags: String,
        override val headlineText: String?,
        override val bodyText: String?,
        override val imageUrl: String? = null,
        override val callToActionText: String? = null,
        override val destinationUrl: String,
        override val imageAltTag: String? = null,
        val grandTotalLabel: String? = null,
        val grandTotalString: String? = null,
        val statementCreditLabel: String? = null,
        val statementCreditString: String? = null,
        val totalAfterStatementCreditLabel: String? = null,
        val totalAfterStatementCreditString: String? = null,
        val termsAndConditions: String? = null,
        val event: (item: BaseDEMTileItem) -> Unit,
        val isTopDividerVisible: Boolean = false,
        @DimenRes val paddingTop: Int = R.dimen.space_demi_xlarge,
        private val analytics: BaseAnalytics?,
) : CoBrandBaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {

    /**
     * ADA description for non-math use case
     */
    private val baseContentDescription = mutableListOf(
            imageAltTag.orEmpty(),
            headlineText,
            bodyText,
            callToActionText
    ).joinToString()

    /**
     * ADA description that includes bonus offer math calculation fields.
     * Handling separately to prevent non-visible content from being
     * included in ADA description, eg termsAndConditions might be
     * available but it is only used/visible for bonus offers.
     */
    private val bonusOfferContentDescription = mutableListOf(
            imageAltTag.orEmpty(),
            headlineText,
            bodyText,
            grandTotalLabel.orEmpty(),
            grandTotalString.orEmpty(),
            statementCreditLabel.orEmpty(),
            statementCreditString.orEmpty(),
            totalAfterStatementCreditLabel.orEmpty(),
            totalAfterStatementCreditString.orEmpty(),
            callToActionText,
            termsAndConditions.orEmpty()
    ).joinToString()

    override fun getLayoutId() = R.layout.upsell_list_item_marketing_base_tile_10

    override fun getItemId() = headlineText.hashCode() + destinationUrl.hashCode()

    val eGiftCardVisibility = when (grandTotalString.isNullOrEmpty()) {
        true -> View.GONE
        false -> View.VISIBLE
    }

    val descriptionForADA = when (grandTotalString.isNullOrEmpty()) {
        true -> baseContentDescription
        false -> bonusOfferContentDescription
    }
}

/**
 * Extension function to create a [CoBrandMarketingTileItem] from the [DEMContent] we receive. This
 * reduces duplicate code since about half of the data comes directly from DEM, so only the optional
 * and dynamic fields need to be provided.
 */
fun DEMContent.toCoBrandMarketingTileItem(
        destinationUrl: String,
        grandTotalLabel: String? = null,
        grandTotalString: String? = null,
        statementCreditLabel: String? = null,
        statementCreditString: String? = null,
        totalAfterStatementCreditLabel: String? = null,
        totalAfterStatementCreditString: String? = null,
        analytics: BaseAnalytics?,
        event: (item: BaseDEMTileItem) -> Unit,
) = CoBrandMarketingTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = getHeaderLong(),
        bodyText = getDescriptionLong(),
        imageUrl = imageUrl,
        callToActionText = callToActionText,
        metaTags = metaTag,
        category = category,
        analyticsName = analyticsName,
        termsAndConditions = getLegalLong(),
        destinationUrl = destinationUrl,
        grandTotalLabel = grandTotalLabel,
        grandTotalString = grandTotalString,
        statementCreditLabel = statementCreditLabel,
        statementCreditString = statementCreditString,
        totalAfterStatementCreditLabel = totalAfterStatementCreditLabel,
        totalAfterStatementCreditString = totalAfterStatementCreditString,
        analytics = analytics,
        imageAltTag = imageAltTag,
        event = event
)
