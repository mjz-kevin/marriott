package com.marriott.mrt.core.network.services.rate_types;

import com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.response.RateCollectionsResponse;
import com.marriott.mrt.core.network.services.rate_types.response.DefaultRateTypesResponse;
import com.marriott.mrt.core.network.services.rate_types.response.RateTypeResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface RatesService {

    @GET("/v2/rate-types/{id}")
    Call<RateTypeResponse> getRateType(@Path("id") String id);

    @GET("/v2/rate-collections/{id}")
    Call<RateCollectionsResponse> getRateCollectionsType(@Path("id") String id);

    @GET("/v2/rate-types")
    Call<DefaultRateTypesResponse> getDefaultRateTypes();
}
