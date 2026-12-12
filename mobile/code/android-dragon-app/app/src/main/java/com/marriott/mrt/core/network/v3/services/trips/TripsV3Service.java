package com.marriott.mrt.core.network.v3.services.trips;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.network.services.trips.response.PostTripBookResponse;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

/**
 * API interface for managing trips in V3. Request includes Accertify header.
 */
public interface TripsV3Service {

    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("v3/trips")
    Call<PostTripBookResponse> bookTrip(@Body() HashMap<String, Object> postTripsRequestBodyParams,
                                        @Header(HeaderKeys.X_PAYMENT_TRACKING_ID) String paymentTrackingId,
                                        @Header(HeaderKeys.X_DEVICE_TRACKING_TOKEN) String deviceTrackingToken);
}
