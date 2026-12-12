package com.marriott.mrt.core.network.services.autosuggestions;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by abarb345 on 1/5/16.
 */
public class SmartAutoSuggestionsRequest extends DSAPNetworkRequest implements Callback<AutoSuggestionsResponse> {

    private static final String TAG = SmartAutoSuggestionsRequest.class.getSimpleName();

    private SmartAutoSuggestionsRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration, SuggestionsNetworkParams suggestionsNetworkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration, suggestionsNetworkParams);
    }

    private static class SuggestionsNetworkParams extends NetworkParams {

        private AutoSuggestionsBodyParams bodyParams;

        public SuggestionsNetworkParams() {
            super();
            bodyParams = new AutoSuggestionsBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final SuggestionsNetworkParams mSuggestionsNetworkParams = new SuggestionsNetworkParams();

        public Builder() {}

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
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public SmartAutoSuggestionsRequest build() {
            return new SmartAutoSuggestionsRequest(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration,
                    mSuggestionsNetworkParams);
        }

        /**
         * [REQUIRED]
         *
         * @param suggestionsBodyParams
         *
         * @return
         */
        public Builder addPropertyBody(AutoSuggestionsBodyParams suggestionsBodyParams) {
            if (suggestionsBodyParams != null) {
                mSuggestionsNetworkParams.bodyParams = suggestionsBodyParams;
            }
            return this;
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return AutoSuggestionsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        SuggestionsNetworkParams params = (SuggestionsNetworkParams) getNetworkParams();
        AutoSuggestionServices services = restAdapter.create(AutoSuggestionServices.class);
        Call<AutoSuggestionsResponse> call = services.getSmartAutoSuggestions(
                params.bodyParams.getLocation(), params.bodyParams.getRadius(),
                params.bodyParams.getQuery(), params.bodyParams.getPlaceId(),
                params.bodyParams.getSessionId());
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<AutoSuggestionsResponse> response = call.execute();
                onResponse(call, response);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting Auto Suggestions - ", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<AutoSuggestionsResponse> call, Response<AutoSuggestionsResponse> response) {
        super.onResponse(response);

    }

    @Override
    public void onFailure(Call<AutoSuggestionsResponse> call, Throwable t) {
        super.onFailure(new AutoSuggestionsResponse());
    }
}