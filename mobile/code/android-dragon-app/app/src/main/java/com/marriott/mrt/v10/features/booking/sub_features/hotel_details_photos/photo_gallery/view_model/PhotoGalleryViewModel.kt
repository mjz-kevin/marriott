package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoGalleryViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val propertyRepository: PropertyRepository,
        bookingRepository: BookingRepository,
        private val analytics: PhotoGalleryAnalytics,
) : MarriottBaseViewModel<PhotoGalleryInfoState, PhotoGalleryInfoEvents>(analytics) {

    private val bookingFlow = bookingRepository.booking()

    //used to track the time of the last photo click.
    private var lastNavTime = 0L

    companion object {
        val TAG: String by lazy { PhotoGalleryViewModel::class.java.simpleName }
        private const val CLICK_ANIMATION_DELAY = 500
    }

    override fun buildInitialState() = PhotoGalleryInfoState()

    fun onPhotoSelected(photoGalleryListItem: PhotoGalleryListItem) {
        val timeSinceLastClick = System.currentTimeMillis() - lastNavTime
        lastNavTime = System.currentTimeMillis()
        if (timeSinceLastClick > CLICK_ANIMATION_DELAY) {
            //the animation for gallery is 500ms. This prevents the user from interacting during that time.
            sendEvent(
                    PhotoGalleryInfoEvents.NavigateToPhotoFragment(
                            photoGalleryListItem.id,
                            photoGalleryListItem.imageUrl
                    )
            )
        }

    }

    fun onBackClicked() = sendEvent(PhotoGalleryInfoEvents.NavigateBackEvent)

    init {
        getPropertyPhotos()
    }

    fun getPropertyPhotos() {
        viewModelScope.launch {
            bookingFlow.first().run {
                val brandCode = search.area.property?.brandCode.orEmpty()
                val propertyPhotosState = propertyRepository.getMedia(
                        search.area.property?.propertyCode.orEmpty()
                ).observeProperty().filterTerminalValues().first()

                if (propertyPhotosState.isSuccess && propertyPhotosState.value() != null) {
                    propertyPhotosState.value()?.let { propertyPhotos ->
                        val list: List<PhotoCategoryTabListItem> =
                                listOf(buildAllPhotosTab(propertyPhotos)) + buildPhotoCategoryTabs(propertyPhotos)

                        updateState {
                            copy(
                                    brandCode = brandCode,
                                    photoGalleryListItems = list
                            )
                        }
                    }
                } else {
                    sendEvent(PhotoGalleryInfoEvents.DisplayErrorMessage)
                }
            }
        }
    }

    fun onTabSelected(position: Int) {
        val selectedCategory = currentState.photoGalleryListItems.getOrNull(position)?.category ?: return
        viewModelScope.launch {
            val marshaCode = bookingFlow.first().search.area.property?.propertyCode.getOrDefault()
            analytics.trackState(selectedCategory, marshaCode)
        }
    }

    private fun buildAllPhotosTab(propertyMediaModel: PropertyMediaModel): PhotoCategoryTabListItem =
            PhotoCategoryTabListItem(
                    category = contentResolver.getString(R.string.SEARCH_FILTER_SELECTION_DEFAULT),
                    tabItems = buildPhotoItems(
                            propertyMediaModel.images,
                            contentResolver.getString(R.string.SEARCH_FILTER_SELECTION_DEFAULT),
                            contentResolver.getString(R.string.SEARCH_FILTER_SELECTION_DEFAULT)
                    )
            )

    private fun buildPhotoCategoryTabs(propertyMediaModel: PropertyMediaModel) = propertyMediaModel
            .mediaMap.mapNotNull { mediaType ->
                val featureImages = mediaType.value
                PhotoCategoryTabListItem(
                        category = featureImages.category,
                        tabItems = buildPhotoItems(
                                list = featureImages.imageModel,
                                id = mediaType.key.name,
                                category = featureImages.category
                        )
                )

            }

    private fun buildPhotoItems(list: List<ImageModel>, id: String, category: String): List<PhotoGalleryListItem> =
            list.map { model ->
                PhotoGalleryListItem(
                        imageUrl = model.imageUrl,
                        title = model.title,
                        id = id,
                        imageCaption = model.caption,
                        altText = model.alternateText,
                        category = category
                )
            }

    fun selectCategory(category: String) {
        updateState { copy(initialCategory = category) }
    }
}
