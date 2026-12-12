package com.marriott.mrt.v10.features.loyalty.wishlist

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FetchWishlistScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.features.wishlist.WishListAnalytics
import com.marriott.mrt.v10.features.wishlist.adapter.MostLovedPropertyTileItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListRetryItem
import com.marriott.mrt.v10.features.wishlist.adapter.WishListSkeletonItem
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.features.wishlist.view_model.WishListEvent
import com.marriott.mrt.v10.features.wishlist.view_model.WishListState
import com.marriott.mrt.v10.features.wishlist.view_model.WishListViewModel
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class WishListViewModelTest :
    MarriottBaseViewModelTest<WishListState, WishListEvent, WishListViewModel>() {

    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val preLoadPropertyRepository: PreLoadPropertyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: WishListAnalytics = mockk(relaxed = true)
    private val createWishlistAnalytics: CreateWishlistAnalytics = mockk(relaxed = true)

    private val propertyCodeList = listOf("BR", "MN", "XZ")

    override fun viewModelProvider(): WishListViewModel =
            WishListViewModel(
                    wishlistRepository = wishlistRepository,
                    propertyRepository = propertyRepository,
                    preLoadPropertyRepository = preLoadPropertyRepository,
                    bookingRepository = bookingRepository,
                    mrtContentResolver = mrtContentResolver,
                    featureFlagRepository = featureFlagRepository,
                    configRepository = configRepository,
                    brandInfo = brandInfo,
                    authManager = authManager,
                    userRepository = userRepository,
                    analytics = analytics,
            )

    override fun setup() {
        every { authManager.customerIdOrEmpty } returns "CustomerID"
        mockkObject(CrashReporter)
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>()
        )
        super.setup()
    }

    override fun tearDown() {
        unmockkObject(CrashReporter)
        super.tearDown()
    }

    @Test
    fun `given viewmodel when build initial state {buildInitialState()} called then verify initial state`() {
        //given
        mockkModelData()
        setupViewModel()
        //when
        val state = viewModel.buildInitialState()
        //then
        state.isRetry isEqualTo false
        state.wishListItems.size isEqualTo 3
        state.wishListItems.forEach {
            it as? WishListSkeletonItem isInstanceOf WishListSkeletonItem::class.java
        }
    }

    @Test
    fun `given viewmodel initialized when wishlist uninitialized then verify backend throws 422 error and send bread crumb event`() {
        //given
        mockkModelData()
        //when
        setupViewModel()
        //then
        verify { CrashReporter.leaveBreadCrumb(any(), any(), any()) }
    }

    @Test
    fun `given wishlist empty when viewmodel initialized then convert saved favorite property into wishlist and update local cache`() =
            runTest {
                //given
                every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                        toReturn = DataDefaults.defaultData<UserWishlistModel>()
                                .copy(shouldConvertFavorites = true)
                )
                every { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                        toReturn = DataDefaults.defaultData<UserInfoModel>()
                                .copy(savedPropertyIds = propertyCodeList)
                )
                mockkPropertyModel()
                //when
                setupViewModel()
                //then
                coVerify { wishlistRepository.updateWishList(any()) }
            }

    @Test
    fun `given user wishlist data and when view model initialized then verify wishlist data to show created including preloaded favorites`() {
        //given
        val userWishList = DataDefaults.defaultDataList<UserWishlist>(3) { _, userWishlist ->
            userWishlist.copy(properties = propertyCodeList)
        }
        coEvery { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                toReturn = DataDefaults.defaultData<UserWishlistModel>()
                        .copy(wishlistList = userWishList)
        )
        mockkPropertyModel()
        coEvery {
            preLoadPropertyRepository.getPropertyInfoFromPreload(any())
        } returns DataDefaults.defaultDataList<PreLoadPropertyModel>(10) { _, model ->
            model.copy(propertyName = "Marriott")
        }

        //when
        setupViewModel()
        //then
        val wishlistItem = currentState.wishListItems.filterIsInstance<WishListItem>()
        val carouselBaseTileListItem =
                currentState.wishListItems.filterIsInstance<CarouselBaseTileListItem>()
        carouselBaseTileListItem.first().carouselTileList?.size isEqualTo 10
        carouselBaseTileListItem.first().carouselTileList?.forEach {
            it as? MostLovedPropertyTileItem isInstanceOf MostLovedPropertyTileItem::class.java
            (it as? MostLovedPropertyTileItem)?.propertyName isEqualTo "Marriott"
        }
        wishlistItem.size isEqualTo 3
    }

    @Test
    fun `given viewmodel initialized when backend throw error then verify loading of retry item`() {
        //given & when
        coEvery { wishlistRepository.userWishlist } returns mockCustomerModelStateError()
        setupViewModel()
        //then
        val retryItem = currentState.wishListItems.filterIsInstance<WishListRetryItem>()
        retryItem.size isEqualTo 1
        retryItem.first() isInstanceOf WishListRetryItem::class.java
        verify { analytics.trackWishlistApiError() }
    }

    @Test
    fun `given viewmodel initialized when on wishlist clicked {onWishListClicked} then verify NavigateToWishListDetails event sent`() {
        val wishlistItem = getWishListItem()
        //given
        setupViewModel()
        //when
        viewModel.onWishListClicked(wishlistItem)
        //then
        verifyEvent(
                WishListEvent.NavigateToWishListDetails(
                        wishlistItem.id.toString(),
                        wishlistItem.propertyIds,
                        wishlistItem.title.toString()
                )
        )
    }

    @Test
    fun `given viewmodel initialized when create wishlist clicked {onClickCreateWishlist} then verify booking cleared, NavigateToCreateWishList event sent`() {
        //given
        setupViewModel()
        //when
        viewModel.onClickCreateWishlist()
        //then
        coVerify { bookingRepository.clearBooking() }
        verifyEvent(WishListEvent.NavigateToCreateWishList("", WishListMode.EDIT, true))
        verify { analytics.trackCreateWishlistCTAButtonClicked() }
    }

    @Test
    fun `given wishlist reached max {50} when add to wishlist clicked {onClickAddToWishlist} then verify booking cleared, ShowMaxWishlistLimitReachedMessage event sent`() {
        //given
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        maxWishlistAllowed = 50
                )
        )
        val userWishList = DataDefaults.defaultDataList<UserWishlist>(50) { _, userWishlist ->
            userWishlist.copy(properties = propertyCodeList)
        }
        coEvery { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                toReturn = DataDefaults.defaultData<UserWishlistModel>()
                        .copy(wishlistList = userWishList)
        )
        mockkPropertyModel()
        setupViewModel()
        //when
        viewModel.onClickAddToWishlist()
        //then
        coVerify { bookingRepository.clearBooking() }
        verifyEvent(WishListEvent.ShowMaxWishlistLimitReachedMessage)
        verify { analytics.trackCreateWishlistPlusIconClicked() }
    }

    @Test
    fun `given viewmodel initialized when add to wishlist clicked {onClickAddToWishlist} then NavigateToCreateWishList event sent to create wishlist`() {
        //given
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        maxWishlistAllowed = 49
                )
        )
        setupViewModel()
        //when
        viewModel.onClickAddToWishlist()
        //then
        coVerify { bookingRepository.clearBooking() }
        verifyEvent(WishListEvent.NavigateToCreateWishList("", WishListMode.EDIT, true))
        verify { analytics.trackCreateWishlistPlusIconClicked() }
    }

    @Test
    fun `given wishlist data when delete wishlist fun called {onDeleteClicked} then verify updateWishList called`() {
        //given
        setupViewModel()
        //when
        viewModel.onDeleteClicked("")
        //then
        coVerify { wishlistRepository.updateWishList(any()) }
        verify { analytics.trackDeleteWishlistClick() }
    }

    @Test
    fun `given wishlist data when retry wishlist clicked {onRetryClicked} then forceupdate wishlist data`() {
        //given
        setupViewModel()
        //when
        viewModel.onRetryClicked()
        //then
        verify { wishlistRepository.userWishlist.forceUpdate() }
        currentState.wishListItems.size isEqualTo 3
        currentState.wishListItems.forEach {
            it isInstanceOf WishListSkeletonItem::class.java
        }
    }

    @Test
    fun `given wishlist data when move away from Wishlist page then send end transaction crash report`() {
        //given
        setupViewModel()
        //when
        viewModel.embraceMomentEndTransaction()
        //then
        coVerify { CrashReporter.endTransaction(tag = TRANSACTION) }
    }

    @Test
    fun `given wishlist data when visit Wishlist page then send start transaction crash report`() {
        //given
        setupViewModel()
        //when
        viewModel.embraceMomentStartTransaction()
        //then
        coVerify { CrashReporter.startTransaction(tag = TRANSACTION) }
    }

    @Test
    fun `given most loved property data when card clicked {onMostLovedPropertyItemClicked} then send event {NavigateToHotelDetails} to navigate to detail page`() {
        val propertyCode = "propertyCode"
        //given
        setupViewModel()
        //when
        viewModel.onMostLovedPropertyItemClicked(propertyCode)
        //then
        verifyEvent(WishListEvent.NavigateToHotelDetails(propertyCode))
    }

    private fun mockkPropertyModel() {
        every {
            propertyRepository.getPropertyInformation(
                    propertyCodeList, any(), any()
            )
        } returns
                mockModelStateSuccess(
                        toReturn = DataDefaults.defaultData<List<PropertyInfoModel>>()
                )
    }

    private fun mockkModelData() {
        coEvery { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                toReturn = DataDefaults.defaultData<UserWishlistModel>()
        )
        coEvery { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                toReturn = DataDefaults.defaultData<UserInfoModel>()
        )
    }

    private fun getWishListItem() = DataDefaults.defaultData<WishListItem>()
            .copy(id = "id", propertyIds = listOf("acb"), title = "title")
}
