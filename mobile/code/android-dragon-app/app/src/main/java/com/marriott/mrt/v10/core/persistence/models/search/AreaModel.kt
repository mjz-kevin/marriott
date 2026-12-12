package com.marriott.mrt.v10.core.persistence.models.search

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel

/**
 * Model used to hold all the search session related data like location, property, offer & category.
 * @param location [LocationModel] contains data related to location (locationName, distance, longitude, latitude etc)
 * @param property [SelectedPropertyModel] contains data related property which user selected.
 * @param offer [OfferModel] contains data related to offers on properties.
 * @param category [CategoryModel] contains data related to search categories.
 * @param isAnywhereSearchFlow checks whether the user is searching globally.
 */
data class AreaModel(
        val location: LocationModel? = null,
        val property: SelectedPropertyModel? = null,
        val offer: OfferModel? = null,
        val category: CategoryModel? = null,
        private val isAnywhereSearchFlow: Boolean = false,
        val isPickUpWhereYouLeftOffFlow: Boolean = false
) {
    val isPropertySelected: Boolean
        get() = property != null && location == null

    val isLocationOrPropertySelected: Boolean
        get() = property != null || location != null

    val isCategorySearch: Boolean
        get() = category != null

    val isMBOPAnywhereSearch: Boolean
        get() = offer?.participatingProperties?.isNotEmpty().getOrDefault() && isAnywhereSearchFlow

    val hasAreaDefined: Boolean
        get() = isLocationOrPropertySelected || isCategorySearch || isMBOPAnywhereSearch

    /**
     * @return formatted location label
     * depends if the user selected a location, property or mbop any where search.
     */
    fun formatLocationText(contentResolver: MRTContentResolver): String? = when {
        location?.locationName?.orNull() != null -> location.locationName
        isAnywhereSearchFlow || isCategorySearch -> contentResolver.getString(R.string.ANYWHERE_LABEL)
        property?.propertyName != null -> property.propertyName
        else -> null
    }

    fun isSameLocationAndProperty(areaModel: AreaModel) =
        location?.locationName == areaModel.location?.locationName && property?.propertyCode?.uppercase() == areaModel.property?.propertyCode?.uppercase()
}
