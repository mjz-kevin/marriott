package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.model.property.ImageModel

/**
 * A tile with an imageview optimizing for showing room images.
 */
data class RoomGalleryTileComposeItem(
    val imageURL: String,
    val propertyCode: String? = null,
    val altText: String? = null,
    val title: String? = null,
    val imageCaption: String? = null,
    val roomType: String? = null,
    val brandCode: String? = null,
    val pointValue: Int? = null,
    val goToFlexCalendar: Boolean = false,
    val goToDialer: Boolean = false,
    val recyclerPosition: Int? = null,
    val enableImageLogging: Boolean = false,
    private val areAllItemsFocusable: Boolean = true,
    private val areNoItemsFocusable: Boolean = false,
    private val listSize: Int? = null,
) {

    /**
     * Content description for talk back will use alt text coming from
     * API if available if not use the image title then use hotel name
     * as a fallback.
     *
     * will return empty if all of the properties are null
     */
    @Composable
    fun contentDescription(): String {
        val resources = LocalContext.current.resources
        return remember(this) { getContentDescriptionForImage(resources) }
    }

    private fun getContentDescriptionForImage(resources: Resources): String {
        val imageDescription = when {
            !imageCaption.isNullOrBlank() -> imageCaption
            !altText.isNullOrBlank() -> altText
            else -> title.orEmpty()
        }

        val list = mutableListOf(imageDescription)

        if (imageURL.isNotEmpty()) {
            val index = getReadableIndex()
            resources.let {
                when (listSize) {
                    null -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_MANY_ADA, index))
                    }

                    index -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_Y_ADA, index, listSize))
                    }

                    else -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_Y_ADA, index, listSize))
                    }
                }

                if (areAllItemsFocusable && listSize != index) {
                    list.add(it.getString(R.string.IMAGE_GALLERY_SWIPE_TO_LOAD_MORE_ADA))
                }
            }
        }

        return list.joinToString()
    }

    private fun getReadableIndex(): Int = recyclerPosition?.let { it + 1 }.getOrDefault(1)
}

/**
 * Maps an image model to a photo gallery item.
 *
 * @param position this item's position in gallery used for accessibility.
 * @param totalImageCount the total image count used for accessibility.
 * @param roomTypeId the room type of this property photo.
 * @param propertyCode the marsha code of the property.
 */
fun ImageModel.toRoomPhotoGalleryComposeItem(
    position: Int,
    totalImageCount: Int,
    roomTypeId: String,
    propertyCode: String,
) = RoomGalleryTileComposeItem(
    imageURL = this.imageUrl,
    propertyCode = propertyCode,
    imageCaption = this.caption,
    roomType = roomTypeId,
    recyclerPosition = position,
    altText = this.alternateText,
    title = this.title,
    areAllItemsFocusable = false,
    listSize = totalImageCount,
)
