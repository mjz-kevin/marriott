package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.delete.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.response.HttpResponseStatus;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.delete.response.DeletePaymentMethodResponse;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class DeleteConsumerPaymentMethodV3Request extends DSAPV3NetworkRequest implements Callback<Void> {

    private static final String TAG = DeleteConsumerPaymentMethodV3Request.class.getSimpleName();

    private DeleteConsumerPaymentMethodV3Request(String senderTag, Priority priority, Boolean isAsync,
                                                 Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                                 NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class PostPaymentMethodRequestNetworkParams extends NetworkParams {
        private String consumerId;
        private String paymentMethodId;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private PostPaymentMethodRequestNetworkParams mPostPaymentMethodRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostPaymentMethodRequestNetworkParams = new PostPaymentMethodRequestNetworkParams();
        }

        public Builder() {
            mPostPaymentMethodRequestNetworkParams = new PostPaymentMethodRequestNetworkParams();
        }

        public DeleteConsumerPaymentMethodV3Request.Builder setConsumerId(String consumerId) {
            mPostPaymentMethodRequestNetworkParams.consumerId = consumerId;
            return this;
        }

        public DeleteConsumerPaymentMethodV3Request.Builder setPaymentMethodId(String paymentMethodId) {
            mPostPaymentMethodRequestNetworkParams.paymentMethodId = paymentMethodId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public DeleteConsumerPaymentMethodV3Request build() {
            return new DeleteConsumerPaymentMethodV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostPaymentMethodRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return DeletePaymentMethodResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        PostPaymentMethodRequestNetworkParams params = (PostPaymentMethodRequestNetworkParams) getNetworkParams();
        ConsumersPaymentMethodsV3Service service = restAdapter.create(ConsumersPaymentMethodsV3Service.class);

        // Additional query parameter version must be passed and set to '3.1' to trigger Maglev F&R behavior
        Call<Void> call = service.deleteCard(params.consumerId, params.paymentMethodId,
                StringConstants.FRAUD_RISK_CHECK_QUERY_PARAM_VERSION);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<Void> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making DeletePaymentMethodRequest -", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<Void> call, Response<Void> response) {
        // A successful response for delete payment method returns no content in the body. When
        // developing we were getting an error when the GSONFactory (or something like that) was
        // trying to parse through it. In the onResponse method of DeletePaymentMethodRequest, we
        // convert it to the correct responses.
        try {
            String errorBodyString = null;
            if (response.errorBody() != null) {
                errorBodyString = response.errorBody().string();
            }
            if (StringUtils.isEmpty(errorBodyString)) {
                super.onResponse(Response.success(new DeletePaymentMethodResponse()));
            } else {
                super.onResponse(Response.error(response.code() < HttpResponseStatus.ERROR_BAD_REQUEST ?
                        HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR :
                        response.code(), ResponseBody.create(null, errorBodyString)));
            }
        } catch (Exception e) {
            super.onFailure(new DeletePaymentMethodResponse());
        }
    }

    @Override
    public void onFailure(Call<Void> call, Throwable t) {
        super.onFailure(new DeletePaymentMethodResponse());
    }
}