package com.marriott.mrt.v10.core.repositories.paymentmethods

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerPaymentMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeleteCustomerPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PaymentMethodExpirationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPaymentMethodInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.services.payment_methods.post.response.PostPaymentMethodsResponse
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.delete.request.DeleteConsumerPaymentMethodV3Request
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.delete.response.DeletePaymentMethodResponse
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.request.GetConsumerPaymentMethodsV3Request
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.display.response.GetConsumerPaymentMethodsV3Response
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.request.EditConsumerPaymentMethodV3Request
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.edit.response.EditPaymentMethodV3Response
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request.PostConsumerPaymentMethodV3Request
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request.PostConsumerPaymentMethodV3RequestBodyParams
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.response.PostPaymentMethodsV3Response
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentMethod
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentProcessAttribute
import com.marriott.mrt.core.network.v3.services.payment_methods.model.CreditCardV3Request
import com.marriott.mrt.core.network.v3.services.payment_methods.model.GetCreditCardV3Response
import com.marriott.mrt.core.network.v3.services.payment_methods.request.GetPaymentMethodByIdV3Request
import com.marriott.mrt.core.network.v3.services.payment_methods.request.PostPaymentMethodsV3Request
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.graphql_services.services.PaymentGQLService
import com.marriott.mrt.v10.core.networking.payments.PAYMENT_METHOD_SYSTEM_DTT
import com.marriott.mrt.v10.core.networking.payments.PaymentsDTTService
import com.marriott.mrt.v10.core.networking.payments.request.CreatePaymentMethodRequest
import com.marriott.mrt.v10.core.networking.payments.request.CreditCardRequestBody
import com.marriott.mrt.v10.core.networking.payments.response.CreatePaymentMethodResponse
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.PaymentCardUtils
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

class PaymentMethodsBuilder @Inject constructor(
        private val dateResolver: MRTDateResolver,
        private val lookupsRepository: LookupsRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val paymentGQLService: PaymentGQLService,
        private val contentResolver: MRTContentResolver,
        @Named(NetworkEndpointModule.DSAPV3_ENDPOINT)
        private val dsap3Endpoint: RetrofitEndpoint,
        private val dttBookingUtils: DTTBookingUtils
) {

    companion object {
        private val TAG: String by lazy { PaymentMethodsBuilder::class.java.simpleName }
        private const val CO_BRAND_ISSUER_TYPE_CODE_CHASE = "CH"
    }

    private val expiryDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY)
    }

    /**
     * Fetches and returns the list of payment methods associated with the user's profile.
     * Feature flagged to select the corresponding gql or eApi get user payment methods call.
     * [com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service]
     */
    suspend fun build(
            existingModel: PaymentMethodsModel?,
            customerId: String
    ): Either<PaymentMethodsModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(TAG, "build: $customerId")
        val lookup = fetchLookups()
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.USER_PAYMENTS_USE_EAPI)) {
            val getResponse = eAPIGetPaymentMethods(customerId)
            getResponse.mapToEither(getResponse.appErrorMessage) {
                mapResponseToPaymentMethods(customerId, it.paymentMethods, lookup)
            }
        } else {
            gqlGetPaymentMethods(customerId, lookup)
        }
    }

    /**
     * Fetches the payment method by ID from v3/payment-methods (NON-consumer payment APIs).
     * [com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service]
     *
     * Note that this ID is NOT the same as the paymentMethodId returned in a consumer payment method response.
     */
    suspend fun getPaymentMethodById(paymentId: String): Either<UserPaymentMethodModel, ApiError> {
        val response = getTempPaymentMethodDetails(paymentId)

        if (response.isHttpStatusCodeSuccess) {
            response.creditCards.firstOrNull()?.let {
                return Either.Success(
                        UserPaymentMethodModel(
                                id = paymentId,
                                customerId = TEMPORARY_PAYMENT_METHOD_ID,
                                issuerType = it.type.code,
                                last4DigitCardNumber = it.lastFourDigits.orEmpty(),
                                expMonth = it.expiration?.month.getOrDefault(),
                                expYear = it.expiration?.year.getOrDefault(),
                                freedomPayToken = response.creditCards.firstOrNull()?.number
                        )
                )
            }
        }

        return Either.Failure(response.asApiError())
    }

    /**
     * Creates a new payment method, NOT associated with the user's profile, that can be used for a one-time payment.
     * [com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service]
     */
    suspend fun useNewCard(
            tempModel: TemporaryPaymentMethod,
            propertyId: String,
            uxlMigrationStatusHeader: String?,
            accertifyId: String?,
            inAuthId: String?,
            productPaymentMethods: List<ProductPaymentMethods>?
    ): Either<PaymentMethodsModel, ApiError> {
        return if (
            dttBookingUtils.isDTTPaymentMethodsService(propertyId, uxlMigrationStatusHeader)
        ) {
            dTTPaymentMethods(productPaymentMethods, tempModel, propertyId, accertifyId, inAuthId)
        } else {
            eAPIPaymentMethods(tempModel, propertyId, accertifyId, inAuthId, productPaymentMethods)
        }
    }

    /**
     * Saves a new payment method to the user's profile.
     * [com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service]
     */
    suspend fun add(
            paymentMethodModel: UnsavedPaymentMethod,
            customerId: String,
            accertifyId: String?,
            inAuthId: String?,
            memberInfo: MemberInformation?
    ): Either<PaymentMethodsModel, ApiError> {
        val addResponse = addPaymentMethod(
                paymentMethodModel = paymentMethodModel,
                customerId = customerId,
                accertifyId = accertifyId,
                inAuthId = inAuthId,
                memberInfo = memberInfo
        )
        val lookup = fetchLookups()

        return addResponse.mapToEither(addResponse.appErrorMessage) {
            mapResponseToPaymentMethods(customerId, it.paymentMethods, lookup)
        }
    }

    /**
     * Modifies an existing payment method on the user's profile.
     * Feature flagged to select the corresponding gql or eApi edit payment call.
     * [com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service]
     */
    suspend fun edit(
            paymentMethodModel: ModifiedPaymentMethod,
            customerId: String,
            accertifyId: String?,
            inAuthId: String?
    ): Either<PaymentMethodsModel, ApiError> = withContext(Dispatchers.IO) {
        val lookup = fetchLookups()
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.USER_PAYMENTS_USE_EAPI)) {
            val editResponse = eAPIEditPaymentMethod(
                    paymentMethodModel = paymentMethodModel,
                    customerId = customerId,
                    accertifyId = accertifyId,
                    inAuthId = inAuthId
            )

            editResponse.mapToEither(editResponse.appErrorMessage) {
                mapResponseToPaymentMethods(customerId, it.paymentMethods, lookup)
            }
        } else {
            val headers = mapOf(
                    Pair(HeaderKeys.X_PAYMENT_TRACKING_ID, accertifyId.orEmpty()),
                    Pair(HeaderKeys.X_DEVICE_TRACKING_TOKEN, inAuthId.orEmpty())
            )
            gqlEditPaymentMethod(paymentMethodModel, headers, lookup, customerId)
        }
    }

    /**
     * Removes an existing payment method from the user's profile.
     * Feature flagged to select the corresponding gql or eApi delete payment method.
     * [com.marriott.mrt.core.network.v3.services.consumer_payment_methods.ConsumersPaymentMethodsV3Service]
     */
    suspend fun delete(paymentMethodId: String, customerId: String): Either<Unit, ApiError> =
            withContext(
                    Dispatchers.IO
            ) {
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.USER_PAYMENTS_USE_EAPI)) {
                    val deleteResponse = eAPIDeletePaymentMethod(paymentMethodId, customerId)
                    deleteResponse.mapToEither(deleteResponse.appErrorMessage) {}
                } else {
                    val deleteResponse = gqlDeletePaymentMethod(paymentMethodId, customerId)
                    deleteResponse.mapToEither(
                            contentResolver.getString(R.string.DELETE_CREDIT_CARD_ERROR)
                    ) {}
                }
            }

    private suspend fun fetchLookups(): LookupModel? = withContext(Dispatchers.IO) {
        lookupsRepository.purposeTypes.observeLookup().filterTerminalValues().first().value()
    }

    private suspend fun eAPIGetPaymentMethods(
            customerId: String
    ): GetConsumerPaymentMethodsV3Response = fetchRequest(
            GetConsumerPaymentMethodsV3Request.Builder()
                    .setConsumerId(customerId)
                    .build()
    )

    private suspend fun usePaymentMethod(
            paymentMethodModel: TemporaryPaymentMethod,
            propertyId: String,
            accertifyId: String?,
            inAuthId: String?,
            productPaymentMethods: List<ProductPaymentMethods>?
    ): PostPaymentMethodsResponse {
        val postPaymentMethodRequest = PostPaymentMethodsV3Request.Builder()
                .setType(CodeType(getPaymentMethodType(productPaymentMethods)))
                .setCreditCards(
                        arrayListOf(
                                CreditCardV3Request(
                                        paymentMethodModel.creditCardNumber,
                                        paymentMethodModel.cvv,
                                        PaymentCardUtils.getExpirationObject(
                                                paymentMethodModel.expiryDate,
                                                expiryDateFormat
                                        ),
                                        paymentMethodModel.cardholderName,
                                        CodeType(paymentMethodModel.typeCode)
                                )
                        )
                )
                .setMarshaCode(propertyId)
                .setAccertifyTransactionId(accertifyId)
                .setInAuthTransactionId(inAuthId)

        // provide zip code if the user entered it
        if (!paymentMethodModel.zipCode.isNullOrBlank()) {
            postPaymentMethodRequest.setBillingAddress(BillingAddress(paymentMethodModel.zipCode))
        }

        return fetchRequest(postPaymentMethodRequest.build())
    }

    private suspend fun getTempPaymentMethodDetails(paymentId: String): GetCreditCardV3Response {
        val request = GetPaymentMethodByIdV3Request.Builder()
                .setPaymentId(paymentId)
        return fetchRequest(request.build())
    }

    private suspend fun addPaymentMethod(
            paymentMethodModel: UnsavedPaymentMethod,
            customerId: String,
            accertifyId: String?,
            inAuthId: String?,
            memberInfo: MemberInformation?
    ): PostPaymentMethodsV3Response {
        val bodyParams = PostConsumerPaymentMethodV3RequestBodyParams.Builder()
                .setPaymentMethodType(PaymentMethod.V3_PAYMENT_METHOD_TYPE_CODE)
                .setPreferred(paymentMethodModel.isPreferred)
                .setPaymentIssuerType(paymentMethodModel.typeCode)
                .setPanLast4(paymentMethodModel.lastFourDigits)
                .setExpiration(
                        PaymentCardUtils.getExpirationObject(
                                paymentMethodModel.expiryDate,
                                expiryDateFormat
                        )
                )
                .setCvv(paymentMethodModel.cvv)
                .setCcNumber(paymentMethodModel.creditCardNumber)
                .setNickname(paymentMethodModel.nickname)
                .setPurpose(paymentMethodModel.purposeCode)
                .setMemberInformation(memberInfo)

        // provide zip code if the user entered it
        if (!paymentMethodModel.zipCode.isNullOrBlank()) {
            bodyParams.setBillingAddress(BillingAddress(paymentMethodModel.zipCode))
        }

        val postPaymentMethodRequest = PostConsumerPaymentMethodV3Request.Builder()
                .setConsumerId(customerId)
                .setAccertifyTransactionId(accertifyId)
                .setInAuthTransactionId(inAuthId)
                .addBodyParams(bodyParams.build())
                .build()

        return fetchRequest(postPaymentMethodRequest)
    }

    private suspend fun eAPIEditPaymentMethod(
            paymentMethodModel: ModifiedPaymentMethod,
            customerId: String,
            accertifyId: String?,
            inAuthId: String?
    ): EditPaymentMethodV3Response {
        val bodyParams = PostConsumerPaymentMethodV3RequestBodyParams.Builder()
                .setPreferred(paymentMethodModel.isPreferred)
                .setNickname(paymentMethodModel.nickname)
                .setRevisionToken(paymentMethodModel.revisionToken)
                .setExpiration(
                        PaymentCardUtils.getExpirationObject(
                                paymentMethodModel.expiryDate,
                                expiryDateFormat
                        )
                )
                .setPurpose(paymentMethodModel.purposeCode)
                .setPaymentIssuerType(paymentMethodModel.typeCode)

        // provide zip code if the user entered it
        if (!paymentMethodModel.zipCode.isNullOrBlank()) {
            bodyParams.setBillingAddress(BillingAddress(paymentMethodModel.zipCode))
        }

        val postPaymentMethodRequest = EditConsumerPaymentMethodV3Request.Builder()
                .setConsumerId(customerId)
                .setAccertifyTransactionId(accertifyId)
                .setInAuthTransactionId(inAuthId)
                .setPaymentId(paymentMethodModel.paymentId)
                .addBodyParams(bodyParams.build())
                .build()

        return fetchRequest(postPaymentMethodRequest)
    }

    private suspend fun eAPIDeletePaymentMethod(
            paymentMethodId: String,
            customerId: String
    ): DeletePaymentMethodResponse = fetchRequest(
            DeleteConsumerPaymentMethodV3Request.Builder()
                    .setConsumerId(customerId)
                    .setPaymentMethodId(paymentMethodId)
                    .build()
    )

    /**
     * Method for fetching and mapping of the user payment methods
     * */
    private suspend fun gqlGetPaymentMethods(
            customerId: String,
            lookup: LookupModel?
    ): Either<PaymentMethodsModel, ApiError> = withContext(Dispatchers.IO) {
        val response = paymentGQLService.getCustomerPaymentMethods(customerId)
        response.mapToEither(
                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        ) { responseData ->
            val paymentMethods = responseData?.customerPaymentMethods
            PaymentMethodsModel(
                    id = customerId,
                    paymentMethods = paymentMethods?.mapNotNull {
                        it?.let { paymentMethod ->
                            mapUserPaymentMethods(
                                    paymentMethod.customerPaymentMethod,
                                    lookup,
                                    customerId
                            )
                        }
                    } ?: emptyList()
            )
        }
    }

    /**
     * Modifies an existing payment method on the user's profile and map the
     * modify payment gql response to the PaymentMethodsModel
     * */
    private suspend fun gqlEditPaymentMethod(
            paymentMethodModel: ModifiedPaymentMethod,
            headers: Map<String, String>,
            lookup: LookupModel?,
            customerId: String
    ): Either<PaymentMethodsModel, ApiError> = withContext(Dispatchers.IO) {
        val input = UpdateCustomerPaymentMethodInput(
                customerId = customerId,
                expiration = PaymentCardUtils.getExpirationObject(
                        paymentMethodModel.expiryDate,
                        expiryDateFormat
                )?.run {
                    PaymentMethodExpirationInput(month.getOrDefault(), year.getOrDefault())
                }.toOptional(),
                id = paymentMethodModel.paymentId,
                nickname = paymentMethodModel.nickname.toOptional(),
                preferred = paymentMethodModel.isPreferred.toOptional(),
                purpose = LookupInput(paymentMethodModel.purposeCode).toOptional(),
                revisionToken = paymentMethodModel.revisionToken.toOptional()
        )

        val response = paymentGQLService.updateCustomerPaymentMethod(input, headers)
        response.mapToEither(
                contentResolver.getString(R.string.CREDIT_CARD_SAVE_ERROR)
        ) { responseData ->
            val paymentMethods = responseData?.updateCustomerPaymentMethod?.paymentMethods
            PaymentMethodsModel(
                    id = customerId,
                    paymentMethods = paymentMethods?.mapNotNull {
                        it?.let { paymentMethod ->
                            mapUserPaymentMethods(
                                    paymentMethod.customerPaymentMethod,
                                    lookup,
                                    customerId
                            )
                        }
                    } ?: emptyList()
            )
        }
    }

    /**
     * Method Removes an existing payment from the user's profile.
     * */
    private suspend fun gqlDeletePaymentMethod(
            paymentMethodId: String,
            customerId: String
    ) = withContext(Dispatchers.IO) {
        paymentGQLService.deleteCustomerPaymentMethod(
                DeleteCustomerPaymentMethodInput(
                        customerId,
                        paymentMethodId,
                )
        )
    }

    private fun mapResponseToPaymentMethods(
            customerId: String,
            paymentMethods: List<PaymentMethod>?,
            lookup: LookupModel?,
    ) = PaymentMethodsModel(
            id = customerId,
            paymentMethods = paymentMethods?.map {
                UserPaymentMethodModel(
                        id = it.paymentMethodId,
                        customerId = customerId,
                        encodedPaymentData = it.encodedPaymentMethodData,
                        paymentMethodType = it.paymentMethodType.code,
                        issuerType = it.paymentMethodIssuerType.code,
                        last4DigitCardNumber = it.panLast4,
                        cardNickName = it.nickname,
                        purposeCode = it.purpose.code,
                        purposeDescription = it.purpose.code?.let { code ->
                            getPurposeTypeDescriptionFromLookup(
                                    code, lookup
                            )
                        },
                        createTimestamp = it.createTimestamp,
                        updateTimestamp = it.updateTimestamp,
                        expMonth = it.expiration?.month.getOrDefault(),
                        expYear = it.expiration?.year.getOrDefault(),
                        isCoBrand = isCoBrandCard(it.cobrand?.issuer?.code),
                        coBrandIssuerCode = it.cobrand?.issuer?.code,
                        coBrandProductCode = it.cobrand?.issuerProduct?.code,
                        isPreferred = it.preferred,
                        freedomPayToken = it.freedomPayToken,
                        revisionToken = it.revisionToken
                )
            } ?: emptyList()
    )

    private suspend fun eAPIPaymentMethods(
            tempModel: TemporaryPaymentMethod,
            propertyId: String,
            accertifyId: String?,
            inAuthId: String?,
            productPaymentMethods: List<ProductPaymentMethods>?
    ): Either<PaymentMethodsModel, ApiError> {
        val createResponse = usePaymentMethod(
                paymentMethodModel = tempModel,
                propertyId = propertyId,
                accertifyId = accertifyId,
                inAuthId = inAuthId,
                productPaymentMethods = productPaymentMethods
        )
        if (!createResponse.isHttpStatusCodeSuccess) {
            return Either.Failure(createResponse.asApiError(createResponse.appErrorMessage))
        }

        // only proceeds if creation was successful
        return when (val getResponse = getPaymentMethodById(createResponse.id)) {
            is Either.Success -> Either.Success(
                    PaymentMethodsModel(
                            id = TEMPORARY_PAYMENT_METHOD_ID,
                            paymentMethods = listOf(getResponse.value)
                    )
            )

            is Either.Failure -> Either.Failure(getResponse.reason)
        }
    }

    /**
     * Method for mapping customer payment method to the UserPaymentMethodsModel
     * */
    private fun mapUserPaymentMethods(
            customerPaymentMethod: CustomerPaymentMethod,
            lookup: LookupModel?,
            customerId: String
    ) = customerPaymentMethod.run {
        UserPaymentMethodModel(
                id = id,
                customerId = customerId,
                encodedPaymentData = encodedData,
                paymentMethodType = type?.code,
                issuerType = issuerType?.code,
                last4DigitCardNumber = panLast4.orEmpty(),
                cardNickName = nickname,
                purposeCode = purpose?.code,
                purposeDescription = getPurposeTypeDescriptionFromLookup(
                        purpose?.code.orEmpty(),
                        lookup
                ),
                createTimestamp = createTimestamp.toString(),
                updateTimestamp = updateTimestamp.toString(),
                expMonth = expiration?.month.getOrDefault(),
                expYear = expiration?.year.getOrDefault(),
                isCoBrand = isCoBrandCard(cobrand?.issuer?.code),
                coBrandIssuerCode = cobrand?.issuer?.code,
                coBrandProductCode = cobrand?.issuerProduct?.code,
                isPreferred = preferred.getOrFalse(),
                freedomPayToken = freedomPayToken,
                revisionToken = revisionToken
        )
    }

    private fun getPurposeTypeDescriptionFromLookup(
            purposeCode: String,
            lookup: LookupModel?
    ): String? =
            lookup?.dataItemList?.firstOrNull {
                purposeCode.equals(
                        it.code,
                        ignoreCase = true
                )
            }?.description

    private fun isCoBrandCard(issuerCode: String?): Boolean =
            issuerCode?.contentEquals(CO_BRAND_ISSUER_TYPE_CODE_CHASE) == true

    private fun getPaymentMethodType(productPaymentMethods: List<ProductPaymentMethods>?): String {
        var acceptedPaymentMethodCode: String? = null
        val creditCardPaymentTypes = ProductPaymentMethods.ccPaymentTypes

        for (acceptedPaymentMethod in productPaymentMethods.orEmpty()) {
            creditCardPaymentTypes.firstOrNull {
                acceptedPaymentMethod.id.equals(
                        other = it,
                        ignoreCase = true
                )
            }?.let {
                acceptedPaymentMethodCode = it
            }
        }
        return acceptedPaymentMethodCode.getOrDefault(ProductPaymentMethods.CODE_5_CC_GUARANTEE)
    }

    // DTT functions

    private suspend fun dTTPaymentMethods(
            productPaymentMethods: List<ProductPaymentMethods>?,
            tempModel: TemporaryPaymentMethod,
            propertyId: String,
            accertifyId: String?,
            inAuthId: String?
    ): Either<PaymentMethodsModel, ApiError> {
        val paymentIdResponse =
                getPaymentMethodIDDTT(
                        productPaymentMethods,
                        tempModel,
                        propertyId,
                        accertifyId,
                        inAuthId
                )

        return when (paymentIdResponse) {
            is Either.Success -> {
                getPaymentMethodDTT(paymentIdResponse.value.paymentMethodId)
            }

            is Either.Failure -> {
                paymentIdResponse
            }
        }
    }

    private suspend fun getPaymentMethodIDDTT(
            productPaymentMethods: List<ProductPaymentMethods>?,
            tempModel: TemporaryPaymentMethod,
            propertyId: String,
            accertifyId: String?,
            inAuthId: String?
    ): Either<CreatePaymentMethodResponse, ApiError> {
        val request = CreatePaymentMethodRequest(
                type = CodeType(getPaymentMethodType(productPaymentMethods)),
                creditCards = listOf(
                        CreditCardRequestBody(
                                number = tempModel.creditCardNumber,
                                type = CodeType(tempModel.typeCode),
                                cardHolderName = tempModel.cardholderName,
                                expirationDate = PaymentCardUtils.getExpirationObject(
                                        tempModel.expiryDate,
                                        expiryDateFormat
                                )
                        )
                ),
                billingAddress = BillingAddress(tempModel.zipCode),
                paymentProcessAttributes = listOf(
                        PaymentProcessAttribute("propertyCode", propertyId)
                )
        )

        val paymentMethodIdResponse = executeModelProviderRequest {
            dsap3Endpoint.service<PaymentsDTTService>().createPaymentMethod(
                    bodyParams = request,
                    paymentTrackingId = accertifyId,
                    deviceTrackingToken = inAuthId
            )
        }

        return when (paymentMethodIdResponse) {
            is Either.Success -> {
                Either.Success(paymentMethodIdResponse.value)
            }

            is Either.Failure -> {
                Either.Failure(paymentMethodIdResponse.reason)
            }
        }
    }

    private suspend fun getPaymentMethodDTT(
            paymentMethodId: String
    ): Either<PaymentMethodsModel, ApiError> {
        val paymentMethodResponse = executeModelProviderRequest {
            dsap3Endpoint.service<PaymentsDTTService>().getPaymentMethodById(paymentMethodId)
        }

        return when (paymentMethodResponse) {
            is Either.Success -> {
                if (paymentMethodResponse.value.creditCards.firstOrNull() != null) {
                    val creditCard = paymentMethodResponse.value.creditCards.first()
                    val userPaymentMethods = listOf(
                            UserPaymentMethodModel(
                                    id = paymentMethodId,
                                    customerId = TEMPORARY_PAYMENT_METHOD_ID,
                                    issuerType = creditCard.type.code,
                                    last4DigitCardNumber = creditCard.lastFourDigits.orEmpty(),
                                    expMonth = creditCard.expiration?.month.getOrDefault(),
                                    expYear = creditCard.expiration?.year.getOrDefault(),
                                    freedomPayToken = paymentMethodResponse.value.creditCards.firstOrNull()?.number
                            )
                    )

                    Either.Success(
                            PaymentMethodsModel(
                                    id = TEMPORARY_PAYMENT_METHOD_ID,
                                    paymentMethods = userPaymentMethods
                            )
                    )
                } else {
                    val message = "Error fetching payment method"
                    val error = ApiError(message = message, system = PAYMENT_METHOD_SYSTEM_DTT)

                    logError(
                            apiError = error,
                            message = error.message ?: message
                    )

                    Either.Failure(error)
                }
            }

            is Either.Failure -> {
                Either.Failure(paymentMethodResponse.reason)
            }
        }
    }

    private fun logError(
            apiError: ApiError,
            errorTitle: String = "Payment Method",
            message: String,
    ) {
        CrashReporter.logError(
                title = errorTitle,
                message = message,
                properties = mutableMapOf<String, Any>().apply {
                    apiError.code?.let { this["errorCode"] = it }
                    apiError.httpStatus?.toString()?.let { this["httpStatusCode"] = it }
                    apiError.system?.let { this["system"] = it }
                }
        )
    }
}

data class TemporaryPaymentMethod(
        val creditCardNumber: String,
        val expiryDate: String, // MM/yy
        val typeCode: String,
        val cardholderName: String,
        val cvv: String,
        val zipCode: String?
) {
    /**
     * Parses the expiry month from the [expiryDate] as an Integer.
     * ex. 02/21 --> 2
     */
    val expiryMonth: Int = expiryDate.take(2).toInt()

    /**
     * Parses the expiry year from the [expiryDate] as an Integer.
     * ex. 02/21 --> 2021
     */
    val expiryYear: Int = 2000 + expiryDate.takeLast(2).toInt()
}

data class UnsavedPaymentMethod(
        val creditCardNumber: String,
        val expiryDate: String, // MM/yy
        val cvv: String,
        val isPreferred: Boolean,
        val typeCode: String,
        val purposeCode: String,
        val nickname: String,
        val zipCode: String?
) {
    val lastFourDigits get() = creditCardNumber.takeLast(4)
}

data class ModifiedPaymentMethod(
        val paymentId: String,
        val expiryDate: String, // MM/yy
        val isPreferred: Boolean,
        val typeCode: String?,
        val purposeCode: String,
        val nickname: String,
        val zipCode: String? = null,
        val revisionToken: String
) {

    constructor(model: UserPaymentMethodModel, isPreferred: Boolean) : this(
            paymentId = model.id,
            expiryDate = "%02d/%d".format(model.expMonth, model.expYear % 100),
            isPreferred = isPreferred,
            typeCode = model.issuerType,
            purposeCode = model.purposeCode.orEmpty(),
            nickname = model.cardNickName.orEmpty(),
            revisionToken = model.revisionToken.orEmpty()
    )
}
