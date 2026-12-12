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
 * Created by abarb345 on 1/13/17.
 */

public class ProductsRequest extends DSAPNetworkRequest implements Callback<ProductsResponse> {

    private static final String TAG = ProductsRequest.class.getSimpleName();

    public static final String INCLUDE_BASIC_INFORMATION = "products.basic-information";
    @Deprecated() // use [GetProductsByIdRequest.INCLUDE_ACCEPTED_PAYMENT_METHODS]
    public static final String INCLUDE_ACCEPTED_PAYMENT_METHODS = "products.accepted-payment-methods";
    public static final String INCLUDE_AVAILABILITY_ATTRIBUTES = "products.availability-attributes";
    @Deprecated() // use GetProductsByIdRequest.INCLUDE_AVAILABLE_ADD_ONS
    public static final String INCLUDE_AVAILABLE_ADD_ONS = "products.available-add-ons";
    public static final String INCLUDE_RATES = "products.rates";
    public static final String INCLUDE_RATE_DETAILS = "products.rate-details";
    public static final String INCLUDE_NOTICES = "properties.notices";
    @Deprecated() // use GetProductsByIdRequest.INCLUDE_TERMS_AND_CONDITIONS
    public static final String INCLUDE_TERMS_AND_CONDITIONS = "products.terms-and-conditions";
    public static final String INCLUDE_ATTRIBUTES = "products.attributes";
    public static final String INCLUDE_TOTAL_PRICING = "products.total-pricing";

    private ProductsRequest(String senderTag, Priority priority, Boolean isAsync,
                            Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                            ProductsRequestNetworkParams productsRequestNetworkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                productsRequestNetworkParams);
    }

    private static class ProductsRequestNetworkParams extends NetworkParams {
        private String include;
        private String offset;
        private ProductsRequestBodyParams bodyParams;

        public ProductsRequestNetworkParams() {
            super();
            bodyParams = new ProductsRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final ProductsRequestNetworkParams productsRequestNetworkParams;

        /**
         * Create a builder to build a request.
         *
         * @param networkRequestSender [OPTIONAL] Used to get the sender tag which will save the ProductsResponse to the
         *                             ProductsResponse queue to return the ProductsResponse to the sender. May be
         *                             {@code null} if the sender does not need to handle the ProductsResponse, and it
         *                             will not be saved to the ProductsResponse queue.
         */
        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            productsRequestNetworkParams = new ProductsRequestNetworkParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        public Builder setIncludeParams(IncludeParam includeParam) {
            productsRequestNetworkParams.include = includeParam == null ? null :
                    includeParam.getIncludeParamaters();
            return this;
        }

        public Builder setOffset(String offset) {
            productsRequestNetworkParams.offset = offset;
            return this;
        }

        public Builder addBodyParams(ProductsRequestBodyParams productsRequestBodyParams) {
            productsRequestNetworkParams.bodyParams = productsRequestBodyParams;
            return this;
        }

        @Override
        public ProductsRequest build() {
            return new ProductsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, productsRequestNetworkParams);
        }

    }

    @Override
    public Class getNetworkResponseClass() {
        return ProductsResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        ProductsRequestNetworkParams params = (ProductsRequestNetworkParams) getNetworkParams();
        ProductsService services = restAdapter.create(ProductsService.class);

        Call<ProductsResponse> call = services.postProducts(params.include, params.offset,
                params.bodyParams);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<ProductsResponse> results = call.execute();
                onResponse(call, results);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting Products - ", e);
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
