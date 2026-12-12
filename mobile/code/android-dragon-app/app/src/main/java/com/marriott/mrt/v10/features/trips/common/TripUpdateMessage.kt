package com.marriott.mrt.v10.features.trips.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.extensions.lateCheckOutString
import com.marriott.mrt.v10.features.trips.common.extensions.standardCheckOutTimeString
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import java.util.Date

sealed interface TripUpdateMessage {
    fun updateType(): TripUpdateType

    @DrawableRes
    fun iconRes(): Int

    @StringRes
    fun buttonRes(): Int?

    fun isMemberLevelUpdate(): Boolean
}

sealed class InfoTripUpdateMessage : TripUpdateMessage {
    data object ThanksForStaying : InfoTripUpdateMessage()
    data object ThanksForStayingOTA : InfoTripUpdateMessage()

    override fun updateType(): TripUpdateType = TripUpdateType.INFO
    override fun iconRes(): Int = R.drawable.ic_more_points_on_stays_10
    override fun buttonRes(): Int? = null
    override fun isMemberLevelUpdate(): Boolean = false
    fun title(contentResolver: MRTContentResolver): String = contentResolver
            .getString(R.string.STAY_CHECKED_OUT_GREETING_HEADING2)

    fun description(contentResolver: MRTContentResolver): String {
        val stringRes = when (this) {
            ThanksForStaying -> R.string.STAY_CHECKED_OUT_GREETING_BASELINE_BODY
            ThanksForStayingOTA -> R.string.STAY_CHECKED_OUT_OTA_GREETING_BODY
        }
        return contentResolver.getString(stringRes)
    }
}

sealed class MobileKeyUpdateMessage : TripUpdateMessage {
    data object LearnMore : MobileKeyUpdateMessage()
    data object RequestedMobileKey : MobileKeyUpdateMessage()
    data object FrontDesk : MobileKeyUpdateMessage()
    data object ShareMobileKey : MobileKeyUpdateMessage()
    data object AllSet : MobileKeyUpdateMessage()

    override fun updateType(): TripUpdateType = TripUpdateType.MOBILE_KEY
    override fun iconRes(): Int = R.drawable.ic_mobile_key_10
    override fun isMemberLevelUpdate(): Boolean = false

    override fun buttonRes(): Int? = when (this) {
        LearnMore -> R.string.LEARN_MORE
        RequestedMobileKey -> R.string.MOBILE_KEY_STAY_LEARN_MORE_BUTTON
        FrontDesk -> null
        AllSet -> R.string.MOBILE_KEY_STAY_LEARN_MORE_BUTTON
        ShareMobileKey -> R.string.MOBILE_KEY_STATIC_SHARE_LINK_TITLE
    }

    fun title(contentResolver: MRTContentResolver): String {
        val stringRes = when (this) {
            LearnMore -> R.string.MOBILE_KEY_STAY_LEARN_MORE_TITLE
            RequestedMobileKey -> R.string.MOBILE_KEY_STAY_REQUESTED_MOBILE_KEY
            FrontDesk -> R.string.MOBILE_KEY_STAY_FRONT_DESK
            AllSet -> R.string.YOURE_ALL_SET_TITLE
            ShareMobileKey -> R.string.MOBILE_KEY_STATIC_SHARE_HEADLINE_TITLE
        }
        return contentResolver.getString(stringRes)
    }

    fun description(contentResolver: MRTContentResolver): String {
        val stringRes = when (this) {
            LearnMore -> R.string.MOBILE_KEY_STAY_LEARN_MORE_KEY
            RequestedMobileKey -> R.string.MOBILE_KEY_STAY_REQUESTED_MOBILE_KEY_BODY
            FrontDesk -> R.string.MOBILE_KEY_STAY_FRONT_DESK_MAIN_TEXT
            AllSet -> R.string.MOBILE_KEY_STAY_DOWNLOADED_LEARN_MORE
            ShareMobileKey -> R.string.MOBILE_KEY_STATIC_SHARE_BODY_TITLE
        }
        return contentResolver.getString(stringRes)
    }
}

sealed class LateCheckOutUpdateMessage : TripUpdateMessage {
    data object RequestedCheckInModifiable : LateCheckOutUpdateMessage()
    data object GrantedCheckInModifiable : LateCheckOutUpdateMessage()
    data object GrantedCheckOutEligible : LateCheckOutUpdateMessage()
    data object RequestedCheckOutEligible : LateCheckOutUpdateMessage()
    data object NotRequestedCheckOutEligible : LateCheckOutUpdateMessage()

    override fun updateType(): TripUpdateType = TripUpdateType.LATE_CHECK_OUT
    override fun iconRes(): Int = R.drawable.ic_priority_late_checkout_10
    override fun buttonRes(): Int? = null
    override fun isMemberLevelUpdate(): Boolean = false

    fun title(
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver,
            propertyPolicies: PropertyPoliciesModel
    ): String = when (this) {
        RequestedCheckInModifiable,
        RequestedCheckOutEligible -> contentResolver.getString(R.string.ELITE_LCO_REQUESTED_TITLE)

        GrantedCheckInModifiable,
        GrantedCheckOutEligible -> contentResolver.getString(R.string.ELITE_LCO_GRANTED_TITLE)

        NotRequestedCheckOutEligible -> contentResolver.getString(
                R.string.ELITE_LCO_NOT_REQUESTED_TITLE,
                propertyPolicies.standardCheckOutTimeString(dateResolver)
        )
    }

    fun description(
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver,
            trip: Trip,
            tripDetailsModel: TripDetailsModel,
            propertyPolicies: PropertyPoliciesModel,

            ): String = when (this) {
        RequestedCheckInModifiable -> contentResolver.getString(
                R.string.ELITE_LCO_REQUESTED_MESSAGE,
                tripDetailsModel.lateCheckOutString(dateResolver)
        )

        GrantedCheckInModifiable -> {
            val endDate = dateResolver.genericDateParse(trip.endDate) ?: Date()
            contentResolver.getString(
                    R.string.ELITE_LCO_GRANTED_MESSAGE,
                    tripDetailsModel.lateCheckOutString(dateResolver),
                    dateResolver.getDateFormatter(R.string.DATE_MONTH_SINGLE_DAY_SHORT).format(endDate)
            )
        }

        GrantedCheckOutEligible -> contentResolver.getString(
                R.string.ELITE_LCO_GRANTED_CHECKOUT_ELIGIBLE_MESSAGE,
                tripDetailsModel.lateCheckOutString(dateResolver)
        )

        RequestedCheckOutEligible -> contentResolver.getString(
                R.string.ELITE_LCO_REQUESTED_CHECKOUT_ELIGIBLE_MESSAGE,
                propertyPolicies.standardCheckOutTimeString(dateResolver),
                tripDetailsModel.lateCheckOutString(dateResolver)
        )

        NotRequestedCheckOutEligible -> contentResolver.getString(
                R.string.ELITE_LCO_NOT_REQUESTED_CHECKOUT_ELIGIBLE_MESSAGE
        )
    }
}

sealed class NUATripUpdateMessage : TripUpdateMessage {
    data object Approved : NUATripUpdateMessage()
    data object Denied : NUATripUpdateMessage()
    data object Pending : NUATripUpdateMessage()
    data object Eligible : NUATripUpdateMessage()
    data object NotEligible : NUATripUpdateMessage()

    override fun updateType(): TripUpdateType = TripUpdateType.SUITE_NIGHT_AWARD
    override fun iconRes(): Int = R.drawable.ic_suite_night_awards_10
    override fun buttonRes(): Int? = when (this) {
        Eligible -> R.string.SNA_STATUS_BUTTON_ELIGIBLE
        Pending -> R.string.SNA_STATUS_BUTTON_PENDING
        else -> null
    }

    override fun isMemberLevelUpdate(): Boolean = when (this) {
        Denied -> false
        else -> true
    }

    fun title(
            contentResolver: MRTContentResolver
    ): String {
        val stringRes = when (this) {
            Approved -> R.string.NUA_STATUS_HEADER_APPROVED

            Denied -> R.string.SNA_STATUS_HEADER_DENIED
            Pending -> R.string.SNA_STATUS_HEADER_PENDING
            Eligible -> R.string.SNA_STATUS_HEADER_ELIGIBLE
            NotEligible -> R.string.NUA_STATUS_HEADER_INELIGIBLE
        }
        return contentResolver.getString(stringRes)
    }

    fun description(
            contentResolver: MRTContentResolver
    ): String {
        val stringRes = when (this) {
                Approved -> R.string.NUA_STATUS_BODY_APPROVED
                Denied -> R.string.NUA_STATUS_BODY_DENIED
                Pending -> R.string.NUA_STATUS_BODY_PENDING
                Eligible -> R.string.NUA_STATUS_BODY_ELIGIBLE
                NotEligible -> R.string.NUA_STATUS_BODY_INELIGIBLE
            }
        return contentResolver.getString(stringRes)
    }
}

/**
 * Map the Trip Updates enum to a message for display
 */
fun TripUpdate.toTripUpdateMessage(): TripUpdateMessage = when (this) {
    TripUpdate.THANKS_FOR_STAYING -> InfoTripUpdateMessage.ThanksForStaying
    TripUpdate.THANKS_FOR_STAYING_OTA -> InfoTripUpdateMessage.ThanksForStayingOTA
    TripUpdate.LEARN_MORE -> MobileKeyUpdateMessage.LearnMore
    TripUpdate.REQUESTED_MOBILE_KEY -> MobileKeyUpdateMessage.RequestedMobileKey
    TripUpdate.FRONT_DESK -> MobileKeyUpdateMessage.FrontDesk
    TripUpdate.SHARE_MOBILE_KEY -> MobileKeyUpdateMessage.ShareMobileKey
    TripUpdate.ALL_SET -> MobileKeyUpdateMessage.AllSet
    TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE -> LateCheckOutUpdateMessage.RequestedCheckInModifiable
    TripUpdate.GRANTED_CHECK_IN_MODIFIABLE -> LateCheckOutUpdateMessage.GrantedCheckInModifiable
    TripUpdate.GRANTED_CHECK_OUT_ELIGIBLE -> LateCheckOutUpdateMessage.GrantedCheckOutEligible
    TripUpdate.REQUESTED_CHECK_OUT_ELIGIBLE -> LateCheckOutUpdateMessage.RequestedCheckOutEligible
    TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE -> LateCheckOutUpdateMessage.NotRequestedCheckOutEligible
    TripUpdate.APPROVED -> NUATripUpdateMessage.Approved
    TripUpdate.DENIED -> NUATripUpdateMessage.Denied
    TripUpdate.PENDING -> NUATripUpdateMessage.Pending
    TripUpdate.ELIGIBLE -> NUATripUpdateMessage.Eligible
    TripUpdate.NOT_ELIGIBLE -> NUATripUpdateMessage.NotEligible
}
