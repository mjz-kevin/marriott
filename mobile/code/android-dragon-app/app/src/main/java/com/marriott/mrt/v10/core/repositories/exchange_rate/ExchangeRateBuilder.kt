package com.marriott.mrt.v10.core.repositories.exchange_rate

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.common.models.Conversion
import com.marriott.mrt.core.network.services.trips.request.ConversionsRequest
import com.marriott.mrt.core.network.services.trips.response.ConversionsResponse
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to return the exchange rate between two defined currencies.
 */
@Deprecated("This has been replaced with GQLExchangeRateBuilder as part of DTT currency conversion [APP-35789]")
class ExchangeRateBuilder @Inject constructor() {

    suspend fun buildExchangeRate(
            destinationCurrency: String,
            originCurrency: String
    ): Either<ExchangeRateModel, ApiError> = withContext(Dispatchers.IO) {
        // Build conversion object
        val conversion = Conversion().apply {
            inputCurrency = originCurrency
            inputValue = 100
            inputValueDecimalPoint = 2
            outputCurrency = destinationCurrency
        }

        // Build request
        val conversionsRequest = ConversionsRequest.Builder(null)
                .setConversion(conversion)
                .build()

        fetchRequest<NetworkResponse>(conversionsRequest).mapToEither(null) {
            processResponse(it as ConversionsResponse, destinationCurrency, originCurrency)
        }
    }

    private fun processResponse(
            conversionsResponse: ConversionsResponse,
            destinationCurrency: String,
            originCurrency: String
    ): ExchangeRateModel {
        val exchangeRate = Convert.formatToDecimalPlaces(
                conversionsResponse.conversions.exchangeRate.toDouble(),
                conversionsResponse.conversions.exchangeRateDecimalPoint
        )

        return ExchangeRateModel(
                destinationCurrency,
                originCurrency,
                exchangeRate
        )
    }
}
