package com.marriott.mrt.core.network.v3.services.payment_methods.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.payment_methods.post.response.PostPaymentMethodsResponse;
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentProcessAttribute;
import com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service;
import com.marriott.mrt.core.network.v3.services.payment_methods.model.CreditCardV3Request;
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType;

import java.io.IOException;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Send card details using POST v3/payment-methods API
 * <p>
 * Created by vjoy121 on 12/24/20.
 */
public class PostPaymentMethodsV3Request extends DSAPV3NetworkRequest implements Callback<PostPaymentMethodsResponse> {

    private static final String TAG = PostPaymentMethodsV3Request.class.getSimpleName();

    private PostPaymentMethodsV3Request(String senderTag, Priority priority, Boolean isAsync,
                                        Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                        NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class PostPaymentMethodsRequestNetworkParams extends NetworkParams {
        private PostPaymentMethodsV3RequestBodyParams bodyParams;
        private String accertifyTransactionId;
        private String inAuthTransactionId;

        public PostPaymentMethodsRequestNetworkParams() {
            super();
            bodyParams = new PostPaymentMethodsV3RequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final PostPaymentMethodsRequestNetworkParams mPostPaymentMethodsRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostPaymentMethodsRequestNetworkParams = new PostPaymentMethodsRequestNetworkParams();
        }

        public Builder() {
            mPostPaymentMethodsRequestNetworkParams = new PostPaymentMethodsRequestNetworkParams();
        }

        public Builder addBodyParams(PostPaymentMethodsV3RequestBodyParams PostPaymentMethodsRequestBodyParams) {
            mPostPaymentMethodsRequestNetworkParams.bodyParams = PostPaymentMethodsRequestBodyParams;
            return this;
        }

        public Builder setType(CodeType type) {
            mPostPaymentMethodsRequestNetworkParams.bodyParams.setType(type);
            return this;
        }

        public Builder setCreditCards(ArrayList<CreditCardV3Request> creditCards) {
            mPostPaymentMethodsRequestNetworkParams.bodyParams.setCreditCards(creditCards);
            return this;
        }

        public Builder setBillingAddress(BillingAddress billingAddress) {
            mPostPaymentMethodsRequestNetworkParams.bodyParams.setBillingAddress(billingAddress);
            return this;
        }

        public Builder setMarshaCode(String marshaCode) {
            mPostPaymentMethodsRequestNetworkParams.bodyParams.setPaymentProcessAttribute(new PaymentProcessAttribute("propertyCode", marshaCode));
            return this;
        }


        public Builder setAccertifyTransactionId(String transactionId) {
            mPostPaymentMethodsRequestNetworkParams.accertifyTransactionId = transactionId;
            return this;
        }

        public Builder setInAuthTransactionId(String inAuthId) {
            mPostPaymentMethodsRequestNetworkParams.inAuthTransactionId = inAuthId;
            return this;
        }


        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public PostPaymentMethodsV3Request build() {
            return new PostPaymentMethodsV3Request(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostPaymentMethodsRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return PostPaymentMethodsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        PostPaymentMethodsRequestNetworkParams params = (PostPaymentMethodsRequestNetworkParams) getNetworkParams();

        PaymentMethodsV3Service paymentMethodsV3Service = restAdapter.create(PaymentMethodsV3Service.class);

        Call<PostPaymentMethodsResponse> call = paymentMethodsV3Service.postPaymentMethods(
                params.bodyParams, params.accertifyTransactionId, params.inAuthTransactionId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<PostPaymentMethodsResponse> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making post v3 payment methods -", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<PostPaymentMethodsResponse> call, Response<PostPaymentMethodsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<PostPaymentMethodsResponse> call, Throwable t) {
        super.onFailure(new PostPaymentMethodsResponse());
    }
}
