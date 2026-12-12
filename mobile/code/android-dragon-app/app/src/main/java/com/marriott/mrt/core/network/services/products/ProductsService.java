package com.marriott.mrt.core.network.services.products;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.services.products.request.ProductsRequestBodyParams;
import com.marriott.mrt.core.network.services.products.response.ProductDescriptionsListResponse;
import com.marriott.mrt.core.network.services.products.response.ProductsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Created by abarb345 on 1/13/17.
 */

public interface ProductsService {

    @POST("/v2/queries/products")
    Call<ProductsResponse> postProducts(@Query("include") String include, @Query("offset") String offset, @Body ProductsRequestBodyParams productsRequestBodyParams);

    @GET("/v2/products/{id}")
    Call<ProductsResponse> getProductsById(@Path("id") String id, @Query("include") String include, @Header(HeaderKeys.X_MEMBER_INFO) String eliteStatus);

    @GET("/v2/products/{id}")
    Call<ProductDescriptionsListResponse> getProductsDescriptions(@Path("id") String productId, @Query("include") String include);

}
