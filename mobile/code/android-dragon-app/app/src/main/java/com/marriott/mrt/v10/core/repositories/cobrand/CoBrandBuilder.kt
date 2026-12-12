package com.marriott.mrt.v10.core.repositories.cobrand

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandPrequalQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.config.TargetMboxNames.LOCAL_DEM_PREFIX
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.CoBrandGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentBuilder
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CoBrandBuilder @Inject constructor(
        private val demContentBuilder: DEMContentBuilder,
        private val bookingRepository: BookingRepository,
        private val gqlService: CoBrandGQLService,
        private val authManager: AuthManager,
        private val applicationScope: CoroutineScope,
        private val featureFlagRepository: FeatureFlagRepository,
        private val tripsRepository: TripsRepository
) {

    companion object {
        private const val PREQUAL_RESULT_OFFER_IDENTIFIER = "prequalResultOfferIdentifier"
        private const val GENERATED_OFFER_IDENTIFIER = "generatedOfferIdentifier"
        private const val PREQUAL_FAILURE_REASON = "PrequalFailureReason"
        private const val PREQUAL_REQUEST = "CoBrand - Prequal Request"
        private const val PREQUAL_RESULT = "CoBrand - Prequal Result"
        private const val PREQUAL_ERROR_MESSAGE = "PrequalError"
        private const val PREQUAL_FOC_COMPLETE = "focComplete"
        private const val AD_REQUEST = "CoBrand - Ad Request"
        private const val IS_PREQUAL_OFFER = "isPrequalOffer"
        private const val PLACEMENT_GROUP = "placementGroup"
        private const val MEMBER_COUNTRY = "memberCountry"
        private const val NO_CONTENT = "No Content Found"
        private const val CUSTOMER_ID = "altCustID"
        private const val OFFER_CODE = "offerCode"
        private const val COMPLETED = "Completed"
        private const val FOC_SENT = "focSent"
        private const val RPC = "rpcCode"
        private const val SPID = "spid"
        private const val MBOX = "mBox"
        private const val UNAUTHORIZED_USER = "Unauthorized User"
        private const val AMEX_PREFILL_UNAVAILABLE = "Amex Prefill Unavailable"
        private const val CHASE_PREFILL_UNAVAILABLE = "Chase Prefill Unavailable"
    }

    /**
     * Function to manage building and returning DEM content based on parameters and user screen.
     */
    @Suppress("LongMethod", "CyclomaticComplexMethod")
    suspend fun buildCoBrandDEM(
            target: TargetMbox.Cobrand,
            sourceTarget: String,
            sourceIdentifier: String,
            sourceParameters: Map<String?, Any?>,
            loadFromUXL: Boolean,
            memberCountry: String? = null,
            tripId: String? = null,
            forceLocalLoad: Boolean = false
    ): Either<DEMModel, ApiError> = withContext(Dispatchers.IO) {
        val coBrandPropertyInfo = mutableMapOf<String, String>()

        startEmbraceMoment(PREQUAL_REQUEST)
        val adobeEcid = AdobeUtils.getAdobeExperienceCloudId()
        val offerIdentifier = DeviceUtils.getUniqueIdentifier()

        val demParameter = DEMParameter.Builder()

        val isDigitalServicesEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CO_BRAND_SERVICES_ENABLED)
        val chaseOffersEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CHASE_OFFERS_ENABLED)
        val isAllOfferCodesEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_SEND_ALL_COBRAND_OFFER_CODES)

        coBrandPropertyInfo.apply {
            this[GENERATED_OFFER_IDENTIFIER] = offerIdentifier
            this[CUSTOMER_ID] = authManager.customerIdOrEmpty
            this[MEMBER_COUNTRY] = memberCountry.orEmpty()
            this[PLACEMENT_GROUP] = sourceIdentifier
            this[MBOX] = target.mbox
        }

        var prequalResultOfferIdentifier: String? = null
        var focComplete = false
        var specialMessage = ""
        if (!isDigitalServicesEnabled || forceLocalLoad) {
            //Force load of default content when digital services is disabled.
            val defaultTarget = TargetMbox.Cobrand(
                    LOCAL_DEM_PREFIX + target.mbox,
                    target.localResourceId,
                    target.position
            )
            demParameter.setMbox(defaultTarget)
            endEmbraceMoment(
                    PREQUAL_RESULT,
                    "Completed - Loading Local Content",
                    coBrandPropertyInfo
            )
        } else {
            demParameter.setMbox(target)

            val prequalResult = gqlService.getCobrandPrequal(
                    customerId = authManager.customerIdOrEmpty,
                    offerIdentifier = offerIdentifier,
                    placement = sourceIdentifier
            )

            var prequal: AndroidCobrandPrequalQuery.Prequal? = null

            when (prequalResult) {
                is Either.Failure -> {
                    coBrandPropertyInfo[PREQUAL_FAILURE_REASON] =
                            prequalResult.reason.toApiError().details
                    endEmbraceMoment(PREQUAL_REQUEST, "Prequal API Failure", coBrandPropertyInfo)
                    return@withContext Either.Failure(prequalResult.reason.toApiError())
                }

                is Either.Success -> {
                    prequal = prequalResult.value.response?.customer?.coBrand?.prequal
                    prequal?.let {
                        prequalResultOfferIdentifier = it.offerIdentifier
                        focComplete = it.firmOfferOfCreditComplete.getOrFalse()
                    }
                    if (prequal == null && prequalResult.value.hasError) {
                        prequalResult.value.error?.elementAt(0).let {
                            coBrandPropertyInfo[PREQUAL_ERROR_MESSAGE] = it?.message.toString()
                        }
                    }
                }
            }
            endEmbraceMoment(PREQUAL_REQUEST, COMPLETED, coBrandPropertyInfo)

            startEmbraceMoment(PREQUAL_RESULT)
            prequalResultOfferIdentifier?.let {
                coBrandPropertyInfo[PREQUAL_RESULT_OFFER_IDENTIFIER] = it
                coBrandPropertyInfo[PREQUAL_FOC_COMPLETE] = focComplete.toString()
            }
            coBrandPropertyInfo[MBOX] = target.mbox

            specialMessage = getSpecialMessage(prequal).orEmpty()
            //Add Special Message to DEM if present
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_SPECIAL_MESSAGES,
                    specialMessage
            )
            coBrandPropertyInfo[SPID] = specialMessage

            // Add RPC Offers
            val rpcOfferPairs = if (isAllOfferCodesEnabled) {
                getAllNonRespathAndRespathOffers(prequal)
            } else {
                getEitherRespathOrNonRespathRPCOfferPair(prequal, sourceTarget)
            }

            val rpcCode = rpcOfferPairs?.first.orEmpty()
            val offerCode = rpcOfferPairs?.second.orEmpty()

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_RPC_CODE,
                    rpcCode
            )

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_OFFER_CODE,
                    offerCode
            )

            coBrandPropertyInfo.apply {
                this[RPC] = rpcCode
                this[OFFER_CODE] = offerCode
            }

            //ADD Cust ID
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_ALT_CUST_ID,
                    authManager.customerIdOrEmpty
            )

            //Request MVP Migration Content
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_MVP_MIGRATION,
                    true.toString()
            )

            //Request Chase Dao Supported Content
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_CHASE_DAO_SUPPORTED,
                    true.toString()
            )

            //Adobe ECID
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_ECID,
                    adobeEcid
            )

            val bookingModel = bookingRepository.booking().first()
            val propertyCode = bookingModel.search.area.property?.propertyCode.orEmpty()
            val currencyCode = getCurrencyCode(bookingModel, tripId)

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Reservation.KEY_MARSHA_CODE,
                    propertyCode.lowercase()
            )
            demParameter.addTargetProperty(
                    DEMParameter.Companion.Reservation.KEY_MRT_PROPERTY_CODE,
                    propertyCode
            )

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_CURRENCY_CODE,
                    currencyCode
            )

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                    memberCountry.orEmpty()
            )

            demParameter.addTargetProperty(
                    DEMParameter.Companion.Cobrand.KEY_FEATURE_ENABLED,
                    DEMParameter.Companion.Cobrand.KEY_SPOTLIGHT_EXPANDABLE_READY +
                            // Send KEY_PHOENIX_URL_SUPPORTED in each request to indicate
                            // that this build can handle CoBrand Phoenix-formatted Urls
                            "|${DEMParameter.Companion.Cobrand.KEY_PHOENIX_URL_SUPPORTED}"
            )

            endEmbraceMoment(PREQUAL_RESULT, COMPLETED, coBrandPropertyInfo)
        }

        startEmbraceMoment(AD_REQUEST)
        coBrandPropertyInfo[MBOX] = target.mbox

        demParameter.loadFromUXL(loadFromUXL)
        demParameter.adobeSourceParameters(sourceParameters)

        val demItem =
                demContentBuilder.build(listOf(demParameter.build()))
                        .mapToLoadingState().value()
                        ?.firstOrNull()

        return@withContext if (demItem != null) {
            /*
            This check is to see if we are getting chase urls back even though chase DAO migration has happened.
            If DAO has happened, chaseOffers should be "disabled" which just means the url we open won't be
            a chase url anymore but still ultimately opens chase functionality.

            If its marked as disabled and chase is in the url, it means we have an old cached item or something accidental
            and we shouldn't have that. Thus, just hide it.
             */
            if (!forceLocalLoad &&
                !chaseOffersEnabled &&
                demItem.demContentList.firstOrNull()?.destinationUrl?.contains(
                        "chase", true
                ) == true
            ) {
                endEmbraceMoment(AD_REQUEST, "Completed - Forcing Local Load", coBrandPropertyInfo)
                // This forces a load of on device content, but there is none so it is meant to hide incorrect data
                buildCoBrandDEM(
                        target = target,
                        sourceTarget = sourceTarget,
                        sourceIdentifier = sourceIdentifier,
                        sourceParameters = sourceParameters,
                        loadFromUXL = loadFromUXL,
                        forceLocalLoad = true
                )
            } else {
                coBrandPropertyInfo[IS_PREQUAL_OFFER] =
                        demItem.demContentList.firstOrNull()?.isPrequalOffer.getOrDefault()
                                .toString()
                if (isDigitalServicesEnabled && !forceLocalLoad &&
                    // make FOC call if focComplete = false
                    !focComplete &&
                    demItem.demContentList.firstOrNull()?.isPrequalOffer == true
                ) {
                    coBrandPropertyInfo[FOC_SENT] = "true"
                    //fire FOC async and do not wait for soft credit checks.
                    applicationScope.launch {
                        /*
                        The cached offer's offerIdentifier is returned in the prequal
                        result, and if it is not null, we send that back in the FOC call.
                         */
                        gqlService.makeCobrandFOC(
                                authManager.customerIdOrEmpty,
                                prequalResultOfferIdentifier ?: offerIdentifier
                        )
                    }
                }
                endEmbraceMoment(AD_REQUEST, COMPLETED, coBrandPropertyInfo)
                Either.Success(demItem.copy(isCobrandModel = true))
            }
        } else {
            endEmbraceMoment(AD_REQUEST, NO_CONTENT, coBrandPropertyInfo)
            Either.Failure(ApiError(NO_CONTENT))
        }
    }

    /**
     * Return the url for an American Express credit card prefilled application
     */
    suspend fun amexPrefill(
            url: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        authManager.customerId?.let { id ->
            return@withContext when (
                val result = gqlService.getAmexPrefillUrl(id, url)
            ) {
                is Either.Success -> {
                    result.value.response?.customer?.coBrand?.amexPrefill?.returnUrl?.let {
                        Either.Success(it)
                    } ?: run {
                        val error = result.value.error?.elementAt(0) ?: AMEX_PREFILL_UNAVAILABLE
                        Either.Failure(ApiError("$error"))
                    }
                }

                is Either.Failure -> {
                    Either.Failure(ApiError(result.reason.toApiError().message))
                }
            }
        }
        Either.Failure(ApiError(UNAUTHORIZED_USER))
    }

    /**
     * Return the formatted url for a Chase credit card prefilled application
     */
    suspend fun chasePrefill(
            spid: String,
            url: String,
            cookieId: String,
            mcd: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        authManager.customerId?.let { id ->
            return@withContext when (
                val result = gqlService.getChasePrefillUrl(
                        customerId = id,
                        spid = spid,
                        returnUrl = url
                )
            ) {
                is Either.Success -> {
                    result.value.response?.customer?.coBrand?.prefill?.daoCardUrl?.let { daoUrl ->
                        var prefillUrl: String = daoUrl
                        // When we make the chasePrefill API call there's no way to tell the
                        // backend that this a combo app, so the Url we get back will have
                        // combo=N as a default. We check the original destinationURL then update
                        // it to combo=Y in prefillUrl so Chase backend knows to include offer
                        // details at the top of the credit card application page.
                        if (url.contains(CoBrandRepository.CHASE_COMBO_APP, true)) {
                            prefillUrl = daoUrl.replace(
                                    "combo=N", CoBrandRepository.CHASE_COMBO_APP, true
                            )
                        }
                        prefillUrl = StringBuilder(prefillUrl).apply {
                            append(";${DynamicContentGQLBuilder.ALT_CUST_ID}=${authManager.customerIdOrEmpty}")
                            append(";${DynamicContentGQLBuilder.COOKIE_ID}=$cookieId")
                            append(";${DynamicContentGQLBuilder.MCD}=$mcd")
                        }.toString()
                        Either.Success(prefillUrl)
                    } ?: run {
                        val error = result.value.error?.elementAt(0) ?: CHASE_PREFILL_UNAVAILABLE
                        Either.Failure(ApiError("$error"))
                    }
                }

                is Either.Failure -> {
                    Either.Failure(ApiError(result.reason.toApiError().message))
                }
            }
        }
        Either.Failure(ApiError(UNAUTHORIZED_USER))
    }

    /**
     * Filter for both _nonrespath and _respath offers in the prequal response/model outputs
     * Always grab both _respath & _nonrespath RPC values from modelOutputs
     * Always grab both _respath & _nonrespath OFFER values from modelOutputs
     *
     *
     * First - RPC Code comma separated e.g "0513, 0510"
     * Second - Offer Code comma separated e.g "FNA_3, EG350_50k"
     *
     * return e.g rpcCode = "0513, 0513" offerCode = "FNA_3, EG350_50k"
     */
    private fun getAllNonRespathAndRespathOffers(prequal: AndroidCobrandPrequalQuery.Prequal?): Pair<String, String> {
        val rpcOfferPairs = prequal?.modelOutputs
                ?.mapNotNull { modelOutput ->
                    modelOutput?.parameterValue?.let { parseModelParameter(it) }
                } ?: emptyList()

        val rpcCodes = rpcOfferPairs.joinToString(separator = ",") { it.first }
        val offerCodes = rpcOfferPairs.joinToString(separator = ",") { it.second }

        return Pair(rpcCodes, offerCodes)
    }

    /**
     * Return back the RPC and Offer Codes from the Prequal response for either nonrepath or respath.
     * Grab only one RPC Code and Offer code for either nonrepath or respath
     *
     * e.g
     * {"name": "rpcCode", "value": "0513"}, {"name": "offerCode","value": "FNA_3"}
     *
     * If sourceTarget equals TargetMbox.SelectPaymentInfo.SELECT_PAYMENT_INFO_CREDIT_CARD.mbox
     * use _respath RPC and Offer code
     *
     *
     * If sourceTarget equals TargetMbox.Booking.REVIEW_RESERVATION_CREDIT_CARD.mbox
     * use _nonrespath RPC and Offer code
     *
     * First - RPC Code
     * e.g respath "0513" nonrespath "0510"
     *
     * Second - Offer Code
     * e.g respath "FNA_3" nonrespath "EG350_50k"
     *
     * return e.g rpcCode = 0513 offerCode = FNA_3
     */
    private fun getEitherRespathOrNonRespathRPCOfferPair(
            prequal: AndroidCobrandPrequalQuery.Prequal?,
            sourceTarget: String
    ): Pair<String, String>? = prequal?.let {
        val keyParam =
                if (sourceTarget.equals(
                            TargetMbox.SelectPaymentInfo.SELECT_PAYMENT_INFO_CREDIT_CARD.mbox,
                            true
                    ) ||
                    sourceTarget.equals(
                            TargetMbox.Booking.REVIEW_RESERVATION_CREDIT_CARD.mbox, true
                    )
                ) {
                    "_respath"
                } else {
                    "_nonrespath"
                }

        prequal.modelOutputs?.firstOrNull {
            it?.parameter?.contains(keyParam, true) == true
        }?.parameterValue?.let {
            parseModelParameter(it)
        }
    }

    /**
     * Parse model parameters
     * return RPC and OFFER in a pair
     */
    private fun parseModelParameter(
            parameterValue: String?
    ): Pair<String, String>? = parameterValue?.let { param ->
        val pairs = createModelOutputPairs(param)
        val RPC = pairs.firstOrNull { it.first.equals("RPC", true) }?.second
        val offerCode = pairs.firstOrNull { it.first.equals("OFFER", true) }?.second
        //if found, return them above.
        if (!RPC.isNullOrEmpty() && !offerCode.isNullOrEmpty()) {
            Pair(RPC, offerCode)
        } else {
            null
        }
    }

    /**
     * Utility to return special message codes by joining the acquisition source codes.
     */
    private fun getSpecialMessage(prequal: AndroidCobrandPrequalQuery.Prequal?): String? {
        return prequal?.offers?.mapNotNull { offer -> offer?.acquisitionSourceCode }
                ?.distinct()
                ?.joinToString(",")
    }

    /**
     * The Model Output returns a parameter of pairs that needs to be cleaned up so that it can
     * be accurately used.
     */
    private fun createModelOutputPairs(parameter: String): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()

        parameter.split(",")
                .forEach {
                    val splitResult = it
                            .replace("'", "")
                            .replace("{", "")
                            .replace("}", "")
                            .split(":")
                    if (splitResult.size == 2) {
                        result.add(Pair(splitResult[0], splitResult[1]))
                    }
                }

        return result
    }

    /**
     * Starts embrace transaction
     *
     * @param tag - name of request/result this transaction tracks
     */
    private fun startEmbraceMoment(tag: String) {
        CrashReporter.startTransaction(tag = tag, shouldRestart = false)
    }

    /**
     * Ends embrace transaction
     *
     * @param tag - name of request/result this transaction tracks
     * @param endReason - the reason why this transaction was terminated
     */
    private fun endEmbraceMoment(
            tag: String,
            endReason: String,
            coBrandPropertyInfo: Map<String, String>
    ) {
        CrashReporter.endTransaction(tag, endReason, coBrandPropertyInfo)
    }

    /**
     * Get the currencyCode from any recent booking or current/upcoming trip
     * If a non-null tripId is available, we want to use that currency over
     * any booking currency :
     *      For trip that is points only, use ""
     *      For trip that is cash only, use trip's origin currency
     *      For trip that is points + cash, use trip's origin currency
     */
    private fun getCurrencyCode(bookingModel: BookingModel, tripId: String?): String {
        tripId?.let {
            val isRedemption = tripsRepository.getTripDetails(it).currentValue.value()?.isRedemption.getOrFalse()
            return if (isRedemption) {
                val tripValue = tripsRepository.getTripDetails(
                        it
                ).currentValue.value()?.grandTotal?.originValue.getOrDefault(0.00)
                if (tripValue > 0) {
                    tripsRepository.getTripDetails(it).currentValue.value()?.grandTotal?.originCurrency.orEmpty()
                } else {
                    ""
                }
            } else {
                tripsRepository.getTripDetails(it).currentValue.value()?.grandTotal?.originCurrency.orEmpty()
            }
        }

        return bookingModel.roomRate.selectedRate?.productRates?.firstOrNull()?.grandTotalRate?.originCurrency.orEmpty()
    }
}
