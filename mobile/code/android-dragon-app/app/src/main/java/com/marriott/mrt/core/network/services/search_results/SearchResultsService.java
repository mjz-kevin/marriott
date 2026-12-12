package com.marriott.mrt.core.network.services.search_results;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesBodyParams;
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.LowestAvailableRatesResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SearchResultsService {

    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    @POST("/v2/queries/lowest-available-rates")
    Call<LowestAvailableRatesResponse> getLowestAvailableRates(
            @Query("sort") String sort,
            @Query("offset") int offset,
            @Query("limit") int limit,
            @Query("include") String include,
            @Body LowestAvailableRatesBodyParams lowestAvailableRatesBodyParams
    );

}
