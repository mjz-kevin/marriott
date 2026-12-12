package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.FUNCTION_ID
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.MBOP_OFFER_ID
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.MBOP_OFFER
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.offers.observeOffer
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MbopUtils @Inject constructor(
        private val offerRepository: OfferRepository,
        private val bookingRepository: BookingRepository,
        private val featureFlagRepository: FeatureFlagRepository
) {
    /**
     * If the MBOP FF is ON AND URL is for an MBOP offer, extracts offer ID
     * and fetches offer details, then navigates to Search Location to proceed with a fresh Booking flow.
     *
     * If the URL does not contain an offer ID OR is any error in fetching offer details,
     * this will return null.
     */
    suspend fun handleMBOPOffer(
            url: String,
            displayFullProgressLoaderEvent: (isVisible: Boolean) -> Unit,
            navigateToOfferDetailsEvent: (url: String, offerId: String) -> Unit
    ): OfferModel? =
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)) {
                val offer = URLUtils.getMBOPOfferId(url)?.let {
                    displayFullProgressLoaderEvent.invoke(true)
                    // if URL is for an MBOP offer, extract offer ID from destination URL
                    offerRepository.getOfferById(it).observeOffer().filterTerminalValues().first().value()
                }?.let { offer ->
                    // handle offer in-app booking flow
                    bookingRepository.clearBooking()
                    navigateToOfferDetailsEvent.invoke(url, offer.id)
                    offer
                }
                displayFullProgressLoaderEvent.invoke(false)
                offer
            } else {
                null
            }

    suspend fun isMBOPOffer(url: String): Boolean =
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)) {
            URLUtils.getMBOPOfferId(url) != null
        } else {
            false
        }

    /**
     * Converts an MBOP web url to deep link url and forwards the query params.
     *
     * Example input:
     * https://www.marriott.com/offers/save-on-a-staycation-in-the-us-and-canada-1355589?ct=Asheville&st=NC&cn=US
     * Example output:
     * marriottcn://mobile?fid=mbo&oid=1355589&ct=Asheville&st=NC&cn=US
     */
    fun convertWebUrlToDeepLink(url: String) = url.substringAfter("?").let { urlParams ->
        val fidParam = "$FUNCTION_ID=$MBOP_OFFER"
        val offerIdParam = "$MBOP_OFFER_ID=${URLUtils.getMBOPOfferId(url)}"
        "$SCHEME_MARRIOTT_CN_FULL?$fidParam&$offerIdParam&$urlParams"
    }
}
