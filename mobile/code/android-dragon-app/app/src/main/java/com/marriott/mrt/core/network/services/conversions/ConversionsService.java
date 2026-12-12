package com.marriott.mrt.core.network.services.conversions;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.network.services.trips.request.ConversionsRequestBodyParams;
import com.marriott.mrt.core.network.services.trips.response.ConversionsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ConversionsService {

    /**
     * Performs a currency conversion
     *
     * @return all inputs (request data) and outputs on the conversion
     */
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("/v2/conversions")
    Call<ConversionsResponse> convertCurrency(@Body ConversionsRequestBodyParams bodyParams);
}
