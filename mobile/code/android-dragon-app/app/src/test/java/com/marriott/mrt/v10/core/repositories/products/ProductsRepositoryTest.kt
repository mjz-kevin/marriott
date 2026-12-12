package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.daos.products.ProductExtrasDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductRateDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductTermsDao
import com.marriott.mrt.v10.core.persistence.daos.room_details.RoomProductDetailsDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import io.mockk.CapturingSlot
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.UUID

class ProductsRepositoryTest : MarriottBaseTest() {

    private val productTermsDao: ProductTermsDao = mockk()
    private val productTermsBuilder: ProductTermsBuilder = mockk()
    private val dttProductTermsBuilder: DTTProductTermsBuilder = mockk()
    private val productExtrasDao: ProductExtrasDao = mockk()
    private val productExtrasBuilder: ProductExtrasBuilder = mockk()
    private val dttProductExtrasBuilder: DTTProductExtrasBuilder = mockk()
    private val productRateDetailsDao: ProductRateDetailsDao = mockk()
    private val productRateDetailsBuilder: ProductRateDetailsBuilder = mockk()
    private val roomProductDetailsDao: RoomProductDetailsDao = mockk()
    private val roomProductDetailsBuilder: RoomProductDetailsBuilder = mockk()
    private val dttRoomProductDetailsBuilder: DTTRoomProductDetailsBuilder = mockk()
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk()
    private val propertyId: String = "WASSV"

    private fun setupRepository() = ProductsRepository(
            productTermsDao = productTermsDao,
            dttProductTermsBuilder = dttProductTermsBuilder,
            productExtrasDao = productExtrasDao,
            productExtrasBuilder = productExtrasBuilder,
            dttProductExtrasBuilder = dttProductExtrasBuilder,
            productRateDetailsDao = productRateDetailsDao,
            productRateDetailsBuilder = productRateDetailsBuilder,
            roomProductDetailsDao = roomProductDetailsDao,
            roomProductDetailsBuilder = roomProductDetailsBuilder,
            dttRoomProductDetailsBuilder = dttRoomProductDetailsBuilder,
            mrtModelStateManager = mrtModelStateManager,
            dttBookingUtils = dttBookingUtils
    )

    @Before
    fun setupTest() {
        coEvery { dttBookingUtils.isDTTEnabled(any(), any()) } returns true
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true
    }

    @Test
    fun `GIVEN productId input is valid AND exist WHEN getFreshProductRateDetails() is executed THEN return a successful productRateDetails model`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val amountList = listOf(4)
        val expected = setupRateDetails(productId = productId, amountList = amountList)

        val repository = setupRepository()

        runTest {
            // When
            val result: LoadingState<ProductRateDetailsModel> =
                    repository.getFreshProductRateDetails(productId)

            // Then
            coVerify { productRateDetailsDao.insert(expected.addDefaultModelData()) }
            coVerify { productRateDetailsBuilder.buildProductRateDetails(productId) }

            result.isSuccess.isTrue()
            result.value()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual.rateSegments isEqualTo expected.rateSegments
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.successValue() != null)
            }
            result isEqualTo LoadingState.Success(expected)
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid OR does NOT exist OR error fetching rate details WHEN getFreshProductRateDetails() is executed THEN return a failure with APIError`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val apiError = defaultData<ApiError>().copy(message = "abc")
        setupRateDetails(productId = productId, apiError = apiError)

        val repository = setupRepository()

        runTest {
            // When
            val result: LoadingState<ProductRateDetailsModel> =
                    repository.getFreshProductRateDetails(productId)

            // Then
            coVerify { productRateDetailsBuilder.buildProductRateDetails(productId) }

            result.isError.isTrue()
            result.getApiError() isEqualTo apiError
            assert(result.value() == null)
            result isEqualTo LoadingState.Error(value = null, error = apiError)
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productRateDetails is NOT cached WHEN getProductRateDetails() is executed THEN return a successful productRateDetails model from builder`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val amountList = listOf(4)
        val modelLambdaCapture = slot<() -> Flow<ProductRateDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductRateDetailsModel?) -> Either<ProductRateDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductRateDetailsModel) -> Unit>()
        val expected = setupRateDetails(
                productId = productId,
                amountList = amountList,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductRateDetailsModel> =
                    repository.getProductRateDetails(productId)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit

            coVerify {
                productRateDetailsDao.getProductRateDetailsFlow(productId)
                productRateDetailsDao.insert(expected)
                productRateDetailsBuilder.buildProductRateDetails(productId)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual.rateSegments isEqualTo expected.rateSegments
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productRateDetails is cached WHEN getProductRateDetails() is executed THEN return a successful productRateDetails model from dao`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val amountList = listOf(4)
        val modelLambdaCapture = slot<() -> Flow<ProductRateDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductRateDetailsModel?) -> Either<ProductRateDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductRateDetailsModel) -> Unit>()
        val expected = setupRateDetails(
                productId = productId,
                amountList = amountList,
                isCached = true,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductRateDetailsModel> =
                    repository.getProductRateDetails(productId)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                productRateDetailsBuilder.buildProductRateDetails(any())
                productRateDetailsDao.insert(expected)
            }
            coVerify {
                productRateDetailsDao.getProductRateDetailsFlow(productId)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual.rateSegments isEqualTo expected.rateSegments
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid AND does NOT exist OR error fetching rate details WHEN getProductRateDetails() is executed THEN return a failure with APIError`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val apiError = defaultData<ApiError>().copy(message = "abc")
        val modelLambdaCapture = slot<() -> Flow<ProductRateDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductRateDetailsModel?) -> Either<ProductRateDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductRateDetailsModel) -> Unit>()
        setupRateDetails(
                productId = productId,
                apiError = apiError,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductRateDetailsModel> =
                    repository.getProductRateDetails(productId)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Failure(apiError)

            coVerify(exactly = 0) {
                productRateDetailsDao.insert(defaultData<ProductRateDetailsModel>())
            }
            coVerify {
                productRateDetailsDao.getProductRateDetailsFlow(productId)
                productRateDetailsBuilder.buildProductRateDetails(productId)
            }

            result.currentValue.let {
                it.isError.isTrue()
                it.getApiError() isEqualTo apiError
                assert(it.value() == null)
                it isEqualTo LoadingState.Error(value = null, error = apiError)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND roomProductDetails is not cached WHEN getRoomProductDetails() is executed THEN return a successful roomProductDetails model from builder`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val descriptions = listOf("abc", "def", "ghi")
        val modelLambdaCapture = slot<() -> Flow<RoomProductDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (RoomProductDetailsModel?) -> Either<RoomProductDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (RoomProductDetailsModel) -> Unit>()
        val expected = setupRoomProductDetails(
                productId = productId,
                descriptions = descriptions,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )
        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<RoomProductDetailsModel> =
                    repository.getRoomProductDetails(propertyId, productId)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit

            coVerify {
                roomProductDetailsDao.getRoomProductDetailsFlow(productId)
                dttRoomProductDetailsBuilder.buildRoomProductDetails(productId)
                roomProductDetailsDao.insert(expected)
            }
            coVerify(exactly = 0) { roomProductDetailsBuilder.buildRoomProductDetails(any()) }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual.roomDescriptionList isEqualTo expected.roomDescriptionList
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND roomProductDetails is cached WHEN getRoomProductDetails() is executed THEN return a successful roomProductDetails model from dao`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val descriptions = listOf("abc", "def", "ghi")
        val modelLambdaCapture = slot<() -> Flow<RoomProductDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (RoomProductDetailsModel?) -> Either<RoomProductDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (RoomProductDetailsModel) -> Unit>()
        val expected = setupRoomProductDetails(
                productId = productId,
                descriptions = descriptions,
                isCached = true,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )
        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<RoomProductDetailsModel> =
                    repository.getRoomProductDetails(propertyId, productId)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                dttRoomProductDetailsBuilder.buildRoomProductDetails(productId)
                roomProductDetailsBuilder.buildRoomProductDetails(productId)
                roomProductDetailsDao.insert(expected)
            }
            coVerify {
                roomProductDetailsDao.getRoomProductDetailsFlow(productId)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual.roomDescriptionList isEqualTo expected.roomDescriptionList
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid AND does NOT exist OR error fetching room details WHEN getRoomProductDetails() is executed THEN return a failure with APIError`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val apiError = defaultData<ApiError>().copy(message = "abc")

        val modelLambdaCapture = slot<() -> Flow<RoomProductDetailsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (RoomProductDetailsModel?) -> Either<RoomProductDetailsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (RoomProductDetailsModel) -> Unit>()
        setupRoomProductDetails(
                productId = productId,
                apiError = apiError,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )
        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<RoomProductDetailsModel> =
                    repository.getRoomProductDetails(propertyId, productId)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Failure(apiError)

            coVerify(exactly = 0) {
                roomProductDetailsDao.insert(defaultData<RoomProductDetailsModel>())
                roomProductDetailsBuilder.buildRoomProductDetails(any())
            }
            coVerify {
                roomProductDetailsDao.getRoomProductDetailsFlow(productId)
                dttRoomProductDetailsBuilder.buildRoomProductDetails(productId)
            }

            result.currentValue.let {
                it.isError.isTrue()
                it.getApiError() isEqualTo apiError
                assert(it.value() == null)
                it isEqualTo LoadingState.Error(value = null, error = apiError)
            }
        }
    }

    @Test
    fun `GIVEN product details exist WHEN clearCaches() is executed THEN clear all the product details from the dao`() {
        // Given
        val repository = setupRepository()
        coEvery { productRateDetailsDao.clearProductRateDetails() } returns Unit
        coEvery { productTermsDao.clearProductTerms() } returns Unit
        coEvery { productExtrasDao.clearProductExtras() } returns Unit

        runTest {
            // When
            repository.clearCaches()

            // Then
            coVerify { productRateDetailsDao.clearProductRateDetails() }
            coVerify { productTermsDao.clearProductTerms() }
            coVerify { productExtrasDao.clearProductExtras() }
        }
    }

    @Test
    fun `GIVEN forceRefresh is false WHEN observeProducts() is called THEN return observe() with hasExpired set as cachePolicyFifteenMinutes`() {
        // Given
        val forceRefresh = false
        val mrtModelState: MRTModelState<ProductRateDetailsModel> = mockk()

        every {
            mrtModelState.observe(any(), any())
        } returns flowOf()

        runTest {
            // When
            mrtModelState.observeProducts(forceRefresh)

            // Then
            coVerify {
                mrtModelState.observe(cachePolicyFifteenMinutes, cachePolicyFifteenMinutes)
            }
        }
    }

    @Test
    fun `GIVEN forceRefresh is true WHEN observeProducts() is called THEN return observe() with hasExpired set as cachePolicyNoCache`() {
        // Given
        val forceRefresh = true
        val mrtModelState: MRTModelState<ProductRateDetailsModel> = mockk()

        every {
            mrtModelState.observe(any(), any())
        } returns flowOf()

        runTest {
            // When
            mrtModelState.observeProducts(forceRefresh)

            // Then
            coVerify {
                mrtModelState.observe(cachePolicyNoCache, cachePolicyFifteenMinutes)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productTerms is NOT cached WHEN getProductTerms() is executed THEN return a successful productTerms model from builder`() {
        // Given
        val productId = UUID.randomUUID().toString()
        val modelLambdaCapture = slot<() -> Flow<ProductTermsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductTermsModel?) -> Either<ProductTermsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductTermsModel) -> Unit>()

        val expected = setupProductTerms(
                productId = productId,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductTermsModel> =
                    repository.getProductTerms(productId)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit

            coVerify {
                productTermsDao.getProductTermsFlow(productId)
                productTermsDao.insert(expected)
                dttProductTermsBuilder.buildProductTerms(productId)
            }
            coVerify(exactly = 0) { productTermsBuilder.buildProductTerms(any()) }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productTerms is cached WHEN getProductTerms() is executed THEN return a successful productTerms model from dao`() {
        // Given
        val productId = UUID.randomUUID().toString()
        val modelLambdaCapture = slot<() -> Flow<ProductTermsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductTermsModel?) -> Either<ProductTermsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductTermsModel) -> Unit>()

        val expected = setupProductTerms(
                productId = productId,
                isCached = true,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductTermsModel> =
                    repository.getProductTerms(productId)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                dttProductTermsBuilder.buildProductTerms(productId)
                productTermsBuilder.buildProductTerms(any())
                productTermsDao.insert(expected)
            }
            coVerify {
                productTermsDao.getProductTermsFlow(productId)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid AND does NOT exist OR error fetching rate details WHEN getProductTerms() is executed THEN return a failure with APIError`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val apiError = defaultData<ApiError>().copy(message = "Server Error")
        val modelLambdaCapture = slot<() -> Flow<ProductTermsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductTermsModel?) -> Either<ProductTermsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductTermsModel) -> Unit>()

        setupProductTerms(
                productId = productId,
                apiError = apiError,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductTermsModel> = repository.getProductTerms(productId)

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Failure(apiError)

            coVerify(exactly = 0) {
                productTermsDao.insert(defaultData<ProductTermsModel>())
                productTermsBuilder.buildProductTerms(any())
            }
            coVerify {
                productTermsDao.getProductTermsFlow(productId)
                dttProductTermsBuilder.buildProductTerms(productId)
            }

            result.currentValue.let {
                it.isError.isTrue()
                it.getApiError() isEqualTo apiError
                assert(it.value() == null)
                it isEqualTo LoadingState.Error(value = null, error = apiError)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productExtras is NOT cached WHEN getProductExtras() is executed THEN return a successful productExtras model from builder`() {
        // Given
        val productId = UUID.randomUUID().toString()
        val modelLambdaCapture = slot<() -> Flow<ProductExtrasModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductExtrasModel?) -> Either<ProductExtrasModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductExtrasModel) -> Unit>()

        val expected = setupProductExtras(
                productId = productId,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductExtrasModel> = repository.getProductExtras(
                    productId,
                    propertyId
            )

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit

            coVerify {
                productExtrasDao.getProductExtrasFlow(productId)
                productExtrasDao.insert(expected)
                dttProductExtrasBuilder.buildProductExtras(productId, propertyId)
            }
            coVerify(exactly = 0) { productExtrasBuilder.buildProductExtras(any(), any()) }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is valid AND exists AND productExtras is cached WHEN getProductExtras() is executed THEN return a successful productExtras model from dao`() {
        // Given
        val productId = UUID.randomUUID().toString()
        val modelLambdaCapture = slot<() -> Flow<ProductExtrasModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductExtrasModel?) -> Either<ProductExtrasModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductExtrasModel) -> Unit>()

        val expected = setupProductExtras(
                productId = productId,
                isCached = true,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductExtrasModel> = repository.getProductExtras(
                    productId,
                    propertyId
            )

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                dttProductExtrasBuilder.buildProductExtras(productId, propertyId)
                productExtrasDao.insert(expected)
                productExtrasBuilder.buildProductExtras(any(), any())
            }
            coVerify {
                productExtrasDao.getProductExtrasFlow(productId)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.productId isEqualTo expected.productId
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN productId input is NOT valid AND does NOT exist OR error fetching rate details WHEN getProductExtras() is executed THEN return a failure with APIError`() {
        // Given
        val productId: String = UUID.randomUUID().toString()
        val apiError = defaultData<ApiError>().copy(message = "Server Error")
        val modelLambdaCapture = slot<() -> Flow<ProductExtrasModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (ProductExtrasModel?) -> Either<ProductExtrasModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ProductExtrasModel) -> Unit>()

        setupProductExtras(
                productId = productId,
                apiError = apiError,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<ProductExtrasModel> = repository.getProductExtras(
                    productId,
                    propertyId
            )

            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Failure(apiError)

            coVerify(exactly = 0) {
                productExtrasDao.insert(defaultData<ProductExtrasModel>())
                productExtrasBuilder.buildProductExtras(any(), any())
            }
            coVerify {
                productExtrasDao.getProductExtrasFlow(productId)
                dttProductExtrasBuilder.buildProductExtras(productId, propertyId)
            }

            result.currentValue.let {
                it.isError.isTrue()
                it.getApiError() isEqualTo apiError
                assert(it.value() == null)
                it isEqualTo LoadingState.Error(value = null, error = apiError)
            }
        }
    }

    private fun setupRateDetails(
            productId: String,
            amountList: List<Int> = emptyList(),
            apiError: ApiError? = null,
            isCached: Boolean = false,
            modelLambdaCapture: CapturingSlot<() -> Flow<ProductRateDetailsModel>>? = null,
            modelBuilderLambdaCapture: CapturingSlot<
                    suspend (ProductRateDetailsModel?)
                    -> Either<ProductRateDetailsModel, ApiError>
                    >? = null,
            persistLambdaCapture: CapturingSlot<suspend (ProductRateDetailsModel) -> Unit>? = null
    ): ProductRateDetailsModel {
        val rateSegments: List<RateSegment> = amountList.map { createRateSegment(it) }
        val productRateDetails = defaultData<ProductRateDetailsModel>().copy(
                productId = productId,
                rateSegments = rateSegments
        )

        // Model State
        val productRateDetailsModelState: MRTModelState<ProductRateDetailsModel> = mockk()
        every { productRateDetailsModelState.observe(any(), any()) } returns flowOf(
                if (apiError == null) {
                    LoadingState.Success(productRateDetails)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        )
        every { productRateDetailsModelState.currentValue } returns
                if (apiError == null) {
                    LoadingState.Success(productRateDetails)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }

        if (modelLambdaCapture != null && modelBuilderLambdaCapture != null && persistLambdaCapture != null) {
            every {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            } returns productRateDetailsModelState
        }

        // DAO
        coEvery {
            productRateDetailsDao.getProductRateDetailsFlow(productId)
        } returns if (isCached) {
            flowOf(productRateDetails)
        } else {
            flowOf(null)
        }

        if (!isCached) {
            coEvery {
                productRateDetailsDao.insert(productRateDetails)
            } returns Unit

            // Builder
            coEvery {
                productRateDetailsBuilder.buildProductRateDetails(productId)
            } returns if (apiError == null) {
                Either.Success(productRateDetails)
            } else {
                Either.Failure(apiError)
            }
        }

        return productRateDetails
    }

    private fun setupRoomProductDetails(
            productId: String,
            descriptions: List<String> = emptyList(),
            apiError: ApiError? = null,
            isCached: Boolean = false,
            modelLambdaCapture: CapturingSlot<() -> Flow<RoomProductDetailsModel>>? = null,
            modelBuilderLambdaCapture: CapturingSlot<
                    suspend (RoomProductDetailsModel?)
                    -> Either<RoomProductDetailsModel, ApiError>
                    >? = null,
            persistLambdaCapture: CapturingSlot<suspend (RoomProductDetailsModel) -> Unit>? = null
    ): RoomProductDetailsModel {
        val roomProductDetails = RoomProductDetailsModel(
                productId = productId,
                roomDescriptionList = descriptions.map { RoomFeature(it, descriptions) }
        )

        // Model State
        val roomProductDetailsModelState: MRTModelState<RoomProductDetailsModel> = mockk()
        every { roomProductDetailsModelState.observe(any(), any()) } returns flowOf(
                if (apiError == null) {
                    LoadingState.Success(roomProductDetails)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        )
        every { roomProductDetailsModelState.currentValue } returns
                if (apiError == null) {
                    LoadingState.Success(roomProductDetails)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        if (modelLambdaCapture != null && modelBuilderLambdaCapture != null && persistLambdaCapture != null) {
            every {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            } returns roomProductDetailsModelState
        }

        // DAO
        coEvery {
            roomProductDetailsDao.getRoomProductDetailsFlow(productId)
        } returns if (isCached) {
            flowOf(roomProductDetails)
        } else {
            flowOf(null)
        }

        if (!isCached) {
            coEvery {
                roomProductDetailsDao.insert(roomProductDetails)
            } returns Unit

            // Builder
            coEvery {
                dttRoomProductDetailsBuilder.buildRoomProductDetails(productId)
            } returns if (apiError == null) {
                Either.Success(roomProductDetails)
            } else {
                Either.Failure(apiError)
            }
        }

        return roomProductDetails
    }

    private fun setupProductTerms(
            productId: String,
            apiError: ApiError? = null,
            isCached: Boolean = false,
            modelLambdaCapture: CapturingSlot<() -> Flow<ProductTermsModel>>? = null,
            modelBuilderLambdaCapture: CapturingSlot<
                    suspend (ProductTermsModel?)
                    -> Either<ProductTermsModel, ApiError>
                    >? = null,
            persistLambdaCapture: CapturingSlot<suspend (ProductTermsModel) -> Unit>? = null
    ): ProductTermsModel {
        val productTerms = defaultData<ProductTermsModel>().copy(
                productId = productId
        )

        // Model State
        val productTermsModelState: MRTModelState<ProductTermsModel> = mockk()
        every { productTermsModelState.observe(any(), any()) } returns flowOf(
                if (apiError == null) {
                    LoadingState.Success(productTerms)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        )
        every { productTermsModelState.currentValue } returns
                if (apiError == null) {
                    LoadingState.Success(productTerms)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        if (modelLambdaCapture != null && modelBuilderLambdaCapture != null && persistLambdaCapture != null) {
            every {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            } returns productTermsModelState
        }

        // DAO
        coEvery {
            productTermsDao.getProductTermsFlow(productId)
        } returns if (isCached) {
            flowOf(productTerms)
        } else {
            flowOf(null)
        }

        if (!isCached) {
            coEvery {
                productTermsDao.insert(productTerms)
            } returns Unit

            // Builder
            coEvery {
                dttProductTermsBuilder.buildProductTerms(productId)
            } returns if (apiError == null) {
                Either.Success(productTerms)
            } else {
                Either.Failure(apiError)
            }
        }

        return productTerms
    }

    private fun setupProductExtras(
            productId: String,
            apiError: ApiError? = null,
            isCached: Boolean = false,
            modelLambdaCapture: CapturingSlot<() -> Flow<ProductExtrasModel>>? = null,
            modelBuilderLambdaCapture: CapturingSlot<
                    suspend (ProductExtrasModel?)
                    -> Either<ProductExtrasModel, ApiError>
                    >? = null,
            persistLambdaCapture: CapturingSlot<suspend (ProductExtrasModel) -> Unit>? = null
    ): ProductExtrasModel {
        val productExtras = defaultData<ProductExtrasModel>().copy(
                productId = productId
        )

        // Model State
        val productExtrasModelState: MRTModelState<ProductExtrasModel> = mockk()
        every { productExtrasModelState.observe(any(), any()) } returns flowOf(
                if (apiError == null) {
                    LoadingState.Success(productExtras)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        )
        every { productExtrasModelState.currentValue } returns
                if (apiError == null) {
                    LoadingState.Success(productExtras)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        if (modelLambdaCapture != null && modelBuilderLambdaCapture != null && persistLambdaCapture != null) {
            every {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            } returns productExtrasModelState
        }

        // DAO
        coEvery {
            productExtrasDao.getProductExtrasFlow(productId)
        } returns if (isCached) {
            flowOf(productExtras)
        } else {
            flowOf(null)
        }

        if (!isCached) {
            coEvery {
                productExtrasDao.insert(productExtras)
            } returns Unit

            // Builder
            coEvery {
                dttProductExtrasBuilder.buildProductExtras(productId, propertyId)
            } returns if (apiError == null) {
                Either.Success(productExtras)
            } else {
                Either.Failure(apiError)
            }
        }

        return productExtras
    }

    private fun createRateSegment(amount: Int): RateSegment {
        return defaultData<RateSegment>().copy(
                startDate = "",
                rateProductAmount = RatePrice(
                        localCurrency = "USD",
                        originCurrency = "USD",
                        originValue = formatToDecimalPlaces(
                                amount * 10000,
                                2
                        ),
                        localValue = formatToDecimalPlaces(
                                amount * 10000,
                                2
                        ),
                        code = "USD",
                        description = "USD"
                )
        )
    }
}
