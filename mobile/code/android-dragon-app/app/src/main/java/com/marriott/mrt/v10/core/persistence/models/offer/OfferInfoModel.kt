package com.marriott.mrt.v10.core.persistence.models.offer

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import java.util.Calendar

/**
 * Model used to show high level offer content on Hotel details screen
 *
 * @property id - Offer Id
 * @property title = Offer Title
 * @property offerCategory - Category of offer (example Hotel Offer)
 * @property imageUrl - Akami image url for offer
 * @property bookingStartDate - earliest date the a user can start booking with this offer
 * @property bookingEndDate - last date a user can book with this offer
 * @property applicablePropertiesCount - count of all participating properties for this offer
 */
@Entity
data class OfferInfoModel(
        @PrimaryKey val id: String,
        val title: String,
        val offerCategory: String?,
        val imageUrl: String?,
        val bookingStartDate: Long,
        val bookingEndDate: Long,
        val applicablePropertiesCount: Int?
) : BaseModel(currentModelVersion = 1) {

    /**
     * Returns true if today's date is in between the offer's start date and expiration date.
     */
    @Ignore
    val isBookable = Calendar.getInstance().isDateBetween(bookingStartDate.toCalendar(), bookingEndDate.toCalendar())
}
