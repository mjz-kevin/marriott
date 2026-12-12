package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models

import android.os.Parcelable
import com.marriott.mrt.R
import kotlinx.parcelize.Parcelize

@Parcelize
data class AccountActivityItem(
        val date: String,
        val postDate: String,
        val startDate: String,
        val displayStartDate: String,
        val endDate: String,
        val noOfNights: Int,
        val base: String,
        val bonus: String,
        val extraEarning: Int,
        val title: String,
        val description: String?,
        val nightsFormat: Int = R.plurals.CAPITAL_NIGHTS_PLURAL,
        val pointsEarned: Int,
        val pointsFormat: Int,
        val pointsValue: String,
        val awardsOrNightsPointsDescription: String,
        val typeCode: String,
        val typeDescription: String,
        val propertyId: String,
        val isHotelStay: Boolean,
        val isQualifyingItem: Boolean,
        val isCancelledStay: Boolean = false,
        val canceledDate: String? = null,
        val orderedDate: String? = null,
        val awardCount: Int = 0,
        val awardDescription: String
) : Parcelable
