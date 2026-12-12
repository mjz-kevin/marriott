package com.marriott.mrt.core.network.services.inputs.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.inputs.InputsService;
import com.marriott.mrt.core.network.services.inputs.response.AttractionsResponse;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by jmcbride on 8/11/16.
 */
public class AttractionsRequest extends DSAPNetworkRequest implements Callback<AttractionsResponse> {

    // Logging Tag
    private static final String TAG = AttractionsRequest.class.getSimpleName();

    protected AttractionsRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            AttractionsRequestParams attractionsRequestParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                attractionsRequestParams);
    }

    private static class AttractionsRequestParams extends NetworkParams {
        private AttractionsRequestBodyParams attractionsRequest;

        public AttractionsRequestParams() {
            super();
            attractionsRequest = new AttractionsRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private final AttractionsRequestParams mAttractionsRequestBodyParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mAttractionsRequestBodyParams = new AttractionsRequestParams();
        }

        /**
         * Sets the property for the Attractions body params.
         *
         * @param marshaCode
         *         the property to set
         *
         * @return the new {@link Builder} object
         */
        public Builder setProperty(String marshaCode) {
            mAttractionsRequestBodyParams.attractionsRequest.setProperty(StringUtils.lowerCase(marshaCode));
            return this;
        }

        //TODO: Awaiting API team to make changes to request payload for category types
        /*public Builder setCategoryTypes(ArrayList<String> categoryTypes) {
            return this;
        }*/

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public AttractionsRequest build() {
            return new AttractionsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mAttractionsRequestBodyParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return AttractionsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        AttractionsRequestParams params = (AttractionsRequestParams) getNetworkParams();

        InputsService services = restAdapter.create(InputsService.class);

        Call<AttractionsResponse> call = services.postAttractions(params.attractionsRequest);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<AttractionsResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting AttractionsResults - ", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<AttractionsResponse> call, Response<AttractionsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<AttractionsResponse> call, Throwable t) {
        super.onFailure(new AttractionsResponse());
    }
}
