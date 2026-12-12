package com.marriott.mrt.core.network.v3.services.payment_methods;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.services.payment_methods.post.response.PostPaymentMethodsResponse;
import com.marriott.mrt.core.network.v3.services.payment_methods.model.GetCreditCardV3Response;
import com.marriott.mrt.core.network.v3.services.payment_methods.request.PostPaymentMethodsV3RequestBodyParams;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * API interface for managing non-consumer (temporary) payment methods in V3.
 * These APIs are used when we add an alternate card in the booking flow.
 */
public interface PaymentMethodsV3Service {

    String V3_PAYMENT_METHODS_URL = "/v3/payment-methods";

    @GET(V3_PAYMENT_METHODS_URL + "/{paymentId}")
    Call<GetCreditCardV3Response> getPaymentMethodById(@Path("paymentId") String paymentId);

    @POST(V3_PAYMENT_METHODS_URL)
    Call<PostPaymentMethodsResponse> postPaymentMethods(@Body PostPaymentMethodsV3RequestBodyParams bodyParams,
                                                        @Header(HeaderKeys.X_PAYMENT_TRACKING_ID) String paymentTrackingId,
                                                        @Header(HeaderKeys.X_DEVICE_TRACKING_TOKEN) String deviceTrackingToken);
}
