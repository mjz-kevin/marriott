package com.marriott.mrt.core.network.services.salesforce.request;

import android.content.Context;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.salesforce.response.TripsChatServiceRequestResponse;
import com.marriott.mrt.core.network.services.trips.TripsService;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by pchau561 on 6/7/17.
 */

public class TripsChatServiceRequest extends DSAPNetworkRequest implements Callback<TripsChatServiceRequestResponse> {

    private static final String TAG = TripsChatServiceRequest.class.getSimpleName();

    protected TripsChatServiceRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class TripsChatServiceRequestParams extends NetworkParams {

        private String mConfirmationId;

        private String mItemId;
        private TripsChatServiceRequestBodyParams mBodyParams;

        private TripsChatServiceRequestParams() {
            mBodyParams = new TripsChatServiceRequestBodyParams();
        }
    }

    public static class TripsChatServiceRequestBodyParams extends GsonObject {

        @SerializedName("guestServiceId")
        private String guestServiceId;

        public void setGuestServiceId(String guestServiceId) {
            this.guestServiceId = guestServiceId;
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private TripsChatServiceRequestParams mParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mParams = new TripsChatServiceRequestParams();

        }

        @Override
        protected Builder getThis() {
            return this;
        }

        public Builder setConfirmationNo(String confirmationNo) {
            mParams.mConfirmationId = confirmationNo;
            return this;
        }

        public Builder setItemId(String itemId) {
            mParams.mItemId = itemId;
            return this;
        }

        public Builder setGuestServiceId(String guestServiceId) {
            mParams.mBodyParams.setGuestServiceId(guestServiceId);
            return this;
        }

        @Override
        public TripsChatServiceRequest build() {
            return new TripsChatServiceRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return TripsChatServiceRequestResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);
        TripsChatServiceRequestParams params = (TripsChatServiceRequestParams) getNetworkParams();
            TripsService services = restAdapter.create(TripsService.class);

            Call<TripsChatServiceRequestResponse> call = services.getCaseNumber(params.mConfirmationId,
                    params.mItemId, params.mBodyParams);
            Boolean isAsync = getIsAsync();
            if (isAsync != null && isAsync) {
                call.enqueue(this);
            }
            else {
                try {
                    Response<TripsChatServiceRequestResponse> results = call.execute();
                    onResponse(call, results);
                }
                catch (IOException e) {
                    TLogger.e(TAG, "makeNetworkRequest: getting salesforce case id - ", e);
                    onFailure(call, e);
                }
            }

    }

    @Override
    public void onResponse(Call<TripsChatServiceRequestResponse> call, Response<TripsChatServiceRequestResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<TripsChatServiceRequestResponse> call, Throwable t) {
        super.onFailure(new TripsChatServiceRequestResponse());
    }
}
