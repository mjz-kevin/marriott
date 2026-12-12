package com.marriott.mrt.core.network.services.carts;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.carts.get.response.GetCartsByIdResponse;
import com.marriott.mrt.core.network.services.carts.patch.request.ExtendCartSessionRequestBodyParams;
import com.marriott.mrt.core.network.services.carts.patch.response.ExtendCartSessionResponse;
import com.marriott.mrt.core.network.services.carts.post.request.EditCartRequestBodyParams;
import com.marriott.mrt.core.network.services.carts.post.request.PostCartsRequestBodyParams;
import com.marriott.mrt.core.network.services.carts.post.response.EditCartResponse;
import com.marriott.mrt.core.network.services.carts.post.response.PostCartsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CartsService {

    @POST("/v2/carts")
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    Call<PostCartsResponse> postCarts(@Body PostCartsRequestBodyParams bodyParams);

    @POST("/v2/carts")
    @Headers(HeaderKeys.CONTENT_TYPE + ":" + HeaderValues.ACCEPT_APPLICATION_JSON)
    Call<PostCartsResponse> postCarts(@Body PostCartsRequestBodyParams bodyParams, @Query("include") String include);

    @GET("/v2/carts/{id}/items/{itemId}/total-pricing")
    Call<GetCartsByIdResponse> getCartsById(@Path("id") String id, @Path("itemId") String itemId);

    @POST("v2/carts/{existing-cart-id}")
    Call<EditCartResponse> editCart(@Path("existing-cart-id") String id, @Body EditCartRequestBodyParams bodyParams);

    @POST("v2/carts/{cartId}")
    Call<ExtendCartSessionResponse> extendCartSession(@Path("cartId") String id, @Body ExtendCartSessionRequestBodyParams bodyParams);

    @DELETE("v2/carts/{cartId}")
    Call<NetworkResponse> deleteCart(@Path("cartId") String id);
}
