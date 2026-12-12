package com.marriott.mrt.core.network.services.consumers.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.IncludeParam;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.consumers.ConsumersService;
import com.marriott.mrt.core.network.services.consumers.response.RewardsPromotionsResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by jidic421 on 10/3/2018.
 */

public class RewardsPromotionsRequest extends DSAPNetworkRequest implements Callback<RewardsPromotionsResponse> {

    private static final String TAG = RewardsPromotionsRequest.class.getSimpleName();

    public static final String INCLUDE_PROMOTIONS_DESCRIPTION = "promotions.descriptions";
    public static final String INCLUDE_PROMOTIONS_MEDIA = "promotions.media";
    public static final String INCLUDE_PROMOTIONS_OFFERS_DESCRIPTION = "promotions.offers.descriptions";

    protected RewardsPromotionsRequest(String senderTag, Priority priority, Boolean isAsync, Boolean cacheResponse,
            long cacheExpiration, long updateCacheExpiration, NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, networkParams);
    }

    @Override
    public Class getNetworkResponseClass() {
        return RewardsPromotionsResponse.class;
    }

    private static class RewardsPromotionsRequestParams extends NetworkParams {
        private String consumerId;
        private String include;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private RewardsPromotionsRequestParams rewardsPromotionsRequestParams;

        public Builder() {
            rewardsPromotionsRequestParams = new RewardsPromotionsRequestParams();
        }

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            rewardsPromotionsRequestParams = new RewardsPromotionsRequestParams();
        }

        public Builder setConsumerId(String consumerId) {
            rewardsPromotionsRequestParams.consumerId = consumerId;
            return this;
        }

        public Builder setIncludeParams(IncludeParam includeParam) {
            if (includeParam == null || includeParam.getParamList() == null || includeParam.getParamList().isEmpty()) {
                return this;
            }
            rewardsPromotionsRequestParams.include = includeParam.getIncludeParamaters();
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public RewardsPromotionsRequest build() {
            return new RewardsPromotionsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, rewardsPromotionsRequestParams);
        }
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);
        RewardsPromotionsRequestParams params = (RewardsPromotionsRequestParams) getNetworkParams();
        ConsumersService services = restAdapter.create(ConsumersService.class);
        Call<RewardsPromotionsResponse> call = services.getRewardsPromotions(params.consumerId, params.include);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<RewardsPromotionsResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting rewards promotions- ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<RewardsPromotionsResponse> call, Response<RewardsPromotionsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<RewardsPromotionsResponse> call, Throwable t) {
        super.onFailure(new RewardsPromotionsResponse());
    }
}
