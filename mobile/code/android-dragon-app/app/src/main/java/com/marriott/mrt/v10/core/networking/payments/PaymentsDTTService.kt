package com.marriott.mrt.v10.core.networking.payments

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.v3.services.payment_methods.model.GetCreditCardV3Response
import com.marriott.mrt.v10.core.networking.payments.request.CreatePaymentMethodRequest
import com.marriott.mrt.v10.core.networking.payments.response.CreatePaymentMethodResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

const val PAYMENT_METHOD_SYSTEM_DTT = "/ecommerce/v1/payment/payment-methods/{paymentMethodId}"
internal const val DTT_PAYMENT_METHODS_URL = "/ecommerce/v1/payment/payment-methods"

/**
 * Service used for the new payment methods DTT APIs
 */
interface PaymentsDTTService {

    @POST(DTT_PAYMENT_METHODS_URL)
    suspend fun createPaymentMethod(
            @Header(HeaderKeys.X_PAYMENT_TRACKING_ID) paymentTrackingId: String?,
            @Header(HeaderKeys.X_DEVICE_TRACKING_TOKEN) deviceTrackingToken: String?,
            @Body bodyParams: CreatePaymentMethodRequest
    ): CreatePaymentMethodResponse

    /**
     * Used to get payment info to be stored as a new payment Method
     *
     * @param paymentId
     * @return
     */
    @GET("$DTT_PAYMENT_METHODS_URL/{paymentMethodId}")
    suspend fun getPaymentMethodById(@Path("paymentMethodId") paymentId: String): GetCreditCardV3Response
}
