package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.response.GetConsumerPaymentMethodsV3Response;
import com.marriott.mrt.core.util.StringConstants;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class GetConsumerPaymentMethodsV3Request extends DSAPV3NetworkRequest implements Callback<GetConsumerPaymentMethodsV3Response> {

    private static final String TAG = GetConsumerPaymentMethodsV3Request.class.getSimpleName();

    protected GetConsumerPaymentMethodsV3Request(String senderTag, Priority priority, Boolean isAsync,
                                                 Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                                 GetPaymentMethodsRequestParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class GetPaymentMethodsRequestParams extends NetworkParams {
        private String consumerId;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private GetPaymentMethodsRequestParams mGetPaymentMethodsRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mGetPaymentMethodsRequestParams = new GetPaymentMethodsRequestParams();
        }

        public Builder() {
            mGetPaymentMethodsRequestParams = new GetPaymentMethodsRequestParams();
        }

        public Builder setConsumerId(String consumerId) {
            mGetPaymentMethodsRequestParams.consumerId = consumerId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public GetConsumerPaymentMethodsV3Request build() {
            return new GetConsumerPaymentMethodsV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mGetPaymentMethodsRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return GetConsumerPaymentMethodsV3Response.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        GetPaymentMethodsRequestParams params = (GetPaymentMethodsRequestParams) getNetworkParams();
        ConsumersPaymentMethodsV3Service services = restAdapter.create(ConsumersPaymentMethodsV3Service.class);

        // Additional query parameter version must be passed and set to '3.1' to trigger Maglev F&R behavior
        Call<GetConsumerPaymentMethodsV3Response> call = services.getPaymentMethods(
                params.consumerId, StringConstants.FRAUD_RISK_CHECK_QUERY_PARAM_VERSION);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<GetConsumerPaymentMethodsV3Response> results = call.execute();
                onResponse(call, results);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting GetPaymentMethodsRequest - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<GetConsumerPaymentMethodsV3Response> call, Response<GetConsumerPaymentMethodsV3Response> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<GetConsumerPaymentMethodsV3Response> call, Throwable t) {
        super.onFailure(new GetConsumerPaymentMethodsV3Response());
    }
}
