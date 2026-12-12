package com.marriott.mrt.core.network.services.products.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.IncludeParam;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.products.ProductsService;
import com.marriott.mrt.core.network.services.products.response.ProductDescriptionsListResponse;
import com.marriott.mrt.core.network.services.products.response.ProductsDescriptionResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Created by smish250(Sunil Mishra) on 3/14/2017.
 */

public class ProductsDescriptionsRequest extends DSAPNetworkRequest implements Callback<ProductDescriptionsListResponse> {
    public static final String INCLUDE_PRODUCT_DESCRIPTIONS = "products.descriptions";
    private static final String TAG = ProductsDescriptionsRequest.class.getSimpleName();

    private ProductsDescriptionsRequest(String senderTag, Priority priority, Boolean isAsync,
                                        Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                        ProductDescriptionsByIdRequestNetworkParams productDescriptionsByIdRequestNetworkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                productDescriptionsByIdRequestNetworkParams);
    }

    @Override
    public Class getNetworkResponseClass() {
        return ProductsDescriptionResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        ProductDescriptionsByIdRequestNetworkParams params = (ProductDescriptionsByIdRequestNetworkParams) getNetworkParams();
        ProductsService services = restAdapter.create(ProductsService.class);

        Call<ProductDescriptionsListResponse> call = services.getProductsDescriptions(params.productId, params.include);
        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<ProductDescriptionsListResponse> results = call.execute();
                onResponse(call, results);
            } catch (IOException exception) {
                TLogger.e(TAG, "makeNetworkRequest: error getting Products Descriptions - ", exception);
                onFailure(call, exception);
            }

        }
    }

    @Override
    public void onResponse(Call<ProductDescriptionsListResponse> call, Response<ProductDescriptionsListResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<ProductDescriptionsListResponse> call, Throwable throwable) {
        super.onFailure(new ProductDescriptionsListResponse());
    }

    private static class ProductDescriptionsByIdRequestNetworkParams extends NetworkParams {
        private String include;
        private String productId;
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final ProductDescriptionsByIdRequestNetworkParams productDescriptionsByIdRequestNetworkParams;

        /**
         * Create a builder to build a request.
         *
         * @param networkRequestSender [OPTIONAL] Used to get the sender tag which will save the response to the
         *                             response queue to return the response to the sender. May be {@code null} if the
         *                             sender does not need to handle the response, and it will not be saved to the
         *                             response queue.
         */
        @Deprecated
        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            productDescriptionsByIdRequestNetworkParams = new ProductDescriptionsByIdRequestNetworkParams();
        }

        public Builder() {
            productDescriptionsByIdRequestNetworkParams = new ProductDescriptionsByIdRequestNetworkParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public ProductsDescriptionsRequest build() {
            return new ProductsDescriptionsRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, productDescriptionsByIdRequestNetworkParams);
        }

        /**
         * [REQUIRED] Set the ID of the consumer
         *
         * @param productId The ID/marshaCode of the Property
         * @return
         */
        public Builder setProductId(String productId) {
            productDescriptionsByIdRequestNetworkParams.productId = productId;
            return this;
        }

        public ProductsDescriptionsRequest.Builder setIncludeParams(IncludeParam includeParam) {
            productDescriptionsByIdRequestNetworkParams.include = includeParam == null ? null :
                    includeParam.getIncludeParamaters();
            return this;
        }
    }
}
