package com.marriott.mrt.core.network.services.consumers;

import com.marriott.mrt.core.network.services.consumers.response.ConsumersResponse;
import com.marriott.mrt.core.network.services.consumers.response.ConsumersTokenResponse;
import com.marriott.mrt.core.network.services.consumers.response.RewardsPromotionsResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * Created by jmcbride on 7/19/16.
 */
public interface ConsumersService {
    @GET("/v2/consumers/{id}")
    Call<ConsumersResponse> getConsumer(@Path("id") String id, @Query("include") String include);

    @GET("/v2/consumers/{consumer-id}/tokens")
    Call<ConsumersTokenResponse> getConsumersToken(@Path("consumer-id") String consumerId, @QueryMap(encoded = false) Map<String, String> queryParams);

    @GET("/v2/consumers/{id}/promotions")
    Call<RewardsPromotionsResponse> getRewardsPromotions(@Path("id") String id, @Query("include") String include);
}
