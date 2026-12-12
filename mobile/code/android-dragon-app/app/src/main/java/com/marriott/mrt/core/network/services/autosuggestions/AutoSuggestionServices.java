package com.marriott.mrt.core.network.services.autosuggestions;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

/**
 * Created by abarb345 on 9/15/16.
 */
public interface AutoSuggestionServices {


    /**
     * Smart AutoSuggest for v2
     *
     * @param query The query param
     * @return
     */
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    @GET("/v2/suggestions")
    Call<AutoSuggestionsResponse> getSmartAutoSuggestions(
            @Query("location") String location,
            @Query("radius") String radius, @Query("q") String query,
            @Query("placeId") String placeId, @Query("sessionid") String sessionId);

}
