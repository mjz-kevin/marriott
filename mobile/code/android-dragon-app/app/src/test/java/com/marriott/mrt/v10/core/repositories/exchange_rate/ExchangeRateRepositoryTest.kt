package com.marriott.mrt.v10.core.repositories.exchange_rate

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateDao
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateSetDao
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateSetModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateUsdModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ExchangeRateRepositoryTest : MarriottBaseTest() {

    private val exchangeRateDao: ExchangeRateDao = mockk()
    private val exchangeRateSetDao: ExchangeRateSetDao = mockk()
    private val exchangeRateBuilder: ExchangeRateBuilder = mockk()
    private val gqlExchangeRateBuilder: GQLExchangeRateBuilder = mockk()
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    private fun setupRepository() = ExchangeRateRepository(
            exchangeRateDao = exchangeRateDao,
            exchangeRateSetDao = exchangeRateSetDao,
            exchangeRateBuilder = exchangeRateBuilder,
            gqlExchangeRateBuilder = gqlExchangeRateBuilder,
            mrtModelStateManager = mrtModelStateManager,
            featureFlagRepository = featureFlagRepository
    )

    @Before
    fun setupTest() {
        registerDefaultValue(ExchangeRateSetModel())
        registerDefaultValue(
                ExchangeRateModel(
                        destinationCurrency = "EUR",
                        exchangeRate = 1.1,
                        originCurrency = "USD"
                )
        )
        registerDefaultValue(
                ExchangeRateUsdModel(
                        destinationCurrency = "EUR",
                        exchangeRate = 110,
                        currencyDecimalPoint = 2
                )
        )
    }

    @Test
    @Suppress("LongMethod")
    fun `GIVEN no ExchangeRateSet WHEN getExchangeRate called THEN fetch gqlExchangeRateBuilder`() {
        // --- Given ---
        val destinationCurrency = "EUR"
        val originCurrency = "USD"

        val exchangeRateSetModel = defaultData<ExchangeRateSetModel>().copy(
                exchangeRates = listOf(
                        ExchangeRateUsdModel(
                                destinationCurrency = destinationCurrency,
                                exchangeRate = 110,
                                currencyDecimalPoint = 2
                        ),
                        ExchangeRateUsdModel(
                                destinationCurrency = originCurrency,
                                exchangeRate = 110,
                                currencyDecimalPoint = 2
                        )
                )
        )

        coEvery {
            exchangeRateSetDao.getExchangeRateSetFlow()
        } returns flowOf<ExchangeRateSetModel?>(null)

        coEvery { gqlExchangeRateBuilder.build() } returns Either.Success(
                exchangeRateSetModel
        )
        coEvery { exchangeRateSetDao.insert(any<ExchangeRateSetModel>()) } just Runs

        val modelLambdaCapture = slot<() -> Flow<ExchangeRateSetModel?>>()
        val builderLambdaCapture =
                slot<suspend (ExchangeRateSetModel?) -> Either<ExchangeRateSetModel, ApiError>>()

        val mockExchangeRateSetState: MRTModelState<ExchangeRateSetModel> =
                mockk(relaxed = true)
        every { mockExchangeRateSetState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(exchangeRateSetModel)
        )
        every { mockExchangeRateSetState.currentValue } returns LoadingState.Success(
                exchangeRateSetModel
        )

        every {
            mrtModelStateManager.mrtModelState(
                    model = capture(modelLambdaCapture),
                    modelBuilder = capture(builderLambdaCapture),
                    persist = any(),
                    cacheKey = any()
            )
        } returns mockExchangeRateSetState

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL
            )
        } returns true

        val repository = setupRepository()

        runTest {
            // --- When ---
            val (originResult, destinationResult) = repository.getExchangeRates(
                    originCurrency,
                    destinationCurrency
            )

            // --- Then ---
            coVerify(exactly = 1) {
                mrtModelStateManager.mrtModelState<ExchangeRateSetModel>(
                        model = any(),
                        modelBuilder = any(),
                        persist = any(),
                        cacheKey = "ExchangeRate"
                )
            }

            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            builderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(
                    exchangeRateSetModel
            )

            coVerify(exactly = 1) {
                gqlExchangeRateBuilder.build()
            }

            // - Finally, confirm the currency was found in the result
            destinationResult?.destinationCurrency isEqualTo destinationCurrency
            destinationResult?.exchangeRate isEqualTo 110
            destinationResult?.currencyDecimalPoint isEqualTo 2

            originResult?.destinationCurrency isEqualTo originCurrency
            originResult?.exchangeRate isEqualTo 110
            originResult?.currencyDecimalPoint isEqualTo 2
        }
    }

    @Test
    fun `GIVEN cached ExchangeRateSet WHEN getExchangeRate is called THEN no builder call is made`() {
        // --- Given ---
        val destinationCurrency = "JPY"
        val originCurrency = "USD"

        val exchangeRateSetModel = defaultData<ExchangeRateSetModel>().copy(
                exchangeRates = listOf(
                        ExchangeRateUsdModel(
                                destinationCurrency = originCurrency,
                                exchangeRate = 100,
                                currencyDecimalPoint = 2
                        ),
                        ExchangeRateUsdModel(
                                destinationCurrency = destinationCurrency,
                                exchangeRate = 8,
                                currencyDecimalPoint = 3
                        )
                )
        )

        // 2. DAO returns the cached model
        coEvery {
            exchangeRateSetDao.getExchangeRateSetFlow()
        } returns flowOf(exchangeRateSetModel)

        // 3. Capture lambdas in mrtModelStateManager
        val modelLambdaCapture = slot<() -> Flow<ExchangeRateSetModel?>>()
        val builderLambdaCapture =
                slot<suspend (ExchangeRateSetModel?) -> Either<ExchangeRateSetModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (ExchangeRateSetModel) -> Unit>()

        val mockExchangeRateSetState: MRTModelState<ExchangeRateSetModel> =
                mockk(relaxed = true)
        every { mockExchangeRateSetState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(exchangeRateSetModel)
        )
        every { mockExchangeRateSetState.currentValue } returns LoadingState.Success(
                exchangeRateSetModel
        )

        every {
            mrtModelStateManager.mrtModelState(
                    model = capture(modelLambdaCapture),
                    modelBuilder = capture(builderLambdaCapture),
                    persist = capture(persistLambdaCapture),
                    cacheKey = any()
            )
        } returns mockExchangeRateSetState

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL)
        } returns true

        val repository = setupRepository()

        runTest {
            // --- When ---
            val (originResult, destinationResult) = repository.getExchangeRates(
                    originCurrency,
                    destinationCurrency
            )

            // --- Then ---
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo exchangeRateSetModel

            coVerify(exactly = 0) { gqlExchangeRateBuilder.build() }
            coVerify(exactly = 0) { exchangeRateSetDao.insert(any<ExchangeRateSetModel>()) }

            destinationResult?.destinationCurrency isEqualTo destinationCurrency
            destinationResult?.exchangeRate isEqualTo 8

            originResult?.destinationCurrency isEqualTo originCurrency
            originResult?.exchangeRate isEqualTo 100
        }
    }

    @Test
    fun `GIVEN cached ExchangeRateSet does NOT contain the destination currency WHEN getExchangeRate is called THEN return null`() {
        // --- Given ---
        val exchangeRateSetModel = defaultData<ExchangeRateSetModel>().copy(
                // Some rates, but not the one we need
                exchangeRates = listOf(
                        ExchangeRateUsdModel(
                                destinationCurrency = "USD",
                                exchangeRate = 100,
                                currencyDecimalPoint = 2
                        )
                )
        )
        coEvery {
            exchangeRateSetDao.getExchangeRateSetFlow()
        } returns flowOf(exchangeRateSetModel)

        val mockExchangeRateSetState: MRTModelState<ExchangeRateSetModel> =
                mockk(relaxed = true)
        every { mockExchangeRateSetState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(exchangeRateSetModel)
        )
        every { mockExchangeRateSetState.currentValue } returns LoadingState.Success(
                exchangeRateSetModel
        )

        every {
            mrtModelStateManager.mrtModelState<ExchangeRateSetModel>(
                    model = any(),
                    modelBuilder = any(),
                    persist = any(),
                    cacheKey = any()
            )
        } returns mockExchangeRateSetState

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL
            )
        } returns true

        val repository = setupRepository()

        runTest {
            // --- When ---
            val (_, result) = repository.getExchangeRates("USD", "EUR")

            // --- Then ---
            result isEqualTo null
        }
    }

    @Test
    fun `GIVEN feature flag ON WHEN convertRatePrice is called THEN use optimized method`() {
        // --- Given ---
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL
            )
        } returns true

        val origin = "USD"
        val destination = "EUR"
        val usdRateItem =
                ExchangeRateUsdModel(
                        destinationCurrency = "USD",
                        exchangeRate = 1,
                        currencyDecimalPoint = 2
                )
        val eurRateItem =
                ExchangeRateUsdModel(
                        destinationCurrency = "EUR",
                        exchangeRate = 120,
                        currencyDecimalPoint = 2
                )

        val exchangeRateSetModel = defaultData<ExchangeRateSetModel>().copy(
                exchangeRates = listOf(usdRateItem, eurRateItem)
        )

        val mockState: MRTModelState<ExchangeRateSetModel> = mockk(relaxed = true)
        every { mockState.observeExchangeRateSet(any(), any()) } returns flowOf(
                LoadingState.Success(exchangeRateSetModel)
        )
        every { mockState.currentValue } returns LoadingState.Success(exchangeRateSetModel)
        every {
            mrtModelStateManager.mrtModelState<ExchangeRateSetModel>(
                    any(), any(), any(), any()
            )
        } returns mockState

        // --- RatePrice to convert
        val ratePrice = RatePrice(
                originCurrency = origin,
                localCurrency = "USD",
                originValue = 100.0,
                localValue = 100.0,
                code = "test",
                description = "test description"
        )

        val repository = setupRepository()

        runTest {
            // --- When ---
            val converted =
                    repository.convertRatePrice(ratePrice, CurrencyType.valueOf(destination))

            coVerify(exactly = 0) { gqlExchangeRateBuilder.build() }
            coVerify(exactly = 0) { exchangeRateSetDao.insert(any<ExchangeRateSetModel>()) }

            // --- Then ---
            // For a 1.2 rate, 100 USD -> 120.0 EUR
            converted.originCurrency isEqualTo "EUR"
            converted.originValue isEqualTo 120.0
        }
    }

    @Test
    fun `GIVEN feature flag OFF WHEN convertRatePrice is called THEN use legacy method`() {
        // --- Given ---
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL
            )
        } returns false

        val origin = "USD"
        val destination = "EUR"

        val exchangeRateModel = defaultData<ExchangeRateModel>().copy(
                destinationCurrency = "EUR",
                originCurrency = "USD",
                exchangeRate = 1.3
        )
        val mockState: MRTModelState<ExchangeRateModel> = mockk(relaxed = true)
        every { mockState.observeExchangeRate(any(), any()) } returns flowOf(
                LoadingState.Success(exchangeRateModel)
        )
        every { mockState.currentValue } returns LoadingState.Success(exchangeRateModel)

        every {
            mrtModelStateManager.mrtModelState<ExchangeRateModel>(
                    any(), any(), any(), any()
            )
        } returns mockState

        val ratePrice = RatePrice(
                originCurrency = origin,
                localCurrency = "USD",
                originValue = 200.0,
                localValue = 200.0,
                code = "test",
                description = "test description"
        )

        val repository = setupRepository()

        runTest {
            // --- When ---
            val converted =
                    repository.convertRatePrice(ratePrice, CurrencyType.valueOf(destination))

            // --- Then ---

            // Ensure the new builder is not invoked
            coVerify(exactly = 0) { gqlExchangeRateBuilder.build() }

            // We used the legacy exchange rate of 1.3
            converted.originCurrency isEqualTo "EUR"
            converted.originValue isEqualTo 260.0
        }
    }

    @Test
    fun `GIVEN same currency selected WHEN convertRatePrice is called THEN no conversion is performed`() {
        // --- Given ---
        val ratePrice = RatePrice(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = 300.0,
                localValue = 300.0,
                code = "test",
                description = "test description"
        )

        val destinationCurrency = CurrencyType.valueOf("USD")
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL
            )
        } returns true

        val repository = setupRepository()

        runTest {
            // --- When ---
            val converted = repository.convertRatePrice(ratePrice, destinationCurrency)

            // --- Then ---
            converted.originCurrency isEqualTo "USD"
            converted.originValue isEqualTo 300.0
        }
    }
}
