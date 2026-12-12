package com.marriott.mrt.v10.core.repositories.booking.cart

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation.Cart
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartAddOnsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartRedemptionRecommendationsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCart
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCreateCartResults
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceUpdateCartAddOns
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceUpdateCartRedemptionRecommendationsResults
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartAddOnsByRoomInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartRedeemCurrencyType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartRedemptionOptionsSelection
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAwardRecommendationsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartRedemptionRecommendationsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductAddOnRequestStatus
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.carts.DTTCartBuilder
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class DTTCartBuilderTest : MarriottBaseBuilderTest<DTTCartBuilder>() {

    private val bookingGQLService: BookingGQLService = mockk()
    private val authManager: AuthManager = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    companion object {
        private const val DEFAULT_ANY = "default"
    }

    private val uxlMigrationStatusHeader = "header"
    private val cartId = "cartId"
    private val cartLineItemId = "1"
    private val cartLineItemGroupId = "cartLineItemGroupId"
    private val customerId = "customerId"

    private val roomAddOn = RoomAddOn(
            id = "N1",
            ordinal = "1",
            description = "Near elevator",
            categoryCode = "location",
            statusCode = "ON_REQUEST",
            startDate = "2024-11-11",
            endDate = "2024-11-13"
    )
    private val booking = defaultData<BookingModel>().copy(
            reservation = defaultData<ReservationModel>().copy(
                    roomAddOns = listOf(roomAddOn)
            ),
            roomRate = defaultData<RoomRateModel>().copy(
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader
            )
    )

    override fun builderProvider(): DTTCartBuilder = DTTCartBuilder(
            authManager = authManager,
            dateResolver = dateResolver,
            userRepository = userRepository,
            featureFlagRepository = featureFlagRepository,
            bookingGQLService = bookingGQLService,
            propertyRepository = propertyRepository,
            configRepository = configRepository,
            contentResolver = contentResolver
    )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        registerDefaultValue(
                CommerceNrpAddOnType.ANCILLARY
        ) // right now, assuming all NRPs are ancillary
        registerDefaultValue(
                CommerceCartRedeemCurrencyType.CERTIFICATES
        )
        setupBuilder()
    }

    @Test
    fun `GIVEN a booking and cart model WHEN updating cart addons THEN an updated CartTotalPricingMetaData should be returned`() {
        val addOnsList = listOf(roomAddOn)
        val expectedAddOns = mapOf(cartLineItemId to addOnsList)
        val cart = defaultData<CartModel>().copy(
                id = cartId,
                lineItemIds = listOf(cartLineItemId),
                lineItemGroupId = cartLineItemGroupId
        )
        val mockCartAddOnsResponse = createUpdateCartAddOnsMock(addOnsList)

        coEvery {
            bookingGQLService.updateCartAddOns(
                    input = createUpdateCartAddOnsInput()
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCartAddOnsResponse)

        runTest {
            val result = builder.buildUpdateCartAddOns(
                    booking = booking,
                    existingCart = cart
            )

            // GQL service was called
            coVerify(exactly = 1) { bookingGQLService.updateCartAddOns(any()) }

            result.verifySuccess {
                // verifying the add-ons contents match our expected add-ons from mocks
                this.roomAddons isEqualTo expectedAddOns
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN updating cart addons THEN an api error should be returned`() {
        val mockedErrorMessage = "add-ons failed to be updated on backend"
        val cart = defaultData<CartModel>().copy(
                id = cartId,
                lineItemIds = listOf(cartLineItemId),
                lineItemGroupId = cartLineItemGroupId
        )

        coEvery {
            bookingGQLService.updateCartAddOns(
                    input = createUpdateCartAddOnsInput()
            )
        } returns EitherUtils.buildGQLFailureError(errorMessage = mockedErrorMessage)

        runTest {
            val result = builder.buildUpdateCartAddOns(
                    booking = booking,
                    existingCart = cart
            )

            // the GQL service was called
            coVerify(exactly = 1) { bookingGQLService.updateCartAddOns(any()) }

            result.verifyFailure {
                // we got the mocked error msg we expected from the mocked GQL service
                message isEqualTo mockedErrorMessage
            }
        }
    }

    @Test
    fun `GIVEN cart data is missing from api response WHEN updating cart addons THEN an api error should be returned`() {
        val cart = defaultData<CartModel>().copy(
                id = cartId,
                lineItemIds = listOf(cartLineItemId),
                lineItemGroupId = cartLineItemGroupId
        )
        val mockCartAddOnsResponse = createUpdateCartAddOnsErrorMock()

        coEvery {
            bookingGQLService.updateCartAddOns(
                    input = createUpdateCartAddOnsInput()
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCartAddOnsResponse)

        runTest {
            val result = builder.buildUpdateCartAddOns(
                    booking = booking,
                    existingCart = cart
            )

            // the GQL service was called
            coVerify(exactly = 1) { bookingGQLService.updateCartAddOns(any()) }

            result.verifyFailure {
                // this is an error message specified by builder if cart data is missing
                message isEqualTo "Commerce Cart data missing from UXL."
            }
        }
    }

    @Test
    fun `GIVEN a valid input exists WHEN buildUpdateCartCertificates is executed THEN an updated CartModel with the applied FNAs should be returned`() {
        //Given
        val certificates = listOf(defaultData<FreeNightAwardModel>().copy(certificateNumber = 1235))
        val fnaAppliedToDate = "2025-05-27"
        val mockCartFNAsResponse = createUpdateCartFNAsMock(
                datesFNAStatus = listOf(Pair(fnaAppliedToDate, true))
        )

        val input = listOf(
                defaultData<CommerceUpdateCartRedemptionRecommendationsInput>().copy(
                        cartLineItemGroupId = cartLineItemGroupId,
                        awardRecommendations = listOf(
                                defaultData<CommerceUpdateCartAwardRecommendationsInput>().copy(
                                        awardNumber = "1235",
                                        redeemCurrencyType = CommerceCartRedeemCurrencyType.CERTIFICATES
                                )
                        ).toOptional(),
                        isApplyFnaWithTopOff = true,
                        isFreeNightAwardRequired = true,
                        isFullPointsRequired = true,
                        redemptionOptionsSelection = listOf(
                                CommerceCartRedemptionOptionsSelection.POINTS,
                                CommerceCartRedemptionOptionsSelection.CERTIFICATES
                        ).toOptional()
                )
        )

        coEvery {
            bookingGQLService.updateCartCertificates(
                    cartId = cartId,
                    input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCartFNAsResponse)

        runTest {
            //When
            val result = builder.buildUpdateCartCertificates(
                    cartId = cartId,
                    cartLineItemGroupId = cartLineItemGroupId,
                    certificatesToUse = certificates,
                    eligibleFNAs = certificates,
                    confirmationNumber = null,
                    cartTotalPointsWithCerts = defaultData<RatePointsPrice>().copy(
                        points = 1000
                    ),
            )
            coVerify(exactly = 1) {
                bookingGQLService.updateCartCertificates(
                        cartId = cartId,
                        input = input
                )
            }

            //Then
            result.verifySuccess {
                this.id isEqualTo cartId
                this.eligibleFNAs.size isEqualTo 1
                this.eligibleFNAs isEqualTo certificates
                this.nightlyRates.size isEqualTo 1
                this.nightlyRates.first().date isEqualTo fnaAppliedToDate
                this.nightlyRates.first().pointsRate?.isFreeNightAward isEqualTo true
            }
        }
    }

    @Test
    fun `GIVEN a valid input exists with empty certificatesToUse WHEN buildUpdateCartCertificates is executed THEN an updated CartModel with NO FNAs applied should be returned`() {
        //Given
        val certificates = emptyList<FreeNightAwardModel>()
        val eligibleCertificates = listOf(
                defaultData<FreeNightAwardModel>().copy(
                        certificateNumber = 1
                )
        )
        val date = "2025-11-27"
        val mockCartFNAsResponse = createUpdateCartFNAsMock(datesFNAStatus = listOf(Pair(date, false)))

        val input = listOf(
                defaultData<CommerceUpdateCartRedemptionRecommendationsInput>().copy(
                        cartLineItemGroupId = cartLineItemGroupId,
                        awardRecommendations = null.toOptional(),
                        isApplyFnaWithTopOff = true,
                        isFreeNightAwardRequired = true,
                        isFullPointsRequired = true,
                        redemptionOptionsSelection = listOf(
                                CommerceCartRedemptionOptionsSelection.POINTS
                        ).toOptional()
                )
        )

        coEvery {
            bookingGQLService.updateCartCertificates(
                    cartId = cartId,
                    input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCartFNAsResponse)

        runTest {
            //When
            val result = builder.buildUpdateCartCertificates(
                    cartId = cartId,
                    cartLineItemGroupId = cartLineItemGroupId,
                    certificatesToUse = certificates,
                    eligibleFNAs = eligibleCertificates,
                    confirmationNumber = null,
                    cartTotalPointsWithCerts = defaultData<RatePointsPrice>().copy(
                        points = 1000
                    ),
            )
            coVerify(exactly = 1) {
                bookingGQLService.updateCartCertificates(
                        cartId = cartId,
                        input = input
                )
            }
            //Then
            result.verifySuccess {
                this.id isEqualTo cartId
                this.eligibleFNAs.size isEqualTo 1
                this.eligibleFNAs isEqualTo eligibleCertificates
                this.nightlyRates.first().pointsRate?.isFreeNightAward isEqualTo false // NO FNAs are applied
            }
        }
    }

    @Test
    fun `GIVEN a valid input and there is an api error WHEN buildUpdateCartCertificates is executed AND returns THEN GQLError return failure with error message`() {
        //Given
        val certificates = listOf(
                defaultData<FreeNightAwardModel>().copy(
                        certificateNumber = 1
                )
        )

        val input = listOf(
                defaultData<CommerceUpdateCartRedemptionRecommendationsInput>().copy(
                        cartLineItemGroupId = cartLineItemGroupId,
                        awardRecommendations = listOf(
                                defaultData<CommerceUpdateCartAwardRecommendationsInput>().copy(
                                        awardNumber = "1",
                                        redeemCurrencyType = CommerceCartRedeemCurrencyType.CERTIFICATES
                                )
                        ).toOptional(),
                        isApplyFnaWithTopOff = true,
                        isFreeNightAwardRequired = true,
                        isFullPointsRequired = true,
                        redemptionOptionsSelection = listOf(
                                CommerceCartRedemptionOptionsSelection.POINTS,
                                CommerceCartRedemptionOptionsSelection.CERTIFICATES
                        ).toOptional()
                )
        )

        coEvery {
            bookingGQLService.updateCartCertificates(
                    cartId = cartId,
                    input = input
            )
        } returns EitherUtils.buildGQLFailureError(errorMessage = "GQL Error")

        runTest {
            //When
            val result = builder.buildUpdateCartCertificates(
                    cartId = cartId,
                    cartLineItemGroupId = cartLineItemGroupId,
                    certificatesToUse = certificates,
                    eligibleFNAs = certificates,
                    confirmationNumber = null,
                    cartTotalPointsWithCerts = defaultData<RatePointsPrice>().copy(
                        points = 1000
                    ),
            )

            coVerify(exactly = 1) {
                bookingGQLService.updateCartCertificates(
                        cartId = cartId,
                        input = input
                )
            }
            //Then
            result.verifyError(message = "GQL Error")
        }
    }

    @Test
    fun `GIVEN cart data is missing from api response WHEN buildUpdateCartCertificates is executed THEN an GQL error should be returned`() {
        //Given
        val certificates = listOf(
                defaultData<FreeNightAwardModel>().copy(
                        certificateNumber = 1
                )
        )
        val mockCartFNAsResponse = createUpdateCartFNAsMock(cartMissing = true)

        val input = listOf(
                defaultData<CommerceUpdateCartRedemptionRecommendationsInput>().copy(
                        cartLineItemGroupId = cartLineItemGroupId,
                        awardRecommendations = listOf(
                                defaultData<CommerceUpdateCartAwardRecommendationsInput>().copy(
                                        awardNumber = "1",
                                        redeemCurrencyType = CommerceCartRedeemCurrencyType.CERTIFICATES
                                )
                        ).toOptional(),
                        isApplyFnaWithTopOff = true,
                        isFreeNightAwardRequired = true,
                        isFullPointsRequired = true,
                        redemptionOptionsSelection = listOf(
                                CommerceCartRedemptionOptionsSelection.POINTS,
                                CommerceCartRedemptionOptionsSelection.CERTIFICATES
                        ).toOptional()
                )
        )

        coEvery {
            bookingGQLService.updateCartCertificates(
                    cartId = cartId,
                    input = input
            )
        } returns EitherUtils.buildGQLSuccessEither(mockCartFNAsResponse)

        runTest {
            //When
            val result = builder.buildUpdateCartCertificates(
                    cartId = cartId,
                    cartLineItemGroupId = cartLineItemGroupId,
                    certificatesToUse = certificates,
                    eligibleFNAs = certificates,
                    confirmationNumber = null,
                    cartTotalPointsWithCerts = defaultData<RatePointsPrice>().copy(
                        points = 1000
                    ),
            )

            coVerify {
                bookingGQLService.updateCartCertificates(
                        cartId = cartId,
                        input = input
                )
            }
            //Then
            result.verifyError(message = "Commerce Cart data missing from UXL.")
        }
    }

    @Test
    fun `GIVEN a booking model with room addons WHEN buildCreateCart() is called THEN a cart model with the corresponding room addons should be returned`() {
        val input = createCommerceCreateCartWithRoomAddOnsInput(booking, false)

        every { authManager.customerId } returns customerId
        every {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))
        coEvery {
            bookingGQLService.createCart(input)
        } returns EitherUtils.buildGQLSuccessEither(
                createCommerceCreateCartWithAddOnsMockResponse(roomAddOn)
        )

        runTest {
            val result = builder.buildCreateCart(booking)

            coVerify(exactly = 1) {
                bookingGQLService.createCart(input)
            }

            result.verifySuccess {
                roomAddons isEqualTo mapOf("1" to listOf(roomAddOn))
            }
        }
    }

    //TODO: APP-35924 - Add test case for create cart with NRP add on

    @Test
    fun `GIVEN there is an api error WHEN creating a cart THEN an api error should be returned`() {
        val defaultBooking = defaultData<BookingModel>()
        val mockedErrorMessage = "create cart failed"

        every { authManager.customerId } returns customerId
        every {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))
        coEvery {
            bookingGQLService.createCart(any<CommerceCreateCartInput>())
        } returns EitherUtils.buildGQLFailureError(errorMessage = mockedErrorMessage)

        runTest {
            val result = builder.buildCreateCart(defaultBooking)

            coVerify(exactly = 1) {
                bookingGQLService.createCart(any())
            }

            result.verifyFailure {
                message isEqualTo mockedErrorMessage
            }
        }
    }

    @Test
    fun `GIVEN cart data is missing from api response WHEN creating a cart THEN an api error should be returned`() {
        val defaultBooking = defaultData<BookingModel>()

        every { authManager.customerId } returns customerId
        every {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))
        coEvery {
            bookingGQLService.createCart(any<CommerceCreateCartInput>())
        } returns EitherUtils.buildGQLSuccessEither(createCommerceCreateCartErrorMock())

        runTest {
            val result = builder.buildCreateCart(defaultBooking)

            coVerify(exactly = 1) {
                bookingGQLService.createCart(any())
            }

            result.verifyFailure {
                message isEqualTo "Commerce Cart data missing from UXL."
            }
        }
    }

    @Test
    fun `GIVEN a valid cart id WHEN calling buildDeleteCart() THEN a success should be returned`() {
        coEvery {
            bookingGQLService.deleteCartById(cartId)
        } returns EitherUtils.buildGQLSuccessEither(createDeleteCartMockResponse())

        runTest {
            val result = builder.buildDeleteCart(cartId)

            coVerify(exactly = 1) {
                bookingGQLService.deleteCartById(cartId)
            }

            result.verifySuccess()
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN calling buildDeleteCart() THEN a failure should be returned`() {
        val errorMessage = "Failed to delete cart"

        coEvery {
            bookingGQLService.deleteCartById(cartId)
        } returns EitherUtils.buildGQLFailureError(errorMessage)

        runTest {
            val result = builder.buildDeleteCart(cartId)

            coVerify(exactly = 1) {
                bookingGQLService.deleteCartById(cartId)
            }

            result.verifyFailure {
                message isEqualTo errorMessage
            }
        }
    }

    private fun createDeleteCartMockResponse(): AndroidDeleteCartMutation.Data =
            AndroidDeleteCartMutation.Data(
                    AndroidDeleteCartMutation.Commerce(
                            AndroidDeleteCartMutation.Cart(
                                    AndroidDeleteCartMutation.DeleteCartById(
                                            __typename = "",
                                            androidDttResponseStatus = null
                                    )
                            )
                    )
            )

    private fun createCommerceCreateCartWithAddOnsMockResponse(
            roomAddOn: RoomAddOn
    ): AndroidCreateCartMutation.Data {
        val cartItem = defaultData<AndroidCommerceCart.Item>().copy(
                id = roomAddOn.ordinal,
                productType = AndroidCommerceCart.ProductType(
                        __typename = "",
                        androidCommerceCartProductTypeHotelRoom = defaultData<AndroidCommerceCartProductTypeHotelRoom>().copy(
                                segments = listOf(
                                        defaultData<AndroidCommerceCartProductTypeHotelRoom.Segment>().copy(
                                                isSleepingRoom = true,
                                                addOns = listOf(
                                                        AndroidCommerceCartProductTypeHotelRoom.AddOn(
                                                                requestCode = roomAddOn.id,
                                                                startDate = roomAddOn.startDate,
                                                                endDate = roomAddOn.endDate,
                                                                description = roomAddOn.description,
                                                                status = ProductAddOnRequestStatus.ON_REQUEST,
                                                                category = AndroidCommerceCartProductTypeHotelRoom.Category(
                                                                        code = roomAddOn.categoryCode.orEmpty()
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        val createCartResults = AndroidCommerceCreateCartResults(
                cart = AndroidCommerceCreateCartResults.Cart(
                        __typename = "",
                        androidCommerceCart = defaultData<AndroidCommerceCart>().copy(
                                itemGroups = listOf(
                                        defaultData<AndroidCommerceCart.ItemGroup>().copy(
                                                items = listOf(cartItem)
                                        )
                                )
                        ),
                        androidDttResponseStatus = null
                )
        )

        return AndroidCreateCartMutation.Data(
                AndroidCreateCartMutation.Commerce(
                        Cart(
                                defaultData<AndroidCreateCartMutation.CreateCart>().copy(
                                        androidCommerceCreateCartResults = createCartResults
                                )
                        )
                )
        )
    }

    private fun createCommerceCreateCartErrorMock(): AndroidCreateCartMutation.Data =
            AndroidCreateCartMutation.Data(
                    AndroidCreateCartMutation.Commerce(
                            Cart(
                                    defaultData<AndroidCreateCartMutation.CreateCart>().copy(
                                            androidCommerceCreateCartResults = null
                                    )
                            )
                    )
            )

    private fun createCommerceCreateCartWithRoomAddOnsInput(
            booking: BookingModel,
            enableCertificationOption: Boolean
    ): CommerceCreateCartInput {
        val addons = listOf(
                CommerceCartAddOnsByRoomInput(
                        ordinal = booking.reservation.roomAddOns.first().ordinal?.toInt()
                                .getOrDefault(),
                        addOnDetails = listOf(
                                CommerceCartAddOnsInput(
                                        id = booking.reservation.roomAddOns.first().id.toOptional(),
                                        requestCode = booking.reservation.roomAddOns.first().id,
                                        startDate = booking.reservation.roomAddOns.first().startDate.toOptional(),
                                        endDate = booking.reservation.roomAddOns.first().endDate.toOptional()
                                )
                        ).toOptional()
                )
        )

        return CommerceCreateCartInput(
                customerId = customerId.toOptional(),
                itemGroups = listOf(
                        CommerceCreateCartItemGroupInput(
                                productId = booking.roomRate.getRateProductId().getOrDefault(),
                                isFullPointsRequired = booking.isBookingWithPoints(),
                                quantity = booking.search.numberOfRooms.toOptional(),
                                addOns = addons.toOptional(),
                                isApplyFnaWithTopOff = enableCertificationOption.toOptional(),
                                isFreeNightAwardRequired = enableCertificationOption.toOptional(),
                                nonRoomProductAddOns = null.toOptional()
                        )
                ).toOptional()
        )
    }

    private fun createUpdateCartAddOnsInput() =
            CommerceUpdateCartAddOnsInput(
                    cartId = cartId,
                    itemGroups = listOf(
                            CommerceUpdateCartAddOnsItemGroupInput(
                                    cartLineItemGroupId = cartLineItemGroupId,
                                    itemAddOns = listOf(
                                            CommerceUpdateCartAddOnsItemInput(
                                                    cartLineItemId = cartLineItemId,
                                                    addOns = listOf(
                                                            roomAddOn.toCartAddOn()
                                                    ).toOptional(),
                                                    isRemoveAllAddOns = false.toOptional()
                                            )
                                    )
                            )
                    )
            )

    private fun createUpdateCartAddOnsErrorMock(): AndroidUpdateCartAddOnsMutation.Data =
            AndroidUpdateCartAddOnsMutation.Data(
                    AndroidUpdateCartAddOnsMutation.Commerce(
                            AndroidUpdateCartAddOnsMutation.Cart(
                                    AndroidUpdateCartAddOnsMutation.UpdateCartAddOns(
                                            __typename = "Lookup",
                                            androidCommerceUpdateCartAddOns = null,
                                            androidDttResponseStatus = defaultData<AndroidDttResponseStatus>()
                                    )
                            )
                    )
            )

    private fun createUpdateCartAddOnsMock(
            addOns: List<RoomAddOn>
    ): AndroidUpdateCartAddOnsMutation.Data {
        val items = addOns.map {
            defaultData<AndroidCommerceCart.Item>().copy(
                    id = it.ordinal,
                    productType = defaultData<AndroidCommerceCart.ProductType>().copy(
                            androidCommerceCartProductTypeHotelRoom = defaultData<AndroidCommerceCartProductTypeHotelRoom>().copy(
                                    segments = listOf(
                                            AndroidCommerceCartProductTypeHotelRoom.Segment(
                                                    id = "",
                                                    isSleepingRoom = true,
                                                    addOns = listOf(
                                                            AndroidCommerceCartProductTypeHotelRoom.AddOn(
                                                                    requestCode = it.id,
                                                                    description = it.description,
                                                                    status = ProductAddOnRequestStatus.ON_REQUEST,
                                                                    category = AndroidCommerceCartProductTypeHotelRoom.Category(
                                                                            it.categoryCode.orEmpty()
                                                                    ),
                                                                    startDate = it.startDate,
                                                                    endDate = it.endDate
                                                            )
                                                    ),
                                                    product = AndroidCommerceCartProductTypeHotelRoom.Product(
                                                            __typename = "Lookup",
                                                            androidCommerceCartProductHotelRoom = null,
                                                            androidHotelRoomNrpAddOns = null
                                                    )
                                            )
                                    )
                            )
                    )
            )
        }

        val cartAddOns = AndroidCommerceUpdateCartAddOns(
                cart = defaultData<AndroidCommerceUpdateCartAddOns.Cart>().copy(
                        androidCommerceCart = defaultData<AndroidCommerceCart>().copy(
                                itemGroups = listOf(
                                        defaultData<AndroidCommerceCart.ItemGroup>().copy(
                                                items = items
                                        )
                                )
                        )
                )
        )

        return AndroidUpdateCartAddOnsMutation.Data(
                AndroidUpdateCartAddOnsMutation.Commerce(
                        AndroidUpdateCartAddOnsMutation.Cart(
                                AndroidUpdateCartAddOnsMutation.UpdateCartAddOns(
                                        __typename = "Lookup",
                                        androidCommerceUpdateCartAddOns = cartAddOns,
                                        androidDttResponseStatus = null
                                )
                        )
                )
        )
    }

    /**
     * Convert from [RoomAddOn] to API ready add-on [CommerceCartAddOnsInput] for the DTT UXL Cart Input.
     */
    private fun RoomAddOn.toCartAddOn() = CommerceCartAddOnsInput(
            id = id.toOptional(),
            startDate = startDate.toOptional(),
            endDate = endDate.toOptional(),
            requestCode = id
    )

    /**
     * Utility function for helping to mock Cart FNA responses.
     *
     * @param appliedFNAs -- list of Pair<Date String, FNA> that the cart should be mocked to return
     *          ex. "2025-12-19" --> FreeNightAwardModel(id=...)
     */
    private fun createUpdateCartFNAsMock(
            cartMissing: Boolean = false,
            datesFNAStatus: List<Pair<String, Boolean>> = emptyList()
    ): AndroidUpdateCartRedemptionRecommendationsMutation.Data {
        val commerceCart = if (cartMissing) {
            null
        } else {
            defaultData<AndroidCommerceCart>().copy(
                    id = cartId,
                    itemGroups = listOf(
                            defaultData<AndroidCommerceCart.ItemGroup>().copy(
                                    items = generateCartItemsMock(datesFNAStatus)
                            )
                    )
            )
        }

        val updateCartRedemptionRecommendations =
                defaultData<AndroidUpdateCartRedemptionRecommendationsMutation.UpdateCartRedemptionRecommendations>().copy(
                        androidCommerceUpdateCartRedemptionRecommendationsResults = defaultData<AndroidCommerceUpdateCartRedemptionRecommendationsResults>().copy(
                                cart = defaultData<AndroidCommerceUpdateCartRedemptionRecommendationsResults.Cart>().copy(
                                        androidCommerceCart = commerceCart
                                )
                        )
                )

        return AndroidUpdateCartRedemptionRecommendationsMutation.Data(
                AndroidUpdateCartRedemptionRecommendationsMutation.Commerce(
                        AndroidUpdateCartRedemptionRecommendationsMutation.Cart(
                                updateCartRedemptionRecommendations = updateCartRedemptionRecommendations
                        )
                )
        )
    }

    private fun generateCartItemsMock(
            datesFNAStatus: List<Pair<String, Boolean>>
    ): List<AndroidCommerceCart.Item> {
        val rateDetails: List<AndroidCommerceCartProductHotelRoom.RateDetail> = when {
            else -> datesFNAStatus.map {
                defaultData<AndroidCommerceCartProductHotelRoom.RateDetail>().copy(
                        isFna = it.second,
                        startDate = it.first, // date string "2025-12-19"
                        rate = defaultData<AndroidCommerceCartProductHotelRoom.Rate>().copy(
                                androidRateAmountPoints = defaultData<AndroidRateAmountPoints>().copy(
                                        points = 10000
                                )
                        )
                )
            }
        }

        val segments = listOf(
                defaultData<AndroidCommerceCartProductTypeHotelRoom.Segment>().copy(
                        product = defaultData<AndroidCommerceCartProductTypeHotelRoom.Product>().copy(
                                androidCommerceCartProductHotelRoom = defaultData<AndroidCommerceCartProductHotelRoom>().copy(
                                        rateDetails = rateDetails
                                )
                        ),
                        isSleepingRoom = true
                )
        )

        val cartItems: List<AndroidCommerceCart.Item> = listOf(
                defaultData<AndroidCommerceCart.Item>().copy(
                        productType = defaultData<AndroidCommerceCart.ProductType>().copy(
                                androidCommerceCartProductTypeHotelRoom = defaultData<AndroidCommerceCartProductTypeHotelRoom>().copy(
                                        segments = segments
                                ),
                        )
                )
        )

        return cartItems
    }
}
