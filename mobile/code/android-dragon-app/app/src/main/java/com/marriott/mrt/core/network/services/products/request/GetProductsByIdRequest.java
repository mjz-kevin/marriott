package com.marriott.mrt.core.network.services.products.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.IncludeParam;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.products.ProductsService;
import com.marriott.mrt.core.network.services.products.response.ProductsResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Provides information about Room Products. This includes rates, rate details, terms and condtions,
 * etc.
 * <p>
 * Documentation: https://confluence.marriott.com/display/API/V2+-+Products
 * <p>
 * Created by abarb345 on 2/7/17.
 */
public class GetProductsByIdRequest extends DSAPNetworkRequest implements Callback<ProductsResponse> {

    // Logging Tag
    private static final String TAG = GetProductsByIdRequest.class.getSimpleName();

    public static final String INCLUDE_TERMS_AND_CONDITIONS = "products.terms-and-conditions";
    public static final String INCLUDE_ACCEPTED_PAYMENT_METHODS = "products.accepted-payment-methods";
    public static final String INCLUDE_AVAILABLE_ADD_ONS = "products.available-add-ons";

    protected GetProductsByIdRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
            GetProductsByIdRequestParams getProductsByIdRequestParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                getProductsByIdRequestParams);
    }

    private static class GetProductsByIdRequestParams extends NetworkParams {
        private String productId;
        private String include;
        private String eliteStatus;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {

        private GetProductsByIdRequestParams mGetProductsByIdRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mGetProductsByIdRequestParams = new GetProductsByIdRequestParams();
        }

        public Builder setProductId(String productId) {
            mGetProductsByIdRequestParams.productId = productId;
            return this;
        }

        public Builder setMemberType(String eliteStatus) {
            mGetProductsByIdRequestParams.eliteStatus = eliteStatus;
            return this;
        }

        public Builder setIncludeParams(IncludeParam includeParam) {
            mGetProductsByIdRequestParams.include = includeParam == null ? null :
                    includeParam.getIncludeParamaters();
            return this;
        }

        @Override
        protected GetProductsByIdRequest.Builder getThis() {
            return this;
        }

        @Override
        public GetProductsByIdRequest build() {
            return new GetProductsByIdRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mGetProductsByIdRequestParams);
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return ProductsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        GetProductsByIdRequestParams params = (GetProductsByIdRequestParams) getNetworkParams();
        ProductsService services = restAdapter.create(ProductsService.class);

        Call<ProductsResponse> call = services.getProductsById(params.productId, params.include, params.eliteStatus);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        }
        else {
            try {
                Response<ProductsResponse> results = call.execute();
                onResponse(call, results);
            }
            catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting product ID's information- ", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<ProductsResponse> call, Response<ProductsResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<ProductsResponse> call, Throwable t) {
        super.onFailure(new ProductsResponse());
    }
}
