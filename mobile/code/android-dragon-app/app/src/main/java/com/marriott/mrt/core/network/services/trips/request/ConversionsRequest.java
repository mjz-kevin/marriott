package com.marriott.mrt.core.network.services.trips.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.common.models.Conversion;
import com.marriott.mrt.core.network.services.conversions.ConversionsService;
import com.marriott.mrt.core.network.services.trips.response.ConversionsResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ConversionsRequest extends DSAPNetworkRequest implements Callback<ConversionsResponse> {

    private static final String TAG = ConversionsRequest.class.getSimpleName();

    protected ConversionsRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class ConversionsRequestNetworkParams extends NetworkParams {
        private ConversionsRequestBodyParams mConversionsRequestBodyParams;

        private ConversionsRequestNetworkParams() {
            super();
            mConversionsRequestBodyParams = new ConversionsRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<ConversionsRequest.Builder> {

        private final ConversionsRequestNetworkParams mConversionsRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mConversionsRequestNetworkParams = new ConversionsRequestNetworkParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public ConversionsRequest build() {
            return new ConversionsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mConversionsRequestNetworkParams);
        }

        public ConversionsRequest.Builder setConversion(Conversion conversion) {
            if (conversion != null) {
                mConversionsRequestNetworkParams.mConversionsRequestBodyParams.setConversion(conversion);
            }
            return this;
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return ConversionsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        ConversionsRequestNetworkParams params = (ConversionsRequestNetworkParams) getNetworkParams();
        ConversionsService service = restAdapter.create(ConversionsService.class);

        Call<ConversionsResponse> call = service.convertCurrency(params.mConversionsRequestBodyParams);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<ConversionsResponse> response = call.execute();
                onResponse(call, response);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting response - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<ConversionsResponse> call, Response<ConversionsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<ConversionsResponse> call, Throwable t) {
        super.onFailure(new ConversionsResponse());
    }
}
