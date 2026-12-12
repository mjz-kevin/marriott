package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.response.EditPaymentMethodV3Response;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request.PostConsumerPaymentMethodV3RequestBodyParams;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress;
import com.marriott.mrt.core.util.StringConstants;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by jidic421 on 08/28/19.
 */
public class EditConsumerPaymentMethodV3Request extends DSAPV3NetworkRequest implements Callback<EditPaymentMethodV3Response> {

    private static final String TAG = EditConsumerPaymentMethodV3Request.class.getSimpleName();

    private EditConsumerPaymentMethodV3Request(String senderTag, Priority priority, Boolean isAsync,
                                               Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                               NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class EditPaymentMethodRequestNetworkParams extends NetworkParams {
        private PostConsumerPaymentMethodV3RequestBodyParams bodyParams;
        private String consumerId;
        private String paymentId;
        private String accertifyTransactionId;
        private String inAuthTransactionId;
        private BillingAddress billingAddress;

        public EditPaymentMethodRequestNetworkParams() {
            super();
            bodyParams = new PostConsumerPaymentMethodV3RequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<EditConsumerPaymentMethodV3Request.Builder> {
        private final EditConsumerPaymentMethodV3Request.EditPaymentMethodRequestNetworkParams mEditPaymentMethodRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mEditPaymentMethodRequestNetworkParams = new EditConsumerPaymentMethodV3Request.EditPaymentMethodRequestNetworkParams();
        }

        public Builder() {
            mEditPaymentMethodRequestNetworkParams = new EditConsumerPaymentMethodV3Request.EditPaymentMethodRequestNetworkParams();
        }

        public EditConsumerPaymentMethodV3Request.Builder addBodyParams(PostConsumerPaymentMethodV3RequestBodyParams postPaymentMethodRequestBodyParams) {
            mEditPaymentMethodRequestNetworkParams.bodyParams = postPaymentMethodRequestBodyParams;
            return this;
        }

        public EditConsumerPaymentMethodV3Request.Builder setConsumerId(String consumerId) {
            mEditPaymentMethodRequestNetworkParams.consumerId = consumerId;
            return this;
        }

        public EditConsumerPaymentMethodV3Request.Builder setPaymentId(String paymentId) {
            mEditPaymentMethodRequestNetworkParams.paymentId = paymentId;
            return this;
        }

        public EditConsumerPaymentMethodV3Request.Builder setAccertifyTransactionId(String transactionId) {
            mEditPaymentMethodRequestNetworkParams.accertifyTransactionId = transactionId;
            return this;
        }

        public EditConsumerPaymentMethodV3Request.Builder setInAuthTransactionId(String inAuthId) {
            mEditPaymentMethodRequestNetworkParams.inAuthTransactionId = inAuthId;
            return this;
        }

        public EditConsumerPaymentMethodV3Request.Builder setBillingAddress(BillingAddress billingAddress) {
            mEditPaymentMethodRequestNetworkParams.billingAddress = billingAddress;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public EditConsumerPaymentMethodV3Request build() {
            return new EditConsumerPaymentMethodV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mEditPaymentMethodRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return EditPaymentMethodV3Response.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        EditConsumerPaymentMethodV3Request.EditPaymentMethodRequestNetworkParams params = (EditConsumerPaymentMethodV3Request.EditPaymentMethodRequestNetworkParams) getNetworkParams();
        ConsumersPaymentMethodsV3Service service = restAdapter.create(ConsumersPaymentMethodsV3Service.class);

        // Additional query parameter version must be passed and set to '3.1' to trigger Maglev F&R behavior
        Call<EditPaymentMethodV3Response> call = service.editCard(params.consumerId, params.paymentId, params.bodyParams,
                StringConstants.FRAUD_RISK_CHECK_QUERY_PARAM_VERSION, params.accertifyTransactionId,
                params.inAuthTransactionId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<EditPaymentMethodV3Response> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making post payment method -", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<EditPaymentMethodV3Response> call, Response<EditPaymentMethodV3Response> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<EditPaymentMethodV3Response> call, Throwable t) {
        super.onFailure(new EditPaymentMethodV3Response());
    }
}
