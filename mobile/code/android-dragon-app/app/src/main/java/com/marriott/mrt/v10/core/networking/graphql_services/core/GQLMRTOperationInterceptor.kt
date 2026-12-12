package com.marriott.mrt.v10.core.networking.graphql_services.core

import android.content.Context
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddCustomerFeaturesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmbassadorConciergeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmexPrefillQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAssessCustomerRisksQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCartByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChallengeUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChasePrefillQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCheckInCheckOutConfirmationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandFOCMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandPrequalQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDeviceRegistrationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDigitalKeyInvitationSentMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartToModifyOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCustomerWishlistMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckInMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckOutMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyShareTokenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderServiceRequestsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCrmTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerAuthMetadataQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerCommunicationOptionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPaymentMethodsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPreferenceExperienceQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerWishlistQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceRegistrationTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceSharedKeyStaysQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDigitalKeyShareTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCancelAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttGetNUAStatusQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttOrderDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttUpdateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFindMyReservationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGenerateCustomerOneTimePasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPreferencesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetPersonalInfoPreferncesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetQrCodeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetRoomUpgradeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGiftCardTransactionHistoryQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGuestServicesAndServiceRequestsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtGiftCardInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidManageGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidMarkGiftCardsAsSeenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidNUAAwardRequestsAndRoomTypesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdProductExtrasQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdRoomDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdTermsAndConditionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterCustomerDeviceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterMobilePhoneMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRemoveGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidReportLostGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveAmbassadorServicePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveCustomerPersonalInfoPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSharedDigitalKeyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateAmbassadorExperiencePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartAddOnsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartNonRoomProductsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartRedemptionRecommendationsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerCommunicationOptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerSubscriptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyDownloadMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyUsedMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateLoyaltyRewardsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateSharedKeyStatusMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountActivityQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountProgramPartnersQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserCorporateRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRewardsInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateCustomerOneTimePasswordQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateOneTimePasswordAdaptiveMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewNewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidYearlyQuery
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.QueryParamKeys
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.ResourceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import javax.inject.Inject

/**
 * Interceptor that adds the GQL operation name as a path segment to the request. This is used
 * to help identify requests for analytics purposes.
 */
class GQLMRTOperationInterceptor @Inject constructor(
    private val authManager: AuthManager,
    @ApplicationContext val context: Context,
    private val lazyBookingRepository: dagger.Lazy<BookingRepository>,
    private val debugRepository: DebugRepository
) : Interceptor {

    private val tag by lazy { GQLMRTOperationInterceptor::class.java.simpleName }
    private val regexOperationName = ".*\"operationName\":\"(\\w*)\","

    /**
     * Deserialize our GQL operation signatures JSON so we can find the signature for each operation
     * and add it as a header on each MRT GQL request.
     */
    private val operationSignatures: GQLOperationSignatures? by lazy {
        ResourceUtils.readJsonResourceFile(
                MainApplication.getInstance(),
                R.raw.gql_operation_signatures,
                GQLOperationSignatures::class.java
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val operationName = getOperationName(originalRequest)

        if (operationName.isNullOrEmpty() && BuildConfig.IS_PROD) {
            // operation name not found - should never happen
            // request will be rejected in Prod so returning failure rather than hitting backend
            return Response.Builder()
                    .code(500)
                    .body("".toResponseBody(null))
                    .protocol(Protocol.HTTP_2)
                    .message("Failed to find operation name.")
                    .request(chain.request())
                    .build()
        } else {
            val newRequest = operationName?.let {
                val httpUrlBuilder = originalRequest.url.newBuilder()
                        .addPathSegment(operationName)

                val dsapClusterCode = debugRepository.getDSAPClusterCode()
                if (dsapClusterCode?.isNotEmpty() == true) {
                    httpUrlBuilder.addQueryParameter(QueryParamKeys.DSAP_CLUSTER, dsapClusterCode)
                }

                val newHeaders = getHeaders(originalRequest, operationName)
                originalRequest.newBuilder()
                        .url(httpUrlBuilder.build())
                        .headers(newHeaders)
                        .build()
            } ?: originalRequest

            return chain.proceed(newRequest)
        }
    }

    /**
     * Parse the "operationName" value from the GQL request body. If no operation name found,
     * this will be logged to our reporting tool for tracking since this should never happen in Prod.
     * @return null if the operation name can't be found
     */
    private fun getOperationName(request: Request): String? = try {
        val buffer = Buffer()
        request.newBuilder().build().body?.writeTo(buffer)
        val requestBody = buffer.readUtf8()

        var operationName = Regex(regexOperationName).find(requestBody)?.groupValues?.get(1)
        if (operationName.isNullOrEmpty()) {
            // couldn't find operation name in request body - should never happen
            // logging as error and capping the requestBody to 64 characters to limit the data sent
            CrashReporter.logWarning("Unable to find GQL operation name.", requestBody.take(64))
        }
        operationName
    } catch (e: Exception) {
        CrashReporter.logWarning(
            title = "Exception parsing GQL operation name.",
            message = request.url.toString(),
            properties = null,
            throwable = e,
        )
        TLogger.e(tag, "Exception parsing GQL operation name.", e)
        null
    }

    @Suppress("LongMethod")
    private fun getHeaders(request: Request, operation: String): Headers {
        return request.headers.newBuilder().apply {
            val authorizationType = getAuthorizationType(operation)
            val useBasicAuth = authorizationType != AuthorizationType.BEARER_ONLY
            val useBearerAuth = authorizationType != AuthorizationType.BASIC_ONLY
            val basicAuthToken = if (useBasicAuth) authManager.getBasicToken() else null

            addHeaderIfMissing(
                request,
                HeaderKeys.AUTHORIZATION,
                InterceptorUtils.getAuthorization(authManager, basicAuthToken, useBearerAuth)
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.X_DEVICE_ID,
                InterceptorUtils.HeaderValues.getXDeviceIdAndroid(context)
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.USER_AGENT,
                InterceptorUtils.getAppUserAgent()
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.ACCEPT_LANGUAGE,
                InterceptorUtils.getLanguageLocale()
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.GQL_CLIENT_NAME,
                InterceptorUtils.HeaderValues.GQL_CLIENT_NAME
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.GQL_CLIENT_VERSION,
                DeviceUtils.Versions.getSimpleVersionName()
            )
            addHeaderIfMissing(
                request,
                HeaderKeys.X_PRIVACY_IGNORE,
                true.toString()
            )

            /**
             * UXL for DTT is requesting that we send ing Correlation ID instead of X Request ID
             * Since we need X Request ID for existing prod UXL we are going to send them both in.
             * UXL told us that this will work but they must have the same value which is why
             * getting the request id once and putting it in X Request ID and Correlation ID
             */
            val requestId = InterceptorUtils.HeaderValues.getXRequestId()

            addHeaderIfMissing(
                request,
                HeaderKeys.X_REQUEST_ID,
                requestId
            )

            /**
             * Request from UXL (APP-47763) to update correlation id to {prefix}~X~{suffix}
             * Prefix can be no longer than 25 char and should be the operation name.
             * If name is longer that the first 13 chars and the last 12 char for the name.
             *
             * Suffix can be any unique value keeping it as requestId as we do in BAU
             */
            addHeaderIfMissing(
                request,
                HeaderKeys.CORRELATION_ID,
                "${DTTUtils.convertOperationNameToCorrelationIdPrefix(operation)}~X~$requestId"
            )

            lazyBookingRepository.get().getCurrentBookingModel()?.propertyCode?.let { propertyCode ->
                add(HeaderKeys.X_PROPERTY_CODE, propertyCode)
            }
            if (operation == AndroidCobrandPrequalQuery.OPERATION_NAME ||
                operation == AndroidCobrandFOCMutation.OPERATION_NAME
            ) {
                // Use to distinguish Android from iOS or web
                addHeaderIfMissing(
                    request,
                    HeaderKeys.GQL_COBRAND_CLIENT_ID,
                    InterceptorUtils.HeaderValues.GQL_CLIENT_NAME
                )
            }

            /**
             * This is used to manually override the GQL path in the embrace logging. Without this
             * the logging groups the GQL calls in the reports and wild cards the operation name.
             */
            addHeaderIfMissing(
                request,
                HeaderKeys.X_EMBRACE_PATH,
                "/$operation-gql"
            )

            CrashReporter.leaveBreadCrumb(
                    currentClass = GQLMRTOperationInterceptor::class.java,
                    methodName = "intercept",
                    details = "GQLMRTOperationInterceptor Interceptor 2 : $operation"
            )

            // when enabled, providing this header with a value of "true" will force the UXL layer
            // to validate the signatures in the lower environment similar to what is done in Prod
            if (debugRepository.isUXLForceSafelistingEnabled()) {
                addHeaderIfMissing(
                    request,
                    HeaderKeys.GQL_FORCE_SAFELISTING,
                    true.toString()
                )
            }

            addHeaderIfMissing(
                request,
                HeaderKeys.GQL_OPERATION_NAME,
                operation
            )

            operationSignatures?.getSignature(operation)?.let { signature ->
                addHeaderIfMissing(
                    request,
                    HeaderKeys.GQL_OPERATION_SIGNATURE,
                    signature
                )
            } ?: run {
                CrashReporter.leaveBreadCrumb(
                        currentClass = GQLMRTOperationInterceptor::class.java,
                        methodName = "intercept",
                        details = "GQLMRTOperationInterceptor No Signature : $operation"
                )

                TLogger.w(
                        tag,
                        "WARNING: No signature found for GQL operation: " +
                                "$operation. " +
                                "This request may be rejected in Production."
                )
                CrashReporter.logWarning(
                        "No signature found for GQL operation.",
                        operation
                )
            }
        }.build()
    }

    private enum class AuthorizationType {
        BASIC_ONLY, BEARER_ONLY, BASIC_AND_BEARER,
    }

    private fun Headers.Builder.addHeaderIfMissing(
            request: Request,
            headerName: String,
            headerValue: String
    ) {
        if (request.headers.get(headerName) == null) {
            add(headerName, headerValue)
        }
    }

    /**
     * Check what type of authorization is required for a given [Operation].
     */
    @Suppress("LongMethod")
    private fun getAuthorizationType(operation: String): AuthorizationType =
            when (operation) {
                // Add cases for BASIC_AND_BEARER when needed:
                AndroidFindMyReservationQuery.OPERATION_NAME,
                AndroidCheckInCheckOutConfirmationMutation.OPERATION_NAME,
                AndroidCancelOrderMutation.OPERATION_NAME,
                AndroidUpdateCustomerContactInformationMutation.OPERATION_NAME,
                AndroidConfirmCancelOrderMutation.OPERATION_NAME,
                AndroidCancelOrderLineItemMutation.OPERATION_NAME,
                AndroidConfirmCancelOrderLineItemMutation.OPERATION_NAME,
                AndroidCreateAwardOrderMutation.OPERATION_NAME,
                AndroidCancelAwardOrderMutation.OPERATION_NAME,
                AndroidDttUpdateAwardOrderMutation.OPERATION_NAME,
                AndroidDttCreateAwardOrderMutation.OPERATION_NAME,
                AndroidDttCancelAwardOrderMutation.OPERATION_NAME,
                AndroidRegisterCustomerDeviceMutation.OPERATION_NAME,
                AndroidGetRoomUpgradeQuery.OPERATION_NAME,
                AndroidUserAccountProgramPartnersQuery.OPERATION_NAME,
                AndroidChallengeUserAdaptiveQuery.OPERATION_NAME,
                AndroidValidateOneTimePasswordAdaptiveMutation.OPERATION_NAME,
                AndroidOfferByIdQuery.OPERATION_NAME,
                AndroidProductByIdProductExtrasQuery.OPERATION_NAME,
                AndroidProductByIdRoomDetailsQuery.OPERATION_NAME,
                AndroidProductByIdTermsAndConditionsQuery.OPERATION_NAME,
                AndroidCustomerAuthMetadataQuery.OPERATION_NAME,
                AndroidCreateCartMutation.OPERATION_NAME,
                AndroidCreateCartToModifyOrderMutation.OPERATION_NAME,
                AndroidCreateOrderMutation.OPERATION_NAME,
                AndroidCartByIdQuery.OPERATION_NAME,
                AndroidDeleteCartMutation.OPERATION_NAME,
                AndroidUpdateCartAddOnsMutation.OPERATION_NAME,
                AndroidUpdateOrderLineItemMutation.OPERATION_NAME,
                AndroidUpdateCartNonRoomProductsMutation.OPERATION_NAME,
                AndroidUpdateCartRedemptionRecommendationsMutation.OPERATION_NAME,
                AndroidCommerceCreateGuestListMutation.OPERATION_NAME,
                AndroidCreateGuestListMutation.OPERATION_NAME,
                AndroidRegisterMobilePhoneMutation.OPERATION_NAME,
                AndroidCreateDigitalCheckInMutation.OPERATION_NAME,
                AndroidSearchProductsByPropertyQuery.OPERATION_NAME,
                AndroidCreateDigitalCheckOutMutation.OPERATION_NAME,
                    -> {
                    AuthorizationType.BASIC_AND_BEARER
                }

                AndroidDeviceRegistrationTokenQuery.OPERATION_NAME,
                AndroidConfirmDeviceRegistrationMutation.OPERATION_NAME,
                AndroidCreateDigitalKeyMutation.OPERATION_NAME,
                AndroidUpdateDigitalKeyDownloadMutation.OPERATION_NAME,
                AndroidUpdateDigitalKeyUsedMutation.OPERATION_NAME,
                AndroidGetPersonalInfoPreferncesQuery.OPERATION_NAME,
                AndroidCobrandPrequalQuery.OPERATION_NAME,
                AndroidCobrandFOCMutation.OPERATION_NAME,
                AndroidUserBasicInformationQuery.OPERATION_NAME,
                AndroidAddCustomerFeaturesMutation.OPERATION_NAME,
                AndroidUpdateCustomerCommunicationOptionsMutation.OPERATION_NAME,
                AndroidCustomerCommunicationOptionsQuery.OPERATION_NAME,
                AndroidUserRewardsInformationQuery.OPERATION_NAME,
                AndroidUpdateUserPreferencesMutation.OPERATION_NAME,
                AndroidAssessCustomerRisksQuery.OPERATION_NAME,
                AndroidGenerateCustomerOneTimePasswordMutation.OPERATION_NAME,
                AndroidValidateCustomerOneTimePasswordQuery.OPERATION_NAME,
                AndroidUserAccountActivityQuery.OPERATION_NAME,
                AndroidUpdateUserContactInformationMutation.OPERATION_NAME,
                AndroidUpdateUserProfileMutation.OPERATION_NAME,
                AndroidUpdateUserPersonalInformationMutation.OPERATION_NAME,
                AndroidTripsQuery.OPERATION_NAME,
                AndroidDttTripsQuery.OPERATION_NAME,
                AndroidTripDetailsQuery.OPERATION_NAME,
                AndroidDttTripDetailsQuery.OPERATION_NAME,
                AndroidDttReservationDetailsQuery.OPERATION_NAME,
                AndroidDttGetNUAStatusQuery.OPERATION_NAME,
                AndroidDttOrderDetailsQuery.OPERATION_NAME,
                AndroidDttReservationStayInfoQuery.OPERATION_NAME,
                AndroidDttReservationMobileKeyInfoQuery.OPERATION_NAME,
                AndroidUpdateOrderMutation.OPERATION_NAME,
                AndroidUpdateOrderPaymentMethodMutation.OPERATION_NAME,
                AndroidUpdateLoyaltyRewardsMutation.OPERATION_NAME,
                AndroidRegisterLoyaltyPromotionsMutation.OPERATION_NAME,
                AndroidGuestServicesAndServiceRequestsQuery.OPERATION_NAME,
                AndroidCreateOrderServiceRequestsMutation.OPERATION_NAME,
                AndroidCreateStayServiceRequestMutation.OPERATION_NAME,
                AndroidCrmTokenQuery.OPERATION_NAME,
                AndroidCreateCustomerWishlistMutation.OPERATION_NAME,
                AndroidUpdateCustomerAuthPreferenceMutation.OPERATION_NAME,
                AndroidYearlyQuery.OPERATION_NAME,
                AndroidCustomerPaymentMethodsQuery.OPERATION_NAME,
                AndroidUpdateCustomerPaymentMethodMutation.OPERATION_NAME,
                AndroidDeleteCustomerPaymentMethodMutation.OPERATION_NAME,
                AndroidGetAmbassadorPreferencesQuery.OPERATION_NAME,
                AndroidCustomerPreferenceExperienceQuery.OPERATION_NAME,
                AndroidSaveAmbassadorServicePreferencesMutation.OPERATION_NAME,
                AndroidSaveCustomerPersonalInfoPreferencesMutation.OPERATION_NAME,
                AndroidUpdateAmbassadorExperiencePreferencesMutation.OPERATION_NAME,
                AndroidCustomerWishlistQuery.OPERATION_NAME,
                AndroidAmbassadorConciergeQuery.OPERATION_NAME,
                AndroidNUAAwardRequestsAndRoomTypesQuery.OPERATION_NAME,
                AndroidUpdateCustomerSubscriptionsMutation.OPERATION_NAME,
                AndroidAmexPrefillQuery.OPERATION_NAME,
                AndroidChasePrefillQuery.OPERATION_NAME,
                AndroidGetQrCodeQuery.OPERATION_NAME,
                AndroidHrtUpdateCustomerAuthPreferenceMutation.OPERATION_NAME,
                AndroidHrtUpdateCustomerContactInformationMutation.OPERATION_NAME,
                AndroidHrtUpdateCustomerPasswordMutation.OPERATION_NAME,
                AndroidCreateDigitalKeyShareTokenMutation.OPERATION_NAME,
                AndroidConfirmDigitalKeyInvitationSentMutation.OPERATION_NAME,
                AndroidUpdateSharedKeyStatusMutation.OPERATION_NAME,
                AndroidDigitalKeyShareTokenQuery.OPERATION_NAME,
                AndroidSharedDigitalKeyQuery.OPERATION_NAME,
                AndroidDeviceSharedKeyStaysQuery.OPERATION_NAME,
                AndroidUserRelationshipInformationQuery.OPERATION_NAME,
                AndroidUserCorporateRelationshipInformationQuery.OPERATION_NAME,
                AndroidViewGiftCardsQuery.OPERATION_NAME,
                AndroidViewNewGiftCardsQuery.OPERATION_NAME,
                AndroidAddGiftCardMutation.OPERATION_NAME,
                AndroidRemoveGiftCardMutation.OPERATION_NAME,
                AndroidReportLostGiftCardMutation.OPERATION_NAME,
                AndroidHrtGiftCardInfoQuery.OPERATION_NAME,
                AndroidGiftCardTransactionHistoryQuery.OPERATION_NAME,
                AndroidManageGiftCardMutation.OPERATION_NAME,
                AndroidMarkGiftCardsAsSeenMutation.OPERATION_NAME -> {
                    AuthorizationType.BEARER_ONLY
                }

                else -> {
                    AuthorizationType.BASIC_ONLY
                }
            }
}
