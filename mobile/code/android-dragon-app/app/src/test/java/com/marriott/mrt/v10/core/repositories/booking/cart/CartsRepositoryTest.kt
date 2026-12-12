package com.marriott.mrt.v10.core.repositories.booking.cart

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyPointsRateModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyRateModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.carts.CartBuilder
import com.marriott.mrt.v10.core.repositories.carts.CartTotalPricingMetaData
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.carts.DTTCartBuilder
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

/**
 * Unit tests for Carts Repository
 */
class CartsRepositoryTest : MarriottBaseTest() {

    private val dttCartBuilder: DTTCartBuilder = mockk()
    private val cartBuilder: CartBuilder = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk()
    private val dttBookingUtils: DTTBookingUtils = mockk()

    private val uxlMigrationStatusHeader = "header"
    private val roomAddOn = RoomAddOn(
            id = "N1",
            ordinal = "1",
            description = "Near elevator",
            categoryCode = "location",
            statusCode = "ON_REQUEST",
            startDate = "2024-11-11",
            endDate = "2024-11-13"
    )
    private val bookingModel = defaultData<BookingModel>().copy(
            reservation = defaultData<ReservationModel>().copy(
                    roomAddOns = listOf(roomAddOn)
            ),
            roomRate = defaultData<RoomRateModel>().copy(
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader
            ),
            search = defaultData<SearchModel>().copy(
                    area = defaultData<AreaModel>().copy(
                            property = defaultData<SelectedPropertyModel>().copy(
                                    propertyCode = "ABCDE"
                            )
                    ),
                    travelerDetails = defaultData<TravelerDetailsModel>().copy(
                            numberOfRooms = 1
                    )
            )
    )
    private val defaultCart = defaultData<CartModel>().copy(id = UUID.randomUUID().toString())
    private val cartWithAddOns = defaultCart.copy(roomAddons = mapOf("N1" to listOf(roomAddOn)))
    private val defaultCartMetaData =
            defaultData<CartTotalPricingMetaData>().copy(id = defaultCart.id)
    private val cartMetaDataWithAddOns =
            defaultData<CartTotalPricingMetaData>().copy(addOns = mapOf("N1" to listOf(roomAddOn)))

    private fun setupRepository() = CartsRepository(
            dttCartBuilder = dttCartBuilder,
            cartBuilder = cartBuilder,
            featureFlagRepository = featureFlagRepository,
            dttBookingUtils = dttBookingUtils
    )

    @Test
    fun `GIVEN DTT is enabled WHEN cart is created THEN only DTT calls are made`() {
        setupIsDttEnabledMocks()
        setUpDefaultCart()

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)

            // only DTT call was made
            coVerify(exactly = 1) { dttCartBuilder.buildCreateCart(bookingModel) }

            // no eAPI calls were made
            coVerify(exactly = 0) { cartBuilder.buildCreateCart(any()) }
            coVerify(exactly = 0) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }
        }
    }

    @Test
    fun `GIVEN DTT is disabled WHEN cart is created THEN only eAPI calls are made`() {
        setupIsDttEnabledMocks(isEnabled = false)
        setUpDefaultCart()

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)

            // only eAPI calls were made
            coVerify(exactly = 1) { cartBuilder.buildCreateCart(bookingModel) }
            coVerify(exactly = 1) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }

            // no DTT calls were made
            coVerify(exactly = 0) { dttCartBuilder.buildCreateCart(any()) }
        }
    }

    @Test
    fun `GIVEN DTT is enabled WHEN cart add-ons are updated THEN only DTT calls are made`() {
        setupIsDttEnabledMocks()
        setUpDefaultCart()
        coEvery {
            dttCartBuilder.buildUpdateCartAddOns(any(), any())
        } returns Either.Success(cartWithAddOns)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            repository.updateCartAddOns(bookingModel)

            // only DTT call was made
            coVerify(exactly = 1) { dttCartBuilder.buildUpdateCartAddOns(bookingModel, any()) }

            // no eAPI calls were made
            coVerify(exactly = 0) { cartBuilder.buildUpdateCartAddOns(any(), any()) }
            coVerify(exactly = 0) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }
        }
    }

    @Test
    fun `GIVEN DTT is disabled WHEN cart add-ons are updated THEN only eAPI calls are made`() {
        setupIsDttEnabledMocks(isEnabled = false)
        setUpDefaultCart()
        coEvery {
            cartBuilder.buildUpdateCartAddOns(any(), any())
        } returns Either.Success(cartMetaDataWithAddOns)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            repository.updateCartAddOns(bookingModel)

            // only eAPI calls were made
            coVerify(exactly = 1) { cartBuilder.buildUpdateCartAddOns(bookingModel, any()) }
            coVerify(exactly = 2) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }

            // no DTT calls were made
            coVerify(exactly = 0) { dttCartBuilder.buildUpdateCartAddOns(any(), any()) }
        }
    }

    @Test
    fun `GIVEN DTT is enabled WHEN cart free-night awards are updated THEN only DTT calls are made`() {
        setupIsDttEnabledMocks()
        setUpDefaultCart()
        coEvery {
            dttCartBuilder.buildUpdateCartCertificates(any(), any(), any(), any(), any(), any())
        } returns Either.Success(defaultCart)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            repository.applyCertificatesToCart(
                    cartId = defaultCart.id,
                    certificatesToUse = emptyList(),
                    booking = bookingModel
            )

            // only DTT call was made
            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartCertificates(any(), any(), any(), any(), any(), any())
            }

            // no eAPI calls were made
            coVerify(exactly = 0) {
                cartBuilder.buildUpdateCartCertificates(defaultCart.id, any(), any())
            }
            coVerify(exactly = 0) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }
        }
    }

    @Test
    fun `GIVEN DTT is disabled WHEN cart free-night awards are updated THEN only eAPI calls are made`() {
        setupIsDttEnabledMocks(isEnabled = false)
        setUpDefaultCart()
        coEvery {
            cartBuilder.buildUpdateCartCertificates(any(), any(), any())
        } returns Either.Success(defaultCartMetaData)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            repository.applyCertificatesToCart(
                    cartId = defaultCart.id,
                    certificatesToUse = emptyList(),
                    booking = bookingModel
            )

            // only eAPI calls were made
            coVerify(exactly = 1) {
                cartBuilder.buildUpdateCartCertificates(defaultCart.id, any(), any())
            }
            coVerify(exactly = 2) {
                cartBuilder.buildCartsTotalPricing(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                )
            }

            // no DTT calls were made
            coVerify(exactly = 0) {
                dttCartBuilder.buildUpdateCartCertificates(any(), any(), any(), any(), any(), any())
            }
        }
    }

    /**
     * //............................................................
     * //.DDDDDDDDDDDDDD......DDTTTTTTTTTTTTTTTT.TTTTTTTTTTTTTTTTTTT..
     * //.DDDDDDDDDDDDDDDD....DDTTTTTTTTTTTTTTTT.TTTTTTTTTTTTTTTTTTT..
     * //.DDDDDDDDDDDDDDDDD...DDTTTTTTTTTTTTTTTT.TTTTTTTTTTTTTTTTTTT..
     * //.DDDDDDDDDDDDDDDDDD..DDTTTTTTTTTTTTTTTT.TTTTTTTTTTTTTTTTTTT..
     * //.DDDDDDDDDDDDDDDDDD..DDTTTTTTTTTTTTTTTT.TTTTTTTTTTTTTTTTTTT..
     * //.DDDDD......DDDDDDD........TTTTTT.............TTTTTT.........
     * //.DDDDD.......DDDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD........DDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD.......DDDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD.......DDDDDDD.......TTTTTT.............TTTTTT.........
     * //.DDDDD......DDDDDDD........TTTTTT.............TTTTTT.........
     * //.DDDDDDDDDDDDDDDDDD........TTTTTT.............TTTTTT.........
     * //.DDDDDDDDDDDDDDDDD.........TTTTTT.............TTTTTT.........
     * //.DDDDDDDDDDDDDDDDD.........TTTTTT.............TTTTTT.........
     * //.DDDDDDDDDDDDDDDD..........TTTTTT.............TTTTTT.........
     * //.DDDDDDDDDDDDDD............TTTTTT.............TTTTTT.........
     * //.............................................................
     */

    @Test
    fun `GIVEN a booking model with an existing cart WHEN there are cart add ons to update THEN a cart model with the updated add ons should be returned`() {
        val cartWithAddOns = defaultCart.copy(roomAddons = mapOf("N1" to listOf(roomAddOn)))
        coEvery {
            dttCartBuilder.buildUpdateCartAddOns(
                    booking = bookingModel,
                    existingCart = defaultCart
            )
        } returns Either.Success(
                cartWithAddOns
        )

        setupIsDttEnabledMocks()
        setUpDefaultCart()

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            val loadingState = repository.updateCartAddOns(bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartAddOns(bookingModel, defaultCart)
            }

            loadingState.verifySuccess {
                it?.id isEqualTo defaultCart.id
                it?.roomAddons?.values?.firstOrNull()?.firstOrNull() isEqualTo bookingModel.reservation.roomAddOns.firstOrNull()
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN updating cart addons THEN an error loading state should be returned`() {
        val mockedErrorMessage = "some error message"
        coEvery {
            dttCartBuilder.buildUpdateCartAddOns(
                    booking = bookingModel,
                    existingCart = defaultCart
            )
        } returns Either.Failure(defaultData<ApiError>().copy(message = mockedErrorMessage))

        setupIsDttEnabledMocks()
        setUpDefaultCart()
        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            val loadingState = repository.updateCartAddOns(bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartAddOns(bookingModel, defaultCart)
            }

            assert(loadingState is LoadingState.Error)
            loadingState.getApiError()?.message isEqualTo mockedErrorMessage
        }
    }

    @Test
    fun `GIVEN there is no existing cart WHEN updating cart addons THEN an error loading state should be returned AND builder is never called`() {
        setupIsDttEnabledMocks()
        val repository = setupRepository()

        runTest {
            val loadingState = repository.updateCartAddOns(bookingModel)

            assert(loadingState is LoadingState.Error)
            coVerify(exactly = 0) { dttCartBuilder.buildUpdateCartAddOns(any(), any()) }
        }
    }

    @Test
    fun `GIVEN a valid cartId, certificatesToUse, and cart existing with eligibleFNAs WHEN applyCertificatesToCart is called THEN return a cart model with fna applied to nightly breakdown`() {
        val certificates = listOf(defaultData<FreeNightAwardModel>().copy(certificateKey = 42353))
        val nightlyRateModel = defaultData<NightlyRateModel>().copy(
                pointsRate = defaultData<NightlyPointsRateModel>().copy(
                        isFreeNightAward = true,
                        points = 10000
                )
        )

        val cartWithFNAsApplied = defaultCart.copy(
                eligibleFNAs = certificates,
                nightlyRates = listOf(nightlyRateModel)
        )

        // MOCKS
        setupIsDttEnabledMocks()
        coEvery { dttCartBuilder.buildCreateCart(bookingModel) } returns Either.Success(
                defaultCart.copy(eligibleFNAs = certificates)
        )
        coEvery {
            dttCartBuilder.buildUpdateCartCertificates(
                    cartId = cartWithFNAsApplied.id,
                    cartLineItemGroupId = any(),
                    certificatesToUse = certificates,
                    eligibleFNAs = certificates,
                    confirmationNumber = null,
                    cartTotalPointsWithCerts = any()
            )
        } returns Either.Success(cartWithFNAsApplied)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel).verifySuccess {
                it?.eligibleFNAs isEqualTo certificates
            }
            coVerify(exactly = 1) { dttCartBuilder.buildCreateCart(bookingModel) }

            val loadingState = repository.applyCertificatesToCart(
                    cartId = cartWithFNAsApplied.id,
                    certificatesToUse = certificates,
                    booking = bookingModel
            )
            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartCertificates(
                        cartId = cartWithFNAsApplied.id,
                        cartLineItemGroupId = any(),
                        certificatesToUse = certificates,
                        eligibleFNAs = certificates,
                        confirmationNumber = null,
                        cartTotalPointsWithCerts = any()
                )
            }
            loadingState.verifySuccess {
                it?.eligibleFNAs isEqualTo certificates
                it?.nightlyRates?.first() isEqualTo nightlyRateModel
            }
        }
    }

    @Test
    fun `GIVEN there is an DTT UXL error WHEN applyCertificatesToCart is called THEN return an error loading state`() {
        val groupId = UUID.randomUUID().toString()
        val existingCart = defaultCart.copy(lineItemGroupId = groupId)

        // mocks
        setupIsDttEnabledMocks()
        coEvery { dttCartBuilder.buildCreateCart(bookingModel) } returns Either.Success(
                existingCart
        )
        coEvery {
            dttCartBuilder.buildUpdateCartCertificates(
                    cartId = existingCart.id,
                    cartLineItemGroupId = groupId,
                    certificatesToUse = any(),
                    eligibleFNAs = any(),
                    confirmationNumber = any(),
                    cartTotalPointsWithCerts = any()
            )
        } returns Either.Failure(defaultData<ApiError>())

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            coVerify(exactly = 1) { dttCartBuilder.buildCreateCart(bookingModel) }
            val loadingState = repository.applyCertificatesToCart(
                    cartId = existingCart.id,
                    certificatesToUse = emptyList(),
                    booking = bookingModel
            )

            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartCertificates(
                        cartId = existingCart.id,
                        cartLineItemGroupId = groupId,
                        certificatesToUse = any(),
                        eligibleFNAs = any(),
                        confirmationNumber = any(),
                        cartTotalPointsWithCerts = any()
                )
            }
            coVerify(exactly = 0) { dttCartBuilder.buildDeleteCart(any()) }
            assert(loadingState is LoadingState.Error)
            assert(repository.getExistingCart() != null)
        }
    }

    @Test
    fun `GIVEN a valid booking model with room addons AND DTT is enabled WHEN creating a cart THEN a cart model with the appropriate room addons should be returned`() {
        setupIsDttEnabledMocks()
        setUpDefaultCart()

        coEvery {
            dttCartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(cartWithAddOns)

        val repository = setupRepository()

        runTest {
            val result = repository.createCart(bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(bookingModel)
            }

            result.verifySuccess {
                it?.roomAddons isEqualTo mapOf("N1" to listOf(roomAddOn))
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN creating a cart THEN an error loading state should be returned`() {
        val mockedErrorMessage = "Create cart failed"

        setupIsDttEnabledMocks()
        setUpDefaultCart()

        coEvery {
            dttCartBuilder.buildCreateCart(bookingModel)
        } returns Either.Failure(defaultData<ApiError>().copy(message = mockedErrorMessage))

        val repository = setupRepository()

        runTest {
            val loadingState = repository.createCart(bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(bookingModel)
            }

            assert(loadingState is LoadingState.Error)
            loadingState.getApiError()?.message isEqualTo mockedErrorMessage
        }
    }

    @Test
    fun `GIVEN a valid cart id WHEN calling deleteCart() THEN a success loading state should be returned`() {
        setupIsDttEnabledMocks(true)

        coEvery {
            dttCartBuilder.buildDeleteCart(defaultCart.id)
        } returns Either.Success(Unit)
        coEvery {
            dttCartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(defaultCart)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(bookingModel)
            }

            assert(repository.cartFlow.first() != null)

            val loadingState = repository.deleteCart(defaultCart.id, bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildDeleteCart(defaultCart.id)
            }

            coVerify(exactly = 0) {
                dttCartBuilder.buildUpdateCartCertificates(any(), any(), any(), any(), any(), any())
            }

            assert(loadingState is LoadingState.Success)
            assert(repository.cartFlow.first() == null)
        }
    }

    @Test
    fun `GIVEN an FNA is applied in the booking model WHEN calling deleteCart() THEN buildUpdateCartCertificates() should be called`() {
        val fnaModel = defaultData<FreeNightAwardModel>()
        val fnaBookingModel = bookingModel.copy(
                reservation = bookingModel.reservation.copy(appliedCertificates = listOf(fnaModel))
        )
        setupIsDttEnabledMocks()

        coEvery {
            dttCartBuilder.buildDeleteCart(defaultCart.id)
        } returns Either.Success(Unit)
        coEvery {
            dttCartBuilder.buildUpdateCartCertificates(defaultCart.id, any(), any(), any(), any(), any())
        } returns Either.Success(defaultData<CartModel>())
        coEvery {
            dttCartBuilder.buildCreateCart(fnaBookingModel)
        } returns Either.Success(defaultCart)
        coEvery { dttBookingUtils.isDTTEnabled(fnaBookingModel) } returns true

        val repository = setupRepository()

        runTest {
            repository.createCart(fnaBookingModel)
            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(fnaBookingModel)
            }

            assert(repository.cartFlow.first() != null)

            val loadingState = repository.deleteCart(defaultCart.id, fnaBookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildDeleteCart(defaultCart.id)
            }

            coVerify(exactly = 1) {
                dttCartBuilder.buildUpdateCartCertificates(defaultCart.id, any(), any(), any(), any(), any())
            }

            assert(loadingState is LoadingState.Success)
            assert(repository.cartFlow.first() == null)
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN calling deleteCart() THEN a failure loading state should be returned`() {
        val errorMessage = "Failed to delete cart"
        setupIsDttEnabledMocks(true)

        coEvery {
            dttCartBuilder.buildDeleteCart(defaultCart.id)
        } returns Either.Failure(ApiError(errorMessage))
        coEvery {
            dttCartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(defaultCart)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(bookingModel)
            }

            assert(repository.cartFlow.first() != null)

            val loadingState = repository.deleteCart(defaultCart.id, bookingModel)

            coVerify(exactly = 1) {
                dttCartBuilder.buildDeleteCart(defaultCart.id)
            }

            coVerify(exactly = 0) {
                dttCartBuilder.buildUpdateCartCertificates(any(), any(), any(), any(), any(), any())
            }

            assert(loadingState is LoadingState.Error)
            assert(repository.cartFlow.first() == null)
            loadingState.getApiError()?.message isEqualTo errorMessage
        }
    }

    @Test
    fun `GIVEN there is an existing cart WHEN abandonCart() is called THEN the cart state flow should be cleared`() {
        setupIsDttEnabledMocks()
        coEvery {
            dttCartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(defaultCart)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            coVerify(exactly = 1) {
                dttCartBuilder.buildCreateCart(bookingModel)
            }

            assert(repository.cartFlow.first() != null)

            repository.abandonCart()

            assert(repository.cartFlow.first() == null)
        }
    }

    /**
     * //....................................................................
     * //.........................AAAAAAA.........PPPPPPPPPPPPPP......IIIII..
     * //.........................AAAAAAAA........PPPPPPPPPPPPPPPP....IIIII..
     * //.........................AAAAAAAA........PPPPPPPPPPPPPPPPP...IIIII..
     * //........................AAAAAAAAA........PPPPPPPPPPPPPPPPP...IIIII..
     * //........................AAAAAAAAAA.......PPPPPPPPPPPPPPPPP...IIIII..
     * //.....eeeeeeee..........AAAAAAAAAAA.......PPPPPP.....PPPPPPP..IIIII..
     * //....eeeeeeeeeee........AAAAAAAAAAA.......PPPPPP......PPPPPP..IIIII..
     * //...eeeeeeeeeeeee.......AAAAAAAAAAAA......PPPPPP......PPPPPP..IIIII..
     * //..eeeeeeeeeeeeee......AAAAAA.AAAAAA......PPPPPP.....PPPPPPP..IIIII..
     * //..eeeeeeeeeeeeeee.....AAAAAA.AAAAAA......PPPPPP...PPPPPPPPP..IIIII..
     * //.eeeeeee...eeeeee.....AAAAAA..AAAAAA.....PPPPPPPPPPPPPPPPP...IIIII..
     * //.eeeeee....eeeeee....AAAAAA...AAAAAA.....PPPPPPPPPPPPPPPPP...IIIII..
     * //.eeeeeeeeeeeeeeee....AAAAAA...AAAAAAA....PPPPPPPPPPPPPPPP....IIIII..
     * //.eeeeeeeeeeeeeeee....AAAAAAAAAAAAAAAA....PPPPPPPPPPPPPPP.....IIIII..
     * //.eeeeeeeeeeeeeeee...AAAAAAAAAAAAAAAAA....PPPPPPPPPPPP........IIIII..
     * //.eeeeeeeeeeeeeeee...AAAAAAAAAAAAAAAAAA...PPPPPP..............IIIII..
     * //.eeeeee.............AAAAAAAAAAAAAAAAAA...PPPPPP..............IIIII..
     * //.eeeeeee...eeeeee..AAAAAAAAAAAAAAAAAAA...PPPPPP..............IIIII..
     * //..eeeeeeeeeeeeeee..AAAAAA.......AAAAAAA..PPPPPP..............IIIII..
     * //..eeeeeeeeeeeeeee.AAAAAAA........AAAAAA..PPPPPP..............IIIII..
     * //...eeeeeeeeeeeee..AAAAAAA........AAAAAA..PPPPPP..............IIIII..
     * //....eeeeeeeeeee...AAAAAA.........AAAAAAA.PPPPPP..............IIIII..
     * //......eeeeeee.......................................................
     * //....................................................................
     */

    @Suppress("LongMethod")
    @Test
    fun `GIVEN a valid cartId, certificatesToUse and booking model exists with an existing cart with eligibleFNAs WHEN applyCertificatesToCart is called THEN return a cart model with empty nightly rate`() {
        val certificates = listOf(defaultData<FreeNightAwardModel>())
        val nightlyRates = emptyList<NightlyRateModel>()
        val existingCart = defaultCart.copy(
                lineItemGroupId = UUID.randomUUID().toString(),
                eligibleFNAs = certificates
        )
        val cartMetaData = defaultData<CartTotalPricingMetaData>().copy(
                // expected values
                id = existingCart.id,
                listSize = 1,
                eligibleFNAs = certificates,
        )
        setupIsDttEnabledMocks(isEnabled = false)
        setUpFNACartForEapi(existingCart, cartMetaData)

        coEvery {
            cartBuilder.buildCartsTotalPricing(
                    cartId = existingCart.id,
                    itemId = any(),
                    eligibleFNAs = certificates,
                    addOns = any(),
                    nonRoomProducts = any()
            )
        } returns Either.Success(existingCart.copy(nightlyRates = nightlyRates))
        coEvery {
            cartBuilder.buildUpdateCartCertificates(
                    cartId = existingCart.id,
                    certificatesToUse = certificates,
                    eligibleFNAs = certificates
            )
        } returns Either.Success(cartMetaData)

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            val loadingState = repository.applyCertificatesToCart(
                    cartId = existingCart.id,
                    certificatesToUse = certificates,
                    booking = bookingModel
            )

            coVerify(exactly = 1) { cartBuilder.buildCreateCart(bookingModel) }
            coVerify(exactly = 2) {
                cartBuilder.buildCartsTotalPricing(
                        cartId = existingCart.id,
                        itemId = any(),
                        eligibleFNAs = cartMetaData.eligibleFNAs,
                        addOns = cartMetaData.addOns,
                        nonRoomProducts = cartMetaData.nonRoomProducts
                )
            }
            coVerify(exactly = 1) {
                cartBuilder.buildUpdateCartCertificates(
                        cartId = existingCart.id,
                        certificatesToUse = certificates,
                        eligibleFNAs = certificates,
                )
            }
            loadingState.verifySuccess {
                it?.nightlyRates?.isEmpty()
            }
        }
    }

    @Test
    fun `GIVEN there is an api error WHEN applyCertificatesToCart is called THEN return an error loading state`() {
        val existingCart = defaultCart.copy(
                lineItemGroupId = UUID.randomUUID().toString()
        )

        val cartMetaData = defaultData<CartTotalPricingMetaData>().copy( // expected values
                id = existingCart.id
        )

        setupIsDttEnabledMocks(isEnabled = false)
        setUpFNACartForEapi(existingCart, cartMetaData)

        coEvery {
            cartBuilder.buildUpdateCartCertificates(
                    cartId = existingCart.id,
                    certificatesToUse = any(),
                    eligibleFNAs = any(),
            )
        } returns Either.Failure(defaultData<ApiError>())

        val repository = setupRepository()

        runTest {
            repository.createCart(bookingModel)
            val loadingState = repository.applyCertificatesToCart(
                    cartId = existingCart.id,
                    certificatesToUse = emptyList(),
                    booking = bookingModel
            )

            coVerify(exactly = 1) {
                cartBuilder.buildUpdateCartCertificates(
                        cartId = existingCart.id,
                        certificatesToUse = any(),
                        eligibleFNAs = any(),
                )
            }
            coVerify(exactly = 1) {
                cartBuilder.buildCreateCart(bookingModel)
            }
            coVerify(exactly = 1) {
                cartBuilder.buildCartsTotalPricing(
                        cartId = cartMetaData.id,
                        itemId = any(),
                        eligibleFNAs = cartMetaData.eligibleFNAs,
                        addOns = cartMetaData.addOns,
                        nonRoomProducts = cartMetaData.nonRoomProducts
                )
            }
            assert(loadingState is LoadingState.Error)
            assert(repository.getExistingCart() != null)
        }
    }

    /**
     * Sets up the cart mocks to successfully return a default cart for both DTT and eAPI.
     */
    private fun setUpDefaultCart() {
        // DTT default mocks
        coEvery { dttCartBuilder.buildCreateCart(bookingModel) } returns Either.Success(defaultCart)
        coEvery { dttCartBuilder.buildDeleteCart(defaultCart.id) } returns Either.Success(Unit)

        // eAPI default mocks
        coEvery {
            cartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(defaultCartMetaData)
        coEvery {
            cartBuilder.buildCartsTotalPricing(any(), any(), any(), any(), any())
        } returns Either.Success(defaultCart)
        coEvery { cartBuilder.buildDeleteCart(defaultCart.id) } returns Either.Success(Unit)
    }

    private fun setupIsDttEnabledMocks(isEnabled: Boolean = true) {
        // NOTE: isDTTEligible is now private, cannot be mocked via mockk
        coEvery {
            dttBookingUtils.isDTTEnabled(
                    bookingModel.propertyCode.orEmpty(),
                    FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
            )
        } returns isEnabled
        coEvery { dttBookingUtils.isDTTEnabled(bookingModel) } returns isEnabled
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS)
        } returns isEnabled
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
            )
        } returns isEnabled
    }

    /**
     * Returns a default cart for eAPI that uses the [cartMetaData] and returns [cart].
     */
    private fun setUpFNACartForEapi(
            cart: CartModel,
            cartMetaData: CartTotalPricingMetaData,
    ) {
        coEvery {
            cartBuilder.buildCreateCart(bookingModel)
        } returns Either.Success(cartMetaData)
        coEvery {
            cartBuilder.buildCartsTotalPricing(
                    cartId = cart.id,
                    itemId = any(),
                    eligibleFNAs = cartMetaData.eligibleFNAs,
                    addOns = cartMetaData.addOns,
                    nonRoomProducts = cartMetaData.nonRoomProducts
            )
        } returns Either.Success(cart)
        coEvery {
            cartBuilder.buildDeleteCart(cart.id)
        } returns Either.Success(Unit)
    }
}
