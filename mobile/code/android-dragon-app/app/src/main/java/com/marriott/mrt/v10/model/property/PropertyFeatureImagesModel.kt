package com.marriott.mrt.v10.model.property

import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.titleCase

/**
 * Data class to hold the property's images for a given category
 */
data class PropertyFeatureImagesModel(
        @Deprecated("Not used for DAC images")
        val categoryCode: String? = null,
        val categoryDescription: String? = null,
        val imageModel: List<ImageModel> = emptyList()
) {

    /**
     * The category using categoryDescription. If it's null, then will return
     * the category code with the first letter capitalized or an empty string.
     */
    val category: String get() = categoryDescription.getOrDefault(categoryCode).titleCase()
}

/**
 * Data class to hold the information about property image.
 */
data class ImageModel(
        val title: String? = null,
        val caption: String? = null,
        val alternateText: String? = null,
        val marketingCaption: String? = null,
        val isPrimary: Boolean = false,
        val roomPoolIds: List<String> = emptyList(),
        @Deprecated(
            "roomTypeIds is replaced by inventoryTypeCodes in DTT, " +
                "existing roomTypeIds will be contained in inventoryTypeCode"
        )
        val roomTypeIds: List<String> = emptyList(),
        val inventoryTypeCodes: List<String> = emptyList(),
        val imageUrl: String
) {

    /**
     * Check if the image matches the room id.
     *
     * @param roomId - the room id, case insensitive.
     * @return - boolean if matches
     */
    fun matchesRoomId(
        roomId: String
    ): Boolean = roomPoolIds.contains(roomId, true) || inventoryTypeCodes.contains(roomId, true) ||
        roomTypeIds.contains(roomId, true)
}
