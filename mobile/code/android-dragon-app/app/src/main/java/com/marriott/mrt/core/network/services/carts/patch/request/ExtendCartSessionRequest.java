package com.marriott.mrt.core.network.services.carts.patch.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.response.HttpResponseStatus;
import com.marriott.mrt.core.network.services.carts.CartsService;
import com.marriott.mrt.core.network.services.carts.patch.response.ExtendCartSessionResponse;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ExtendCartSessionRequest extends DSAPNetworkRequest implements Callback<ExtendCartSessionResponse> {

    private static final String TAG = ExtendCartSessionRequest.class.getSimpleName();

    private ExtendCartSessionRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class ExtendCartSessionRequestNetworkParams extends NetworkParams {
        private ExtendCartSessionRequestBodyParams bodyParams;

        private String cartId;

        public ExtendCartSessionRequestNetworkParams() {
            super();
            bodyParams = new ExtendCartSessionRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private ExtendCartSessionRequestNetworkParams mPostCartsRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostCartsRequestNetworkParams = new ExtendCartSessionRequestNetworkParams();
        }

        //        public Builder addBodyParams(ExtendCartSessionRequestBodyParams postCartsRequestBodyParams) {
        //            mPostCartsRequestNetworkParams.bodyParams = postCartsRequestBodyParams;
        //            return this;
        //        }

        public Builder setCartId(String cartId) {
            mPostCartsRequestNetworkParams.cartId = cartId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public ExtendCartSessionRequest build() {
            return new ExtendCartSessionRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostCartsRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return ExtendCartSessionResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        ExtendCartSessionRequestNetworkParams params = (ExtendCartSessionRequestNetworkParams) getNetworkParams();
        CartsService service = restAdapter.create(CartsService.class);

        Call<ExtendCartSessionResponse> call = service.extendCartSession(params.cartId, params.bodyParams);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<ExtendCartSessionResponse> response = call.execute();
                onResponse(call, response);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making post carts -", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<ExtendCartSessionResponse> call, Response<ExtendCartSessionResponse> response) {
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
                super.onResponse(Response.success(new ExtendCartSessionResponse()));
            }
            else {
                super.onResponse(Response.error(response.code() < HttpResponseStatus.ERROR_BAD_REQUEST ?
                        HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR :
                        response.code(), ResponseBody.create(null, errorBodyString)));
            }
        }
        catch (Exception e) {
            super.onFailure(new ExtendCartSessionResponse());
        }
    }

    @Override
    public void onFailure(Call<ExtendCartSessionResponse> call, Throwable t) {
        super.onFailure(new ExtendCartSessionResponse());
    }
}
