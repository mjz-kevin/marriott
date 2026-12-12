package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.content.Context
import android.view.View
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.core.persistence.models.folio.TripsBasicInformation
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileAction
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.PastTripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.PastTripTabDependencyProvider
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PastTripsTabItemTest : MarriottStateGenericItemTest<TripsTabState, PastTripsTabItem>() {

    private val dependencies: PastTripTabDependencyProvider = mockk(relaxed = true)
    private val wishlistDependency: WishListInfoActions = mockk(relaxed = true)

    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val accountActivityModelState: MRTCustomerModelState<UserAccountActivityModel> =
            mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val view = View(context)
    private val launchBottomSheet: WishListActionResult.LaunchBottomSheet = mockk(relaxed = true)
    private val complete: WishListActionResult.Complete = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)

    override fun genericItemProvider(): PastTripsTabItem {
        return PastTripsTabItem(
                dependencies = dependencies,
                tripsContentProvider = tripsContentProvider,
                wishlistDependency = wishlistDependency
        )
    }

    private val _startDate = 100L
    private val pointsEarned = 10
    private val propertyId = "propertyId"
    private val propertyCode = "propertyCode"
    private val propertyName = "propertyName"
    private val brandCode = "brandCode"
    private val startDate = "startDate"
    private val endDate = "endDate"
    private val phoneNumber = "phoneNumber"
    private val rewardsNumber = "rewardsNumber"

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        registerDefaultValues()
        setupMocks()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given userAccountActivity is success when calling onItemCreated then verify event and state`() =
            runTest {
                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo TripsTabEvents.OnUpdateComplete

                (currentState.tripsList[0] as InfoMessageTileItem).titleRes isEqualTo R.string.TRIPS_MISSING_A_PAST_STAY
                (currentState.tripsList[0] as InfoMessageTileItem).actions isInstanceOf InfoMessageTileAction::class.java
            }

    @Test
    fun `given userAccountActivity is error when calling onItemCreated then verify event`() =
            runTest {
                //given
                every {
                    dependencies.userRepository.accountActivity
                } returns mockCustomerModelStateError()

                every {
                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                } returns "API_ERROR_API_IS_DOWN_MESSAGE"

                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo TripsTabEvents.OnErrorEncountered(
                        "API_ERROR_API_IS_DOWN_MESSAGE"
                )
            }

    @Test
    fun `given userAccountActivity is success and there are no past trips when calling onItemCreated then verify event and state `() =
            runTest {
                //given
                every {
                    dependencies.userRepository.accountActivity
                } returns mockCustomerModelStateSuccess(
                        defaultData<UserAccountActivityModel>().copy(
                                details = emptyList()
                        )
                )

                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo TripsTabEvents.OnUpdateComplete

                val emptyTripsItem = (currentState.tripsList[1] as EmptyTripsItem)

                (currentState.tripsList[0] as InfoMessageTileItem).titleRes isEqualTo R.string.TRIPS_MISSING_A_PAST_STAY
                (currentState.tripsList[0] as InfoMessageTileItem).actions isInstanceOf InfoMessageTileAction::class.java

                emptyTripsItem.tripsTabPosition isEqualTo TripsViewModel.PAST_TAB_POSITION
                emptyTripsItem.mainTextResourceId isEqualTo R.string.NO_PAST_TRIPS_LABEL
                emptyTripsItem.guidelineMargin isEqualTo 4.px()
            }

    @Test
    fun `when setting up generic item and calling buildInitialState then verify the state object returned`() {
        //when
        setupGenericItem()

        //then
        genericItem.buildInitialState() isEqualTo TripsTabState(
                tripsList = List(2) {
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.trips_item_trips_landing_skeleton_view_10
                    )
                }
        )
    }

    @Test
    fun `given there is a UserAccountActivityModel when calling refresh then verify forceUpdate`() {
        //given
        every {
            dependencies.userRepository.accountActivity
        } returns accountActivityModelState

        //when
        setupGenericItem()

        genericItem.refresh()

        //then
        verify(exactly = 1) {
            accountActivityModelState.forceUpdate()
        }
    }

    @Test
    fun `given generic item builds when calling onPastTripImageClicked then verify event`() =
            runTest {
                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onPastTripImageClicked(propertyCode)

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo PastTripsTabEvents.PropertyClicked(propertyCode)
            }

    @Test
    fun `given generic item builds when calling onClickInfo then verify event`() = runTest {
        //when
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onClickInfo()

        //then
        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo PastTripsTabEvents.OnClickMissingPastStayInfo
    }

    @Test
    fun `given there is a FolioModel when calling onHotelBillClicked then verify event`() =
            runTest {
                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onHotelBillClicked(
                        propertyName = propertyName,
                        brandCode = brandCode,
                        startDate = startDate,
                        endDate = endDate,
                        propertyCode = propertyCode,
                        phoneNumber = phoneNumber
                )

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo PastTripsTabEvents.HotelBillClicked(
                        startDate = startDate,
                        endDate = endDate,
                        propertyCode = propertyCode
                )
            }

    @Test
    fun `given there is not a FolioModel when calling onHotelBillClicked then verify event`() =
            runTest {
                //given
                coEvery {
                    dependencies.folioRepository.getFolio(
                            rewardsNumber,
                            startDate,
                            endDate,
                            propertyCode
                    )
                } returns LoadingState.Error()

                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onHotelBillClicked(
                        propertyName = propertyName,
                        brandCode = brandCode,
                        startDate = startDate,
                        endDate = endDate,
                        propertyCode = propertyCode,
                        phoneNumber = phoneNumber
                )

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo PastTripsTabEvents.HotelBillUnavailable(
                        propertyName = propertyName,
                        phoneNumber = phoneNumber,
                        brandCode = brandCode,
                        endDate = endDate
                )
            }

    @Test
    fun `given addPropertyToWishlist returns LaunchBottomSheet when calling onHeartIconClicked then verify event`() =
            runTest {
                //given
                coEvery {
                    wishlistDependency.addPropertyToWishlist(propertyCode)
                } returns launchBottomSheet

                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onHeartIconClicked(
                        propertyCode = propertyCode
                )

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo PastTripsTabEvents.NavigateToCreateWishList(propertyCode)
            }

    @Test
    fun `given addPropertyToWishlist returns Complete when calling onHeartIconClicked then verify event`() =
            runTest {
                //given
                coEvery {
                    wishlistDependency.addPropertyToWishlist(propertyCode)
                } returns complete

                //when
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onHeartIconClicked(
                        propertyCode = propertyCode
                )

                //then
                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo PastTripsTabEvents.DisplayConfirmationMessage(
                        complete.message, propertyCode
                )
            }

    private fun registerDefaultValues() {
        registerDefaultValue(
                AccountActivityDetails::class,
                defaultData<AccountActivityDetails>().copy(
                        _startDate = _startDate,
                        _endDate = null,
                        pointsEarned = pointsEarned,
                        propertyId = propertyId,
                        type = AccountActivityDetails.Type("Stay")
                )
        )

        registerDefaultValue(
                UserAccountActivityModel::class,
                defaultData<UserAccountActivityModel>().copy(
                        customerId = "customerId",
                        details = listOf(defaultData<AccountActivityDetails>())
                )
        )

        registerDefaultValue(
                UserRewardsModel::class,
                defaultData<UserRewardsModel>().copy(
                        rewardsNumber = rewardsNumber
                )
        )

        registerDefaultValue(
                TripsBasicInformation::class,
                defaultData<TripsBasicInformation>().copy(
                        id = "id"
                )
        )

        registerDefaultValue(
                FolioModel::class,
                defaultData<FolioModel>().copy(
                        tripsItemBasicInformation = listOf(defaultData<TripsBasicInformation>())
                )
        )
    }

    private fun setupMocks() {
        every {
            dependencies.contentResolver
        } returns contentResolver

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true

        every {
            dependencies.userRepository.accountActivity
        } returns mockCustomerModelStateSuccess(defaultData<UserAccountActivityModel>())

        every {
            dependencies.userRepository.rewards
        } returns mockCustomerModelStateSuccess(defaultData<UserRewardsModel>())

        coEvery {
            dependencies.folioRepository.getFolio(
                    rewardsNumber,
                    startDate,
                    endDate,
                    propertyCode
            )
        } returns LoadingState.Success(listOf(defaultData<FolioModel>()))
    }
}
