package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * This data model holds the property media information.
 * The media is organized into categories by [PropertyMediaType]
 * If you want a list of images regardless of category, use [images]
 */
@Entity
data class PropertyMediaModel(
        @PrimaryKey
        val propertyCode: String,
        val mediaMap: Map<PropertyMediaType, PropertyFeatureImagesModel> = emptyMap(),
        val primaryImageModel: ImageModel? = null
) : BaseModel(currentModelVersion = 1) {

    /**
     * Get all the images where the primary image will always be first.
     */
    val images: List<ImageModel> by lazy {
        val sortedImages = mediaMap.values
                .flatMap { it.imageModel }
                .sortedByDescending { it.isPrimary }

        /**
         * The property manager may or may not add the primary image as
         * part of the gallery. If there isn't one, add the primary image
         * to the list.
         */
        if (sortedImages.firstOrNull()?.isPrimary == false) {
            listOfNotNull(primaryImageModel) + sortedImages
        } else {
            sortedImages
        }
    }

    /**
     * Returns the property photo for a given room type.
     */
    fun findImageByRoomType(
            roomTypeId: String
    ): ImageModel? = getImagesForMediaTypes(PropertyMediaType.roomMediaTypes).firstOrNull {
        it.matchesRoomId(roomTypeId)
    }

    /**
     * Returns the property photos for a given room type.
     */
    fun findImagesByRoomType(
            roomTypeId: String
    ): List<ImageModel> = getImagesForMediaTypes(
            PropertyMediaType.roomMediaTypes
    ).filter { it.matchesRoomId(roomTypeId) }

    /**
     * Get images for the given media types.
     *
     * @param mediaTypes - a list of [PropertyMediaType]
     */
    fun getImagesForMediaTypes(mediaTypes: List<PropertyMediaType>): List<ImageModel> =
            this.mediaMap
                    .filterKeys { key -> key in mediaTypes }
                    .values
                    .flatMap { it.imageModel }
                    .sortedByDescending { it.isPrimary }
                    .toList()

    /**
     * Get the primary image for this property. This will be the image from the "primary" category
     * if it's available. If no "primary" category image is found, this will fall back to using the
     * "hotel-view" image category.
     */
    fun getPrimaryImage(): ImageModel? {
        return primaryImageModel
                ?: mediaMap[PropertyMediaType.HOTEL_VIEW]?.imageModel?.firstOrNull()
    }
}

enum class PropertyMediaType {
    HOTEL_VIEW,
    SUITES,
    GUEST_ROOMS,
    VILLAS,
    SERVICES,
    FEATURES,
    DINING,
    RECREATION_FITNESS,
    ACTIVITIES,
    GOLF,
    SPA,
    NEARBY_ATTRACTIONS,
    EVENTS_MEETINGS,
    WEDDINGS,
    GUEST_ROOMS_FLOOR_PLAN,
    VIDEO_TOUR;

    companion object {
        fun byName(name: String): PropertyMediaType? = try {
            PropertyMediaType.valueOf(name.uppercase())
        } catch (_: IllegalArgumentException) {
            null
        }

        val roomMediaTypes by lazy {
            listOf(
                    SUITES,
                    GUEST_ROOMS,
                    VILLAS,
                    SERVICES,
                    GUEST_ROOMS_FLOOR_PLAN
            )
        }
    }
}
