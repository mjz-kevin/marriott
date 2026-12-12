package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model

sealed class PhotoGalleryInfoEvents {
    data object NavigateBackEvent : PhotoGalleryInfoEvents()
    data object DisplayErrorMessage : PhotoGalleryInfoEvents()
    data class NavigateToPhotoFragment(
            val mediaType: String,
            val imageUrl: String
    ) : PhotoGalleryInfoEvents()
}
