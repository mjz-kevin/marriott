package com.marriott.mrt.core.network.v3.services.payment_methods.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.payment_methods.model.GetCreditCardV3Response;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Fetch a non-consumer payment method data via GET v3/payment-methods API
 */
public class GetPaymentMethodByIdV3Request extends DSAPV3NetworkRequest implements Callback<GetCreditCardV3Response> {

    private static final String TAG = GetPaymentMethodByIdV3Request.class.getSimpleName();

    private GetPaymentMethodByIdV3Request(String senderTag, Priority priority, Boolean isAsync,
                                          Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                          NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class GetPaymentMethodByIdRequestNetworkParams extends NetworkParams {
        private String paymentId;

        public GetPaymentMethodByIdRequestNetworkParams() {
            super();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final GetPaymentMethodByIdRequestNetworkParams mNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mNetworkParams = new GetPaymentMethodByIdRequestNetworkParams();
        }

        public Builder() {
            mNetworkParams = new GetPaymentMethodByIdRequestNetworkParams();
        }

        public Builder setPaymentId(String paymentId) {
            mNetworkParams.paymentId = paymentId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public GetPaymentMethodByIdV3Request build() {
            return new GetPaymentMethodByIdV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return GetCreditCardV3Response.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        GetPaymentMethodByIdRequestNetworkParams params = (GetPaymentMethodByIdRequestNetworkParams) getNetworkParams();

        PaymentMethodsV3Service paymentMethodsV3Service = restAdapter.create(PaymentMethodsV3Service.class);

        Call<GetCreditCardV3Response> call = paymentMethodsV3Service.getPaymentMethodById(params.paymentId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<GetCreditCardV3Response> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making GET v3 payment methods -", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<GetCreditCardV3Response> call, Response<GetCreditCardV3Response> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<GetCreditCardV3Response> call, Throwable t) {
        super.onFailure(new GetCreditCardV3Response());
    }
}
