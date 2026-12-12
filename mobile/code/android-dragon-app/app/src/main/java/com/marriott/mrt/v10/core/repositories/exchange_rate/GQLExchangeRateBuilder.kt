package com.marriott.mrt.v10.core.repositories.exchange_rate

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.ExchangeRateGQLService
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateSetModel
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateUsdModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder class responsible for fetching and constructing an [ExchangeRateSetModel] object
 * from a GraphQL service.
 *
 * This class interacts with [ExchangeRateGQLService] to retrieve exchange rate data and transforms
 * the response into an [ExchangeRateSetModel] object. It handles both successful and failed
 * responses, returning an [Either] type that encapsulates either the [ExchangeRateSetModel]
 * or an [ApiError].
 *
 * @property exchangeRateGQLService The GraphQL service used to fetch exchange rate data.
 */
class GQLExchangeRateBuilder @Inject constructor(
        private val exchangeRateGQLService: ExchangeRateGQLService
) {

    /**
     * Builds an [ExchangeRateSetModel] object by fetching data from the [ExchangeRateGQLService].
     *
     * This function fetches exchange rates for the current date, maps the successful response to an
     * [ExchangeRateSetModel] object, and handles potential errors by returning an [ApiError].
     *
     * @return An [Either] object containing either an [ExchangeRateSetModel] object on success
     *         or an [ApiError] on failure.
     */
    suspend fun build(): Either<ExchangeRateSetModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val exchangeRates = exchangeRateGQLService.fetchExchangeRates()
        ) {
            is Either.Success -> {
                exchangeRates.mapSuccess {
                    val exchangeRateModels =
                            it.response?.exchangeRatesByDate?.filter { exchangeRates ->
                                exchangeRates.outputCurrencyExchangeRate != null &&
                                        exchangeRates.outputCurrencyISOCode != null &&
                                        exchangeRates.outputCurrencyDecimalPoint != null
                            }?.map { exchangeRate ->
                                ExchangeRateUsdModel(
                                        destinationCurrency = exchangeRate.outputCurrencyISOCode!!,
                                        exchangeRate = exchangeRate.outputCurrencyExchangeRate!!,
                                        currencyDecimalPoint = exchangeRate.outputCurrencyDecimalPoint!!
                                )
                            } ?: emptyList()
                    ExchangeRateSetModel(
                            exchangeRates = exchangeRateModels.toList()
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(exchangeRates.reason.toApiError())
            }
        }
    }

    companion object {
        /**
         * The default currency used as the origin currency for exchange rates.
         */
        const val DEFAULT_CURRENCY = "USD"
    }
}
