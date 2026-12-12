package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.response.PostPaymentMethodsV3Response;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress;
import com.marriott.mrt.core.util.StringConstants;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class PostConsumerPaymentMethodV3Request extends DSAPV3NetworkRequest implements Callback<PostPaymentMethodsV3Response> {

    private static final String TAG = PostConsumerPaymentMethodV3Request.class.getSimpleName();

    private PostConsumerPaymentMethodV3Request(String senderTag, Priority priority, Boolean isAsync,
                                               Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                               NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class PostPaymentMethodRequestNetworkParams extends NetworkParams {
        private PostConsumerPaymentMethodV3RequestBodyParams bodyParams;
        private String consumerId;
        private String accertifyTransactionId;
        private String inAuthTransactionId;
        private BillingAddress billingAddress;

        public PostPaymentMethodRequestNetworkParams() {
            super();
            bodyParams = new PostConsumerPaymentMethodV3RequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final PostPaymentMethodRequestNetworkParams mPostPaymentMethodRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostPaymentMethodRequestNetworkParams = new PostPaymentMethodRequestNetworkParams();
        }

        public Builder() {
            mPostPaymentMethodRequestNetworkParams = new PostPaymentMethodRequestNetworkParams();
        }

        public Builder addBodyParams(PostConsumerPaymentMethodV3RequestBodyParams postPaymentMethodRequestBodyParams) {
            mPostPaymentMethodRequestNetworkParams.bodyParams = postPaymentMethodRequestBodyParams;
            return this;
        }

        public PostConsumerPaymentMethodV3Request.Builder setConsumerId(String consumerId) {
            mPostPaymentMethodRequestNetworkParams.consumerId = consumerId;
            return this;
        }

        public PostConsumerPaymentMethodV3Request.Builder setAccertifyTransactionId(String transactionId) {
            mPostPaymentMethodRequestNetworkParams.accertifyTransactionId = transactionId;
            return this;
        }

        public PostConsumerPaymentMethodV3Request.Builder setInAuthTransactionId(String inAuthId) {
            mPostPaymentMethodRequestNetworkParams.inAuthTransactionId = inAuthId;
            return this;
        }

        public PostConsumerPaymentMethodV3Request.Builder setBillingAddress(BillingAddress billingAddress) {
            mPostPaymentMethodRequestNetworkParams.billingAddress = billingAddress;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public PostConsumerPaymentMethodV3Request build() {
            return new PostConsumerPaymentMethodV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostPaymentMethodRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return PostPaymentMethodsV3Response.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        PostPaymentMethodRequestNetworkParams params = (PostPaymentMethodRequestNetworkParams) getNetworkParams();
        ConsumersPaymentMethodsV3Service service = restAdapter.create(ConsumersPaymentMethodsV3Service.class);

        // Additional query parameter version must be passed and set to '3.1' to trigger Maglev F&R behavior
        Call<PostPaymentMethodsV3Response> call = service.postPaymentMethod(params.consumerId, params.bodyParams,
                StringConstants.FRAUD_RISK_CHECK_QUERY_PARAM_VERSION, params.accertifyTransactionId,
                params.inAuthTransactionId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<PostPaymentMethodsV3Response> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making PostPaymentMethodRequest -", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<PostPaymentMethodsV3Response> call, Response<PostPaymentMethodsV3Response> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<PostPaymentMethodsV3Response> call, Throwable t) {
        super.onFailure(new PostPaymentMethodsV3Response());
    }
}
