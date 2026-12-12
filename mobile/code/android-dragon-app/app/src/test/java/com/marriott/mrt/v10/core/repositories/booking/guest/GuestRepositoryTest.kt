package com.marriott.mrt.v10.core.repositories.booking.guest

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.guest.DTTGuestListBuilder
import com.marriott.mrt.v10.core.repositories.guest.GuestListBuilder
import com.marriott.mrt.v10.core.repositories.guest.GuestRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for Guest Repository
 */
class GuestRepositoryTest : MarriottBaseTest() {

    private val guestListBuilder: GuestListBuilder = mockk(relaxed = true)
    private val dttGuestListBuilder: DTTGuestListBuilder = mockk()
    private val dttBookingUtils: DTTBookingUtils = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk(relaxed = true)

    private fun setupRepository() = GuestRepository(
            guestListBuilder = guestListBuilder,
            dttGuestListBuilder = dttGuestListBuilder,
            cartsRepository = cartsRepository,
            dttBookingUtils = dttBookingUtils
    )

    @Before
    fun setupTest() {
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true
    }

    @Test
    fun `GIVEN inputs are valid WHEN createGuestInfo() is called THEN a valid guest id should be returned`() {
        val cashCartId = "cashCart"
        val lineItemGroupId = "1"
        val lineItemIds = listOf("1")
        val tempGuestInfo = defaultData<TemporaryGuestInfo>()
        val rewardsNumber = "123456789"
        val validGuestId = "Valid Guest Id"

        coEvery {
            dttGuestListBuilder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )
        } returns Either.Success(validGuestId)

        coEvery {
            cartsRepository.getExistingCart()
        } returns defaultData<CartModel>().copy(
                id = cashCartId, lineItemGroupId = lineItemGroupId, lineItemIds = lineItemIds
        )

        val bookingModel = defaultData<BookingModel>()

        runTest {
            val repository = setupRepository()
            val loadingState = repository.createGuestInfo(
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber,
                    bookingModel = bookingModel
            )

            coVerify(exactly = 1) {
                dttGuestListBuilder.createCommerceGuestInfo(
                        cartId = cashCartId,
                        cartLineItemGroupId = lineItemGroupId,
                        cartLineItemId = lineItemIds.first(),
                        guestInfo = tempGuestInfo,
                        rewardsNumber = rewardsNumber
                )
            }

            loadingState.verifySuccess {
                it isEqualTo validGuestId
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN createGuestInfo() is called THEN an api error should be returned`() {
        val cashCartId = "cashCart"
        val lineItemGroupId = "1"
        val lineItemIds = listOf("1")
        val tempGuestInfo = defaultData<TemporaryGuestInfo>()
        val rewardsNumber = "123456789"
        val apiErrorMessage = "API Error"

        coEvery {
            dttGuestListBuilder.createCommerceGuestInfo(
                    cartId = cashCartId,
                    cartLineItemGroupId = lineItemGroupId,
                    cartLineItemId = lineItemIds.first(),
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber
            )
        } returns Either.Failure(ApiError(message = apiErrorMessage))

        coEvery {
            cartsRepository.getExistingCart()
        } returns defaultData<CartModel>().copy(
                id = cashCartId, lineItemGroupId = lineItemGroupId, lineItemIds = lineItemIds
        )

        val bookingModel = defaultData<BookingModel>()

        runTest {
            val repository = setupRepository()
            val loadingState = repository.createGuestInfo(
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber,
                    bookingModel = bookingModel
            )

            coVerify(exactly = 1) {
                dttGuestListBuilder.createCommerceGuestInfo(
                        cartId = cashCartId,
                        cartLineItemGroupId = lineItemGroupId,
                        cartLineItemId = lineItemIds.first(),
                        guestInfo = tempGuestInfo,
                        rewardsNumber = rewardsNumber
                )
            }

            assert(loadingState is LoadingState.Error)
            loadingState.getApiError()?.message isEqualTo apiErrorMessage
        }
    }

    @Test
    fun `GIVEN no cart data is returned WHEN createGuestInfo() is called THEN an error should be returned`() {
        val tempGuestInfo = defaultData<TemporaryGuestInfo>()
        val rewardsNumber = "123456789"
        val errorMessage = "No Existing Cart"

        coEvery {
            cartsRepository.getExistingCart()
        } returns null

        val bookingModel = defaultData<BookingModel>()

        runTest {
            val repository = setupRepository()
            val loadingState = repository.createGuestInfo(
                    guestInfo = tempGuestInfo,
                    rewardsNumber = rewardsNumber,
                    bookingModel = bookingModel
            )

            coVerify(exactly = 0) {
                dttGuestListBuilder.createCommerceGuestInfo(any(), any(), any(), any(), any())
            }

            assert(loadingState is LoadingState.Error)
            assert(loadingState.getApiError()?.message == errorMessage)
        }
    }

    @Test
    fun `GIVEN the inputs are valid WHEN toCommerceGuestInput() is called THEN a proper commerce guest input model should be returned`() {
        val tempGuestInfo = defaultData<TemporaryGuestInfo>()

        runTest {
            val input = tempGuestInfo.toCommerceGuestInput(
                    cartId = "cashCart",
                    cartLineItemGroupId = "1",
                    cartLineItemId = "1",
                    rewardsNumber = "123456789"
            )

            assert(input[0].cartId == "cashCart")
            assert(input[0].cartLineItemGroupId.getOrNull() == "1")
            assert(input[0].cartLineItemId == "1")
            assert(
                    input[0].addresses.getOrNull()
                            ?.first()?.line1?.getOrNull() == tempGuestInfo.addressLine1
            )
            assert(
                    input[0].emails.getOrNull()
                            ?.first { it.isPrimary.getOrNull() == true }?.address == tempGuestInfo.emailAddress
            )
            assert(input[0].name.givenName == tempGuestInfo.firstName)
            assert(input[0].name.surname == tempGuestInfo.lastName)
            assert(
                    input[0].phones.getOrNull()
                            ?.first()?.number?.getOrNull() == tempGuestInfo.phoneNumber
            )
        }
    }
}
