package com.marriott.mrt.v10.core.networking

import androidx.annotation.RawRes
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.EAPIErrorMessage
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.NetworkUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.request.NetworkRequest
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.config.response.BaseConfigResponse
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.ResourceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * [fetchRequest] allows executing one [NetworkRequest] and return the resulting [NetworkResponse]
 * as a Kotlin coroutine.
 *
 * All new Kotlin code should use this function to make [NetworkRequest]s. This is a quick way to
 * leverage the existing networking code in the new architecture.
 *
 * When GraphQL becomes available and we can migrate to GraphQL APIs from the existing EAPIs,
 * we'll start using this function less and less. Eventually it's perhaps possible to remove all legacy
 * networking code and this function with it.
 *
 * We can look into using Retrofit in a more modern way for all new network calls we need to make.
 * It's a good idea to try to use a more modern approach in new networking code and not pile on the
 * existing [NetworkRequest] + [NetworkUtils] architecture.
 *
 * Internally it uses the [suspendCoroutine] helper to map from callback-based code to suspending
 * coroutine.
 */
@SuppressWarnings("kotlin:S6310")
suspend fun <T : NetworkResponse> fetchRequest(request: NetworkRequest<*>): T {
    return suspendCoroutine { continuation ->
        request.setNetworkResponseCallback {
            @Suppress("UNCHECKED_CAST")
            continuation.resume(it as T)
        }

        NetworkUtils.queueNetworkRequest(request)
        NetworkUtils.execute()
    }
}

/**
 * This method allows for a network request to be made and a default response to be used if the the network
 * request is failed.
 *
 * @param T the type of [NetworkResponse] this should return
 * @param U the type that [defaultResponseRes] should be serialized to
 *
 * @param executeNetworkRequest is a function that implements the network call to be made.
 * @param defaultResponseRes the JSON resource to use as the default response value. If this is -1, then
 * response will be null if the network request fails.
 * @param shouldUseDefault whether or not [defaultResponseRes] should be used if [executeNetworkRequest] fails.
 * @param buildDefault function that is used to build the [T] [NetworkResponse] from the [U] value
 * inflated from [defaultResponseRes]. if  [T] and [U] are the same, this can be left as the default otherwise
 * caller should provide a function that can convert [U] to [T].
 *
 * @return the [NetworkResponse] for the [executeNetworkRequest]/[defaultResponseRes] or null if the request
 * fails and the default shouldn't be used.
 */
suspend inline fun <reified T : BaseConfigResponse, reified U> fetchRequestWithDefault(
        @RawRes defaultResponseRes: Int = -1, // Default response to be used if the network request fails
        noinline executeNetworkRequest: suspend () -> Response<T>, // Network request to be executed
        shouldUseDefault: () -> Boolean, // Whether or not the default response should be used
        buildDefault: (U?) -> T? = { u: U? -> u as T? } // Default implementation for when U and T are the same
): T? {
    // If the device is connected, execute the network request
    val networkResponse =
            if (DeviceUtils.isDeviceConnected(MainApplication.getInstance())) {
                // Execute the network request and return the response
                executeModelProviderRequest {
                    executeNetworkRequest()
                }
            } else {
                // If the device is not connected, return null
                null
            }
    return when {
        // If the network response is successful, return the response
        networkResponse is Either.Success && networkResponse.value.isSuccessful -> {
            // If the network response is successful, set the http status code and last modified
            networkResponse.value.body()?.apply {
                httpStatusCode = networkResponse.value.code()
                lastModified = networkResponse.value.headers()[HeaderKeys.LAST_MODIFIED].orEmpty()
            }
        }
        // If the network response is not successful and the default should be used, return the default
        shouldUseDefault() -> {
            // If the default response is -1, return null
            if (defaultResponseRes == -1) {
                null
            } else {
                // If the default response is not -1, return the default response
                buildDefault(
                        ResourceUtils.readJsonResourceFile(
                                MainApplication.getInstance(),
                                defaultResponseRes,
                                U::class.java
                        )
                )?.apply {
                    httpStatusCode = HttpResponseStatus.SUCCESS_OK
                }
            }
        }
        // If the network response is not successful and the default should not be used, return null
        else -> {
            null
        }
    }
}

/**
 * Function that wraps a suspend call that is presumably a network call in a try catch and returns
 * an Either from it.
 */
suspend fun <T> executeModelProviderRequest(
        modelProvider: suspend () -> T
): Either<T, ApiError> = withContext(Dispatchers.IO) {
    try {
        Either.Success(modelProvider())
    } catch (httpError: HttpException) {
        Either.Failure(
                ApiError(
                        httpStatus = httpError.code(),
                        message = httpError.toString(), // Standard HTTP Error messages
                        apiErrorMessage = try {
                            httpError.response()?.errorBody()?.let {
                                Gson().fromJson(
                                        it.string(),
                                        EAPIErrorMessage::class.java
                                )
                            }
                        } catch (ex: JsonParseException) {
                            null
                        } // Error message sent by EAPIs
                )
        )
    } catch (e: Exception) {
        Either.Failure(ApiError(e.toString()))
    }
}
