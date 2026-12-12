package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model

data class PhotoGalleryInfoState(
        val brandCode: String? = null,
        val photoGalleryListItems: List<PhotoCategoryTabListItem> = emptyList(),
        val initialCategory: String? = null
)

data class PhotoCategoryTabListItem(
        val category: String,
        val tabItems: List<PhotoGalleryListItem>
)

data class PhotoGalleryListItem(
        val imageUrl: String,
        val category: String,
        val id: String,
        val title: String?,
        val altText: String?,
        val imageCaption: String?
) {

    val imageDescription = when {
        !imageCaption.isNullOrEmpty() -> imageCaption
        !altText.isNullOrEmpty() -> altText
        else -> title
    }
}