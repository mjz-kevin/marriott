package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoInfoState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoIntent
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model.PhotoViewModel
import io.mockk.mockk
import io.mockk.verifyOrder
import kotlinx.coroutines.launch
import org.junit.Test

class PhotoViewModelTest : MarriottBaseTest() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val eventObserver: (PhotoInfoEvents) -> Unit = mockk(relaxed = true)

    private lateinit var viewModel: PhotoViewModel

    private val currentState: PhotoInfoState
        get() = viewModel.currentState

    private fun setupViewModel() {
        viewModel = PhotoViewModel(
            propertyRepository = propertyRepository,
            bookingRepository = bookingRepository,
        )
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        currentState isEqualTo viewModel.buildInitialState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.processIntent(PhotoIntent.OnBackClicked)
        verifyEvents(PhotoInfoEvents.NavigateBackEvent)
    }

    private fun verifyEvents(vararg events: PhotoInfoEvents) {
        verifyOrder {
            events.forEach { eventObserver.invoke(it) }
        }
    }
}
