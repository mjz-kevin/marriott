package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.ModifyTripPaymentMethodBuilder
import com.marriott.mrt.v10.core.repositories.booking.ModifyTripsBuilder
import com.marriott.mrt.v10.core.repositories.great_landing.GreatLandingBookingBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OrderRepositoryTest : MarriottBaseTest() {

    private val bookTripsBuilder: BookTripsBuilder = mockk(relaxed = true)
    private val dttBookTripsBuilder: DTTBookTripsBuilder = mockk()
    private val modifyTripsBuilder: ModifyTripsBuilder = mockk(relaxed = true)
    private val dttModifyTripsBuilder: DTTModifyTripsBuilder = mockk()
    private val modifyTripPaymentMethodBuilder: ModifyTripPaymentMethodBuilder = mockk(
            relaxed = true
    )
    private val dttModifyTripPaymentMethodBuilder: DTTModifyTripPaymentMethodBuilder = mockk()
    private val greatLandingBookingBuilder: GreatLandingBookingBuilder = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk()

    private fun setupRepository() = OrderRepository(
            bookTripsBuilder = bookTripsBuilder,
            dttBookTripsBuilder = dttBookTripsBuilder,
            modifyTripsBuilder = modifyTripsBuilder,
            dttModifyTripsBuilder = dttModifyTripsBuilder,
            modifyTripPaymentMethodBuilder = modifyTripPaymentMethodBuilder,
            dttModifyTripPaymentMethodBuilder = dttModifyTripPaymentMethodBuilder,
            greatLandingBookingBuilder = greatLandingBookingBuilder,
            dttBookingUtils = dttBookingUtils
    )

    @Test
    fun `GIVEN isDTTEligible is true WHEN bookTrip() call is successful THEN dttBookTripsBuilder should return a successful ReservationConfirmationModel`() {
        // GIVEN
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true

        val booking = defaultData<BookingModel>().copy(
                roomRate = defaultData<RoomRateModel>().copy(productId = "myProductId")
        )
        val paymentId = "myPaymentId"
        val paymentMethod = listOf(
                defaultData<CommerceOrderPaymentMethodInput>().copy(
                        asPayment = false.toOptional(),
                        id = paymentId
                )
        )
        val iataNumber = "myNumber"
        val cart = defaultData<CartModel>().copy(
                id = "myCartId",
                lineItemGroupId = "myLineItemGroupId",
                lineItemIds = listOf("myLineItemIds")
        )

        coEvery {
            dttBookTripsBuilder.build(
                    booking = booking,
                    paymentMethod = paymentMethod,
                    iataNumber = iataNumber,
                    cart = cart
            )
        } returns Either.Success(
                defaultData<ReservationConfirmationModel>().copy(
                        _roomReservationMetadata = listOf(
                                defaultData<RoomReservationMetadata>().copy(
                                        confirmationNumber = "myConfirmationNum"
                                )
                        )
                )
        )

        // needed in order to prevent greatLandingBookingBuilder from returning a failure
        coEvery { greatLandingBookingBuilder.build(any(), any()) } returns Either.Success(Unit)

        val repository = setupRepository()

        runTest {
            // WHEN
            val result: LoadingState<ReservationConfirmationModel> =
                    repository.bookTrip(
                            booking = booking,
                            userPaymentMethodModel = null,
                            isAdvancePayment = false,
                            paymentMethodId = paymentId,
                            iataNumber = iataNumber,
                            cart = cart,
                            gmtOffset = ""
                    )

            //THEN
            // verify isDTTEligible is called - needed to prevent failure
            coVerify { dttBookingUtils.isDTTEnabled(any()) }
            // verify dttBookTripsBuilder.build is passed with expected values
            coVerify {
                dttBookTripsBuilder.build(
                        booking = booking,
                        paymentMethod = paymentMethod,
                        iataNumber = iataNumber,
                        cart = cart
                )
            }

            // verify result of dttBookTripsBuilder is successful ReservationConfirmationModel
            result.verifySuccess { it?.roomReservationMetadata?.first()?.confirmationNumber isEqualTo "myConfirmationNum" }
        }
    }

    @Test
    fun `GIVEN isDTTEligible is true AND an error occurs on the builder WHEN bookTrip call is made THEN failure dttBookTripsBuilder APIError is returned`() {
        // GIVEN
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true

        val booking = defaultData<BookingModel>().copy(
                roomRate = defaultData<RoomRateModel>().copy(
                        productId = "myProductId"
                )
        )
        val paymentId = "myPaymentId"
        val paymentMethod = listOf(
                defaultData<CommerceOrderPaymentMethodInput>().copy(
                        asPayment = false.toOptional(),
                        id = paymentId
                )
        )
        val iataNumber = "myNumber"
        val cart = defaultData<CartModel>().copy(
                id = "myCartId",
                lineItemGroupId = "myLineItemGroupId",
                lineItemIds = listOf("myLineItemIds")
        )

        val apiError = defaultData<ApiError>().copy(message = "myApiError")

        coEvery {
            dttBookTripsBuilder.build(
                    booking = booking,
                    paymentMethod = paymentMethod,
                    iataNumber = iataNumber,
                    cart = cart
            )
        } returns Either.Failure(apiError)

        // needed in order to prevent greatLandingBookingBuilder from returning a failure
        coEvery { greatLandingBookingBuilder.build(any(), any()) } returns Either.Success(Unit)

        val repository = setupRepository()

        runTest {
            // WHEN
            val result: LoadingState<ReservationConfirmationModel> =
                    repository.bookTrip(
                            booking = booking,
                            userPaymentMethodModel = null,
                            isAdvancePayment = false,
                            paymentMethodId = paymentId,
                            iataNumber = iataNumber,
                            cart = cart,
                            gmtOffset = ""
                    )

            //THEN
            // verify isDTTEligible is called - needed to prevent failure
            coVerify { dttBookingUtils.isDTTEnabled(any()) }
            // verify dttBookTripsBuilder.build is passed with expected values
            coVerify {
                dttBookTripsBuilder.build(
                        booking = booking,
                        paymentMethod = paymentMethod,
                        iataNumber = iataNumber,
                        cart = cart
                )
            }

            // verify result of dttBookTripsBuilder is expected APIError failure
            result.isError.isTrue()
            result.getApiError() isEqualTo apiError
            assert(result.value() == null)
            result isEqualTo LoadingState.Error(value = null, error = apiError)
        }
    }

    @Test
    fun `GIVEN isDTTEligible is true WHEN deductPointsFromEachRoom is successful THEN dttBookTripsBuilder should return a successful ReservationConfirmationModel`() {
        // GIVEN
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true

        val propertyCode = "myPropertyCode"
        val uxlMigrationStatusHeader = "myMigrationStatusHeader"
        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = propertyCode
                                )
                        )
                ),
                roomRate = defaultData<RoomRateModel>().copy(
                        uxlMigrationStatusHeader = uxlMigrationStatusHeader
                )
        )
        val confirmationModel = defaultData<ReservationConfirmationModel>().copy(
                _roomReservationMetadata = listOf(
                        defaultData<RoomReservationMetadata>().copy(
                                confirmationNumber = "myConfirmationNum"
                        )
                )
        )

        coEvery {
            dttBookTripsBuilder.forceDeductPointsForEachRoom(
                    propertyId = propertyCode,
                    confirmationModel = confirmationModel
            )
        } returns Either.Success(confirmationModel)

        val repository = setupRepository()

        runTest {
            // WHEN
            val result =
                    repository.deductPointsFromEachRoom(
                            booking = booking,
                            confirmationModel = confirmationModel
                    )

            //THEN
            // verify isDTTEligible is called - needed to prevent failure
            coVerify { dttBookingUtils.isDTTEnabled(any()) }
            // verify dttBookTripsBuilder.forceDeductPointsForEachRoom is passed with expected values
            coVerify {
                dttBookTripsBuilder.forceDeductPointsForEachRoom(
                        propertyId = propertyCode,
                        confirmationModel = confirmationModel
                )
            }

            // verify result of dttBookTripsBuilder is successful ReservationConfirmationModel
            result.verifySuccess {
                this.roomReservationMetadata.first().confirmationNumber isEqualTo "myConfirmationNum"
            }
        }
    }

    @Test
    fun `GIVEN isDTTEligible is true AND an error occurs on the builder WHEN deductPointsFromEachRoom call is made THEN failure dttBookTripsBuilder APIError is returned`() {
        // GIVEN
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true

        val propertyCode = "myPropertyCode"
        val uxlMigrationStatusHeader = "myMigrationStatusHeader"
        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = propertyCode
                                )
                        )
                ),
                roomRate = defaultData<RoomRateModel>().copy(
                        uxlMigrationStatusHeader = uxlMigrationStatusHeader
                )
        )
        val confirmationModel = defaultData<ReservationConfirmationModel>().copy(
                _roomReservationMetadata = listOf(
                        defaultData<RoomReservationMetadata>().copy(
                                confirmationNumber = "myConfirmationNum"
                        )
                )
        )

        val apiError = defaultData<ApiError>().copy(message = "myApiError")

        coEvery {
            dttBookTripsBuilder.forceDeductPointsForEachRoom(
                    propertyId = propertyCode,
                    confirmationModel = confirmationModel
            )
        } returns Either.Failure(apiError)

        val repository = setupRepository()

        runTest {
            // WHEN
            val result =
                    repository.deductPointsFromEachRoom(
                            booking = booking,
                            confirmationModel = confirmationModel
                    )

            //THEN
            // verify isDTTEligible is called - needed to prevent failure
            coVerify { dttBookingUtils.isDTTEnabled(any()) }
            // verify dttBookTripsBuilder.forceDeductPointsForEachRoom is passed with expected values
            coVerify {
                dttBookTripsBuilder.forceDeductPointsForEachRoom(
                        propertyId = propertyCode,
                        confirmationModel = confirmationModel
                )
            }

            // verify result of dttBookTripsBuilder is expected APIError failure
            result.verifyFailure()
        }
    }

}
