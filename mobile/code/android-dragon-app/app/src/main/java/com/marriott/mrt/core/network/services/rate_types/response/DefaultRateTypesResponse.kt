package com.marriott.mrt.core.network.services.rate_types.response

import com.marriott.mrt.core.network.response.NetworkResponse

/**
 * Response object for default rate types, this response is required to prepopulate the
 * selectable rates on the rate code options screen.
 */
data class DefaultRateTypesResponse(
        val rateTypes: List<DefaultRateModel>
) : NetworkResponse() {

    /**
     * A default rate type code.
     */
    data class DefaultRateModel(
            val id: String,
            val name: String,
            val descriptions: List<String>,
    )
}
