package com.marriott.mrt.v10.core.persistence.models.room_product

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import kotlin.text.uppercase

/**
 * Conditions to be eligible for a rate
 */
data class QualifiedRateRestriction(
    /**
     * Indicates whether the Alt Cust ID is present in the request or not
     */
    val guestAltCustIdPresentedInd: Boolean?,
    /**
     * Indicates if the guest is authorized to book this rate or not
     */
    val guestAuthorizedInd: Boolean?,
    /**
     * Indicates whether the rate is restricted or not
     */
    val rateRestrictedInd: Boolean?,
    /**
     * Type of Restricted Rate
     */
    val restrictedRateType: HotelRoomRateRestrictedType?,
    /**
     * Whether the RRV service was available when this rate was retrieved. This will always be
     * ‘true’ when an RRV response is sent to the caller. If the ASP Service discovers the RRV Service
     * is not available / does not respond, the ASP Service will set fields within this
     * qualifiedRateRestriction container to show the rate is not restricted, the guest is authorized
     * to reserve the rate, and this @rrvServiceAvailable field will be set to ‘false’. The Offers in
     * the ASP Response will be updated with these settings, which will be referenced by the RCM
     * Service during Hold Rate or Commit Reservation scenarios.
     */
    val rrvServiceAvailableInd: Boolean?,
) {

    /**
     * determines if user is authorized/registered for the QRV rate
     */
    fun needsQrvAuth(): Boolean =
        rrvServiceAvailableInd == true && rateRestrictedInd == true && guestAltCustIdPresentedInd == true && guestAuthorizedInd == false
}

typealias QualifiedRateRestrictionEAPI = com.marriott.mrt.core.network.services.products.response.QualifiedRateRestriction

fun QualifiedRateRestrictionEAPI.toQualifiedRateRestriction() = QualifiedRateRestriction(
    guestAltCustIdPresentedInd = this.guestAltCustIdPresentedInd,
    guestAuthorizedInd = this.guestAuthorizedInd,
    rateRestrictedInd = this.rateRestrictedInd,
    restrictedRateType = HotelRoomRateRestrictedType.safeValueOf(this.restrictedRateType?.uppercase().orEmpty()),
    rrvServiceAvailableInd = this.rrvServiceAvailableInd
)

typealias QualifiedRateRestrictionDTT = AndroidHotelRoomBasicInformation.QualifiedRateRestriction

fun QualifiedRateRestrictionDTT.toQualifiedRateRestriction() = QualifiedRateRestriction(
    guestAltCustIdPresentedInd = this.guestAltCustIdPresentedInd,
    guestAuthorizedInd = this.guestAuthorizedInd,
    rateRestrictedInd = this.rateRestrictedInd,
    restrictedRateType = this.restrictedRateType,
    rrvServiceAvailableInd = this.rrvServiceAvailableInd
)
