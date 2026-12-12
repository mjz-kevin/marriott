package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.adapter_items.PhotoListItem
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class PhotoViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val bookingRepository: BookingRepository,
) : MarriottBaseComposeViewModel<PhotoInfoState, PhotoInfoEvents, PhotoIntent>() {

    override fun buildInitialState() = PhotoInfoState()

    override fun processIntent(intent: PhotoIntent) {
        when (intent) {
            PhotoIntent.OnBackClicked -> sendEvent(PhotoInfoEvents.NavigateBackEvent)
        }
    }

    fun showImages(
        mediaType: String?,
        roomType: String?,
        image: String?,
        propertyCode: String?,
        propertyName: String?
    ) {
        viewModelScope.launch {
            bookingRepository.booking().first().run {
                val propertyCodeToUse = propertyCode ?: this.search.area.property?.propertyCode
                val propertyPhotosState = propertyRepository.getMedia(
                        propertyCodeToUse.orEmpty()
                ).observeProperty().filterTerminalValues().first()
                if (propertyPhotosState.isSuccess && propertyPhotosState.value() != null) {
                    propertyPhotosState.value()?.let { propertyPhotos ->
                        var imagesToDisplay: List<ImageModel>? = null

                        if (roomType != null) {
                            // images for a specific room type
                            imagesToDisplay = propertyPhotos.findImagesByRoomType(roomType)
                        } else if (!mediaType.isNullOrEmpty()) {
                            // only the images in a category
                            imagesToDisplay = propertyPhotos.mediaMap[PropertyMediaType.byName(mediaType)]?.imageModel
                        }

                        if (imagesToDisplay.isNullOrEmpty()) {
                            // display all images (also handles error fallback)
                            imagesToDisplay = propertyPhotos.images
                        }

                        val startPosition = image?.let { imageUrl ->
                            imagesToDisplay.indexOfFirst { it.imageUrl.equals(imageUrl, true) }
                        }.getOrDefault()

                        val photoListItems = imagesToDisplay.mapIndexed { index, imageModel ->
                            PhotoListItem(
                                    imageUrl = imageModel.imageUrl,
                                    title = imageModel.title.orEmpty(),
                                    altText = imageModel.alternateText.orEmpty(),
                                    hotelName = propertyName
                                            ?: search.area.property?.propertyName.orEmpty(),
                                    totalImageNumber = imagesToDisplay.size,
                                    currentImageNumber = index + 1,
                            )
                        }

                        updateState {
                            copy(
                                    photoListItems = photoListItems,
                                    startPosition = max(0, startPosition)
                            )
                        }
                    }
                } else {
                    sendEvent(PhotoInfoEvents.DisplayErrorMessage)
                }
            }
        }
    }
}
