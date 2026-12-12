package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Calendar
import java.util.Date

class LazyPastTripItemTest : MarriottStateGenericItemTest<PastTripState, LazyPastTripItem>() {

    //update for each test as neeeded
    private var startDateD: Date = Date()
    private var startDateS: String = ""
    private var endDateD: Date = Date()
    private var endDateS: String = ""
    private var pointsEarned: Int = 1000
    private var propertyCode: String = "CODE"
    private var isWishListFFEnabled: Boolean = false

    //formatted based on above
    private var formattedStayDate: String = "formattedStayDate"
    private var formattedPoints: String = "1,000 Points Earned"

    //mocks
    private val dependencies: TripDependencyProvider = mockk()
    private val actions: PastTripItemActionCallBack = mockk(relaxed = true)
    private val wishlistInfoActions: WishListInfoActions = mockk()
    private val dateResolver: MRTDateResolver = mockk()
    private val contentResolver: MRTContentResolver = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk()
    override fun genericItemProvider(): LazyPastTripItem {
        setupMocks()

        return LazyPastTripItem(
                startDate = startDateD,
                endDate = endDateD,
                pointsEarned = pointsEarned,
                propertyCode = propertyCode,
                dependencies = dependencies,
                actions = actions,
                isWishListFFEnabled = isWishListFFEnabled,
                wishlistInfoActions = wishlistInfoActions
        )
    }

    private fun setupMocks() {
        every {
            dateResolver.dateToString(startDateD)
        } returns startDateS

        every {
            dateResolver.dateToString(endDateD)
        } returns endDateS

        every {
            dateResolver.stayDateFormatter(startDateS, endDateS)
        } returns formattedStayDate

        every {
            contentResolver.getString(R.string.decimal_format_for_big_numbers)
        } returns "#,###,###"

        every {
            contentResolver.getString(
                    R.string.FORMATTED_POINTS_EARNED,
                    "1,000"
            )
        } returns formattedPoints

        every {
            dependencies.propertyRepository
        } returns propertyRepository

        every {
            dependencies.contentResolver
        } returns contentResolver

        every {
            dependencies.dateResolver
        } returns dateResolver

        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyInfoState
    }

    @Test
    fun `Check initial state and layout id, header not present`() {
        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(defaultData<PropertyInfoModel>()))

        setupGenericItem()

        genericItem.buildInitialState() isEqualTo PastTripState(
                header = null,
                tripDate = formattedStayDate,
                pointsText = formattedPoints,
                propertyCode = propertyCode
        )

        genericItem.getLayoutId() isEqualTo R.layout.trips_item_lazy_past_trip_10
        genericItem.getHeaderLayoutId() isEqualTo null
    }

    @Test
    fun `Check initial state and layout id, header is present`() {
        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(defaultData<PropertyInfoModel>()))

        val startCal = Calendar.getInstance().apply {
            this.add(Calendar.YEAR, 1)
        }

        val startYear = startCal.getYear()
        startDateD = startCal.time

        setupGenericItem()

        genericItem.buildInitialState() isEqualTo PastTripState(
                header = "$startYear",
                tripDate = formattedStayDate,
                pointsText = formattedPoints,
                propertyCode = propertyCode
        )

        genericItem.getLayoutId() isEqualTo R.layout.trips_item_lazy_past_trip_10
        genericItem.getHeaderLayoutId() isEqualTo R.layout.list_item_past_trips_header_10
    }

    @Test
    fun `OnItemCreated - property failure wishlist FF off`() {
        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Error())

        setupGenericItem()

        //no update to item thus it has default current state
        verifyState(genericItem.buildInitialState())
    }

    @Test
    fun `OnItemCreated - property success wishlist FF off`() {
        val propertyImageURL = "defaultPropImageUrl"
        val brandCode = "ABD"
        val propertyName = "Property Name"
        val propertyCode = propertyCode
        val propertyHasUniqueLogo = false

        val propertyItem = defaultData<PropertyInfoModel>().copy(
                fallbackPrimaryImageUrl = propertyImageURL,
                brandCode = brandCode,
                propertyName = propertyName,
                propertyCode = propertyCode,
                hasUniqueLogo = propertyHasUniqueLogo
        )

        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(propertyItem))

        setupGenericItem()

        val checkState = genericItem.buildInitialState().copy(
                propertyImageURL = propertyImageURL,
                brandCode = brandCode,
                propertyName = propertyName,
                propertyCode = propertyCode,
                propertyHasUniqueLogo = propertyHasUniqueLogo,
                showHotelBill = false,
        )
        verifyState(checkState)
    }

    @Test
    fun `OnItemCreated - WishList Added`() {
        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(defaultData<PropertyInfoModel>()))

        isWishListFFEnabled = true
        //wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
        val capturedCallback = slot<suspend (isInWishList: Boolean) -> Unit>()
        coEvery {
            wishlistInfoActions.collectWishListStatus(coroutineScope = any(), propertyId = any(), capture(capturedCallback))
        } just runs

        setupGenericItem()

        runTest {
            capturedCallback.captured.invoke(true)
            genericItem.wishlistPropertyLiveData.value isEqualTo R.drawable.ic_heart_filled_10
            genericItem.wishlistContentDescriptionResID.value isEqualTo R.string.REMOVE_FROM_WISHLIST_TITLE
        }
    }

    @Test
    fun `OnItemCreated - WishList Not Added`() {
        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(defaultData<PropertyInfoModel>()))

        isWishListFFEnabled = true
        //wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
        val capturedCallback = slot<suspend (isInWishList: Boolean) -> Unit>()
        coEvery {
            wishlistInfoActions.collectWishListStatus(coroutineScope = any(), propertyId = any(), capture(capturedCallback))
        } just runs

        setupGenericItem()

        runTest {
            capturedCallback.captured.invoke(false)
            genericItem.wishlistPropertyLiveData.value isEqualTo R.drawable.ic_heart_outlined_10
            genericItem.wishlistContentDescriptionResID.value isEqualTo R.string.SAVE_TO_WISHLIST_TITLE
        }
    }

    @Test
    fun `onClickHotelBill - bad phone number`() {
        val propertyImageURL = "defaultPropImageUrl"
        val brandCode = "ABD"
        val propertyName = "Property Name"
        val propertyCode = propertyCode
        val propertyHasUniqueLogo = false

        val propertyItem = defaultData<PropertyInfoModel>().copy(
                fallbackPrimaryImageUrl = propertyImageURL,
                brandCode = brandCode,
                propertyName = propertyName,
                propertyCode = propertyCode,
                hasUniqueLogo = propertyHasUniqueLogo
        )

        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(propertyItem))

        setupGenericItem()

        genericItem.onClickHotelBill()

        verify {
            actions.onHotelBillClicked(
                    propertyName = propertyName,
                    brandCode = brandCode,
                    startDate = startDateS,
                    endDate = endDateS,
                    propertyCode = propertyCode,
                    phoneNumber = ""
            )
        }
    }

    @Test
    fun `onClickHotelBill - good phone number`() {
        val propertyImageURL = "defaultPropImageUrl"
        val brandCode = "ABD"
        val propertyName = "Property Name"
        val propertyCode = propertyCode
        val propertyHasUniqueLogo = false
        val phones = listOf("7036080489")
        val countryCode = "1"

        val propertyItem = defaultData<PropertyInfoModel>().copy(
                fallbackPrimaryImageUrl = propertyImageURL,
                brandCode = brandCode,
                propertyName = propertyName,
                propertyCode = propertyCode,
                hasUniqueLogo = propertyHasUniqueLogo,
                countryCode = countryCode,
                phones = phones
        )

        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(LoadingState.Success(propertyItem))

        setupGenericItem()

        genericItem.onClickHotelBill()

        verify {
            actions.onHotelBillClicked(
                    propertyName = propertyName,
                    brandCode = brandCode,
                    startDate = startDateS,
                    endDate = endDateS,
                    propertyCode = propertyCode,
                    phoneNumber = ""
            )
        }
    }
}
