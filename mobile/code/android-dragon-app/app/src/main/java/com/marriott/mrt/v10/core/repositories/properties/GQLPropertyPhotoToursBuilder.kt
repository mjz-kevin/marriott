package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.HotelPhotoTour
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated(
        "The images provided by this builder is from CTS and has been deprecated in favor of DAC using PropertyMediaBuilder"
)
class GQLPropertyPhotoToursBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the property photo tour for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyMediaModel, ApiError> = withContext(Dispatchers.IO) {
        val photoToursResponse =
                propertyAPIService.fetchPropertyPhotoTours(propertyCode)

        return@withContext if (photoToursResponse is Either.Success &&
                photoToursResponse.value.response?.hotelPhotoTours != null
        ) {
            Either.Success(
                    photoToursResponse.value.response?.hotelPhotoTours!!
                            .filter {
                                // filter out any preferred photos since those are duplicates
                                !it?.hotelPhotoTour?.photoCategory?.code.equals(
                                        PhotoCategory.PREFERRED_PHOTO_CATEGORY,
                                        true
                                )
                            }
                            .mapNotNull { it?.hotelPhotoTour }
                            .toPropertyMediaModel(propertyCode)
            )
        } else {
            val apiError = (photoToursResponse as? Either.Failure)?.reason?.toApiError()
                    ?: ApiError("Failed to fetch photo tours for $propertyCode")
            Either.Failure(apiError)
        }
    }
}

/**
 * Method to build single [PropertyMediaModel] model object
 */
fun List<HotelPhotoTour>.toPropertyMediaModel(
        propertyCode: String,
) = PropertyMediaModel(
        propertyCode = propertyCode,
        mediaMap = buildMediaMap()
).apply {
    addDefaultModelData()
}

private fun List<HotelPhotoTour>.buildMediaMap() = this.mapNotNull { photoTour ->
    val imageModels = photoTour.images?.distinctBy { it?.name }?.mapNotNull { image ->
        //The application only uses "classic" aspect ratio images.
        val metadata = image?.metadata?.firstOrNull { metadata ->
            CLASSIC_ASPECT_RATIO.equals(metadata?.aspectRatio?.code, true)
        }
        val imageUrl = metadata?.imageFile

        val roomPools = image?.roomTags?.flatMap { tags -> tags?.roomPools?.mapNotNull { pool -> pool?.id }.orEmpty() }.orEmpty()
        val roomTypes = image?.roomTags?.flatMap { tags -> tags?.roomTypes?.mapNotNull { types -> types?.id }.orEmpty() }.orEmpty()

        if (metadata != null && !imageUrl.isNullOrEmpty()) {
            ImageModel(
                    caption = image.captions?.title.getOrDefault(),
                    alternateText = image.captions?.alternateText.getOrDefault(),
                    title = image.captions?.title.getOrDefault(),
                    roomPoolIds = roomPools,
                    roomTypeIds = roomTypes,
                    marketingCaption = image.captions?.marketingCaption.getOrDefault(),
                    imageUrl = imageUrl
            )
        } else {
            null
        }
    }

    val mediaType = photoTour.mediaType()
    if (!imageModels.isNullOrEmpty() && mediaType != null) {
        mediaType to PropertyFeatureImagesModel(
                photoTour.photoCategory?.code,
                photoTour.photoCategory?.description,
                imageModels
        )
    } else {
        null
    }
}.toMap()

private fun HotelPhotoTour.mediaType(): PropertyMediaType? = this.photoCategory?.let {
    PhotoCategory.getValue(
            it.code
    )?.mediaType
}

/**
 * Enum representation of the various categories we get back for property images.
 */
@Deprecated("Currently acts as a mapping layer from CTS to DAC.")
enum class PhotoCategory(
        val rawValue: String,
        val mediaType: PropertyMediaType
) {
    HOTEL("hotel-view", PropertyMediaType.HOTEL_VIEW),
    GUESTROOMS("guest-rooms", PropertyMediaType.GUEST_ROOMS),
    SUITES("suites", PropertyMediaType.SUITES),
    VILLAS("villas", PropertyMediaType.VILLAS),
    FLOORPLAN("guest-room-floor-plan", PropertyMediaType.GUEST_ROOMS_FLOOR_PLAN),
    SERVICES("services", PropertyMediaType.SERVICES),
    FEATURES("features", PropertyMediaType.FEATURES),
    DINING("dining", PropertyMediaType.DINING),
    RECREATION("recreation-and-fitness", PropertyMediaType.RECREATION_FITNESS),
    EVENTS("events-and-meetings", PropertyMediaType.EVENTS_MEETINGS),
    WEDDINGS("weddings", PropertyMediaType.WEDDINGS),
    ATTRACTIONS("nearby-attractions", PropertyMediaType.NEARBY_ATTRACTIONS),
    SPA("spa", PropertyMediaType.SPA);

    companion object {
        fun getValue(code: String): PhotoCategory? = entries.firstOrNull {
            it.rawValue == code.lowercase()
        }
        const val PREFERRED_PHOTO_CATEGORY = "preferred"
    }
}

const val CLASSIC_ASPECT_RATIO = "classic"
