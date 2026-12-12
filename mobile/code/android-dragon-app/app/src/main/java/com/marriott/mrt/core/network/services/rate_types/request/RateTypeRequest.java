package com.marriott.mrt.core.network.services.rate_types.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.rate_types.RatesService;
import com.marriott.mrt.core.network.services.rate_types.response.RateTypeResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by sms574 on 30/10/17.
 */
public class RateTypeRequest extends DSAPNetworkRequest implements Callback<RateTypeResponse> {

    private static final String TAG = RateTypeRequest.class.getSimpleName();
    public static final String RATE_REQUEST_TYPES = "rate-request-types";
    public static final String CLUSTER_RATE_TYPE = "cluster";

    private RateTypeRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            RateTypeRequestParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class RateTypeRequestParams extends NetworkParams {
        private String rateTypeId;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private RateTypeRequestParams rateTypeRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            rateTypeRequestParams = new RateTypeRequestParams();
        }

        public Builder setRateTypeId(String rateTypeId) {
            rateTypeRequestParams.rateTypeId = rateTypeId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public RateTypeRequest build() {
            return new RateTypeRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, rateTypeRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return RateTypeResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        RateTypeRequestParams params = (RateTypeRequestParams) getNetworkParams();
        RatesService services = restAdapter.create(RatesService.class);

        Call<RateTypeResponse> call = services.getRateType(params.rateTypeId);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<RateTypeResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting Rate type info- ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<RateTypeResponse> call, Response<RateTypeResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<RateTypeResponse> call, Throwable t) {
        super.onFailure(new RateTypeResponse());
    }
}
