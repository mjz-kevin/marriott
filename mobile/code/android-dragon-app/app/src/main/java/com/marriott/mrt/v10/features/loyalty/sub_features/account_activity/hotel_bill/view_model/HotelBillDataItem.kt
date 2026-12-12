package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.core.persistence.models.folio.Splits

/**
 * Used for the data which has to be passed to the Hotel Bill PDF generation
 */
data class HotelBillDataItem(
    @DrawableRes
    val brandDrawableId: Int = Int.MIN_VALUE,
    val propertyName: String? = null,
    val propertyContactNumber: String? = null,
    val propertyAddressLine1: String? = null,
    val propertyAddressLine2: String? = null,
    val guestName: String? = null,
    val guestAddressLine1: String? = null,
    val guestAddressLine2: String? = null,
    val guestAddressLine3: String? = null,
    val guestAddressLine4: String? = null,
    val maskedMemberNumber: String? = null,
    val datesOfStay: String? = null,
    val endDate: String? = null,
    val roomNumber: String? = null,
    val guestNumber: String? = null,
    val groupNumber: String? = null,
    val jobName: String? = null,
    val splitItemsList: List<Splits> = emptyList()
)
