package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrder.Item
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCreateCommerceOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderAgentInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderAgentType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodLocaleInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.Locale

class DTTBookTripsBuilderTest : MarriottBaseBuilderTest<DTTBookTripsBuilder>() {
    private val bookingGQLService: BookingGQLService = mockk()
    private val reservationUtils: ReservationUtils = mockk()
    private val userRepository: UserRepository = mockk()
    private val authManager: AuthManager = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk()

    companion object {
        private const val DEFAULT_ANY = "default"
    }

    private val customerId = "customerId"
    private val emailAddress = "ll@gmarriott.com"
    private val altEmailAddress = "alt@marriott.com"
    private val temporaryGuestInfo = defaultData<TemporaryGuestInfo>().copy(
        emailAddress = emailAddress,
        firstName = "sunshine",
        lastName = "day",
        phoneNumber = "123-456-7891",
        phoneNumberDialCode = null,
        phoneNumberCountryCode = null,
        countryCode = "US",
        country = null,
        addressLine1 = "123 L Lane",
        addressLine2 = null,
        city = "sterling",
        stateProvince = "VA",
        postalCode = "20121",
        alternateEmailAddress = null,
        addressTypeCode = null,
        shouldSave = false
    )
    private val temporaryGuestInfoWithAltEmail = defaultData<TemporaryGuestInfo>().copy(
        emailAddress = emailAddress,
        firstName = "sunshine",
        lastName = "day",
        phoneNumber = "123-456-7891",
        phoneNumberDialCode = null,
        phoneNumberCountryCode = null,
        countryCode = "US",
        country = null,
        addressLine1 = "123 L Lane",
        addressLine2 = null,
        city = "sterling",
        stateProvince = "VA",
        postalCode = "20121",
        alternateEmailAddress = altEmailAddress,
        addressTypeCode = null,
        shouldSave = false
    )
    private val booking = defaultData<BookingModel>().copy(
        roomRate = defaultData<RoomRateModel>().copy(
            uxlMigrationStatusHeader = "myHeader"
        ),
        reservation = defaultData<ReservationModel>().copy(
            accertifyTransactionId = "myPaymentTrackingId",
            temporaryGuestInfo = temporaryGuestInfo
        )
    )
    private val emptyTempBooking = defaultData<BookingModel>().copy(
        roomRate = defaultData<RoomRateModel>().copy(
            uxlMigrationStatusHeader = "myHeader"
        ),
        reservation = defaultData<ReservationModel>().copy(
            accertifyTransactionId = "myPaymentTrackingId",
            temporaryGuestInfo = null
        )
    )
    private val bookingWithAltEmail = defaultData<BookingModel>().copy(
        roomRate = defaultData<RoomRateModel>().copy(
            uxlMigrationStatusHeader = "myHeader"
        ),
        reservation = defaultData<ReservationModel>().copy(
            accertifyTransactionId = "myPaymentTrackingId",
            temporaryGuestInfo = temporaryGuestInfoWithAltEmail
        )
    )
    private val paymentId = "myPaymentId"
    private val paymentMethod = listOf(
        defaultData<CommerceOrderPaymentMethodInput>().copy(
            id = paymentId
        ),
    )
    private val iataNumber = "myNumber"
    private val lineItemId = "myLineItemId"
    private val cart = defaultData<CartModel>().copy(
        id = "myCartId",
        lineItemIds = listOf(lineItemId),
        lineItemGroupId = "myLineItemGroupId"
    )
    private val confirmationNumber = "myConfirmationNumber"
    private val itemId = "myItemId"
    private val orderId = "1234567890"
    private val orderRevisionNumber = 1
    private val reservationRevisionNumber = 1
    private val requestedBy = "requestedByid"
    private val roomReservationMetadata = RoomReservationMetadata(
        confirmationNumber = confirmationNumber,
        migratedConfirmationNumber = null,
        itemId = itemId,
        reservationRevisionNumber = reservationRevisionNumber,
        requestedBy = requestedBy
    )
    private val confirmationModel = defaultData<ReservationConfirmationModel>().copy(
        _roomReservationMetadata = listOf(roomReservationMetadata)
    )
    private val confirmationModelMultiRoom = defaultData<ReservationConfirmationModel>().copy(
        _roomReservationMetadata = listOf(roomReservationMetadata, roomReservationMetadata)
    )
    private val propertyId = "myPropertyId"

    private val message = "Response Error"
    private val code = "Error Code"
    private val httpStatus = 500
    private val devMessage = "Dev Message"
    private val mockApiError = ApiError(
        message = message,
        code = code,
        httpStatus = httpStatus,
        devMessage = devMessage
    )

    override fun builderProvider(): DTTBookTripsBuilder = DTTBookTripsBuilder(
        bookingGQLService = bookingGQLService,
        reservationUtils = reservationUtils,
        userRepository = userRepository,
        authManager = authManager,
        featureFlagRepository = featureFlagRepository
    )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_EMAIL_CONFIRMATION_INDICATOR)
        } returns false

        coEvery {
            reservationUtils.getEmailAddress(
                booking = booking,
                authManager = authManager,
                userRepository = userRepository
            )
        } returns emailAddress

        coEvery {
            reservationUtils.getEmailNotificationPreference(
                isRedemption = false,
                featureFlagRepository = featureFlagRepository
            )
        } returns true
    }

    @Test
    fun `GIVEN booking information is valid AND createOrder service is successful WHEN build() is invoked THEN successful GQL response is returned`() {
        //GIVEN

        val mockCommerceOrderResponse = createCommerceOrderMock()
        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = orderRevisionNumber,
            _roomReservationMetadata = listOf(roomReservationMetadata)
        )

        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(booking, emailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        coEvery {
            reservationUtils.makeRoomReservationMetadata(
                confirmationNumber = confirmationNumber,
                migratedTripIdByTripId = emptyMap(),
                itemIds = listOf(itemId),
                reservationRevisionNumber = reservationRevisionNumber
            )
        } returns listOf(roomReservationMetadata)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.build(booking, paymentMethod, iataNumber, cart)

            //THEN
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(booking, emailAddress)
                )
            }

            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }
    }

    @Test
    fun `GIVEN a booking AND createOrder is unsuccessful WHEN build() is invoked THEN an ApiError failure message is returned`() {
        //GIVEN
        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(booking, emailAddress)
            )
        } returns EitherUtils.buildGQLFailureError(
            errorMessage = "Build Failure"
        )

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.build(booking, paymentMethod, iataNumber, cart)

            //THEN
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(booking, emailAddress)
                )
            }

            result.verifyError(
                message = "Build Failure"
            )
        }
    }

    @Test
    fun `GIVEN a booking AND createOrder returns a responseStatus error of not null WHEN build() is invoked THEN a failure message is returned`() {
        //GIVEN
        val errorMessage = "Success with Error in Response Status"
        val mockCommerceOrderResponse = createCommerceOrderResponseStatusErrorMock(errorMessage)

        // Create Order Success - but with Error in Response Status
        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(booking, emailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.build(booking, paymentMethod, iataNumber, cart)

            //THEN
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(booking, emailAddress)
                )
            }

            result.verifyError(
                message = errorMessage
            )
        }
    }

    @Test
    fun `GIVEN a booking AND createOrder response has a missing confirmation number WHEN build() is invoked THEN a failure message is returned`() {
        //GIVEN
        val errorMessage = "Success with Error due to Missing Confirmation Number"
        val mockCommerceOrderResponse = createCommerceOrderResponseNoConfirmationNumberMock(
            errorMessage
        )

        // Create Order Success - but with Error in Response Status
        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(booking, emailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.build(booking, paymentMethod, iataNumber, cart)

            //THEN
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(booking, emailAddress)
                )
            }

            result.verifyError(
                message = errorMessage
            )
        }
    }

    @Test
    fun `GIVEN valid MRB (2) AND updateOrderLineItem is successful WHEN forceDeductPointsForEachRoom is executed THEN updateOrderLineItem should be called 2 times w successful GQL response AND ReservationConfirmationModel returned`() {
        //GIVEN
        val mockCommerceUpdateOrderResponse = createCommerceUpdateOrderMock()
        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = 0,
            _roomReservationMetadata = listOf(roomReservationMetadata, roomReservationMetadata)
        )

        val input = CommerceUpdateOrderLineItemInput(
            confirmationNumber = confirmationNumber,
            orderRevisionNumber = 0,
            reservationRevisionNumber = reservationRevisionNumber,
            orderId = confirmationModel.orderId.toOptional(),
            isDeductPoints = true.toOptional(),
            propertyId = propertyId,
        )

        coEvery {
            bookingGQLService.updateOrderLineItem(
                input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceUpdateOrderResponse)

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.forceDeductPointsForEachRoom(
                propertyId,
                confirmationModelMultiRoom
            )

            //THEN

            //verify updateOrderLineItem is called the number of times equal to the room count
            coVerify(exactly = 2) {
                bookingGQLService.updateOrderLineItem(
                    input = input
                )
            }

            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }
    }

    @Test
    fun `GIVEN multi room points booking AND updateOrderLineItem fails WHEN forceDeductPointsForEachRoom() is executed THEN updateOrderLineItem should return an ApiError failure message`() {
        //GIVEN
        val input = CommerceUpdateOrderLineItemInput(
            confirmationNumber = confirmationNumber,
            orderRevisionNumber = 0,
            reservationRevisionNumber = reservationRevisionNumber,
            orderId = confirmationModel.orderId.toOptional(),
            isDeductPoints = true.toOptional(),
            propertyId = propertyId,
        )

        coEvery {
            bookingGQLService.updateOrderLineItem(
                input = input
            )
        } returns EitherUtils.buildGQLFailureError(
            errorMessage = "Build Failure"
        )

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.forceDeductPointsForEachRoom(
                propertyId,
                confirmationModel
            )

            //THEN
            coVerify {
                bookingGQLService.updateOrderLineItem(
                    input = input
                )
            }

            result.verifyError(
                message = "Build Failure"
            )
        }
    }

    @Suppress("LongMethod")
    @Test
    fun `GIVEN a multi room points booking AND updateOrderLineItem returns an error WHEN forceDeductPointsForEachRoom is executed THEN updateOrderLineItem should return failure message AND ReservationConfirmationModel is empty`() {
        //GIVEN
        val errorMessage = "Response Error"
        val mockCommerceUpdateOrderResponse = createCommerceUpdateOrderFailureMock(errorMessage)

        val input = CommerceUpdateOrderLineItemInput(
            confirmationNumber = confirmationNumber,
            orderRevisionNumber = 0,
            reservationRevisionNumber = reservationRevisionNumber,
            orderId = confirmationModel.orderId.toOptional(),
            isDeductPoints = true.toOptional(),
            propertyId = propertyId,
        )

        // updateOrderLineItem has Error in Response Status
        coEvery {
            bookingGQLService.updateOrderLineItem(
                input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceUpdateOrderResponse)

        coEvery {
            reservationUtils.toApiError(
                responseStatus = defaultData<AndroidDttResponseStatus>().copy(
                    errors = listOf(
                        AndroidDttResponseStatus.Error(
                            message = message,
                            code = code
                        )
                    ),
                    httpStatus = 500
                )
            )
        } returns mockApiError

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.forceDeductPointsForEachRoom(
                propertyId,
                confirmationModel
            )

            //THEN
            coVerify {
                bookingGQLService.updateOrderLineItem(
                    input = input
                )
            }

            coVerify {
                reservationUtils.toApiError(
                    responseStatus = defaultData<AndroidDttResponseStatus>().copy(
                        errors = listOf(
                            AndroidDttResponseStatus.Error(
                                message = message,
                                code = code
                            )
                        ),
                        httpStatus = 500
                    )
                )
            }

            result.verifyError(
                message = errorMessage
            )
        }
    }

    @Test
    fun `GIVEN temporaryGuestInfo is not null THEN return alternateEmailAddress WHEN alternateEmailAddress is not null`() {
        val mockCommerceOrderResponse = createCommerceOrderMock()
        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = orderRevisionNumber,
            _roomReservationMetadata = listOf(roomReservationMetadata)
        )

        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(bookingWithAltEmail, altEmailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        coEvery {
            reservationUtils.makeRoomReservationMetadata(
                confirmationNumber = confirmationNumber,
                migratedTripIdByTripId = emptyMap(),
                itemIds = listOf(itemId),
                reservationRevisionNumber = reservationRevisionNumber
            )
        } returns listOf(roomReservationMetadata)

        coEvery {
            reservationUtils.getEmailAddress(
                booking = bookingWithAltEmail,
                authManager = authManager,
                userRepository = userRepository
            )
        } returns altEmailAddress

        setupBuilder()
        runTest {
            val result = builder.build(bookingWithAltEmail, paymentMethod, iataNumber, cart)
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(bookingWithAltEmail, altEmailAddress)
                )
            }

            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }

    }

    @Test
    fun `Given temporaryGuestInfo is not null AND alternateEmailAddress is null THEN return emailAddress`() {
        val mockCommerceOrderResponse = createCommerceOrderMock()
        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = orderRevisionNumber,
            _roomReservationMetadata = listOf(roomReservationMetadata)
        )

        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(booking, emailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        coEvery {
            reservationUtils.makeRoomReservationMetadata(
                confirmationNumber = confirmationNumber,
                migratedTripIdByTripId = emptyMap(),
                itemIds = listOf(itemId),
                reservationRevisionNumber = reservationRevisionNumber
            )
        } returns listOf(roomReservationMetadata)

        setupBuilder()

        runTest {
            val result = builder.build(booking, paymentMethod, iataNumber, cart)
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(booking, emailAddress)
                )
            }
            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }
    }

    @Test
    fun `GIVEN temporaryGuestIno is null THEN return the email address from UserInfo`() {
        val mockCommerceOrderResponse = createCommerceOrderMock()
        val userEmailModel = defaultData<UserEmailModel>().copy(
            isPrimary = true,
            emailAddress = emailAddress
        )
        every { authManager.customerId } returns customerId
        every { userRepository.userInfo.observeUser() } returns
            flowOf(
                LoadingState.Success(
                    defaultData<UserInfoModel>().copy(
                        emails = listOf(userEmailModel)
                    )
                )
            )

        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = orderRevisionNumber,
            _roomReservationMetadata = listOf(roomReservationMetadata)
        )

        coEvery {
            bookingGQLService.createOrder(
                input = createCommerceOrderInput(emptyTempBooking, emailAddress)
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCommerceOrderResponse)

        coEvery {
            reservationUtils.makeRoomReservationMetadata(
                confirmationNumber = confirmationNumber,
                migratedTripIdByTripId = emptyMap(),
                itemIds = listOf(itemId),
                reservationRevisionNumber = reservationRevisionNumber
            )
        } returns listOf(roomReservationMetadata)

        coEvery {
            reservationUtils.getEmailAddress(
                booking = emptyTempBooking,
                authManager = authManager,
                userRepository = userRepository
            )
        } returns emailAddress

        setupBuilder()
        runTest {
            val result = builder.build(emptyTempBooking, paymentMethod, iataNumber, cart)
            coVerify {
                bookingGQLService.createOrder(
                    input = createCommerceOrderInput(emptyTempBooking, emailAddress)
                )
            }
            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }
    }

    @Suppress("LongMethod")
    @Test
    fun `GIVEN MRB (2) booking AND updateOrderLineItem succeeds at least once WHEN forceDeductPointsForEachRoom is executed THEN updateOrderLineItem should be called with one success AND ReservationConfirmationModel updated`() {
        //GIVEN
        val errorMessage = "Response Error"
        val mockCommerceUpdateOrderResponse = createCommerceUpdateOrderMock()
        val mockCommerceUpdateOrderErrorResponse = createCommerceUpdateOrderFailureMock(
            errorMessage
        )

        val expectedBuildResult = ReservationConfirmationModel(
            orderId = orderId,
            orderRevisionNumber = 0,
            _roomReservationMetadata = listOf(roomReservationMetadata, roomReservationMetadata)
        )
        val input = CommerceUpdateOrderLineItemInput(
            confirmationNumber = confirmationNumber,
            orderRevisionNumber = 0,
            reservationRevisionNumber = reservationRevisionNumber,
            orderId = confirmationModel.orderId.toOptional(),
            isDeductPoints = true.toOptional(),
            propertyId = propertyId,
        )

        coEvery {
            bookingGQLService.updateOrderLineItem(
                input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(
            mockCommerceUpdateOrderResponse
        ) andThen
            EitherUtils.buildGQLSuccessEither(
                mockCommerceUpdateOrderErrorResponse
            ) andThen
            EitherUtils.buildGQLSuccessEither(
                mockCommerceUpdateOrderResponse
            )

        coEvery {
            reservationUtils.toApiError(
                responseStatus = defaultData<AndroidDttResponseStatus>().copy(
                    errors = listOf(
                        AndroidDttResponseStatus.Error(
                            message = message,
                            code = code
                        )
                    ),
                    httpStatus = 500
                )
            )
        } returns mockApiError

        setupBuilder()

        runTest {
            //WHEN
            val result = builder.forceDeductPointsForEachRoom(
                propertyId,
                confirmationModelMultiRoom
            )

            //THEN

            //verify updateOrderLineItem is called the number of times equal to the room count plus retry
            coVerify(exactly = 3) {
                bookingGQLService.updateOrderLineItem(
                    input = input
                )
            }

            // A Partial Success (at least one room succeeding) will result in a success
            result.verifySuccess {
                this isEqualTo expectedBuildResult
            }
        }
    }

    /**
     * @param booking - Booking mode that you want to test
     */
    private fun createNotificationInput(
        booking: BookingModel,
        emailAddressToUse: String? = null
    ): CommerceOrderNotificationInput {
        val deliveryMethodLocaleInput =
            defaultData<CommerceOrderNotificationDeliveryMethodLocaleInput>().copy(
                countryCode = booking.reservation.temporaryGuestInfo?.countryCode.toOptional(),
                languageCode = Locale.getDefault().language
            )
        val deliveryMethodInput =
            defaultData<CommerceOrderNotificationDeliveryMethodInput>().copy(
                deliveryMethod = CommerceOrderNotificationDeliveryMethodType.EMAIL.toOptional(),
                locale = deliveryMethodLocaleInput.toOptional(),
                recipients = listOf(emailAddressToUse).toOptional()
            )
        return defaultData<CommerceOrderNotificationInput>().copy(
            sendEmailNotifications = true.toOptional(),
            deliveryMethods = listOf(deliveryMethodInput).toOptional()
        )
    }

    private fun createCommerceOrderInput(booking: BookingModel, emailAddressToUse: String?) =
        CommerceCreateOrderInput(
            cartLineItemGroups = listOf(
                CommerceCreateOrderLineItemGroupInput(
                    cartLineItems = listOf(
                        CommerceCreateOrderLineItemInput(
                            paymentMethods = paymentMethod,
                            guestsIds = booking.reservation.guestsId?.let { listOf(booking.reservation.guestsId) }
                                .toOptional(),
                            isAcceptedTermsAndConditions = true.toOptional(),
                            cartLineItemId = lineItemId,
                            certificateIds = booking.reservation.appliedCertificates.map { it.certificateNumber.toString() }
                                .toOptional(),
                        )
                    ),
                    isDeductPoints = false.toOptional(),
                    cartLineItemGroupId = cart.lineItemGroupId.toOptional()
                )
            ),
            paymentTrackingId = booking.reservation.accertifyTransactionId.orEmpty(),
            deviceTrackingToken = booking.reservation.inAuthTransactionId.toOptional(),
            agent = CommerceOrderAgentInput(
                id = iataNumber,
                type = CommerceOrderAgentType.IATA
            ).toOptional(),
            cartId = cart.id,
            notifications = createNotificationInput(booking, emailAddressToUse).toOptional()
        )

    private fun createCommerceOrderMock(): AndroidCreateOrderMutation.Data =
        AndroidCreateOrderMutation.Data(
            AndroidCreateOrderMutation.Commerce(
                AndroidCreateOrderMutation.Order(
                    AndroidCreateOrderMutation.CreateOrder(
                        __typename = "AndroidCreateCommerceOrder",
                        androidCreateCommerceOrder = defaultData<AndroidCreateCommerceOrder>().copy(
                            androidCommerceOrder = defaultData<AndroidCommerceOrder>().copy(
                                id = "1234567890",
                                orderRevisionNumber = orderRevisionNumber,
                                items = listOf(
                                    defaultData<Item>().copy(
                                        basicInformation = AndroidCommerceOrder.BasicInformation(
                                            confirmationNumber = "myConfirmationNumber"
                                        ),
                                        id = "myItemId",
                                        reservationRevisionNumber = reservationRevisionNumber,
                                        requestedBy = requestedBy
                                    )
                                )
                            )
                        ),
                        androidDttResponseStatus = null
                    )
                )
            )
        )

    private fun createCommerceOrderResponseStatusErrorMock(
        errorMessage: String? = null
    ): AndroidCreateOrderMutation.Data = AndroidCreateOrderMutation.Data(
        AndroidCreateOrderMutation.Commerce(
            AndroidCreateOrderMutation.Order(
                AndroidCreateOrderMutation.CreateOrder(
                    __typename = "AndroidCreateCommerceOrder",
                    androidCreateCommerceOrder = defaultData(),
                    androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                        errors = listOf(
                            defaultData<AndroidDttResponseStatus.Error>().copy(
                                message = errorMessage
                                    ?: "Response Error"
                            )
                        ),
                        httpStatus = 500
                    )
                )
            )
        )
    )

    private fun createCommerceOrderResponseNoConfirmationNumberMock(
        errorMessage: String? = null
    ): AndroidCreateOrderMutation.Data = AndroidCreateOrderMutation.Data(
        AndroidCreateOrderMutation.Commerce(
            AndroidCreateOrderMutation.Order(
                AndroidCreateOrderMutation.CreateOrder(
                    __typename = "AndroidCreateCommerceOrder",
                    androidCreateCommerceOrder = defaultData<AndroidCreateCommerceOrder>().copy(
                        androidCommerceOrder = null,
                    ),
                    androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                        errors = listOf(
                            defaultData<AndroidDttResponseStatus.Error>().copy(
                                message = errorMessage
                                    ?: "Response Error"
                            )
                        ),
                        httpStatus = 500
                    )
                )
            )
        )
    )

    private fun createCommerceUpdateOrderMock(): AndroidUpdateOrderLineItemMutation.Data =
        AndroidUpdateOrderLineItemMutation.Data(
            AndroidUpdateOrderLineItemMutation.Commerce(
                AndroidUpdateOrderLineItemMutation.Order(
                    updateOrderLineItem = defaultData<AndroidUpdateOrderLineItemMutation.UpdateOrderLineItem>().copy(
                        __typename = "CommerceUpdateOrder",
                        androidCommerceOrder = defaultData<AndroidCommerceOrder>().copy(
                            id = "1234567890",
                            items = listOf(
                                defaultData<Item>().copy(
                                    basicInformation = AndroidCommerceOrder.BasicInformation(
                                        confirmationNumber = confirmationNumber
                                    ),
                                    id = "myItemId"
                                )
                            ),
                            orderRevisionNumber = 0
                        ),
                        androidDttResponseStatus = null
                    )
                )

            )
        )

    private fun createCommerceUpdateOrderFailureMock(
        errorMessage: String? = null
    ): AndroidUpdateOrderLineItemMutation.Data = AndroidUpdateOrderLineItemMutation.Data(
        AndroidUpdateOrderLineItemMutation.Commerce(
            AndroidUpdateOrderLineItemMutation.Order(
                updateOrderLineItem = AndroidUpdateOrderLineItemMutation.UpdateOrderLineItem(
                    __typename = "CommerceUpdateOrder",
                    androidCommerceOrder = null,
                    androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                        errors = listOf(
                            defaultData<AndroidDttResponseStatus.Error>().copy(
                                message = errorMessage
                                    ?: "Response Error",
                                code = "Error Code"
                            )
                        ),
                        httpStatus = 500
                    )
                )
            )

        )
    )
}
