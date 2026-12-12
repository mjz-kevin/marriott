package com.marriott.mrt.core.network.services.carts.post.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.carts.CartsService;
import com.marriott.mrt.core.network.services.carts.post.response.EditCartResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class EditCartRequest extends DSAPNetworkRequest implements Callback<EditCartResponse> {

    private static final String TAG = EditCartRequest.class.getSimpleName();

    private EditCartRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class EditCartRequestNetworkParams extends NetworkParams {
        private EditCartRequestBodyParams bodyParams;

        private String cartId;

        public EditCartRequestNetworkParams() {
            super();
            bodyParams = new EditCartRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private EditCartRequestNetworkParams mPostCartsRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostCartsRequestNetworkParams = new EditCartRequestNetworkParams();
        }

        public Builder addBodyParams(EditCartRequestBodyParams postCartsRequestBodyParams) {
            mPostCartsRequestNetworkParams.bodyParams = postCartsRequestBodyParams;
            return this;
        }

        public Builder setCartId(String cartId) {
            mPostCartsRequestNetworkParams.cartId = cartId;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public EditCartRequest build() {
            return new EditCartRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostCartsRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return EditCartResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        EditCartRequestNetworkParams params = (EditCartRequestNetworkParams) getNetworkParams();
        CartsService service = restAdapter.create(CartsService.class);

        Call<EditCartResponse> call = service.editCart(params.cartId, params.bodyParams);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<EditCartResponse> response = call.execute();
                onResponse(call, response);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making post carts -", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<EditCartResponse> call, Response<EditCartResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<EditCartResponse> call, Throwable t) {
        super.onFailure(new EditCartResponse());
    }
}
