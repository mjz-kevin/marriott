package com.marriott.mrt.core.network.services.inputs;

import com.marriott.mrt.core.network.services.inputs.request.AttractionsRequestBodyParams;
import com.marriott.mrt.core.network.services.inputs.response.AttractionsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Created by jmcbride on 8/8/16.
 */
public interface InputsService {

    @POST("/v2/queries/attractions")
    Call<AttractionsResponse> postAttractions(@Body AttractionsRequestBodyParams attractionsRequest);
}
