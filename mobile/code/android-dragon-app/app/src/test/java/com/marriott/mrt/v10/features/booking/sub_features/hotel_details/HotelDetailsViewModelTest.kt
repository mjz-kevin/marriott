package com.marriott.mrt.v10.features.booking.sub_features.hotel_details

import android.content.SharedPreferences
import android.telephony.PhoneNumberUtils
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsTracker
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelDetailsViewModelTest :
        MarriottBaseViewModelTest<HotelDetailsState, HotelDetailsEvents, HotelDetailsViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val photoModelState: MRTModelState<PropertyMediaModel> = mockk(relaxed = true)
    private val messageModelState: MRTModelState<PropertyMessagesModel> = mockk(relaxed = true)
    private val transportationModelState: MRTModelState<PropertyTransportationModel> = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: HotelDetailsAnalytics = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val offerRepository: OfferRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val larRepository: LARRepository = mockk(relaxed = true)
    private val searchResultUtils: SearchResultsUtils = mockk(relaxed = true)
    private val hotelDetailsTracker: HotelDetailsTracker = mockk(relaxed = true)
    private val defaultPropertyCode = "NYCXR"
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider(): HotelDetailsViewModel = HotelDetailsViewModel(
            applicationScope = testScope,
            bookingRepository = bookingRepository,
            propertyRepository = propertyRepository,
            recentViewedRepository = recentViewedRepository,
            userRepository = userRepository,
            authManager = authManager,
            contentResolver = contentResolver,
            analytics = analytics,
            configRepository = configRepository,
            featureFlagRepository = featureFlagRepository,
            brandInfo = brandInfo,
            offerRepository = offerRepository,
            wishlistRepository = wishlistRepository,
            dateResolver = dateResolver,
            demContentRepository = demContentRepository,
            exchangeRateRepository = exchangeRateRepository,
            larRepository = larRepository,
            searchResultsUtils = searchResultUtils,
            loyaltySharedPrefs = sharedPrefs,
            tracker = hotelDetailsTracker
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val hotelDetailsState = viewModel.buildInitialState()

        hotelDetailsState.rateLabel.isNull()
        hotelDetailsState.hotelName?.isNull()
        hotelDetailsState.currency.isEmpty().isTrue()
    }

    /*
    @Test
    fun `verify basic events`() {
        val propertyCode = "NYCXR"
        val propertyName = "The St. Regis New York"
        val reviewCount = 1000
        val currency = "USD"
        val phoneNumber = "12345678"

        // property address
        val addressLine1 = "Two E 55th St"
        val addressCity = "New York"
        val addressStateProvince = "NY"
        val addressPostalCode = "10022"

        val propertyInfoModel = FakeModels.propertyInfoModel().copy(
                propertyCode = propertyCode,
                propertyName = propertyName,
                currency = currency,
                phones = listOf(phoneNumber),
                totalReviewCount = reviewCount,
                addressLine1 = addressLine1,
                addressCity = addressCity,
                addressStateProvince = addressStateProvince,
                addressPostalCode = addressPostalCode,
        ).addDefaultModelData()

        val fullAddress = propertyInfoModel.fullAddress()

        setupInitFlow(propertyCode = propertyCode, propertyName = propertyName, propertyInfoModel = propertyInfoModel)

        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onNavigateToHotelClicked(0.0, 0.0, "US")

        verifyEvents(
                HotelDetailsEvents.NavigateBack,
                HotelDetailsEvents.StartMapNavigation(0.0, 0.0, "The St. Regis New York", fullAddress, "US")
        )
    }
     */

    @Test
    fun `display hotel details without button`() {
        setupViewModel()
        val hotelDetailsState = viewModel.buildInitialState()

        hotelDetailsState.rateLabel.isNull()
        hotelDetailsState.hotelName.isNull()
        hotelDetailsState.currency.isEmpty().isTrue()

    }

    /*
    @Test
    fun `get hotel details with property code`() {
        val propertyCode = "NYCXR"
        val propertyName = "The St. Regis New York"
        val reviewCount = 1000
        val currency = "USD"
        val phoneNumber = "12345678"

        val propertyInfoModel = FakeModels.propertyInfoModel().copy(
                propertyCode = propertyCode,
                propertyName = propertyName,
                currency = currency,
                phones = listOf(phoneNumber),
                totalReviewCount = reviewCount
        ).addDefaultModelData()

        val userInfoModel = FakeModels.userInfoModel()

        setupInitFlow(propertyCode, propertyName, userInfoModel, propertyInfoModel, phoneNumber)

        setupViewModel()

        propertyName isEqualTo currentState.hotelName
        currentState.currency.isEmpty()
        currentState.detailsListItems.size.isNotNull()

        // check that this hotel's last viewed time was updated
        coVerify { recentViewedRepository.updatePropertyLatestViewTime(propertyCode) }
    }

    @Test
    fun `click on  hotel reviews`() {
        val propertyCode = "NYCXR"
        val propertyName = "The St. Regis New York"
        val reviewCount = 1000
        val currency = "USD"
        val phoneNumber = "12345678"

        val propertyInfoModel = FakeModels.propertyInfoModel().copy(
                propertyCode = propertyCode,
                propertyName = propertyName,
                currency = currency,
                phones = listOf(phoneNumber),
                totalReviewCount = reviewCount
        ).addDefaultModelData()

        val userInfoModel = FakeModels.userInfoModel()

        setupInitFlow(propertyCode, propertyName, userInfoModel, propertyInfoModel, phoneNumber)

        setupViewModel()

        viewModel.onReviewsClicked()

        verifyEvents(
                HotelDetailsEvents.NavigateToWebView("?marshaCode=$propertyCode")
        )
    }

    @Test
    fun `click on what to expect`() {
        val propertyCode = "NYCXR"
        val propertyName = "The St. Regis New York"
        val reviewCount = 1000
        val currency = "USD"
        val phoneNumber = "12345678"
        val brandCode = "RZ"
        val testUrlPath = "NYCXR?mimdevice=app"

        val propertyInfoModel = FakeModels.propertyInfoModel().copy(
                propertyCode = propertyCode,
                propertyName = propertyName,
                currency = currency,
                phones = listOf(phoneNumber),
                totalReviewCount = reviewCount
        ).addDefaultModelData()

        val userInfoModel = FakeModels.userInfoModel()
        val configModel = FakeModels.configModel()

        setupInitFlow(propertyCode, propertyName, userInfoModel, propertyInfoModel, phoneNumber, configModel = configModel)
        every { brandInfo.shouldShowRitzContent(brandCode) } returns false
        setupViewModel()
        configModel.getWhatToExpectUrl(propertyCode, contentResolver) isEqualTo testUrlPath

        viewModel.onFeatureTileClicked(R.string.PLAN_YOUR_STAY_TITLE, brandCode)
        verifyEvents(HotelDetailsEvents.NavigateToWebView(testUrlPath))
    }

    @Test
    fun `verify mobile key is shown for mobile key enabled property`() {
        setupInitFlow()

        every { contactlessModel.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyContactlessModel(defaultPropertyCode, mobileKeyEnabled = true)
                )
        )
        setupViewModel()

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.MOBILE_KEY.textResId
                            && it.featureImageRes == Amenity.MOBILE_KEY.iconResId
                }.isNotNull()

    }

    @Test
    fun `verify mobile key is not shown for property with no mobile key`() {
        setupInitFlow()

        every { contactlessModel.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyContactlessModel(defaultPropertyCode, mobileKeyEnabled = false)
                )
        )
        setupViewModel()

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.MOBILE_KEY.textResId
                            && it.featureImageRes == Amenity.MOBILE_KEY.iconResId
                }.isNull()

    }

    @Test
    fun `verify ev charging is shown for property with chargers`() {
        setupInitFlow()
        every { transportationModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(defaultPropertyCode, listOf(PropertyTransportation(attribute = EV_CHARGING_CODE)))
                )
        )
        setupViewModel()

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.EV_CHARGING_STATION.textResId
                            && it.featureImageRes == Amenity.EV_CHARGING_STATION.iconResId
                }.isNotNull()
    }

    @Test
    fun `verify ev charging is not shown for property with no chargers`() {
        setupInitFlow()
        setupViewModel()

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.EV_CHARGING_STATION.textResId
                            && it.featureImageRes == Amenity.EV_CHARGING_STATION.iconResId
                }.isNull()

    }

    @Test
    fun `verify property facets with key amenities count`() {
        val facets = listOf(Amenity.POOL, Amenity.KITCHEN, Amenity.PETS)
        setupInitFlow()

        every { facetsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySearchFacetsModel(defaultPropertyCode, facets.map { PropertySearchFacet(it.code) })
                )
        )
        setupViewModel()

        facets.size isEqualTo currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .filter { tileItem ->
                    tileItem.isCompact && facets.map { it.textResId }.contains(tileItem.titleRes)
                            && facets.map { it.iconResId }.contains(tileItem.featureImageRes)
                }.size
    }

    @Test
    fun `verify property facets with key amenities max count`() {
        val facets = listOf(Amenity.POOL, Amenity.KITCHEN, Amenity.PETS, Amenity.FAMILY_FRIENDLY, Amenity.FREE_BREAKFAST, Amenity.AIRPORT_SHUTTLE)
        setupInitFlow()

        every { facetsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySearchFacetsModel(defaultPropertyCode, facets.map { PropertySearchFacet(it.code) })
                )
        )
        setupViewModel()

        5 isEqualTo currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .filter { tileItem ->
                    tileItem.isCompact && facets.map { it.textResId }.contains(tileItem.titleRes)
                            && facets.map { it.iconResId }.contains(tileItem.featureImageRes)
                }.size
    }

    @Test
    fun `verify property facets with key amenities max count with ev charging and mobile key`() {
        val facets = listOf(Amenity.POOL, Amenity.KITCHEN, Amenity.PETS, Amenity.FAMILY_FRIENDLY, Amenity.FREE_BREAKFAST, Amenity.AIRPORT_SHUTTLE)
        setupInitFlow()

        every { facetsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySearchFacetsModel(defaultPropertyCode, facets.map { PropertySearchFacet(it.code) })
                )
        )
        every { transportationModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(defaultPropertyCode, listOf(PropertyTransportation(attribute = EV_CHARGING_CODE)))
                )
        )
        every { contactlessModel.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyContactlessModel(defaultPropertyCode, mobileKeyEnabled = true)
                )
        )

        setupViewModel()

        3 isEqualTo currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .filter { tileItem ->
                    tileItem.isCompact && facets.map { it.textResId }.contains(tileItem.titleRes)
                            && facets.map { it.iconResId }.contains(tileItem.featureImageRes)
                }.size

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.MOBILE_KEY.textResId
                            && it.featureImageRes == Amenity.MOBILE_KEY.iconResId
                }.isNotNull()

        currentState.detailsListItems.filterIsInstance(HotelDetailsFeatureTileItem::class.java)
                .firstOrNull {
                    it.isCompact && it.titleRes == Amenity.EV_CHARGING_STATION.textResId
                            && it.featureImageRes == Amenity.EV_CHARGING_STATION.iconResId
                }.isNotNull()
    }

    @Test
    fun `share icon is pressed verify correct event is called with correct string url`() {
        mockkStatic(Uri::class)
        val url = "https://www.marriott.com/hotels/travel/$defaultPropertyCode"
        every { Uri.parse(url).toString() } returns url

        setupInitFlow()
        setupViewModel()
        viewModel.onShareClicked()

        verifyEvents(
                HotelDetailsEvents.NavigateToShare(url, anyString(), anyString())
        )
    }
     */

    private fun setupInitFlow(
            propertyCode: String = defaultPropertyCode,
            propertyName: String = "The St. Regis New York",
            userInfoModel: UserInfoModel = FakeModels.userInfoModel(),
            propertyInfoModel: PropertyInfoModel = FakeModels.propertyInfoModel().copy(
                    propertyCode = propertyCode,
                    propertyName = propertyName
            ).addDefaultModelData(),
            phoneNumber: String = "1234567890",
            customerId: String = "",
            configModel: ConfigModel = FakeModels.configModel()
    ) {
        mockkStatic(MainApplication::class)
        every { MainApplication.getInstance() } returns mainApplication
        mockkStatic(PhoneNumberUtils::class)
        every { contentResolver.getString(any()) } returns "TestString"
        every { contentResolver.getString(any(), any()) } returns "TestString"
        every { brandInfo.shouldShowRitzContent(propertyInfoModel.brandCode) } returns false
        every { brandInfo.isLuxuryBrand(propertyInfoModel.brandCode) } returns false
        every {
            brandInfo.getBrandLogo(propertyInfoModel.brandCode, propertyInfoModel.propertyCode, propertyInfoModel.hasUniqueLogo)
        } returns 0
        every { bookingRepository.booking() } returns flowOf(
                BookingModel()
        )
        every {
            userRepository.userInfo.observe(
                    cachePolicyNoExpire,
                    cachePolicySixHours
            )
        } returns flowOf(
                LoadingState.Success(
                        userInfoModel
                )
        )
        every { configRepository.config() } returns flowOf(configModel)
        every { authManager.customerIdOrEmpty } returns customerId
        every { authManager.customerIdFlow } returns flowOf(customerId)

        every { propertyModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        propertyInfoModel
                )
        )
        every { photoModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyMediaModel(propertyCode)
                )
        )
        every { messageModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyMessagesModel(propertyCode, emptyList())
                )
        )
        every { transportationModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode, emptyList())
                )
        )

        every { PhoneNumberUtils.formatNumber(phoneNumber, any()) } returns phoneNumber
        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyModelState
        every { propertyRepository.getMedia(propertyCode) } returns photoModelState
        every { propertyRepository.getMessages(propertyCode) } returns messageModelState
        every { propertyRepository.getTransportation(propertyCode) } returns transportationModelState

        coEvery { recentViewedRepository.updatePropertyLatestViewTime(propertyCode) } just Runs

    }

    @Test
    fun `given MBOP feature is off, when offer tile is clicked, then navigate to offer details`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { analytics.pageName() } returns "hotel_details"
        every { bookingRepository.booking() } returns flowOf(BookingModel())

        setupViewModel()
        viewModel.onOfferTileClicked("OFF-123", null)

        verifyEvent(
                HotelDetailsEvents.NavigateToOfferDetails(
                        offerId = "OFF-123",
                        pageName = "hotel_details",
                        isFromHotelDetails = true,
                        fallbackRes = 0
                )
        )
    }

    @Test
    fun `given no dates selected, when offer tile is clicked, then navigate to offer details`() {
        val offer = FakeModels.offerModel(id = "OFF-123")
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN) } returns false
        every { analytics.pageName() } returns "hotel_details"
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        every { offerRepository.getOfferById("OFF-123") } returns mockModelStateSuccess(offer)

        setupViewModel()
        viewModel.onOfferTileClicked("OFF-123", null)

        verifyEvent(
                HotelDetailsEvents.NavigateToOfferDetails(
                        offerId = "OFF-123",
                        pageName = "hotel_details",
                        isFromHotelDetails = true,
                        fallbackRes = 0
                )
        )
    }

    @Test
    fun `given valid dates selected, when offer tile is clicked, then navigate to room list`() {
        val offer = FakeModels.offerModel(
                id = "OFF-123",
                stayEndDate = 0,
                stayStartDate = 100,
                minimumStay = 0
        )
        val bookingModelFlow = MutableStateFlow(
                BookingModel(
                        search = SearchModel(
                                area = AreaModel(property = FakeModels.selectedPropertyModel()),
                                startDate = 25,
                                endDate = 50
                        )
                )
        )
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN) } returns false
        every { analytics.pageName() } returns "hotel_details"
        every { bookingRepository.booking() } returns bookingModelFlow
        every { offerRepository.getOfferById("OFF-123") } returns mockModelStateSuccess(offer)
        coEvery { bookingRepository.updateStaging(shouldSave = true, update = any()) } coAnswers {
            val update = arg<SearchModel.() -> SearchModel>(1)
            val updated = bookingModelFlow.value.search.update()
            bookingModelFlow.value = bookingModelFlow.value.copy(search = updated, staging = updated)
        }

        setupViewModel()
        viewModel.onOfferTileClicked("OFF-123", null)

        verifyEvent(HotelDetailsEvents.NavigateToRoomList)
    }

    @Test
    fun `given invalid dates selected, when offer tile is clicked, then navigate to offer calendar with nudge`() {
        val offer = FakeModels.offerModel(
                id = "OFF-123",
                stayEndDate = 100,
                stayStartDate = 200,
                minimumStay = 7
        )
        val bookingModelFlow = MutableStateFlow(
                BookingModel(
                        search = SearchModel(
                                area = AreaModel(property = FakeModels.selectedPropertyModel()),
                                startDate = 25,
                                endDate = 50
                        )
                )
        )
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN) } returns false
        every { analytics.pageName() } returns "hotel_details"
        every { bookingRepository.booking() } returns bookingModelFlow
        every { offerRepository.getOfferById("OFF-123") } returns mockModelStateSuccess(offer)
        coEvery { bookingRepository.updateStaging(shouldSave = true, update = any()) } coAnswers {
            val update = arg<SearchModel.() -> SearchModel>(1)
            val updated = bookingModelFlow.value.search.update()
            bookingModelFlow.value = bookingModelFlow.value.copy(search = updated, staging = updated)
        }

        setupViewModel()
        viewModel.onOfferTileClicked("OFF-123", null)

        verifyEvent(
                HotelDetailsEvents.NavigateToOfferCalendar(
                        showOfferNudge = true,
                        isMGPYourSearchEnabled = false
                )
        )
    }

}
