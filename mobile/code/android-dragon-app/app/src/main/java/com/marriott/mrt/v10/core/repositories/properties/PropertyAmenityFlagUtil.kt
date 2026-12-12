package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.PropertyBasicInformation
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.AmenitySource
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.DESTINATION_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.RESORT_FEE_DESCRIPTION_TYPE

/**
 * This utility encapsulates the logic needed to generate the amenityFlags for Property data. This
 * ensures the amenityFlags we initially get from our preload property data are updated with the
 * latest API data.
 */
object PropertyAmenityFlagUtil {

    private val tag = PropertyAmenityFlagUtil::class.simpleName

    /**
     * Generate the amenityFlags for the given property data.
     */
    fun generateAmenityFlags(
            propertyBasicInfo: PropertyBasicInformation?,
            contactlessFeaturesMobileKeyEnabled: Boolean?,
            existingAmenityFlags: Long
    ): Long {
        var amenityFlags: Long = 0
        for (amenity in Amenity.entries) {
            amenityFlags = when (amenity.amenitySource) {
                AmenitySource.SEARCH_FACETS ->
                    amenityFlags.addFacetAmenityIfFound(
                            amenity, propertyBasicInfo, existingAmenityFlags
                    )

                AmenitySource.OTHER -> {
                    when (amenity) {
                        Amenity.BOOKABLE ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                        propertyBasicInfo?.basicInformation?.bookable
                                    .getOrDefault(),
                                        existingAmenityFlags
                            )

                        Amenity.RESORT_FEE ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                    propertyBasicInfo?.basicInformation?.descriptions.hasDescription(
                                            RESORT_FEE_DESCRIPTION_TYPE
                                    ).getOrDefault(),
                                        existingAmenityFlags
                            )

                        Amenity.DESTINATION_FEE ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                    propertyBasicInfo?.basicInformation?.descriptions.hasDescription(
                                            DESTINATION_FEE_DESCRIPTION_TYPE
                                    ).getOrDefault(),
                                        existingAmenityFlags
                            )

                        Amenity.MAX_PROPERTY ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                    propertyBasicInfo?.basicInformation?.isMax.getOrDefault(),
                                    existingAmenityFlags
                            )

                        Amenity.UNIQUE_LOGO ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                    propertyBasicInfo?.basicInformation?.hasUniquePropertyLogo
                                            .getOrDefault(),
                                                existingAmenityFlags
                            )

                        Amenity.MOBILE_KEY ->
                            amenityFlags.addAmenityIfFound(
                                    amenity, contactlessFeaturesMobileKeyEnabled,
                                    existingAmenityFlags
                            )

                        Amenity.NEW_HOTEL ->
                            amenityFlags.addAmenityIfFound(
                                    amenity,
                                        propertyBasicInfo?.basicInformation?.newProperty
                                    .getOrDefault(),
                                        existingAmenityFlags
                            )

                        else -> {
                            TLogger.w(
                                    tag,
                                    "MISSING AMENITY FLAG SOURCE! Add a source for this amenity so it can be populated with API data."
                            )
                            if (BuildConfig.DEBUG || !BuildConfig.IS_PROD) {
                                // throw an exception for lower env or debug builds to ensure this isn't missed
                                throw UnsupportedOperationException()
                            }
                            amenityFlags
                        }
                    }
                }
            }
        }

        return amenityFlags
    }

    /**
     * Update this amenity flag (Long) value at the bit position specified by the provided [amenity].
     * If [propertyBasicInfo] contain the facet code specified  by the provided [amenity],the bit
     * position will be set to true.
     */
    private fun Long.addFacetAmenityIfFound(
            amenity: Amenity,
            propertyBasicInfo: PropertyBasicInformation?,
            existingAmenityFlags: Long
    ): Long = this.addAmenityIfFound(
            amenity,
            propertyBasicInfo?.matchingSearchFacets.hasFacet(amenity.code)
                    .getOrDefault(),
            existingAmenityFlags
    )

    /**
     * Update this amenity flag (Long) value at the bit position specified by the provided [amenity].
     * If [isFound] is true or if [isFound] is null but [existingAmenityFlags] contains the amenity
     * the bit position will be set to true.
     */
    private fun Long.addAmenityIfFound(
            amenity: Amenity,
            isFound: Boolean?,
            existingAmenityFlags: Long
    ): Long = if (isFound == true || (
        isFound == null && amenity.isAmenitySupported(
                existingAmenityFlags
        )
    )
    ) {
        this or (1L shl amenity.bitPosition)
    } else {
        this
    }

    /**
     * @return true if a search facet is found with a dimension code equal to [facetDimensionCode],
     * false if the code isn't found, and null if there are no facets to check
     */
    private fun List<PropertyBasicInformation.MatchingSearchFacet?>?.hasFacet(
            facetDimensionCode: String
    ): Boolean? =
            this?.any { it?.dimension?.code.equals(facetDimensionCode, true) }

    /**
     * @return true if a description is found with a description type code equal to
     * [descriptionTypeCode], false if the code isn't found
     */
    private fun List<PropertyBasicInformation.Description?>?.hasDescription(
            descriptionTypeCode: String
    ): Boolean =
            this?.any { it?.type?.code.equals(descriptionTypeCode, true) }.getOrFalse()

}
