package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryInfoState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class PhotoGalleryViewModelTest : MarriottBaseViewModelTest<PhotoGalleryInfoState, PhotoGalleryInfoEvents, PhotoGalleryViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val analytics: PhotoGalleryAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): PhotoGalleryViewModel = PhotoGalleryViewModel(
            contentResolver,
        propertyRepository,
        bookingRepository,
        analytics
    )

    @Before
    fun setUp() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        every { propertyRepository.getMedia(any()) } returns mockModelStateSuccess(defaultData())
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        PhotoGalleryInfoState() isEqualTo viewModel.buildInitialState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verifyEvents(PhotoGalleryInfoEvents.NavigateBackEvent)
    }

    /*
    @Test
    fun `verify items and tab titles`() {
        val property = SelectedPropertyModel(propertyName = "Sheraton London", propertyCode = "LONGR")
        val booking = BookingModel()
        val categoryIndoorCode = "Indoor"
        val categoryOutdoorCode = "Outdoor_452"
        val categoryOutDescription = "Outdoor"
        val testImageIndoorUrl = "KingSuiteUrl"
        val testImageOutdoorUrl = "poolUrl"
        val testImageIndoor = ImageModel(imageName = "pool", imageUrl = testImageIndoorUrl)
        val testImageOutdoor = ImageModel(imageName = "King Suite", imageUrl = testImageOutdoorUrl)
        val propertyImageModelOutdoor = PropertyImageModel(photoCategoryCode = categoryOutdoorCode, photoCategoryDescription = categoryOutDescription, listOf(testImageOutdoor))
        val propertyImageModelIndoor = PropertyImageModel(photoCategoryCode = categoryIndoorCode, photoCategoryDescription = null, listOf(testImageIndoor))
        val propertyPhotosModel = PropertyPhotosModel(propertyCode = property.propertyCode, listOf(propertyImageModelIndoor, propertyImageModelOutdoor))

        every { contentResolver.getString(R.string.SEARCH_FILTER_SELECTION_DEFAULT) } returns "All"
        every { bookingRepository.booking() } returns flowOf(booking)
        every { propertyRepository.getPhotos(property.propertyCode).observeProperty() } returns flowOf(LoadingState.Success(propertyPhotosModel))
        setupViewModel()

        3 isEqualTo currentState.photoGalleryListItems.size
        3 isEqualTo currentState.tabList.size
        currentState.photoGalleryListItems.first() isInstanceOf PhotoCategoryTabListItem::class.java
        currentState.tabList.first() isInstanceOf String::class.java

        // testing tab titles
        "All" isEqualTo currentState.tabList.first()
        categoryIndoorCode isEqualTo currentState.tabList[1]
        categoryOutDescription isEqualTo currentState.tabList[2]

        // testing all tab urls currently always the first tab
        testImageIndoorUrl isEqualTo currentState.photoGalleryListItems.first().tabItems.first().imageUrl
        testImageOutdoorUrl isEqualTo currentState.photoGalleryListItems.first().tabItems[1].imageUrl
    }
     */
}
