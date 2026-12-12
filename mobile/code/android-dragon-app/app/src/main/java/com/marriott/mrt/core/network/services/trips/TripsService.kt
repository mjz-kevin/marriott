package com.marriott.mrt.core.network.services.trips

import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.services.salesforce.request.TripsChatServiceRequest.TripsChatServiceRequestBodyParams
import com.marriott.mrt.core.network.services.salesforce.response.TripsChatServiceRequestResponse
import com.marriott.mrt.core.network.services.trips.request.PostV2TripsBookRequestBodyParams
import com.marriott.mrt.core.network.services.trips.response.PostTripBookResponse
import com.marriott.mrt.v10.core.networking.mobile_key.MobileKeyUsedRequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

interface TripsService {
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("/v2/trips/{tripId}/items/{itemId}")
    suspend fun forceDeductPoints(
        @Path("tripId") tripId: String,
        @Path("itemId") itemId: String,
        @Body bodyParams: PostV2TripsBookRequestBodyParams
    ): PostTripBookResponse

    @Deprecated("Use updateDigitalKeyUsed inside MobileKeyService to report digital key used with DTT")
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("/v2/trips/{tripId}/items/{itemId}")
    fun postKeyUsedSuccess(
        @Path("tripId") tripId: String,
        @Path("itemId") itemId: String,
        @Body postKeyUsedRequestBodyParams: MobileKeyUsedRequestBody
    ): Call<Void>

    @Headers(HeaderKeys.CONTENT_TYPE + ":" + InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("v2/trips/{confirmation-number}/items/{item-id}/service-requests")
    fun getCaseNumber(
        @Path("confirmation-number") confirmationNo: String?,
        @Path("item-id") itemId: String?,
        @Body bodyParams: TripsChatServiceRequestBodyParams?
    ): Call<TripsChatServiceRequestResponse>
}
