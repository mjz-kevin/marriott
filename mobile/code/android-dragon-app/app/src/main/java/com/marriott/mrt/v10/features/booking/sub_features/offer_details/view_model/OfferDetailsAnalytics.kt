package com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class OfferDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val DEEP_LINK = "DeepLink"
        private const val USER_INFO_ERROR = "Failed to retrieve user information"
    }

    private var originPageName: String? = null

    override fun pageName(): String = "${originPageName ?: DEEP_LINK}|HotelOffer"

    override fun trackPageView(pageName: String) {}

    fun trackState(params: OfferDetailsAnalyticsParams) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    params.marshaCode?.let { products(it) }
                    contextData[MHR + "offer.id"] = params.offerId
                    contextData[MHR + "offer.name"] = params.offerName
                    contextData[MHR + "offer.type"] = if (params.isMultiProperty) "MPO_OFFER" else "SPO_OFFER"
                    contextData[MHR + "rewards.accountAge"] = params.accountAge ?: USER_INFO_ERROR
                    contextData[MHR + "rewards.accountCreateDate"] = params.accountCreateDate ?: USER_INFO_ERROR
                    contextData[MHR + "rewards.accountNumber"] = params.accountNumber ?: USER_INFO_ERROR
                    contextData[MHR + "rewards.bonvoyPointsBalance"] = params.pointsBalance ?: USER_INFO_ERROR
                    contextData[MHR + "rewards.customerID"] = params.customerId ?: USER_INFO_ERROR
                    contextData[MHR + "rewards.memberLevel"] = Value.PROGRAM_MARRIOTT + ":" + params.memberLevel
                }
        )
    }

    fun trackSearchAction() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "OfferClicked").apply {
                    uri(Value.LOC_BODY, "OfferClick")
                }
        )
    }

    fun setOriginPage(pageName: String?) {
        originPageName = pageName
    }
}

/**
 * Contains all of the data to be sent for gated offers analytics
 *
 * @param marshaCode - marsha code of the property (if available)
 * @param offerId - id of the gated offer
 * @param offerName - name of the gated offer
 * @param isMultiProperty - used to determine type of the gated offer
 * @param accountAge - age of account since creation
 * @param accountCreateDate - date the account was created
 * @param accountNumber - account number of the user
 * @param pointsBalance - current points balance of the account
 * @param customerId - also known as alternate customer id
 * @param memberLevel - member level of the account
 */
data class OfferDetailsAnalyticsParams(
        val marshaCode: String?,
        val offerId: String,
        val offerName: String,
        val isMultiProperty: Boolean,
        val accountAge: String?,
        val accountCreateDate: String?,
        val accountNumber: String?,
        val pointsBalance: String?,
        val customerId: String?,
        val memberLevel: String?
)
