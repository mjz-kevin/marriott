package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.model.property.ImageModel

/**
 * A tile with an imageview optimizing for showing room images.
 */
data class RoomGalleryTileItem(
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
        private val action: RoomGalleryTileActions,
        private val contentResolver: MRTContentResolver? = null
) : GenericItem() {

    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getLayoutId() = R.layout.list_item_room_gallery_tile_10

    /**
     * Content description for talk back will use alt text coming from
     * API if available if not use the image title then use hotel name
     * as a fallback.
     *
     * will return empty if all of the properties are null
     */
    val contentDescription: String get() = getContentDescriptionForImage()

    /**
     * Determines if this gallery image tile item is important for accessibility.
     *
     * "By default the first image in the gallery will be exposed for TalkBack
     * (focusable and importantForAccessibility) unless otherwise specified with [areAllItemsFocusable] or [areNoItemsFocusable]
     *
     * If [areNoItemsFocusable] is set to true then no image should be important for accessibility.
     * This scenario comes when the image does not improve the user experience with TalkBack.
     *
     * Otherwise only the first image in the gallery should be focusable UNLESS [areAllItemsFocusable] is true,
     * in which case all the items should be focusable and can be navigated to with TalkBack's
     * swipe navigation.
     *
     * This is used to improve user experience when using TalkBack navigation on Search Results.
     * The user will only be made aware of the first image in the gallery and does NOT
     * have to scroll through all the images in the gallery on the search results page.
     */
    fun isImportantForAccessibility(): Boolean = !areNoItemsFocusable && (areAllItemsFocusable || getReadableIndex() == 1)

    private fun getContentDescriptionForImage(): String {
        val imageDescription = when {
            !imageCaption.isNullOrBlank() -> imageCaption
            !altText.isNullOrBlank() -> altText
            else -> title.orEmpty()
        }

        val list = mutableListOf(imageDescription)

        if (imageURL.isNotEmpty()) {
            val index = getReadableIndex()
            contentResolver?.let {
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

interface RoomGalleryTileActions : GenericItemActionCallback {
    fun onGalleryImageClicked(item: RoomGalleryTileItem)
}

/**
 * Maps an image model to a photo gallery item.
 *
 * @param position this item's position in gallery used for accessibility.
 * @param totalImageCount the total image count used for accessibility.
 * @param roomTypeId the room type of this property photo.
 * @param propertyCode the marsha code of the property.
 * @param action the item actions.
 * @param contentResolver resolving strings
 */
fun ImageModel.toRoomPhotoGalleryItem(
        position: Int,
        totalImageCount: Int,
        roomTypeId: String,
        propertyCode: String,
        action: RoomGalleryTileActions,
        contentResolver: MRTContentResolver
) = RoomGalleryTileItem(
        imageURL = this.imageUrl,
        propertyCode = propertyCode,
        imageCaption = this.caption,
        roomType = roomTypeId,
        recyclerPosition = position,
        action = action,
        altText = this.alternateText,
        title = this.title,
        areAllItemsFocusable = false,
        listSize = totalImageCount,
        contentResolver = contentResolver
)
