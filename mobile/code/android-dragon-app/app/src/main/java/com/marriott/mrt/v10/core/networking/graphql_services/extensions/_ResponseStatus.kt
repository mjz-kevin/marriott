package com.marriott.mrt.v10.core.networking.graphql_services.extensions

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess

/**
 * Function to convert [AndroidDttResponseStatus] to [ApiError] if error or null if no error
 */
fun AndroidDttResponseStatus.toApiError(): ApiError? =
    if (!httpStatus.isHttpStatusCodeSuccess() || errors?.isNotEmpty() == true) {
        ApiError(
            message = errors?.firstOrNull()?.message,
            code = code,
            httpStatus = httpStatus
        )
    } else {
        null
    }
