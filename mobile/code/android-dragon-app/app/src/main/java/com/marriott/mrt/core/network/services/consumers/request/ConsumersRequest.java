package com.marriott.mrt.core.network.services.consumers.request;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.MainApplication;
import com.marriott.mrt.core.config.AppConstants.BroadcastConstants.Actions;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.IncludeParam;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.consumers.ConsumersService;
import com.marriott.mrt.core.network.services.consumers.response.ConsumersResponse;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import javax.inject.Inject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Retrieve information about the user with the provided customer ID. This is used to access all of
 * the user's profile information such as saved properties, payment methods, rewards information,
 * contact information, etc.
 * <p>
 * Documentation: https://confluence.marriott.com/display/API/V2+-+Consumers+API+-+Get
 * <p>
 * Created by jmcbride on 7/20/16.
 */
public class ConsumersRequest extends DSAPNetworkRequest implements Callback<ConsumersResponse> {

    // Logging Tag
    private static final String TAG = ConsumersRequest.class.getSimpleName();

    public static final String INCLUDE_NAMES = "consumers.names";
    public static final String INCLUDE_CONTACT_INFORMATION = "consumers.contact-information";
    public static final String INCLUDE_PERSONAL_INFORMATION = "consumers.personal-information";
    public static final String INCLUDE_REWARDS = "consumers.rewards";
    public static final String INCLUDE_PREFERENCES = "consumers.preferences";
    public static final String INCLUDE_PAYMENT_METHODS = "consumers.payment-methods";
    public static final String INCLUDE_SUBSCRIPTIONS = "consumers.subscriptions";
    public static final String INCLUDE_INTERESTS = "consumers.interests";
    public static final String INCLUDE_DESTINATIONS = "consumers.destinations";
    public static final String INCLUDE_SAVED_PROPERTIES = "consumers.saved-properties";
    public static final String INCLUDE_PROMOTIONS = "consumers.promotions";
    public static final String INCLUDE_REWARDS_SUMMARY = "rewards.summary";
    public static final String INCLUDE_SUITE_NIGHT_AWARD = "consumers.suite-night-awards";
    public static final String INCLUDE_ACCOUNT = "consumers.accounts";

    @Inject
    AuthManager mAuthManager;

    protected ConsumersRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            ConsumersRequestParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
        CustomEntryPoint.Companion.component().inject(this);
    }

    private static class ConsumersRequestParams extends NetworkParams {
        private String consumerId;
        private String include;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private ConsumersRequestParams consumersRequestParams = new ConsumersRequestParams();

        public Builder() {
        }

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
        }

        public Builder setConsumerId(String consumerId) {
            consumersRequestParams.consumerId = consumerId;
            return this;
        }

        public Builder setIncludeParams(IncludeParam includeParam) {
            if (includeParam == null || includeParam.getParamList() == null || includeParam.getParamList().isEmpty()) {
                return this;
            }

            consumersRequestParams.include = includeParam == null ? null :
                    includeParam.getIncludeParamaters();
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public ConsumersRequest build() {
            return new ConsumersRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, consumersRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return ConsumersResponse.class;
    }

    @Override
    public int getLocalVersion() {
        // incremented local version to remove any incorrect TBOP program affiliation in cache
        // for OBOP, all users will be part of one program
        return 4;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);
        ConsumersRequestParams params = (ConsumersRequestParams) getNetworkParams();

        String consumerId = params.consumerId;
        if (StringUtils.isEmpty(consumerId)) {
            // consumer ID is missing - as a last resort lets check AuthManager for it
            consumerId = mAuthManager.getCustomerId();
            if (StringUtils.isEmpty(consumerId)) {
                // all is lost - the user needs to sign in again to get a consumer ID

                // can't call Consumers without ID - send failure
                onFailure(null, null);

                // send a secure local broadcast notifying anything that's interested that
                // the user needs to authenticate again
                LocalBroadcastManager.getInstance(MainApplication.getInstance()).sendBroadcast(
                        new Intent(Actions.AUTHENTICATION_REQUIRED));
                return;
            }
        }

        ConsumersService services = getRestAdapter().create(ConsumersService.class);
        Call<ConsumersResponse> call = services.getConsumer(consumerId, params.include);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<ConsumersResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                if (BuildConfig.DEBUG) {
                    TLogger.e(TAG, "makeNetworkRequest: error getting Consumer info- ", e);
                }
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<ConsumersResponse> call, Response<ConsumersResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<ConsumersResponse> call, Throwable t) {
        super.onFailure(new ConsumersResponse());
    }

}
