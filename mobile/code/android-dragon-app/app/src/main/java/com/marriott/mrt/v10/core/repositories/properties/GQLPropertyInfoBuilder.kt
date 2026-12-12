package com.marriott.mrt.v10.core.repositories.properties

import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ContactlessFeatures
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.PropertyBasicInformation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMediaDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.BazaarVoiceService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResponse
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResult
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.DESTINATION_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.RESORT_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.SURCHARGE_ORDINANCE_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.HEADER_MESSAGE_TYPE
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.LONG_DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyAcceptedPaymentMethodsModel
import com.marriott.mrt.v10.model.property.PropertyCreditCardsModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel
import com.marriott.mrt.v10.model.property.SHORT_DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.withDefaultImageBaseUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.util.TimeZone
import javax.inject.Inject

class GQLPropertyInfoBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val propertyMediaDao: PropertyMediaDao,
        private val featureFlagRepository: FeatureFlagRepository,
        private val voiceService: BazaarVoiceService
) {
    private companion object {
        const val GMT_TIMEZONE = "GMT"
        const val PHONE_CODE = "phone"
        const val BATCH_AMOUNT = 25
    }

    /**
     * Returns [RCPropertyInfoModel] from rc_hotel_info json with image hosts converted once at first access.
     */
    val rcPropertyInfoBuilder by lazy {
        val rcPropertyInfoData = ResourceUtils.readJsonResourceFile(
                MainApplication.getInstance(),
                R.raw.rc_hotel_info,
                HashMap::class.java
        ) as HashMap<String, LinkedTreeMap<String, String>>
        RCPropertyInfoModel(rcPropertyInfoData = rcPropertyInfoData).withDefaultImageBaseUrl()
    }

    /**
     * Method to fetch the property information for a single property code.
     *
     * If data is successfully found for the property's photo tour, that will also
     * be stored on-device cache to avoid any extra, unnecessary builder requests.
     *
     * Note this intentionally does not just call buildList() with a single list item because per
     * UXL the standalone property query may perform faster.
     */
    suspend fun build(
            propertyCode: String,
            useDacMedia: Boolean
    ): Either<PropertyInfoModel, ApiError> = withContext(Dispatchers.IO) {
        val propertyInfoDeferrable = async { propertyAPIService.fetchPropertyBasicInfo(propertyCode, useDacMedia) }

        val preloadPropertyInfoDeferrable =
                async { dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfo(propertyCode) } }
        val bazaarDeferrable = async { voiceService.fetchBazaarVoiceContent(listOf(propertyCode)) }
        val propertyInfoResponse = propertyInfoDeferrable.await()
        val preloadPropertyInfo = preloadPropertyInfoDeferrable.await()
        val bazaarResponse = bazaarDeferrable.await()

        return@withContext if (propertyInfoResponse is Either.Success &&
            bazaarResponse is Either.Success &&
            propertyInfoResponse.value.response?.property?.propertyBasicInformation?.basicInformation != null
        ) {
            val propertyInfo = propertyInfoResponse.value.response!!.property!!.propertyBasicInformation
            val contactlessFeatures = propertyInfoResponse.value.response?.contactlessFeatures
                    ?.firstOrNull { it?.contactlessFeatures?.propertyCode.equals(propertyCode, true) }
                    ?.contactlessFeatures
            val bazaarResult = bazaarResponse.value.results.firstOrNull {
                it.productStatistics?.productId?.equals(propertyCode, true) ?: false
            }
            val propertyMedia = updatePropertyMediaDB(listOf(propertyInfo), useDacMedia)
                    .firstOrNull()?.getPrimaryImage()

            Either.Success(
                    buildModel(
                            propertyCode,
                            propertyInfo,
                            contactlessFeatures,
                            preloadPropertyInfo,
                            propertyMedia,
                            bazaarResult
                    )
            )
        } else {
            val apiError = (propertyInfoResponse as? Either.Failure)?.reason?.toApiError()
                    ?: (bazaarResponse as? Either.Failure)?.reason
                    ?: ApiError("Failed to fetch property information for $propertyCode}")
            Either.Failure(apiError)
        }
    }

    /**
     * Method to fetch the property information for a list of property codes.
     *
     * If data is successfully found for the property's photo tours, that will also
     * be stored on-device cache to avoid any extra, unnecessary builder requests.
     */
    @SuppressWarnings("LongMethod")
    suspend fun buildList(
            propertyCodes: List<String>,
            useDacMedia: Boolean
    ): Either<List<PropertyInfoModel>, ApiError> = withContext(Dispatchers.IO) {
        // Mutable lists from callers may be modified concurrently (e.g. while coroutines run).
        // Snapshot before distinct/joinToString/DB to avoid ConcurrentModificationException.
        val propertyCodesSnapshot = propertyCodes.toList()
        if (propertyCodesSnapshot.isEmpty()) {
            return@withContext Either.Success(emptyList())
        }

        val propertyCodesNoDuplicates = propertyCodesSnapshot.distinct()

        val propertyCodesString = propertyCodesNoDuplicates.joinToString(",") { it }

        //Batch properties into groups of 25 and make the calls async
        val propertyDeferrables = propertyCodesNoDuplicates.chunked(BATCH_AMOUNT).map {
            async { propertyAPIService.fetchPropertyBasicInfoList(it, useDacMedia) }
        }
        val preloadPropertyInfoListDeferrable = async {
            dbRunOrNull {
                CrashReporter.logInfo(
                        message = "Get preload property info",
                        properties = mutableMapOf<String, String>().apply {
                            this["propertyCodes"] = propertyCodesString
                        }
                )
                preLoadPropertyInfoDao.getPreLoadPropertyInfo(propertyCodesNoDuplicates)
            }.orEmpty()
        }
        val bazaarDeferrable = async { voiceService.fetchBazaarVoiceContent(propertyCodesNoDuplicates) }

        //Await all the property calls to finish
        val propertyResponses = propertyDeferrables.awaitAll()

        //Process the property calls by grouping successes and failures into different lists
        val successfulPropCalls = propertyResponses.mapNotNull {
            if (it is Either.Success) {
                it.value.response
            } else {
                null
            }
        }

        val failedPropCalls = propertyResponses.mapNotNull {
            (it as? Either.Failure)
        }

        //Get data out of successful prop calls and make sure to flatten the lists.
        val propertyBasicInfoList = successfulPropCalls
                .mapNotNull { it.propertiesByIds }
                .flatten()
                .mapNotNull { it?.propertyBasicInformation }

        val propertyContactLess = successfulPropCalls
                .mapNotNull { it.contactlessFeatures }
                .flatten()
                .mapNotNull { it?.contactlessFeatures }

        val bazaarResponse = bazaarDeferrable.await()

        //If we have property basic info, then we got successes and as a result we need to consume and return
        if (propertyBasicInfoList.isNotEmpty() && bazaarResponse is Either.Success) {
            //Update PropertyPhotosModel/PhotoTour cache for all properties
            val propertyMedias = updatePropertyMediaDB(propertyBasicInfoList, useDacMedia)

            //List of Property PhotoTours that will be used to update PropertyPhotosModel/PhotoTour cache
            val propertyInfoList = mapResponseToPropertyInfoModelList(
                    propertyBasicInfoList,
                    propertyContactLess,
                    preloadPropertyInfoListDeferrable.await(),
                    propertyMedias,
                    bazaarResponse.value
            )
            if (propertyInfoList.isNotEmpty()) {
                return@withContext Either.Success(propertyInfoList)
            }
        }

        //pull first failure and use that to report any issues.
        val apiError = failedPropCalls.getOrNull(0)?.reason?.toApiError()
                ?: (bazaarResponse as? Either.Failure)?.reason
                ?: ApiError("Failed to fetch property information for $propertyCodesString")
        return@withContext Either.Failure(apiError)
    }

    /**
     * Updates the [PropertyMediaModel] for the list of basic information.
     * These new models are written to room using [PropertyMediaDao]
     *
     * @param propertyBasicInfoList - the list of property basic information
     * @param useDacMedia - if this list is using DAC
     *
     * @return returns the list of [PropertyMediaModel] inserted into DB
     */
    private suspend fun updatePropertyMediaDB(
            propertyBasicInfoList: List<PropertyBasicInformation>,
            useDacMedia: Boolean
    ): List<PropertyMediaModel> {
        val isAncillarySortEnabled = if (useDacMedia) {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DAC_ANCILLARY_IMAGE_SORT)
        } else {
            false
        }

        val propertyMediaModels: List<PropertyMediaModel> =
                propertyBasicInfoList.mapNotNull { basicInfo ->
                    val media = basicInfo.onHotel?.media ?: return@mapNotNull null
                    val propertyCode = basicInfo.id

                    if (useDacMedia) {
                        PropertyMediaModel(
                                propertyCode = propertyCode,
                                mediaMap = media.photoGallery?.mediaGallery?.toMediaMap(
                                        isAncillarySortEnabled
                                ).orEmpty(),
                                primaryImageModel = media.primaryImage?.productImage?.toImageModels()?.imageModel?.firstOrNull()
                        ).addDefaultModelData()
                    } else {
                        media.photoTour?.filter {
                            // filter out any preferred photos since those are duplicates
                            !it?.hotelPhotoTour?.photoCategory?.code.equals(
                                    PhotoCategory.PREFERRED_PHOTO_CATEGORY,
                                    true
                            )
                        }?.mapNotNull { photoTour ->
                            photoTour?.hotelPhotoTour
                        }?.toPropertyMediaModel(propertyCode)
                    }
                }
        propertyMediaDao.insert(propertyMediaModels)
        return propertyMediaModels
    }

    private fun mapResponseToPropertyInfoModelList(
            propertyBasicInfoList: List<PropertyBasicInformation>,
            propertyContactless: List<ContactlessFeatures>,
            preloadPropertyInfoList: List<PreLoadPropertyModel>,
            propertyMediaModels: List<PropertyMediaModel>,
            bazaarResponse: BazaarResponse

    ): List<PropertyInfoModel> = propertyBasicInfoList
            .filter { it.basicInformation != null }
            .map { propertyInfo ->
                val propertyCode = propertyInfo.id
                val contactlessFeatures = propertyContactless.firstOrNull {
                    it.propertyCode.equals(propertyCode, true)
                }
                val preloadPropertyInfo = preloadPropertyInfoList.firstOrNull {
                    it.propertyCode.equals(propertyCode, true)
                }
                val primaryImageModel = propertyMediaModels.firstOrNull {
                    it.propertyCode.equals(propertyCode, true)
                }?.getPrimaryImage()
                val bazaarResult = bazaarResponse.results.firstOrNull {
                    it.productStatistics?.productId?.equals(propertyCode, true) ?: false
                }

                buildModel(
                        propertyCode,
                        propertyInfo,
                        contactlessFeatures,
                        preloadPropertyInfo,
                        primaryImageModel,
                        bazaarResult
                )
            }.getOrEmpty()

    /**
     * Method to build single [PropertyInfoModel] model object
     */
    @Suppress("LongMethod")
    private fun buildModel(
            propertyCode: String,
            propertyInfo: PropertyBasicInformation,
            contactlessFeatures: ContactlessFeatures?,
            preloadPropertyInfo: PreLoadPropertyModel?,
            primaryImageModel: ImageModel?,
            bazaarResult: BazaarResult?
    ): PropertyInfoModel {
        //basicInformation is checked for null prior to entering function
        val basicInfo = propertyInfo.basicInformation!!
        val contactInfo = propertyInfo.contactInformation
        val reviewInfo = propertyInfo.reviews
        val paymentInfo = propertyInfo.acceptedPaymentMethods

        return PropertyInfoModel(
                propertyCode = propertyCode.lowercase(),
                propertyName = basicInfo.name,
                bookable = basicInfo.bookable.getOrFalse(),
                isResort = basicInfo.resort.getOrFalse(),
                hasGolf = basicInfo.hasGolf.getOrFalse(),
                hasSpa = basicInfo.hasSpa.getOrFalse(),
                maxNumberInRooms = basicInfo.maxNumberInRooms,
                hasFitness = basicInfo.hasFitness.getOrFalse(),
                brandCode = basicInfo.brand.id,
                brandName = basicInfo.brand.name,
                openingDate = basicInfo.openingDate?.toString(),
                roomRenovation = basicInfo.roomRenovation,
                hasUniqueLogo = basicInfo.hasUniquePropertyLogo.getOrFalse(),
                latitude = basicInfo.latitude,
                longitude = basicInfo.longitude,
                timeZone = TimeZone.getTimeZone("$GMT_TIMEZONE${basicInfo.gmtOffset}"),
                gmtOffset = basicInfo.gmtOffset.orEmpty(),
                currency = basicInfo.currency,
                participatesInRewardsProgram = basicInfo.participateRewards.getOrFalse(),
                category = basicInfo.category,
                countryCode = contactInfo?.address?.country?.code,
                phones = contactInfo?.contactNumbers?.filter { PHONE_CODE.equals(it?.type?.code, true) }
                        ?.mapNotNull { it?.phoneNumber?.original } ?: emptyList(),
                addressLine1 = contactInfo?.address?.line1,
                addressCity = contactInfo?.address?.city,
                addressStateProvince = contactInfo?.address?.stateProvince?.description,
                addressPostalCode = contactInfo?.address?.postalCode,
                addressCountryDescription = contactInfo?.address?.country?.description,
                description = buildDescription(
                        basicInfo.descriptions,
                        DESCRIPTION_TYPE
                ),
                shortDescription = buildDescription(
                        basicInfo.descriptions,
                        SHORT_DESCRIPTION_TYPE
                ),
                longDescription = buildDescription(
                        basicInfo.descriptions,
                        LONG_DESCRIPTION_TYPE
                ),
                descriptionHeaderMessage = buildDescription(
                        basicInfo.descriptions,
                        HEADER_MESSAGE_TYPE
                ),
                destinationFeeText = basicInfo.descriptions?.firstOrNull {
                    it?.type?.code.equals(
                            DESTINATION_FEE_DESCRIPTION_TYPE,
                            true
                    )
                }?.text?.orNull(),
                resortFeeText = basicInfo.descriptions?.firstOrNull {
                    it?.type?.code.equals(
                            RESORT_FEE_DESCRIPTION_TYPE,
                            true
                    )
                }?.text?.orNull(),
                surchargeOrdinanceCostText = basicInfo.descriptions?.firstOrNull {
                    it?.type?.code.equals(
                            SURCHARGE_ORDINANCE_FEE_DESCRIPTION_TYPE,
                            true
                    )
                }?.text?.orNull(),
                isMaxHotel = basicInfo.isMax.getOrFalse(),
                averageOverallRating = bazaarResult?.productStatistics?.reviewStatistics?.averageOverallRating.getOrDefault(
                        preloadPropertyInfo?.averageRating
                ),
                totalReviewCount = bazaarResult?.productStatistics?.reviewStatistics?.totalReviewCount.getOrDefault(
                        reviewInfo?.numberOfReviews?.count?.toInt()
                ),
                acceptedPaymentMethods = buildAcceptedPaymentMethodsInfo(paymentInfo),
                creditCards = buildPropertyCreditCardInfo(paymentInfo),
                primaryImageModel = primaryImageModel,
                amenitiesFlags = PropertyAmenityFlagUtil.generateAmenityFlags(
                        propertyBasicInfo = propertyInfo,
                        contactlessFeaturesMobileKeyEnabled = contactlessFeatures?.mobileKeyEnabled,
                        existingAmenityFlags = preloadPropertyInfo?.amenitiesFlags.getOrDefault()
                ),
                localizedPropertyName = preloadPropertyInfo?.getLocalizedPropertyName(),
                localizedCityName = preloadPropertyInfo?.getLocalizedCityName(),
                fallbackPrimaryImageUrl = preloadPropertyInfo?.getDefaultImageURL(),
                imageFocalPoint = preloadPropertyInfo?.imageFP,
                imageSize = preloadPropertyInfo?.imageSize,
                propertyHeroImageUrl = preloadPropertyInfo?.imageURL
        )
    }

    /**
     * Credit Card info
     */
    private fun buildPropertyCreditCardInfo(
            paymentMethods: PropertyBasicInformation.AcceptedPaymentMethods?
    ) = paymentMethods?.creditcards?.map {
        PropertyCreditCardsModel(
                creditCardCode = it?.code,
                creditCardDescription = it?.description
        )
    } ?: emptyList()

    /**
     * Accepted Payment methods
     */
    private fun buildAcceptedPaymentMethodsInfo(
            paymentMethods: PropertyBasicInformation.AcceptedPaymentMethods?
    ) = paymentMethods?.acceptedPaymentMethods?.map {
        PropertyAcceptedPaymentMethodsModel(
                acceptedPaymentTypeCode = it?.type?.code.getOrDefault(it?.type?.code),
                acceptedPaymentTypeDescription = it?.type?.description,
                asGuarantee = it?.asGuarantee.getOrFalse(),
                asPayment = it?.asPayment.getOrFalse(),
        )
    } ?: emptyList()

    /**
     * Property detail messages
     */
    private fun buildDescription(
            descriptions: List<PropertyBasicInformation.Description?>?,
            type: String
    ) = (
            descriptions?.firstOrNull {
                it?.type?.code.equals(
                        type,
                        true
                )
            }?.text.getOrDefault()
            )

}
