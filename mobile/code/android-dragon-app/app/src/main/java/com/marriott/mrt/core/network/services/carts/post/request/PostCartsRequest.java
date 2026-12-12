package com.marriott.mrt.core.network.services.carts.post.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.carts.CartsService;
import com.marriott.mrt.core.network.services.carts.post.response.PostCartsResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by abarb345 on 2/3/17.
 */

public class PostCartsRequest extends DSAPNetworkRequest implements Callback<PostCartsResponse> {

    private static final String TAG = PostCartsRequest.class.getSimpleName();

    private PostCartsRequest(String senderTag, Priority priority, Boolean isAsync,
                             Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                             NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class PostCartsRequestNetworkParams extends NetworkParams {
        private PostCartsRequestBodyParams bodyParams;

        public PostCartsRequestNetworkParams() {
            super();
            bodyParams = new PostCartsRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private PostCartsRequestNetworkParams mPostCartsRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mPostCartsRequestNetworkParams = new PostCartsRequestNetworkParams();
        }

        public Builder addBodyParams(PostCartsRequestBodyParams postCartsRequestBodyParams) {
            mPostCartsRequestNetworkParams.bodyParams = postCartsRequestBodyParams;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public PostCartsRequest build() {
            return new PostCartsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mPostCartsRequestNetworkParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return PostCartsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        PostCartsRequestNetworkParams params = (PostCartsRequestNetworkParams) getNetworkParams();
        CartsService service = restAdapter.create(CartsService.class);

        Call<PostCartsResponse> call;
        if (params.bodyParams.isCertificateOptionEnabled()) {
            call = service.postCarts(params.bodyParams, "carts.matching-certificates");
        } else {
            call = service.postCarts(params.bodyParams);
        }

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<PostCartsResponse> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error making post carts -", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<PostCartsResponse> call, Response<PostCartsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<PostCartsResponse> call, Throwable t) {
        super.onFailure(new PostCartsResponse());
    }
}
