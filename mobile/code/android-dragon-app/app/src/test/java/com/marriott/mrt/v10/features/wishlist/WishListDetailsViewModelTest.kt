package com.marriott.mrt.v10.features.wishlist

import android.content.Context
import android.view.View
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistFilterRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryItem
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.features.wishlist.wishListDetails.WishListDetailAnalytics
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsPropertiesSavedItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishlistDetailsEmptyItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsEvent
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsState
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsViewModel
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.ArgumentMatchers.anyList

class WishListDetailsViewModelTest :
    MarriottBaseViewModelTest<WishListDetailsState, WishListDetailsEvent, WishListDetailsViewModel>() {
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val applicationScope: CoroutineScope = testScope
    private val analytics: WishListDetailAnalytics = mockk(relaxed = true)
    private val createWishlistAnalytics: CreateWishlistAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val wishlistFilterRepository: WishlistFilterRepository = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val view = View(context)

    override fun viewModelProvider() = WishListDetailsViewModel(
            propertyRepository, mrtContentResolver, wishlistRepository, bookingRepository,
            applicationScope, analytics, createWishlistAnalytics, featureFlagRepository,
            wishlistFilterRepository
    )

    override fun setup() {
        mockkStatic(PropertyMediaType::class)
        mockkObject(WishListUtils::class)
        super.setup()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then expect default objects are available in current state`() {
        //given
        setupViewModel()

        //when
        val wishlistDetailsState = viewModel.buildInitialState()

        //then
        with(wishlistDetailsState) {
            title isEqualTo null
            reviewRating isEqualTo null
            propertiesSaved isEqualTo ""
            isDataLoading isEqualTo true
            wishListDetailsItems.isEmpty() isEqualTo true
            isMapViewVisible isEqualTo false
            selectedMarkerTile isEqualTo null
            showMarkerTile isEqualTo false
            heartIcon isEqualTo R.drawable.ic_heart_filled_10
            firstLat isEqualTo 0.0
            firstLong isEqualTo 0.0
            badgeCount isEqualTo "0"
            badgeVisible isEqualTo false
        }
    }

    @Test
    fun `given wishlistId = {wishlistId_1} and filtered by amenities (case - 1) when requesting for wishlist details then expect filtered wishlist details items correctly updated into current state`() {
        //given
        setupMockData(
                wishlistId = "wishlistId_1",
                amenities = listOf(
                        Amenity.PETS,
                    Amenity.FITNESS_CENTER
                ),
                propertiesSaved = "2 saved"
        )
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")

        //then
        currentState.title isEqualTo "WishlistName_1"
        currentState.firstLat isEqualTo 40.755013
        currentState.firstLong isEqualTo -73.973252
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 3
        (currentState.wishListDetailsItems[0] as WishListDetailsPropertiesSavedItem).propertiesSaved isEqualTo "2 saved"
    }

    @Test
    fun `given wishlistId = {wishlistId_1} and filtered by amenities (case - 2) when requesting for wishlist details then expect filtered wishlist details items correctly updated into current state`() {
        //given
        setupMockData(
                wishlistId = "wishlistId_1",
                amenities = listOf(
                        Amenity.PETS,
                    Amenity.RESORT
                ),
                propertiesSaved = "2 saved"
        )
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")

        //then
        currentState.title isEqualTo "WishlistName_1"
        currentState.firstLat isEqualTo 40.755013
        currentState.firstLong isEqualTo -73.973252
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 3
        (currentState.wishListDetailsItems[0] as WishListDetailsPropertiesSavedItem).propertiesSaved isEqualTo "2 saved"
    }

    @Test
    fun `given wishlistId = {wishlistId_2} and filtered by amenities (case - 3) when requesting for wishlist details then expect filtered wishlist details items correctly updated into current state`() {
        //given
        setupMockData(
                wishlistId = "wishlistId_2",
                amenities = listOf(
                        Amenity.RESORT
                ),
                propertiesSaved = "4 saved"
        )
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")

        //then
        currentState.title isEqualTo "WishlistName_2"
        currentState.firstLat isEqualTo 40.755013
        currentState.firstLong isEqualTo -73.973252
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 5
        (currentState.wishListDetailsItems[0] as WishListDetailsPropertiesSavedItem).propertiesSaved isEqualTo "4 saved"
    }

    @Test
    fun `given wishlistId = {wishlistId_2} and filtered by amenities (case - 4) when requesting for wishlist details then expect empty wishlist item`() {
        //given
        setupMockData(
                wishlistId = "wishlistId_2",
                amenities = listOf(
                        Amenity.GOLF,
                    Amenity.CASINO
                )
        )
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")

        //then
        currentState.title isEqualTo "WishlistName_2"
        currentState.firstLat isEqualTo 0.0
        currentState.firstLong isEqualTo 0.0
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 1
        (currentState.wishListDetailsItems[0] as WishlistDetailsEmptyItem)
                .getLayoutId() isEqualTo R.layout.loyalty_list_item_empty_wishlist_details_10
    }

    @Test
    fun `given wishlistId = {wishlistId_2} and filtered by amenities is empty when requesting for wishlist details then expect wishlist details items correctly updated into current state`() {
        //given
        setupMockData(wishlistId = "wishlistId_2", propertiesSaved = "4 saved")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")

        //then
        currentState.title isEqualTo "WishlistName_2"
        currentState.firstLat isEqualTo 40.755013
        currentState.firstLong isEqualTo -73.973252
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 5
        (currentState.wishListDetailsItems[0] as WishListDetailsPropertiesSavedItem).propertiesSaved isEqualTo "4 saved"
    }

    @Test
    fun `given empty wishlist when requesting for wishlist details for wishlistId = {wishlistId_3} then expect empty wishlist item`() {
        //given
        setupMockData(wishlistId = "wishlistId_3")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_3")

        //then
        currentState.title isEqualTo "WishlistName_3"
        currentState.firstLat isEqualTo 0.0
        currentState.firstLong isEqualTo 0.0
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 1
        (currentState.wishListDetailsItems[0] as WishlistDetailsEmptyItem)
                .getLayoutId() isEqualTo R.layout.loyalty_list_item_empty_wishlist_details_10
    }

    @Test
    fun `given wishlistId = {wishlistId_1} when resultProperties is not equal to filtered wishlist properties then expect updateWishlist being triggered`() =
            runTest {
                //given
                setupMockData(wishlistId = "wishlistId_1")
                every {
                    propertyRepository.getPropertyInformation(
                            propertyCodeList = any(), sortOrderList = any(), sort = any()
                    )
                } returns mockModelStateSuccess(
                        listOf(
                                defaultData<PropertyInfoModel>().copy(
                                        propertyCode = "nyclx",
                                        propertyName = "The Lexington Hotel, Autograph Collection",
                                        latitude = 40.755013,
                                        longitude = -73.973252,
                                        amenitiesFlags = 21990601795328,
                                        primaryImageModel = buildImageModel()
                                )
                        )
                )
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.setData(wishListId = "wishlistId_1")

                //then
                coVerify { wishlistRepository.updateWishList(any()) }
            }

    @Test
    fun `given wishlistId when API throwing error response then expect retry item being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_1", isError = true)
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")

        //then
        verify { analytics.trackWishlistApiError() }
        val retryItem = (currentState.wishListDetailsItems[0] as WishListRetryItem)
        retryItem.getLayoutId() isEqualTo R.layout.loyalty_item_wishlist_retry_10
        retryItem.retryMessageResId isEqualTo R.string.HOTEL_AMENITIES_RETRY_MESSAGE
        retryItem.buttonResId isEqualTo R.string.HOTEL_AMENITIES_RETRY_BUTTON_LABEL
    }

    @Test
    fun `given wishlistId = {wishlistId_2} and filtered by amenities is empty when wishlist details items are returned and clicked on any of the gallery image then expect NavigateToHotelDetails event being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_2")
        coEvery { bookingRepository.clearBooking() } returns Unit
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")
        val wishlistDetailItem = (currentState.wishListDetailsItems[1] as WishListDetailsItem)
        wishlistDetailItem.galleryTileItems.value?.get(0)
                ?.let { viewModel.onGalleryImageClicked(it) }

        //then
        verifyEvent(WishListDetailsEvent.NavigateToHotelDetails("nyclx"))
    }

    @Test
    fun `given wishlistId = {wishlistId_1} and filtered by amenities is empty when wishlist details items are returned and on long press on wishlist item then expect NavigateToWishlistOptionsDialogFragment event being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_1")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")
        viewModel.onWishListLongPressed(view)

        //then
        verifyEvent(
                WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment(
                        title = "WishlistName_1",
                        wishListId = "wishlistId_1",
                        propertyIds = listOf(
                                "nyclx",
                            "mcojw"
                        )
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked on wishlist details card item then expect NavigateToHotelDetails event being triggered`() {
        //given
        coEvery { bookingRepository.clearBooking() } returns Unit
        setupViewModel()

        //when
        viewModel.onClickWishlistDetailCard("nyclx")

        //then
        verifyEvent(WishListDetailsEvent.NavigateToHotelDetails("nyclx"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on start browsing button then expect NavigateToBookingFragment event being triggered`() {
        //given
        coEvery { bookingRepository.clearBooking() } returns Unit
        setupViewModel()

        //when
        viewModel.onClickStartBrowsing()

        //then
        verifyEvent(WishListDetailsEvent.NavigateToHome)
    }

    @Test
    fun `given viewmodel is initialized when requesting for gallery images for particular property then expect gallery images correctly returning`() =
            runTest {
                //given
                every { propertyRepository.getMedia("nyclx") } returns mockModelStateSuccess(
                        defaultData<PropertyMediaModel>().copy(
                                propertyCode = "nyclx",
                                mediaMap = mapOf(
                                        Pair(PropertyMediaType.HOTEL_VIEW, buildImagesModel())
                                )
                        )
                )
                setupViewModel()

                //when
                val images = viewModel.onLoadGalleryItems("nyclx")

                //then
                images.isNotEmpty() isEqualTo true
                images[0].imageUrl isEqualTo "https://www.marriott.property_url_1.com"
                images[1].imageUrl isEqualTo "https://www.marriott.property_url_2.com"
                images[2].imageUrl isEqualTo "https://www.marriott.property_url_3.com"
            }

    @Test
    fun `given viewmodel is initialized when clicked heart icon on wishlist item then expect FavoriteIsClicked event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickPropertyHeartWishlist("nyclx")

        //then
        verify { analytics.trackWishlistPropertyHeartClick() }
        verifyEvent(WishListDetailsEvent.FavoriteIsClicked("nyclx"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on retry button then expect loader correctly updated into state and userWishlist forceUpdate being triggered`() {
        //given
        every { wishlistRepository.userWishlist.forceUpdate() } returns Unit
        setupViewModel()

        //when
        viewModel.onRetryClicked()

        //then
        currentState.isDataLoading isEqualTo true
        verify { wishlistRepository.userWishlist.forceUpdate() }
    }

    @Test
    fun `given property code when removing property from wishlist then expect TrackRemovePropertyEvent event being triggered and isMapViewVisible is updated as true in current state`() =
            runTest {
                //given
                setupMockData(wishlistId = "wishlistId_1")
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.setData(wishListId = "wishlistId_1")
                viewModel.removePropertyFromWishList("nyclx")

                //then
                verify { analytics.trackDeleteWishlistProperty() }
                currentState.isMapViewVisible isEqualTo true
            }

    @Test
    fun `given property code when removing property from single property wishlist then expect TrackRemovePropertyEvent event being triggered and isMapViewVisible is updated as false in current state`() =
            runTest {
                //given
                setupMockData(wishlistId = "wishlistId_4")
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.setData(wishListId = "wishlistId_4")
                viewModel.removePropertyFromWishList("nyclx")

                //then
                verify { analytics.trackDeleteWishlistProperty() }
                currentState.isMapViewVisible isEqualTo false
            }

    @Test
    fun `given viewmodel is initialized when filteredPropertyIds list is not empty & count greater than 0 and requesting to reset the mapView then expect objects correctly updated into state`() {
        //given
        setupMockData(wishlistId = "wishlistId_1")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")
        viewModel.resetMapView(
                filteredPropertyIds = listOf(
                        "nyclx",
                    "mcojw"
                ),
                count = "5"
        )

        //then
        currentState.firstLat isEqualTo 40.755013
        currentState.firstLong isEqualTo -73.973252
        currentState.badgeCount isEqualTo "5"
        currentState.badgeVisible isEqualTo true
        currentState.wishListDetailsItems.isNotEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 2
    }

    @Test
    fun `given viewmodel is initialized when filteredPropertyIds list is empty & count is 0 and requesting to reset the mapView then expect objects correctly updated into state`() {
        //given
        setupViewModel()

        //when
        viewModel.resetMapView(
                filteredPropertyIds = emptyList(),
                count = "0"
        )

        //then
        currentState.badgeCount isEqualTo "0"
        currentState.badgeVisible isEqualTo false
        currentState.wishListDetailsItems.isEmpty() isEqualTo true
        currentState.wishListDetailsItems.size isEqualTo 0
    }

    @Test
    fun `given viewmodel is initialized when on click on heart icon to add the property in wishlist from mapview then expect filled heart icon updated on current state`() {
        //given
        setupViewModel()

        //when
        viewModel.propertyToBeDeleted("nyclx")
        viewModel.propertyToBeDeleted("nyclx")

        //then
        currentState.heartIcon isEqualTo R.drawable.ic_heart_filled_10
    }

    @Test
    fun `given viewmodel is initialized when on click on heart icon to remove the property in wishlist from mapview then expect outlined heart icon updated on current state`() {
        //given
        setupViewModel()

        //when
        viewModel.propertyToBeDeleted("nyclx")

        //then
        currentState.heartIcon isEqualTo R.drawable.ic_heart_outlined_10
    }

    @Test
    fun `given viewmodel is initialized when before exiting from mapView to make sure to call cleanUpWork to delete the un-hearted properties then verify the updateWishlist call`() =
            runTest {
                //given
                val wishlistList = listOf(
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_1",
                                name = "WishlistName_1",
                                properties = listOf("mcojw")
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_2",
                                name = "WishlistName_2",
                                properties = listOf(
                                        "nyclx",
                                    "mrkfl",
                                    "mcojw",
                                    "hnmmc"
                                )
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_3",
                                name = "WishlistName_3",
                                properties = emptyList()
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_4",
                                name = "WishlistName_3",
                                properties = listOf("nyclx")
                        )
                ).map {
                    defaultData<WishListItem>().copy(
                            id = it.wishlistId,
                            title = it.name,
                            propertyIds = it.properties.orEmpty()
                    )
                }
                setupMockData(wishlistId = "wishlistId_1")
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.setData(wishListId = "wishlistId_1")
                viewModel.propertyToBeDeleted("nyclx")
                viewModel.cleanUpWork()

                //then
                coVerify { wishlistRepository.updateWishList(wishlistList) }
            }

    @Test
    fun `given viewmodel is initialized when clicked on property card from mapView then expect NavigateToHotelDetail event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.navigateToHotelDetail("propertyCode")

        //then
        verifyEvent(WishListDetailsEvent.NavigateToHotelDetail("propertyCode"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on back button to make sure to call cleanUpWork to delete the un-hearted properties then verify the updateWishlist call and back navigation being triggered`() =
            runTest {
                //given
                val wishlistList = listOf(
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_1",
                                name = "WishlistName_1",
                                properties = listOf("mcojw")
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_2",
                                name = "WishlistName_2",
                                properties = listOf(
                                        "nyclx",
                                    "mrkfl",
                                    "mcojw",
                                    "hnmmc"
                                )
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_3",
                                name = "WishlistName_3",
                                properties = emptyList()
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_4",
                                name = "WishlistName_3",
                                properties = listOf("nyclx")
                        )
                ).map {
                    defaultData<WishListItem>().copy(
                            id = it.wishlistId,
                            title = it.name,
                            propertyIds = it.properties.orEmpty()
                    )
                }
                setupMockData(wishlistId = "wishlistId_1")
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.setData(wishListId = "wishlistId_1")
                viewModel.propertyToBeDeleted("nyclx")
                viewModel.navigateBack()

                //then
                coVerify { wishlistRepository.updateWishList(wishlistList) }
                verifyEvent(WishListDetailsEvent.NavigateBack)
            }

    @Test
    fun `given viewmodel is initialized when clicked on mapView floating button then expect NavigateToMapView event being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_1")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")
        viewModel.onWishlistDetailsMapViewClicked()

        //then
        verify { analytics.trackWishListMapViewButtonClick() }
        verifyEvent(WishListDetailsEvent.NavigateToMapView("wishlistId_1"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on wishlist detail option menu then expect NavigateToWishlistOptionsDialogFragment event being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_1")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")
        viewModel.onWishListDetailsOptionClicked()

        //then
        verifyEvent(
                WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment(
                        title = "WishlistName_1",
                        wishListId = "wishlistId_1",
                        propertyIds = listOf(
                                "nyclx",
                            "mcojw"
                        )
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked on delete button then expect DeleteWishListEvent event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onDeleteWishListClicked()

        //then
        verifyEvent(WishListDetailsEvent.DeleteWishListEvent)
    }

    @Test
    fun `given viewmodel is initialized when clicked on rename button then expect OpenCreateWishListPopup event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onRenameWishListClicked()

        //then
        verifyEvent(WishListDetailsEvent.OpenCreateWishListPopup)
        verify { analytics.trackRenameWishlistClick() }
    }

    @Test
    fun `given viewmodel is initialized when clicked on delete button from confirmation dialog then verify the updateWishlist call and back navigation being triggered`() =
            runTest {
                //given
                val wishlistList = listOf(
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_2",
                                name = "WishlistName_2",
                                properties = listOf(
                                        "nyclx",
                                    "mrkfl",
                                    "mcojw",
                                    "hnmmc"
                                )
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_3",
                                name = "WishlistName_3",
                                properties = emptyList()
                        ),
                        defaultData<UserWishlist>().copy(
                                wishlistId = "wishlistId_4",
                                name = "WishlistName_3",
                                properties = listOf("nyclx")
                        )
                ).map {
                    defaultData<WishListItem>().copy(
                            id = it.wishlistId,
                            title = it.name,
                            propertyIds = it.properties.orEmpty()
                    )
                }
                setupMockData(wishlistId = "wishlistId_1")
                coEvery {
                    wishlistRepository.updateWishList(
                            anyList()
                    )
                } returns defaultData<UserWishlistModel>()
                setupViewModel()

                //when
                viewModel.deleteWishList(wishListId = "wishlistId_1")

                //then
                coVerify { wishlistRepository.updateWishList(wishlistList) }
                verifyEvents(
                        WishListDetailsEvent.DisplayProgressLoader(true),
                        WishListDetailsEvent.DisplayProgressLoader(false),
                        WishListDetailsEvent.NavigateBack
                )
                verify { analytics.trackWishlistDeleteConfirmation() }
            }

    @Test
    fun `given viewmodel is initialized when clicked and select the marker on Mapview then expect respective wishlist item being shown`() {
        //given
        setupMockData(wishlistId = "wishlistId_2")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")
        viewModel.displayMarkerTile(99431421)

        //then
        currentState.showMarkerTile isEqualTo true
        currentState.selectedMarkerTile?.propertyCode isEqualTo "hnmmc"
        currentState.heartIcon isEqualTo R.drawable.ic_heart_filled_10
    }

    @Test
    fun `given viewmodel is initialized when clicked and de-select the marker on Mapview then expect respective wishlist item being shown and UndoSelectedMarker event being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_2")
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_2")
        viewModel.displayMarkerTile(99431421)
        viewModel.displayMarkerTile(99431421)

        //then
        currentState.showMarkerTile isEqualTo false
        currentState.selectedMarkerTile?.propertyCode isEqualTo "hnmmc"
        currentState.heartIcon isEqualTo R.drawable.ic_heart_filled_10
    }

    @Test
    fun `given viewmodel is initialized when on dismiss of marker tile item then expect marker tile item visibility status being updated as false in current state`() {
        //given
        setupViewModel()

        //when
        viewModel.hideMarkerTile()

        //then
        currentState.showMarkerTile isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized when click on filter button then expect NavigateToFilterFragment event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.openFilterScreen()

        //then
        verifyEvent(WishListDetailsEvent.NavigateToFilterFragment)
    }

    @Test
    fun `given wishlistId = {wishlistId_1} when clicked on wishlist details tile item and clicked on clear filter button then verify clearFilters function being triggered`() {
        //given
        setupMockData(wishlistId = "wishlistId_1")
        coEvery { wishlistFilterRepository.clearFilters("wishlistId_1") } returns Unit
        setupViewModel()

        //when
        viewModel.setData(wishListId = "wishlistId_1")
        viewModel.clearFilter()

        //then
        coVerify { wishlistFilterRepository.clearFilters("wishlistId_1") }
    }

    private fun setupMockData(
            wishlistId: String = "wishlistId_1",
            amenities: List<Amenity> = emptyList(),
            isError: Boolean = false,
            propertiesSaved: String = "0 saved"
    ) {
        every { wishlistFilterRepository.getUserFiltersFlow(wishlistId) } returns flowOf(
                defaultData<UserWishlistFiltersModel>().copy(
                        wishlistId = wishlistId,
                        amenities = amenities
                )
        )
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_MAP_VIEW
            )
        } returns true
        if (isError) {
            every { wishlistRepository.userWishlist } returns mockCustomerModelStateError(null)
        } else {
            every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                    buildUserWishlistModel()
            )
        }
        every {
            propertyRepository.getPropertyInformation(
                    propertyCodeList = any(), sortOrderList = any(), sort = any()
            )
        } returns mockModelStateSuccess(buildPropertyModelList(wishlistId))
        every {
            mrtContentResolver.getString(
                    R.string.RATING_FORMAT_SHORT, any<Float>()
            )
        } returns "3.0"
        every {
            mrtContentResolver.getString(
                    R.string.RATING_REVIEWS_ADA, any<String>()
            )
        } returns "Rating 3.0 Reviews"
        every {
            mrtContentResolver.getString(
                    R.string.WISHLIST_PROPERTIES_SAVED,
                    any<String>()
            )
        } returns propertiesSaved
    }

    private fun buildUserWishlistModel() = defaultData<UserWishlistModel>().copy(
            customerId = "customerId",
            httpStatusCode = 200,
            shouldConvertFavorites = false,
            wishlistList = listOf(
                    defaultData<UserWishlist>().copy(
                            wishlistId = "wishlistId_1",
                            name = "WishlistName_1",
                            properties = listOf(
                                    "nyclx",
                                "mcojw"
                            )
                    ),
                    defaultData<UserWishlist>().copy(
                            wishlistId = "wishlistId_2",
                            name = "WishlistName_2",
                            properties = listOf(
                                    "nyclx",
                                "mrkfl",
                                "mcojw",
                                "hnmmc"
                            )
                    ),
                    defaultData<UserWishlist>().copy(
                            wishlistId = "wishlistId_3",
                            name = "WishlistName_3",
                            properties = emptyList()
                    ),
                    defaultData<UserWishlist>().copy(
                            wishlistId = "wishlistId_4",
                            name = "WishlistName_3",
                            properties = listOf("nyclx")
                    )
            ),
            pendingChanges = false
    )

    private fun buildPropertyModelList(
            wishlistId: String = "wishlistId_1"
    ): List<PropertyInfoModel> {
        return when (wishlistId) {
            "wishlistId_1" -> {
                wishlistProperties1()
            }

            "wishlistId_2" -> {
                wishlistProperties2()
            }

            "wishlistId_4" -> {
                listOf(
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "nyclx",
                                propertyName = "The Lexington Hotel, Autograph Collection",
                                latitude = 40.755013,
                                longitude = -73.973252,
                                amenitiesFlags = 21990601795328,
                                primaryImageModel = buildImageModel()
                        )
                )
            }

            else -> {
                emptyList()
            }
        }
    }

    private fun wishlistProperties1() = listOf(
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "nyclx",
                    propertyName = "The Lexington Hotel, Autograph Collection",
                    latitude = 40.755013,
                    longitude = -73.973252,
                    amenitiesFlags = 21990601795328,
                    primaryImageModel = buildImageModel()
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "mcojw",
                    propertyName = "JW Marriott Orlando, Grande Lakes",
                    latitude = 25.928441,
                    longitude = -81.728186,
                    amenitiesFlags = 150091245174528,
                    primaryImageModel = buildImageModel()
            )
    )

    private fun wishlistProperties2() = listOf(
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "nyclx",
                    propertyName = "The Lexington Hotel, Autograph Collection",
                    latitude = 40.755013,
                    longitude = -73.973252,
                    amenitiesFlags = 21990601795328,
                    primaryImageModel = buildImageModel()
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "mrkfl",
                    propertyName = "JW Marriott Marco Island Beach Resort",
                    latitude = 25.928441,
                    longitude = -81.728186,
                    amenitiesFlags = 150091245239808,
                    primaryImageModel = buildImageModel()
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "mcojw",
                    propertyName = "JW Marriott Orlando, Grande Lakes",
                    latitude = 25.928441,
                    longitude = -81.728186,
                    amenitiesFlags = 150091245174528,
                    primaryImageModel = buildImageModel()
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "hnmmc",
                    propertyName = "Wailea Beach Resort - Marriott, Maui",
                    latitude = 20.687903,
                    longitude = -156.442603,
                    amenitiesFlags = 154488201166336,
                    primaryImageModel = buildImageModel()
            )
    )

    private fun buildImagesModel() = defaultData<PropertyFeatureImagesModel>().copy(
            imageModel = listOf(
                    defaultData<ImageModel>().copy(
                            imageUrl = "https://www.marriott.property_url_1.com"
                    ),
                    defaultData<ImageModel>().copy(
                            imageUrl = "https://www.marriott.property_url_2.com"
                    ),
                    defaultData<ImageModel>().copy(
                            imageUrl = "https://www.marriott.property_url_3.com"
                    )
            )
    )

    private fun buildImageModel() = defaultData<ImageModel>().copy(
            imageUrl = "https://www.marriott.property_url_1.com"
    )
}
