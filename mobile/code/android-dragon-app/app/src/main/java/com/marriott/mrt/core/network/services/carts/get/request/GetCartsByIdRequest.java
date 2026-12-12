package com.marriott.mrt.core.network.services.carts.get.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.carts.CartsService;
import com.marriott.mrt.core.network.services.carts.get.response.GetCartsByIdResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by abarb345 on 2/3/17.
 */

public class GetCartsByIdRequest extends DSAPNetworkRequest implements Callback<GetCartsByIdResponse> {

    private static final String TAG = GetCartsByIdRequest.class.getSimpleName();

    protected GetCartsByIdRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            GetCartsByIdRequestParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    private static class GetCartsByIdRequestParams extends NetworkParams {
        private String productId;
        private Integer itemId;
        private List<RateAmount> rateDetailsList;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private GetCartsByIdRequestParams mGetCartsByIdRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mGetCartsByIdRequestParams = new GetCartsByIdRequestParams();
        }

        public Builder setProductId(String productId) {
            mGetCartsByIdRequestParams.productId = productId;
            return this;
        }

        public Builder setItemId(Integer itemId) {
            mGetCartsByIdRequestParams.itemId = itemId;
            return this;
        }

        public Builder setProductResponse(List<RateAmount> rateDetailsList) {
            mGetCartsByIdRequestParams.rateDetailsList = rateDetailsList;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public GetCartsByIdRequest build() {
            return new GetCartsByIdRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mGetCartsByIdRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return GetCartsByIdResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        GetCartsByIdRequestParams params = (GetCartsByIdRequestParams) getNetworkParams();
        CartsService services = restAdapter.create(CartsService.class);

        Call<GetCartsByIdResponse> call = services.getCartsById(params.productId, params.itemId.toString());
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<GetCartsByIdResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting GetCartsByIdRequest - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<GetCartsByIdResponse> call, Response<GetCartsByIdResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<GetCartsByIdResponse> call, Throwable t) {
        super.onFailure(new GetCartsByIdResponse());
    }
}
