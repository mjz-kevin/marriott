package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.DacImage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.MediaGallery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ProductImage
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.util.ImageConstants.Hosts.toAbsoluteImageUrl
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * PropertyMediaBuilder returns images based on different features at the properties.
 * The images are sourced from DAC.
 */
class GQLPropertyMediaBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService,
        private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Method to fetch the DAC images for a single property code
     *
     * @param propertyCode - the MARSHA code for the property
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyMediaModel, ApiError> = withContext(Dispatchers.IO) {
        val propertyMediaResponse =
                propertyAPIService.fetchPropertyMedia(propertyCode)
        val isAncillarySortEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DAC_ANCILLARY_IMAGE_SORT)

        if (propertyMediaResponse is Either.Success) {
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC)) {
                propertyMediaResponse.value.response?.property?.media?.let { media ->
                    val mediaMap = media.photoGallery?.mediaGallery?.toMediaMap(isAncillarySortEnabled) ?: emptyMap()
                    val primaryImageModel = media.primaryImage?.productImage?.edges?.firstOrNull()?.node?.dacImage?.toImageModel()
                    return@withContext Either.Success(
                            PropertyMediaModel(
                                    propertyCode = propertyCode,
                                    mediaMap = mediaMap,
                                    primaryImageModel = primaryImageModel
                            )
                    )
                }
            } else {
                propertyMediaResponse.value.response?.property?.media?.photoGallery?.let {
                    return@withContext Either.Success(
                            PropertyMediaModel(
                                    propertyCode = propertyCode,
                                    mediaMap = it.mediaGallery.toMediaMap(isAncillarySortEnabled)
                            )
                    )
                }
            }
        }

        val reason = (propertyMediaResponse as? Either.Failure)?.reason ?: ""
        Either.Failure(ApiError("Failed to fetch media information for $propertyCode.$reason"))
    }
}

fun MediaGallery.toMediaMap(
        isAncillarySortEnabled: Boolean
): Map<PropertyMediaType, PropertyFeatureImagesModel> {
    val mutableMediaMap = mutableMapOf<PropertyMediaType, PropertyFeatureImagesModel>()

    hotelView?.productImage?.toImageModels()?.let {
        mutableMediaMap[PropertyMediaType.HOTEL_VIEW] = it
    }
    features?.productImage?.toImageModels()?.let {
        mutableMediaMap[PropertyMediaType.FEATURES] = it
    }
    mapPropertyRoomMedia(mutableMediaMap)

    val ancillarySortOption = if (isAncillarySortEnabled) {
        ImageSortOption.ANCILLARY
    } else {
        ImageSortOption.PRIMARY
    }
    mapPropertyAmenitiesMedia(mutableMediaMap, ancillarySortOption)
    mapPropertyNearbyMedia(mutableMediaMap, ancillarySortOption)

    return mutableMediaMap
}

private fun MediaGallery.mapPropertyRoomMedia(
        mediaMap: MutableMap<PropertyMediaType, PropertyFeatureImagesModel>
) {
    guestRooms?.productImage?.toImageModels()?.let {
        mediaMap[PropertyMediaType.GUEST_ROOMS] = it
    }
    suites?.productImage?.toImageModels()?.let {
        mediaMap[PropertyMediaType.SUITES] = it
    }
    villas?.productImage?.toImageModels()?.let {
        mediaMap[PropertyMediaType.VILLAS] = it
    }
    guestRoomFloorPlan?.productImage?.toImageModels()?.let {
        mediaMap[PropertyMediaType.GUEST_ROOMS_FLOOR_PLAN] = it
    }
}

private fun MediaGallery.mapPropertyNearbyMedia(
        mediaMap: MutableMap<PropertyMediaType, PropertyFeatureImagesModel>,
        sortOptions: ImageSortOption
) {
    nearbyAttractions?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.NEARBY_ATTRACTIONS] = it
    }
    activities?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.ACTIVITIES] = it
    }
}

private fun MediaGallery.mapPropertyAmenitiesMedia(
        mediaMap: MutableMap<PropertyMediaType, PropertyFeatureImagesModel>,
        sortOptions: ImageSortOption
) {
    recreationAndFitness?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.RECREATION_FITNESS] = it
    }
    services?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.SERVICES] = it
    }
    spa?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.SPA] = it
    }
    weddings?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.WEDDINGS] = it
    }
    golf?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.GOLF] = it
    }
    dining?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.DINING] = it
    }
    eventsAndMeetings?.productImage?.toImageModels(sortOptions)?.let {
        mediaMap[PropertyMediaType.EVENTS_MEETINGS] = it
    }
}

/**
 * Convert UXLs [ProductImage] fragment to a [ImageModel].
 * Prefix the URL with the base URL so the images can be easily loaded.
 * Primary images will always come first in the list.
 */
fun ProductImage.toImageModels(
        sortOptions: ImageSortOption = ImageSortOption.PRIMARY
): PropertyFeatureImagesModel? = this.edges?.let { edges ->
    val images = edges.distinctBy {
        it?.node?.dacImage?.assetName()
    }.sortedWith(sortOptions.comparator).mapNotNull { edge ->
        edge?.node?.dacImage?.let { image ->
            image.toImageModel().takeUnless { it.imageUrl.isEmpty() }
        }
    }

    PropertyFeatureImagesModel(
            categoryDescription = this.description,
            imageModel = images
    ).takeIf { images.isNotEmpty() }
}

/**
 * Convert UXLs [DacImage] fragment to a [ImageModel].
 * Prefix the URL with the base URL so the images can be easily loaded.
 */
fun DacImage.toImageModel(): ImageModel =
        ImageModel(
                title = this.caption,
                caption = this.caption,
                alternateText = this.alternateDescription,
                marketingCaption = this.marketingCaption,
                imageUrl = this.imageUrls?.classicHorizontal?.toAbsoluteImageUrl().orEmpty(),
                roomPoolIds = this.roomPoolCodes,
                roomTypeIds = this.roomTypeCodes,
                inventoryTypeCodes = this.inventoryTypeCode?.filterNotNull().orEmpty(),
                isPrimary = this.isPrimary.getOrFalse()
        )

private fun DacImage.assetName() = this.imageSrc?.substringAfterLast('/')
        ?.substringBefore('.')

enum class ImageSortOption(val comparator: Comparator<ProductImage.Edge?>) {
    PRIMARY(compareByDescending { it?.node?.dacImage?.isPrimary.getOrFalse() }),
    ANCILLARY(
            compareByDescending<ProductImage.Edge?> { it?.node?.dacImage?.isPrimaryArchitectural.getOrFalse() }
                    .thenByDescending { it?.node?.dacImage?.isPrimaryServices.getOrFalse() }
                    .thenByDescending { it?.node?.dacImage?.isSecondaryArchitectural.getOrFalse() }
                    .thenByDescending { it?.node?.dacImage?.isSecondaryServices.getOrFalse() }
    )
}
