package com.marriott.mrt.v10.features.booking.sub_features.eligibleAwards

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsEvents
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsState
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class EligibleAwardsViewModelTest :
    MarriottBaseViewModelTest<EligibleAwardsState, EligibleAwardsEvents, EligibleAwardsViewModel>() {

    private val bookingRepository: BookingRepository = mockk()
    private val cartsRepository: CartsRepository = mockk()
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk()
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val defaultCartId = "cartId"
    private val certificateNumber = 921084912

    private val fnaAppliedSuccessMsg = "1 Free Night Award(s) has been applied."
    private val fnaRemovedSuccessMsg = "1 Free Night Award(s) has been removed."

    override fun viewModelProvider(): EligibleAwardsViewModel = EligibleAwardsViewModel(
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            bookingRepository = bookingRepository,
            cartsRepository = cartsRepository,
            productsRepository = productsRepository
    )

    @Before
    fun setUp() {
        every { contentResolver.getString(any()) } returns "Test"
        every { contentResolver.getString(any(), any()) } returns "Test"
        every {
            contentResolver.getString(R.string.REWARDS_FREE_NIGHT_AWARDS_APPLIED, any())
        } returns fnaAppliedSuccessMsg
        every {
            contentResolver.getString(R.string.REWARDS_FREE_NIGHT_AWARDS_REMOVED, any())
        } returns fnaRemovedSuccessMsg

        every { dateResolver.dateToString(any()) } returns "2023-05-27"
        every { dateResolver.dateToString(any(), any()) } returns "2023-05-27"

        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { bookingRepository.updateReservation(any()) } returns Unit
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo EligibleAwardsState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        initialiseCartId()
        viewModel.onAllAwardsClicked()
        coEvery {
            cartsRepository.applyCertificatesToCart(
                    any(), any(), any()
            )
        } returns LoadingState.Success(
                FakeModels.cartModel(id = defaultCartId)
        )
        viewModel.onDoneClicked()

        verifyEvents(
                EligibleAwardsEvents.NavigateToAllAwards,
                EligibleAwardsEvents.NavigateBack,
        )
    }

    @Test
    fun `GIVEN there are 3 eligible FNAs to choose from, WHEN screen initializes, THEN display 3 items on UI`() {
        setupViewModel()
        viewModel.initializeAwardList(
                listOf(
                        FakeModels.freeNightAwardModel(certificateNumber = certificateNumber),
                        FakeModels.freeNightAwardModel(certificateNumber = certificateNumber),
                        FakeModels.freeNightAwardModel(certificateNumber = certificateNumber)
                ),
                defaultCartId
        )

        currentState.awardItems.size isEqualTo 3
    }

    /**
    @Test
    fun `GIVEN user has NO FNAs applied, WHEN user selects them and hits save, THEN apply the selected awards`() {
    val awards = listOf(
    defaultData<FreeNightAwardModel>().copy(certificateNumber = 111),
    defaultData<FreeNightAwardModel>().copy(certificateNumber = 222),
    )
    setUpCartEligibleFNAMocks(awards)
    setupViewModel()
    viewModel.initializeAwardList(awards, defaultCartId)
    currentState.awardItems.filterIsInstance<EligibleAwardTileItem>().forEach {
    it.isAppliedLD.value isEqualTo false
    it.onAppliedStateChange()
    it.isAppliedLD.value isEqualTo true
    }

    viewModel.onDoneClicked()
    coVerify { cartsRepository.applyCertificatesToCart(defaultCartId, awards) }
    verifyEvents(
    EligibleAwardsEvents.DisplayMessage(fnaAppliedSuccessMsg),
    EligibleAwardsEvents.NavigateBack
    )
    }

    @Test
    fun `GIVEN user has 2 FNAs applied, WHEN user unselects them and hits save, THEN remove the awards`() {
    val awards = listOf(
    defaultData<FreeNightAwardModel>().copy(certificateNumber = 111),
    defaultData<FreeNightAwardModel>().copy(certificateNumber = 222),
    )
    every { bookingRepository.booking() } returns flowOf(
    BookingModel(
    reservation = defaultData<ReservationModel>().copy(
    appliedCertificates = awards
    )
    )
    )
    setUpCartEligibleFNAMocks(awards)
    setupViewModel()
    viewModel.initializeAwardList(awards, defaultCartId)
    currentState.awardItems.filterIsInstance<EligibleAwardTileItem>().first().let {
    it.isAppliedLD.value isEqualTo true
    it.onAppliedStateChange()
    it.isAppliedLD.value isEqualTo false
    }

    viewModel.onDoneClicked()
    coVerify { cartsRepository.applyCertificatesToCart(defaultCartId, emptyList()) }
    verifyEvents(
    EligibleAwardsEvents.DisplayMessage(any()),
    EligibleAwardsEvents.NavigateBack
    )
    }
     */

    @Test
    fun `GIVEN user has some eligible FNAs, WHEN a failure to apply them to cart occurs, THEN display an error message`() {
        setUpCartEligibleFNAMocks()
        setupViewModel()
        initialiseCartId()
        currentState.awardItems.isNotEmpty()
        coEvery {
            cartsRepository.applyCertificatesToCart(any(), any(), any())
        } returns LoadingState.Error(defaultData<CartModel>())
        viewModel.onDoneClicked()
        verifyEvents(
                EligibleAwardsEvents.DisplayErrorMessage(
                        errorMsgId = R.string.RESERVATION_REVIEW_USE_FREE_NIGHT_AWARDS_ERROR,
                        navigateBack = true
                )
        )
    }

    private fun initialiseCartId() {
        viewModel.initializeAwardList(listOf(FakeModels.freeNightAwardModel()), defaultCartId)
    }

    private fun setUpCartEligibleFNAMocks(
            eligibleFNAs: List<FreeNightAwardModel> = listOf(defaultData<FreeNightAwardModel>())
    ) {
        val cart = defaultData<CartModel>().copy(
                id = defaultCartId,
                grandTotalPointsRate = defaultData<RatePointsPrice>().copy(points = 12000),
                eligibleFNAs = eligibleFNAs
        )
        coEvery {
            cartsRepository.applyCertificatesToCart(any(), any(), any())
        } returns LoadingState.Success(cart)
    }

}
