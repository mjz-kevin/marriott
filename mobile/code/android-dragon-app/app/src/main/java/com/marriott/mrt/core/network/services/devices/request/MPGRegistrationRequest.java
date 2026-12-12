package com.marriott.mrt.core.network.services.devices.request;


import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.MPGNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.devices.DevicesMPGService;
import com.marriott.mrt.core.network.services.devices.response.MPGRegistrationResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by jgarduno on 11/7/17.
 *
 * @deprecated - Use MobileKeyDeviceRegistrationTokenBuilder to fetch device registration token with DTT
 */
@Deprecated
public class MPGRegistrationRequest extends MPGNetworkRequest implements Callback<MPGRegistrationResponse> {

    private static final String TAG = MPGRegistrationRequest.class.getSimpleName();

    protected MPGRegistrationRequest(String senderTag, Priority priority, Boolean isAsync,
                                     Boolean cacheResponse, long cacheExpiration,
                                     long updateCacheExpiration, NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, networkParams);
    }

    private static class RegistrationRequestParams extends NetworkParams {

        private String mDeviceId;
        private String mVendors;

        public RegistrationRequestParams() {
            super();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private final RegistrationRequestParams mRegistrationRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mRegistrationRequestParams = new RegistrationRequestParams();
        }

        @Override
        protected MPGRegistrationRequest.Builder getThis() {
            return this;
        }

        public Builder setDeviceId(String consumerId) {
            mRegistrationRequestParams.mDeviceId = consumerId;
            return this;
        }

        public Builder setVendor(String vendor) {
            mRegistrationRequestParams.mVendors = vendor;
            return this;
        }

        @Override
        public MPGRegistrationRequest build() {
            return new MPGRegistrationRequest(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, mRegistrationRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return MPGRegistrationResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);
        RegistrationRequestParams params = (RegistrationRequestParams) getNetworkParams();
        DevicesMPGService services = restAdapter.create(DevicesMPGService.class);

        Call<MPGRegistrationResponse> call = services.getVerificationToken(params.mDeviceId, params.mVendors);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<MPGRegistrationResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error in Get Registration Response - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<MPGRegistrationResponse> call, Response<MPGRegistrationResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<MPGRegistrationResponse> call, Throwable t) {
        super.onFailure(new MPGRegistrationResponse());
    }

}
