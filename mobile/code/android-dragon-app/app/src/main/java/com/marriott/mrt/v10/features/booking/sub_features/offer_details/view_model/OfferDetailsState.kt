package com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.R

data class OfferDetailsState(
        val isToolbarVisible: Boolean = false,
        val title: String? = null,
        val imageUrl: String? = null,
        val imageCaption: String? = null,
        @DrawableRes val fallbackImageRes: Int? = null,
        val offerTagTint: Int = R.color.icon_default,
        val descriptionTeaser: String? = null, // may come from API with HTML tags
        val description: String? = null, // may come from API with HTML tags
        val minimumStay: String? = null,
        val termsAndConditions: String? = null,
        val isLoading: Boolean = true,
        val isButtonLoading: Boolean = false,
        val searchButtonText: String? = null,
        val startDate: String? = null,
        val endDate: String? = null,
)
