package com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.rate_types.RatesService;
import com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.response.RateCollectionsResponse;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/*
 * Created by sms574 on 31/05/18.
 */

public class RateCollectionRequest extends DSAPNetworkRequest implements Callback<RateCollectionsResponse> {

    private static final String TAG = RateCollectionRequest.class.getSimpleName();

    private RateCollectionRequest(String senderTag, Priority priority, Boolean isAsync,
                                  Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                  RateCollectionRequestParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
        CustomEntryPoint.Companion.component().inject(this);
    }

    private static class RateCollectionRequestParams extends NetworkParams {
        private String rateTypeId;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private RateCollectionRequestParams rateCollectionRequestParams;

        public Builder() {
            this(null);
        }

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            rateCollectionRequestParams = new RateCollectionRequestParams();
        }

        public Builder setRateTypeId(String rateTypeId) {
            rateCollectionRequestParams.rateTypeId = rateTypeId;
            return this;

        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public RateCollectionRequest build() {
            return new RateCollectionRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, rateCollectionRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return RateCollectionsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        RateCollectionRequestParams params = (RateCollectionRequestParams) getNetworkParams();
        RatesService services = restAdapter.create(RatesService.class);

        Call<RateCollectionsResponse> call = services.getRateCollectionsType(params.rateTypeId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<RateCollectionsResponse> results = call.execute();
                onResponse(call, results);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting Rate type info- ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<RateCollectionsResponse> call, Response<RateCollectionsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<RateCollectionsResponse> call, Throwable t) {
        super.onFailure(new RateCollectionsResponse());
    }
}
