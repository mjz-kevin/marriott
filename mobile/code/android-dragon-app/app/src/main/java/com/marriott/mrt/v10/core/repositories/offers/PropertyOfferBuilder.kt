package com.marriott.mrt.v10.core.repositories.offers

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyOffersQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.Offer
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.IdValues
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OfferType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OffersSearchInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToGQLLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.ImageConstants.Hosts.toAbsoluteImageUrl
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.OfferGQLService
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferInfoModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.PropertyOfferModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to fetch Offers data to be displayed on the Hotel details screen.
 */
class PropertyOfferBuilder @Inject constructor(
        private val offerGQLService: OfferGQLService,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository
) {
    companion object {
        /**
         * key to add with each property id in IdValues input model
         */
        private const val PROPERTIES_KEY = "properties"
    }

    private val isMBOPImageFromDac: Boolean by lazy {
        featureFlagRepository.getFeatureFlagState(FeatureFlagEntry.MRT_MBOP_PROPERTY_MEDIA_DAC)
    }

    /**
     * Build the GQL Query to get a list offers from a hotel property code.
     * Maps the GQL response models to their corresponding offer models.
     *
     * @param propertyId - property marsha code
     * @return
     */
    suspend fun build(
            propertyId: String
    ): Either<PropertyOfferModel, ApiError> = withContext(Dispatchers.IO) {
        val list = listOf(propertyId)
        val input = OffersSearchInput(
                offertype = listOf(OfferType.STAY_BASED_ALL).toOptional(),
                queries = listOf(
                        IdValues(
                                id = PROPERTIES_KEY.toOptional(),
                                values = list.toOptional()
                        )
                )
        )
        val offerResponse = offerGQLService.getOffers(
                input = input,
                isMbopImageFromDac = isMBOPImageFromDac
        )
        when (offerResponse) {
            is Either.Success -> {
                val offersList = offerResponse.value.response?.offersSearch?.edges?.let { edges ->
                    buildOfferInfo(edges)
                }.orEmpty()
                Either.Success(PropertyOfferModel(propertyId, offersList))
            }

            is Either.Failure -> {
                val apiError = offerResponse.reason.toApiError()
                logOfferErrors(
                        apiError = apiError,
                        errorTitle = "Error on AndroidPropertyOffersQuery Query",
                        message = apiError.message
                                ?: "Error on AndroidPropertyOffersQuery query for property ID: $propertyId",
                        propertyId = propertyId
                )
                Either.Failure(apiError)
            }
        }
    }

    suspend fun buildOffer(
            offerId: String
    ): Either<OfferModel, ApiError> = withContext(Dispatchers.IO) {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_OFFER_BY_ID)) {
            return@withContext buildOfferFromOfferByIdQuery(offerId)
        } else {
            return@withContext buildOfferFromOfferQuery(offerId)
        }
    }

    /**
     * Attempts to build an [OfferModel] from the result of the new OfferById UXL query.
     */
    private suspend fun buildOfferFromOfferByIdQuery(
            offerId: String
    ): Either<OfferModel, ApiError> = withContext(Dispatchers.IO) {
        val offerResponse = offerGQLService.getOfferById(
                offerId = offerId,
                SearchGQLService.MAX_LAR_QUERY,
                isMbopImageFromDac = isMBOPImageFromDac
        ).mapToGQLLoadingState()

        offerResponse.successValue()?.response?.offerById?.let { offerById ->
            // handle gated offer error scenarios
            offerById.gatedOfferError()?.let {
                return@withContext Either.Failure(it)
            }

            // handle success
            buildOfferModelFromOfferById(offerById = offerById)?.let {
                return@withContext Either.Success(it)
            }
        }

        val defaultErrorMessage = "AndroidOfferByIdQuery: Failed to fetch offer details for offer ID: $offerId"
        val apiError = offerResponse.getApiError() ?: ApiError(defaultErrorMessage)
        logOfferErrors(
                apiError = apiError,
                offerId = offerId,
                errorTitle = "Error on AndroidOfferByIdQuery Query",
                message = apiError.message ?: defaultErrorMessage
        )
        return@withContext Either.Failure(apiError)
    }

    /**
     * Attempts to build an [OfferModel] from the result of the legacy Offer UXL query.
     */
    private suspend fun buildOfferFromOfferQuery(
            offerId: String
    ): Either<OfferModel, ApiError> = withContext(Dispatchers.IO) {
        val offerResponse = offerGQLService.getOffer(
                offerId = offerId,
                SearchGQLService.MAX_LAR_QUERY,
                isMbopImageFromDac = isMBOPImageFromDac
        ).mapToGQLLoadingState()
        offerResponse.successValue()?.response?.offer?.let {
            buildOfferModelFromOffer(it)
        }?.let {
            return@withContext Either.Success(it)
        }

        val defaultErrorMessage = "AndroidOfferQuery: Failed to fetch offer details for offer ID: $offerId"
        val apiError = offerResponse.getApiError() ?: ApiError(defaultErrorMessage)
        logOfferErrors(
                apiError = apiError,
                offerId = offerId,
                errorTitle = "Error on AndroidOfferQuery Query",
                message = apiError.message ?: defaultErrorMessage
        )
        return@withContext Either.Failure(apiError)
    }

    private fun buildOfferInfo(
            edges: List<AndroidPropertyOffersQuery.Edge?>
    ): List<OfferInfoModel> = edges.mapNotNull {
        it?.node?.offer?.let { offer ->
            if (offer.id.isNotBlank() && offer.title.isNotBlank()) {
                OfferInfoModel(
                        id = offer.id,
                        title = offer.title,
                        offerCategory = offer.offerCategory,

                        imageUrl = offer.getImageUrl(isMBOPImageFromDac),
                        bookingStartDate = offer.bookingStartDate?.toString()?.let { date ->
                            dateResolver.stringToCalendar(date)?.timeInMillis
                        }.getOrDefault(),
                        bookingEndDate = offer.bookingEndDate?.toString()?.let { date ->
                            dateResolver.stringToCalendar(date)?.timeInMillis
                        }.getOrDefault(),
                        applicablePropertiesCount = offer.numProperties
                )
            } else {
                null
            }
        }
    }

    private fun buildOfferModelFromOffer(response: AndroidOfferQuery.Offer): OfferModel? =
            response.offer.let { offer ->
                if (!response.clusterCode.isNullOrBlank() &&
                        offer.id.isNotBlank() &&
                        offer.title.isNotBlank() &&
                        response.url.isNotBlank()
                ) {
                    OfferModel(
                            id = offer.id,
                            title = offer.title,
                            offerUrl = response.url,
                            offerCategory = offer.offerCategory,
                            offerType = response.offerType,
                            descriptionTeaser = response.descriptionTeaser,
                            imageUrl = response.offer.getImageUrl(isMBOPImageFromDac),
                            imageCaptionText = response.offer.getImageCaption(isMBOPImageFromDac),
                            participatingProperties = response.getParticipatingPropertiesIdList(),
                            brandCode = response.participatingProperties?.properties?.firstOrNull()?.basicInformation?.brand?.id,
                            termsAndConditions = response.termsAndConditions,
                            additionalTerms = response.additionalTerms,
                            needToKnow = response.needToKnow,
                            description = response.description,
                            minimumStay = response.minimumStay,
                            stayStartDate = response.stayStartDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            stayEndDate = response.stayEndDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),

                            bookingStartDate = offer.bookingStartDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            bookingEndDate = offer.bookingEndDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            clusterCode = response.clusterCode!!, // non-blank + non-null check above
                            applicablePropertiesCount = offer.numProperties
                    )
                } else {
                    null
                }
            }

    private fun buildOfferModelFromOfferById(
            offerById: AndroidOfferByIdQuery.OfferById
    ): OfferModel? =
            offerById.onOffer?.let { onOffer ->
                if (onOffer.clusterCode?.isNotBlank() == true &&
                        onOffer.offer.id.isNotBlank() &&
                        onOffer.offer.title.isNotBlank() &&
                        onOffer.url.isNotBlank()
                ) {
                    OfferModel(
                            id = onOffer.offer.id,
                            title = onOffer.offer.title,
                            offerUrl = onOffer.url,
                            offerCategory = onOffer.offer.offerCategory,
                            offerType = onOffer.offerType,
                            descriptionTeaser = onOffer.descriptionTeaser,
                            imageUrl = onOffer.offer.getImageUrl(isMBOPImageFromDac),
                            imageCaptionText = onOffer.offer.getImageCaption(isMBOPImageFromDac),
                            participatingProperties = onOffer.getParticipatingPropertiesIdList(),
                            brandCode = onOffer.participatingProperties?.properties?.firstOrNull()?.basicInformation?.brand?.id,
                            termsAndConditions = onOffer.termsAndConditions,
                            additionalTerms = onOffer.additionalTerms,
                            needToKnow = onOffer.needToKnow,
                            description = onOffer.description,
                            minimumStay = onOffer.minimumStay,
                            stayStartDate = onOffer.stayStartDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            stayEndDate = onOffer.stayEndDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            bookingStartDate = onOffer.offer.bookingStartDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            bookingEndDate = onOffer.offer.bookingEndDate?.toString()?.let { date ->
                                dateResolver.stringToCalendar(date)?.timeInMillis
                            }.getOrDefault(),
                            clusterCode = onOffer.clusterCode!!, // non-blank + non-null check above
                            applicablePropertiesCount = onOffer.offer.numProperties
                    )
                } else {
                    null
                }
            }

    /**
     * Returns an [ApiError] populated with information from possible gated offer error scenarios
     */
    private fun AndroidOfferByIdQuery.OfferById.gatedOfferError(): ApiError? =
            this.onCustomerSignInRequiredError?.let {
                ApiError(
                        code = it.code,
                        message = null,
                        httpStatus = it.httpStatus
                )
            } ?: this.onCustomerNotEligibleError?.let {
                ApiError(
                        code = it.code,
                        message = null,
                        httpStatus = it.httpStatus
                )
            }

    private fun Offer.getImageCaption(
            isMBOPImageFromDac: Boolean
    ): String = if (isMBOPImageFromDac) {
        this.media?.primaryImage?.caption
    } else {
        this.photos?.captions?.firstOrNull()?.caption
    }.orEmpty()

    private fun Offer.getImageUrl(isMBOPImageFromDac: Boolean): String? = if (isMBOPImageFromDac) {
        this.media?.primaryImage?.imageUrls?.classicHorizontal
    } else {
        this.photos?.images?.firstOrNull()?.url
    }?.toAbsoluteImageUrl()

    private fun AndroidOfferQuery.Offer.getParticipatingPropertiesIdList(): List<String> =
            this.participatingProperties?.properties?.map { it.id } ?: emptyList()

    private fun AndroidOfferByIdQuery.OnOffer.getParticipatingPropertiesIdList(): List<String> =
            this.participatingProperties?.properties?.map { it.id } ?: emptyList()

    private fun logOfferErrors(
            apiError: ApiError,
            errorTitle: String,
            message: String,
            offerId: String? = null,
            propertyId: String? = null
    ) {
        CrashReporter.logWarning(
                title = errorTitle,
                message = message,
                properties = mutableMapOf<String, Any>().apply {
                    apiError.code?.let { this["errorCode"] = it }
                    apiError.httpStatus.toString().let { this["httpStatusCode"] = it }
                    apiError.system?.let { this["operationName"] = it }
                    offerId?.let { this["offerId"] = it }
                    propertyId?.let { this["propertyId"] = it }
                }
        )
    }

}
