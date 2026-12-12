package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model

sealed class PhotoInfoEvents {
    object NavigateBackEvent : PhotoInfoEvents()
    object DisplayErrorMessage : PhotoInfoEvents()
}
