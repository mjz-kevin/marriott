package com.marriott.mrt.v10.core.persistence.models.offer

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.isGreaterThanOrEqual
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import java.util.Calendar

/**
 * Model used to show hotel offers content on Hotel details screen
 *
 * @property id - Offer Id
 * @property title = Offer Title
 * @property offerUrl - Webpage where the offer can be found
 * @property offerCategory - Category of offer (example Hotel Offer)
 * @property offerType - type of offer (example Hotel Offer (non-members))
 * @property descriptionTeaser - short description of offer
 * @property imageUrl - Akami image url for offer
 * @property imageCaptionText - caption text for the [imageUrl]
 * @property participatingProperties - list of all valid property ids for this offer
 * @property brandCode - the code of the brand
 * @property termsAndConditions - Terms and Conditions of offer
 * @property additionalTerms - More Terms and Conditions
 * @property needToKnow - Important things to note about offer
 * @property description - Textual explanation of the what the offer is
 * @property minimumStay - Shortest number of nights the reservation can be
 * @property stayStartDate - The earliest start date a reservation can be made for this offer
 * @property stayEndDate - The last date a reservation can be made for this offer
 * @property bookingStartDate - earliest date the a user can start booking with this offer
 * @property bookingEndDate - last date a user can book with this offer
 * @property applicablePropertiesCount - total number of properties supporting this offer
 */
@Entity
data class OfferModel(
        @PrimaryKey val id: String,
        val title: String,
        val offerUrl: String,
        val offerCategory: String?,
        val offerType: String?,
        val descriptionTeaser: String?,
        val imageUrl: String?,
        val imageCaptionText: String?,
        val participatingProperties: List<String>,
        val brandCode: String?,
        val termsAndConditions: String?,
        val additionalTerms: String?,
        val needToKnow: List<String>?,
        val description: String?,
        val minimumStay: Int?,
        val stayStartDate: Long,
        val stayEndDate: Long,
        val bookingStartDate: Long,
        val bookingEndDate: Long,
        val clusterCode: String,
        val applicablePropertiesCount: Int?
) : BaseModel(currentModelVersion = 1) {

    @Suppress("SENSELESS_COMPARISON", "UselessCallOnNotNull")
    fun nameClusterCodePair(): Pair<String, String>? {
        // Although these properties are non null, this check has been
        // added in order to prevent a NPE in the event data was stored
        // with null values from stale data
        @Suppress("SENSELESS_COMPARISON")
        if (title == null || clusterCode == null) return null
        return Pair(title.orEmpty(), clusterCode.orEmpty())
    }

    companion object {
        const val GATED_OFFER_ERROR_STATUS = 422
        const val OFFER_CODE_SIGN_IN_REQUIRED = "CUSTOMER_SIGN_IN_REQUIRED_ERROR"
        const val OFFER_CODE_CUSTOMER_NOT_ELIGIBLE = "CUSTOMER_NOT_ELIGIBLE_ERROR"
    }

    /**
     * Returns true if today's date is in between the offer's start date and expiration date.
     */
    @Ignore
    val isBookable = Calendar.getInstance().isDateBetween(
            bookingStartDate.toCalendar(),
            bookingEndDate.toCalendar()
    )

    /**
     * If missing the [applicablePropertiesCount] then fallback to assuming offer is for multiple
     * properties as handling throughout flow would be better.
     */
    @Ignore
    val isMultiPropertyOffer: Boolean = applicablePropertiesCount.isGreaterThan(1).getOrTrue()

    /**
     * @return true if the selected date range is within the offer's date range
     * and meets the minimum # nights requirement
     */
    fun areDatesValidForOffer(startDate: Long?, endDate: Long?): Boolean {
        if (startDate == null || endDate == null) {
            return false
        }
        val offerStart = stayStartDate.toCalendar()
        val offerEnd = stayEndDate.toCalendar()
        val stayStart = startDate.toCalendar()
        val stayEnd = endDate.toCalendar()
        val stayNights = stayStart.calculateNumberOfNights(stayEnd).getOrDefault(1)
        return stayNights.isGreaterThanOrEqual(minimumStay) == true &&
                stayStart.isDateBetween(offerStart, offerEnd) &&
                stayEnd.isDateBetween(offerStart, offerEnd)
    }
}
