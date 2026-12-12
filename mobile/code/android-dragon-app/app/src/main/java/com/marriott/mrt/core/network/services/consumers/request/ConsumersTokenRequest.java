package com.marriott.mrt.core.network.services.consumers.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.consumers.ConsumersService;
import com.marriott.mrt.core.network.services.consumers.response.ConsumersTokenResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by pchau561 on 6/8/17.
 *
 * @deprecated Use TripsService.fetchCRMToken() in order to retrieve the token from the CRM system
 */
@Deprecated
public class ConsumersTokenRequest extends DSAPNetworkRequest implements Callback<ConsumersTokenResponse> {

    private final static String TAG = ConsumersTokenRequest.class.getSimpleName();
    public static final String TYPE_CHAT_SALESFORCE = "salesforce";
    public static final String TYPE_MOBILE_DINING = "mobile-dining";

    protected ConsumersTokenRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    public static class ConsumersTokenRequestParams extends NetworkParams {

        private static final String QUERY_PARAM_TYPES = "types";
        private static final String QUERY_PARAM_FLUSH = "flush";

        private String mConsumerId;
        private Map<String, String> mQueryParams;

        private ConsumersTokenRequestParams() {
            mQueryParams = new HashMap<>();
        }

        public Map<String, String> getQueryParams() {
            return mQueryParams;
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private ConsumersTokenRequestParams mConsumersTokenRequestParams;

        /**
         * Create a builder to build a request.
         *
         * @param networkRequestSender
         *         [OPTIONAL] Used to get the sender tag which will save the response to the
         *         response queue to return the response to the sender. May be {@code null} if the
         *         sender does not need to handle the response, and it will not be saved to the
         *         response queue.
         */
        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mConsumersTokenRequestParams = new ConsumersTokenRequestParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        public Builder setTypes(String types) {
            mConsumersTokenRequestParams.mQueryParams.put(ConsumersTokenRequestParams.QUERY_PARAM_TYPES, types);
            return this;
        }

        public Builder setFlush(boolean flush) {
            mConsumersTokenRequestParams.mQueryParams.put(ConsumersTokenRequestParams.QUERY_PARAM_FLUSH, String.valueOf(flush));
            return this;
        }

        public Builder setConsumerId(String consumerId) {
            mConsumersTokenRequestParams.mConsumerId = consumerId;
            return this;
        }

        public ConsumersTokenRequest build() {
            return new ConsumersTokenRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mConsumersTokenRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return ConsumersTokenResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);
        ConsumersTokenRequestParams params = (ConsumersTokenRequestParams) getNetworkParams();
        ConsumersService services = restAdapter.create(ConsumersService.class);

        String consumerId = "";
        if (params.mConsumerId != null) {
            consumerId = params.mConsumerId;
        }
        Call<ConsumersTokenResponse> call = services.getConsumersToken(consumerId, params.mQueryParams);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<ConsumersTokenResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: Error retrieving consumers token - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<ConsumersTokenResponse> call, Response<ConsumersTokenResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<ConsumersTokenResponse> call, Throwable t) {
        super.onFailure(new ConsumersTokenResponse());
    }

}
