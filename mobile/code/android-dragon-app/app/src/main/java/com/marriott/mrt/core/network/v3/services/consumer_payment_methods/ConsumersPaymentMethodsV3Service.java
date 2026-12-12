package com.marriott.mrt.core.network.v3.services.consumer_payment_methods;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.response.GetConsumerPaymentMethodsV3Response;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.response.EditPaymentMethodV3Response;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request.PostConsumerPaymentMethodV3RequestBodyParams;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.response.PostPaymentMethodsV3Response;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * API interface for managing consumers payment methods in V3 consumer's profile
 * Additional query parameter version must be passed and set to '3.1' to trigger Maglev F&R behavior.
 */
public interface ConsumersPaymentMethodsV3Service {

    @GET("/v3/consumers/{consumer-id}/payment-methods")
    Call<GetConsumerPaymentMethodsV3Response> getPaymentMethods(@Path("consumer-id") String consumerId,
                                                                @Query("version") String version);

    @POST("/v3/consumers/{consumer-id}/payment-methods")
    Call<PostPaymentMethodsV3Response> postPaymentMethod(@Path("consumer-id") String consumerId,
                                                         @Body PostConsumerPaymentMethodV3RequestBodyParams bodyParams,
                                                         @Query("version") String version, @Header(HeaderKeys.X_PAYMENT_TRACKING_ID) String paymentTrackingId,
                                                         @Header(HeaderKeys.X_DEVICE_TRACKING_TOKEN) String deviceTrackingToken);

    @PATCH("/v3/consumers/{consumer-id}/payment-methods/{paymentMethodId}")
    Call<EditPaymentMethodV3Response> editCard(@Path("consumer-id") String id,
                                               @Path("paymentMethodId") String paymentMethodId,
                                               @Body PostConsumerPaymentMethodV3RequestBodyParams bodyParams,
                                               @Query("version") String version, @Header(HeaderKeys.X_PAYMENT_TRACKING_ID) String paymentTrackingId,
                                               @Header(HeaderKeys.X_DEVICE_TRACKING_TOKEN) String deviceTrackingToken);

    @DELETE("/v3/consumers/{consumer-id}/payment-methods/{paymentMethodId}")
    Call<Void> deleteCard(@Path("consumer-id") String id,
                          @Path("paymentMethodId") String paymentMethodId, @Query("version") String version);

}
