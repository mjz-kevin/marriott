package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.core_test.awaitThenVerify
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.PriceData
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateNavEvent
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateCardItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateListBestRateMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateTypeSectionListItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateTypeSectionListSkeletonItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.TaxesAndFeesToggleItem
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any

class RateListViewModelTest :
    MarriottBaseViewModelTestV2<RateListState, RateListEvents, RateListViewModel>() {

    companion object {
        private const val DEFAULT_ANY = "default"
    }

    private val productRepository: ProductsRepository = mockk()
    private val accertifyRepository: AccertifyRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk()
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val roomRateUtils: RoomRateUtils = mockk(relaxed = true)
    private val analytics: RateListAnalytics = mockk(relaxed = true)
    private val reservationUtils: ReservationUtils = mockk()
    private val dttBookingUtils: DTTBookingUtils = mockk()

    val testPropertyId = "ABCDE"
    private val tracker: RateListTracker = mockk(relaxed = true)

    override fun viewModelProvider(): RateListViewModel = RateListViewModel(
        productsRepository = productRepository,
        configRepository = configRepository,
        accertifyRepository = accertifyRepository,
        authManager = authManager,
        userRepository = userRepository,
        featureFlagRepository = featureFlagRepository,
        bookingRepository = bookingRepository,
        propertyRepository = propertyRepository,
        contentResolver = contentResolver,
        analytics = analytics,
        roomRateUtils = roomRateUtils,
        dttBookingUtils = dttBookingUtils,
        tracker = tracker
    )

    @Before
    fun setUp() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        registerDefaultValue(RateTypeEnum.CASH_ONLY)

        coEvery { accertifyRepository.initializeAccertifySDK() } returns true
        every { authManager.customerIdFlow } returns flowOf("customer_id")
        every { userRepository.rewards.observeUser() } returns
            flowOf(
                LoadingState.Success(
                    defaultData<UserRewardsModel>().copy(
                        altCustomerId = "",
                        rewardsNumber = "1234",
                        availablePoints = 0
                    )
                )
            )

        setupDefaultBookingMocks()
        defaultPropertyRepositoryMocks(testPropertyId)
    }

    @Test
    fun `GIVEN the user is on RateList WHEN we build initial state THEN rateCardListItem should have one skeleton loader item`() {
        setupViewModel()

        viewModel.buildInitialState().rateCardListItems.first() isInstanceOf RateTypeSectionListSkeletonItem::class.java
    }

    @Test
    fun `GIVEN the user is on RateList WHEN the data is loaded THEN we should have three distinct generic items in a certain order to show on the screen`() {
        setupViewModel()
        viewModel.viewState.awaitThenVerify {
            check(it.rateCardListItems.firstOrNull() is TaxesAndFeesToggleItem)
        }

        currentState.rateCardListItems.first() isInstanceOf TaxesAndFeesToggleItem::class.java
        currentState.rateCardListItems[1] isInstanceOf RateTypeSectionListItem::class.java
        currentState.rateCardListItems[2] isInstanceOf RateListBestRateMessageItem::class.java
    }

    @Test
    fun `GIVEN the user doesn't have enough points and the room is not NRP eligible WHEN the user taps a rate THEN the event to show a snack bar should be triggered`() {
        coEvery {
            reservationUtils.generateLinkToBookingInBrowser(
                any<String>(), any<String>(), any<Pair<Long, Long>>(), any<Int>(), any<Int>()
            )
        } returns ""
        coEvery { roomRateUtils.getDeepLinkURL() } returns ""
        coEvery { dttBookingUtils.isNRPEligible(any(), any(), any(), any()) } returns false

        setupViewModel()
        viewModel.viewState.awaitThenVerify {
            check(it.rateCardListItems.firstOrNull() is TaxesAndFeesToggleItem)
        }

        val rateCard =
            (currentState.rateCardListItems[1] as RateTypeSectionListItem).rateCardList.first() as RateCardItem
        coEvery {
            roomRateUtils.getOnRateSelectedNavEvent(
                rateCard.isMemberRate,
                rateCard.isPointsRate,
                rateCard.totalPointsRate,
                emptyList(),
                any()
            )
        } returns RateNavEvent.NAVIGATE_TO_WEB

        viewModel.processIntent(RateListIntent.OnRateSelected(rateCard))

        currentState.rateCardListItems.first() isInstanceOf TaxesAndFeesToggleItem::class.java

        verifyEvent(
            RateListEvents.ShowSnackBarToWebView(
                "",
                R.string.INSUFFICIENT_POINTS_FOR_REDEMPTION_BOOKING_WINDOW_TITLE_TEXT_SPECIFIC
            )
        )
    }

    private fun setupDefaultBookingMocks() {
        val grandTotal = defaultData<RatePrice>().copy(
            originValue = 110.0,
            originCurrency = "USD",
        )
        val avgNightly = defaultData<RatePrice>().copy(
            originValue = 50.0,
            originCurrency = "USD",
        )
        val taxes = defaultData<RatePrice>().copy(
            originValue = 10.0,
            originCurrency = "USD",
        )
        val rateProduct = defaultData<RateProduct>().copy(
            rateName = "Member Flexible Rate",
            cashRate = defaultData<CashRate>().copy(
                avgNightlyRate = avgNightly,
                grandTotalRate = grandTotal
            ),
            taxesFeesRate = defaultData<TaxesFeesRate>().copy(
                totalTaxesFees = taxes,
                dailyMandatoryFees = null
            ),
            isMembersOnly = true
        )
        val bookingModel = defaultData<BookingModel>().copy(
            search = SearchModel(
                area = AreaModel(
                    property = SelectedPropertyModel(
                        propertyCode = testPropertyId,
                        propertyName = "Viridian City Marriott"
                    )
                )
            ),
            roomRate = defaultData<RoomRateModel>().copy(
                selectedRoom = defaultData<RoomTypeLowestRate>().copy(
                    roomProducts = listOf(
                        defaultData<RoomProductModel>().copy(
                            productRates = listOf(rateProduct),
                        )
                    )
                )
            )
        )
        coEvery { bookingRepository.booking() } returns flowOf(bookingModel)

        val priceData = defaultData<PriceData>()
        coEvery { roomRateUtils.getPriceData(rateProduct, any<String>()) } returns priceData
        every { roomRateUtils.getCancellationInfoIfEligible(any<String>(), any<Boolean>()) } returns ""
    }

    private fun defaultPropertyRepositoryMocks(propertyCode: String) {
        every {
            propertyRepository.getMedia(
                propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
            defaultData<PropertyMediaModel>().copy(
                propertyCode = propertyCode,
                mediaMap = mapOf(Pair(any(), any()))
            )
        )

        every {
            propertyRepository.getAttractions(
                propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
            defaultData<PropertyAttractionsModel>().copy(
                propertyCode = propertyCode,
                attractionsList = listOf(
                    defaultData<PropertyAttraction>()
                ),
                total = 1
            )
        )

        every {
            propertyRepository.getDining(
                propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
            defaultData<PropertyDiningModel>().copy(
                propertyCode = propertyCode,
                diningList = listOf(
                    defaultData<PropertyDining>().copy(
                        name = propertyCode,
                        onProperty = true
                    ),
                    defaultData<PropertyDining>().copy(
                        name = propertyCode,
                        onProperty = true
                    ),
                ),
                total = 1
            )
        )
    }
}
