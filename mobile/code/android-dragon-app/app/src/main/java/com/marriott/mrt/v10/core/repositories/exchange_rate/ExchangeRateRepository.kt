package com.marriott.mrt.v10.core.repositories.exchange_rate

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateDao
import com.marriott.mrt.v10.core.persistence.daos.exchange_rate.ExchangeRateSetDao
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateSetModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateUsdModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for fetching and managing exchange rates between currencies.
 *
 * Provides methods to retrieve exchange rates from local and remote sources, handle caching,
 * and convert prices between currencies.
 */
@Singleton
class ExchangeRateRepository @Inject constructor(
        private val exchangeRateDao: ExchangeRateDao,
        private val exchangeRateSetDao: ExchangeRateSetDao,
        private val exchangeRateBuilder: ExchangeRateBuilder,
        private val gqlExchangeRateBuilder: GQLExchangeRateBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Checks if the exchange rate optimization feature (using GQL) is enabled.
     *
     * @return `true` if the optimization is enabled (using GQL), `false` otherwise (using the legacy method).
     */
    suspend fun exchangeRateOptimizationEnabled(): Boolean =
        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_EXCHANGE_RATES_GQL)

    /**
     * Retrieves all exchange rates as an [MRTModelState] containing an [ExchangeRateSetModel].
     *
     * This function fetches exchange rates from either the local database (cache) or a remote source
     * (using [gqlExchangeRateBuilder]), depending on the cache's state. It utilizes [mrtModelStateManager]
     * to manage the state and caching of the exchange rate data. The exchange rate data is obtained
     * as a set from the default key.
     *
     * @return An [MRTModelState] object containing an [ExchangeRateSetModel] on success, or an
     *         error state if fetching or building the exchange rates fails.
     */
    private fun getAllExchangeRates(): MRTModelState<ExchangeRateSetModel> =
            mrtModelStateManager.mrtModelState(
                    model = {
                        exchangeRateSetDao.getExchangeRateSetFlow()
                    },
                    modelBuilder = {
                        gqlExchangeRateBuilder.build()
                    },
                    persist = { exchangeRateSetDao.insert(it) },
                    cacheKey = EXCHANGE_RATE_CACHE_KEY
            )

    /**
     * Retrieves a specific exchange rate for a given destination and origin currency.
     *
     * This function first retrieves all exchange rates using [getAllExchangeRates], then filters them
     * based on the provided [originCurrency] and [destinationCurrency]
     *
     * @param originCurrency The ISO code of the origin currency.
     * @param destinationCurrency The ISO code of the destination currency.
     * @return A pair of [ExchangeRateUsdModel] object representing the exchange rates matching the origin and destination
     */
    internal suspend fun getExchangeRates(
            originCurrency: String,
            destinationCurrency: String,
    ): Pair<ExchangeRateUsdModel?, ExchangeRateUsdModel?> {
        val allExchangeRates = getAllExchangeRates()
                .observeExchangeRateSet()
                .filterTerminalValues()
                .first()
                .value()

        val destinationCurrencyRate = allExchangeRates?.exchangeRates?.find {
            it.destinationCurrency == destinationCurrency
        }

        val originCurrencyRate = allExchangeRates?.exchangeRates?.find {
            it.destinationCurrency == originCurrency
        }

        return originCurrencyRate to destinationCurrencyRate
    }

    /**
     * Retrieves a specific exchange rate for a given destination and origin currency.
     *
     * @param destinationCurrency The ISO code of the destination currency.
     * @param originCurrency The ISO code of the origin currency.
     * @return An [MRTModelState] object containing an [ExchangeRateModel] representing the exchange rate between the specified currencies.
     * The state will reflect whether the data was retrieved from cache or a fresh fetch was performed.
     */
    internal fun getExchangeRateLegacy(
            destinationCurrency: String,
            originCurrency: String
    ): MRTModelState<ExchangeRateModel> =
            mrtModelStateManager.mrtModelState(
                    model = { exchangeRateDao.getExchangeRateFlow(destinationCurrency, originCurrency) },
                    modelBuilder = {
                        exchangeRateBuilder.buildExchangeRate(destinationCurrency, originCurrency)
                    },
                    persist = { exchangeRateDao.insert(it) },
                    cacheKey = "$destinationCurrency<-$originCurrency"
            )

    companion object {
        /**
         * The cache key used for storing and retrieving exchange rate data.
         */
        private const val EXCHANGE_RATE_CACHE_KEY = "ExchangeRate"
    }
}

/**
 * Observes the [MRTModelState] of an [ExchangeRateSetModel] and emits a [Flow] of [LoadingState] updates.
 *
 * @param hasExpired A [CachePolicy] to determine when cached data is expired. Defaults to 6 hours.
 * @param shouldRefresh A [CachePolicy] to determine if data should be refreshed. Defaults to 6 hours.
 * @return A [Flow] of [LoadingState] updates for the [ExchangeRateSetModel].
 */
fun MRTModelState<ExchangeRateSetModel>.observeExchangeRateSet(
        hasExpired: CachePolicy = cachePolicySixHours,
        shouldRefresh: CachePolicy = cachePolicySixHours
): Flow<LoadingState<ExchangeRateSetModel>> = observe(hasExpired, shouldRefresh)

fun MRTModelState<ExchangeRateModel>.observeExchangeRate(
        hasExpired: CachePolicy = cachePolicyTwentyFourHours,
        shouldRefresh: CachePolicy = cachePolicyTwentyFourHours
): Flow<LoadingState<ExchangeRateModel>> = observe(hasExpired, shouldRefresh)

/**
 * Converts a [RatePrice] to the user's selected currency, updating the `originValue` and `originCurrency`.
 *
 * If the destination currency is `null` or the same as the `localCurrency`, no conversion is performed.
 * This function will use either the optimized or legacy exchange rate method based on feature flag.
 * If an error occurs during conversion, the original [RatePrice] is returned.
 *
 * @param price The [RatePrice] to convert.
 * @param destinationCurrency The user's selected currency (as a [CurrencyType] or `null` if not selected).
 * @return The updated [RatePrice] with the converted values, or the original [RatePrice] if no conversion is needed or an error occurs.
 */
suspend fun ExchangeRateRepository.convertRatePrice(
        price: RatePrice,
        destinationCurrency: CurrencyType?
): RatePrice {
    val currencyCode = destinationCurrency?.name ?: return price

    return if (currencyCode == price.localCurrency) {
        // The user's selected currency matches the local currency. Use the local, no conversion required.
        price.copy(originCurrency = price.localCurrency, originValue = price.localValue)
    } else if (this.exchangeRateOptimizationEnabled()) {
        convertRatePriceOptimized(price, currencyCode)
    } else {
        convertRatePriceLegacy(price, currencyCode)
    }
}

/**
 * Number of fractional digits kept in intermediate BigDecimal calculations.
 *
 * Why 16?
 * * Large enough to preserve full precision when converting between any two ISO‑4217
 *   currencies (max 4 decimal places) while adding headroom for rate scaling.
 * * Matches the 15‑16 significant‑digit precision of IEEE‑754 decimal64, so it
 *   avoids unnecessary bloat yet prevents visible rounding drift.
 *
 * Adjust if you require more or fewer guard digits in intermediate steps.
 */
private const val INTERMEDIATE_SCALE = 16

/**
 * Converts a RatePrice to a new currency using the optimized exchange rate method.
 * This method leverages pre-fetched exchange rates to USD to calculate the desired exchange rate.
 *
 * @param price The RatePrice object to convert.
 * @param destinationCurrencyCode The currency code to convert to.
 * @return The updated RatePrice with the converted values, or the original RatePrice if conversion fails.
 */
private suspend fun ExchangeRateRepository.convertRatePriceOptimized(
        price: RatePrice,
        destinationCurrencyCode: String
): RatePrice {
    val defaultCurrency = GQLExchangeRateBuilder.DEFAULT_CURRENCY
    val (originToUsdRate, destinationToUsdRate) = getExchangeRates(price.originCurrency, destinationCurrencyCode)
    if (originToUsdRate == null || destinationToUsdRate == null) return price

    val originRate = BigDecimal(originToUsdRate.exchangeRate)
            .movePointLeft(originToUsdRate.currencyDecimalPoint)
    val destRate = BigDecimal(destinationToUsdRate.exchangeRate)
            .movePointLeft(destinationToUsdRate.currencyDecimalPoint)

    val cross = when {
        price.originCurrency == defaultCurrency -> destRate
        destinationCurrencyCode == defaultCurrency ->
            BigDecimal.ONE.divide(originRate, INTERMEDIATE_SCALE, RoundingMode.HALF_EVEN)
        else -> destRate.divide(originRate, INTERMEDIATE_SCALE, RoundingMode.HALF_EVEN)
    }

    val newValue = BigDecimal.valueOf(price.originValue)
            .multiply(cross)
            .setScale(destinationToUsdRate.currencyDecimalPoint, RoundingMode.HALF_EVEN)
            .toDouble()

    return price.copy(originCurrency = destinationCurrencyCode, originValue = newValue)
}

/**
 * Converts a RatePrice to a new currency using the legacy exchange rate method.
 * This method fetches the exchange rate on-demand from the repository.
 *
 * @param price The RatePrice object to convert.
 * @param destinationCurrencyCode The currency code to convert to.
 * @return The updated RatePrice with the converted values, or the original RatePrice if conversion fails.
 */
private suspend fun ExchangeRateRepository.convertRatePriceLegacy(
        price: RatePrice,
        destinationCurrencyCode: String
): RatePrice {
    val exchangeResponse = getExchangeRateLegacy(destinationCurrencyCode, price.originCurrency)
            .observeExchangeRate()
            .filterTerminalValues()
            .first()

    //If value comes back (success) then convert the provided RatePrice.
    return exchangeResponse.value()?.let { exchangeRate ->
        price.copy(
                originCurrency = exchangeRate.destinationCurrency,
                originValue = price.originValue * exchangeRate.exchangeRate
        )
    } ?: price
}

/**
 * Converts a given amount from one currency to another.
 *
 * @param price          - The price to convert
 * @param fromCurrency   - The currency to convert from
 * @param toCurrency     - The currency to convert to
 */
suspend fun ExchangeRateRepository.convertPrice(
        price: Double,
        fromCurrency: String,
        toCurrency: String
): Double {
    if (fromCurrency == toCurrency) return price

    return if (this.exchangeRateOptimizationEnabled()) {
        convertPriceOptimized(price, fromCurrency, toCurrency)
    } else {
        convertPriceLegacy(price, fromCurrency, toCurrency)
    }
}

/**
 * Converts a price to a new currency using the optimized exchange rate method.
 * This method leverages pre-fetched exchange rates to USD to calculate the desired exchange rate.
 *
 * @param price The price to convert.
 * @param fromCurrency The currency to convert from.
 * @param toCurrency The currency to convert to.
 * @return The converted price, or the original price if the conversion fails.
 */
private suspend fun ExchangeRateRepository.convertPriceOptimized(
        price: Double,
        fromCurrency: String,
        toCurrency: String
): Double {
    val defaultCurrency = GQLExchangeRateBuilder.DEFAULT_CURRENCY
    val (originToUsdRate, destinationToUsdRate) = getExchangeRates(fromCurrency, toCurrency)
    if (originToUsdRate == null || destinationToUsdRate == null) return price

    val originRate = BigDecimal(originToUsdRate.exchangeRate)
            .movePointLeft(originToUsdRate.currencyDecimalPoint)
    val destRate = BigDecimal(destinationToUsdRate.exchangeRate)
            .movePointLeft(destinationToUsdRate.currencyDecimalPoint)

    val inferredExchangeRate: BigDecimal = when {
        fromCurrency == defaultCurrency -> destRate
        toCurrency == defaultCurrency ->
            BigDecimal.ONE.divide(originRate, INTERMEDIATE_SCALE, RoundingMode.HALF_EVEN)
        else -> destRate.divide(originRate, INTERMEDIATE_SCALE, RoundingMode.HALF_EVEN)
    }

    return BigDecimal.valueOf(price)
            .multiply(inferredExchangeRate)
            .setScale(destinationToUsdRate.currencyDecimalPoint, RoundingMode.HALF_EVEN)
            .toDouble()
}

/**
 * Converts a price to a new currency using the legacy exchange rate method.
 * This method fetches the exchange rate on-demand from the repository.
 *
 * @param price The price to convert.
 * @param fromCurrency The currency to convert from.
 * @param toCurrency The currency to convert to.
 * @return The converted price.
 */
private suspend fun ExchangeRateRepository.convertPriceLegacy(
        price: Double,
        fromCurrency: String,
        toCurrency: String
): Double {
    val exchangeResponse = getExchangeRateLegacy(toCurrency, fromCurrency)
            .observeExchangeRate()
            .filterSuccessfulValues()
            .first()

    return price * exchangeResponse.exchangeRate
}
