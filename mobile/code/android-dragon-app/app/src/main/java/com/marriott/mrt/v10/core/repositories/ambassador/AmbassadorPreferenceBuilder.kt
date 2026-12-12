package com.marriott.mrt.v10.core.repositories.ambassador

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmbassadorConciergeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPreferenceExperienceQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorPreferencesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetAmbassadorServicePreferencesLookUpsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetPersonalInfoPreferncesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveAmbassadorServicePreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmbassadorPersonalInfoLookupsFragment
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmbassadorServiceLookupsFragment
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.BrandCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceAmbassadorContactMethodOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceAmbassadorContactTimeOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceMusicOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceOtherEventsOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceExperienceSportsOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferenceAmbassadorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferenceExperienceInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMBASSADOR_ELITE_PREFERENCE_CUSTOMER_PREFERENCE_EXPERIENCE_LOOKUP_EVENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMBASSADOR_ELITE_PREFERENCE_EXPERIENCE_LOOKUP_EVENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_DEFAULT_VALUE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_KEY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMBASSADOR_ELITE_PREFERENCE_SERVICE_LOOKUP_EVENT
import com.marriott.mrt.v10.core.networking.graphql_services.services.AmbassadorPreferencesGQLServices
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AmbassadorPreferenceBuilder @Inject constructor(
        private val ambassadorPreferencesGQLServices: AmbassadorPreferencesGQLServices
) {

    companion object {
        private const val SUCCESS_STATUS_CODE = "SUCCESS"
        const val MUSIC = "Music"
        const val SPORTS = "Sports"
        const val OTHER = "Other events"
    }

    /**
     * Builder function responsible to fetch the Ambassador Services Preferences from Server
     * via UPL (GraphQL Layer)
     * @param existingModel
     * @param customerId
     */
    suspend fun buildAmbassadorServicePreferences(
            existingModel: AmbassadorServiceModel?,
            customerId: String
    ): Either<AmbassadorServiceModel, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = ambassadorPreferencesGQLServices.fetchAmbassadorServicesPreferences(
                    customerId = customerId
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError &&
                        data.value.response?.customer?.featuresByGroup?.ambassadorPreferences != null
                ) {
                    Either.Success(
                            mapResponseToAmbassadorServiceModel(
                                    customerId = customerId,
                                    response = data.value.response,
                                    existingModel
                            )
                    )
                } else {
                    Either.Success(
                            defaultAmbassadorServiceModel(customerId = customerId, existingModel = existingModel)
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    /**
     * Builder function is responsible to fetch the Ambassador Service LookUps
     */
    suspend fun buildAmbassadorServiceLookUps(): Either<AmbassadorServiceLookUpsModel, ApiError> = withContext(
            Dispatchers.IO
    ) {
        when (val data = ambassadorPreferencesGQLServices.fetchAmbassadorServiceLookUps()) {
            is Either.Success -> {
                if (!data.value.hasError) {
                    Either.Success(mapResponseToAmbassadorServiceLookUpsModel(response = data.value.response))
                } else {
                    val errorMessage = data.value.error?.firstOrNull()?.message
                    CrashReporter.logInfo(
                            message = AMBASSADOR_ELITE_PREFERENCE_SERVICE_LOOKUP_EVENT,
                            properties = mapOf(
                                    Pair(
                                            AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_KEY,
                                            errorMessage
                                                    ?: AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_DEFAULT_VALUE
                                    )
                            )
                    )
                    Either.Failure(ApiError(errorMessage))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    /**
     * This function responsible to save the updated preferences to Remote Server as well as Local DB
     */
    suspend fun saveAmbassadorServicePreferences(
            ambassadorServiceModel: AmbassadorServiceModel
    ): Either<AndroidSaveAmbassadorServicePreferencesMutation.SaveAmbassadorPreferences?, ApiError> {
        return when (
            val data = ambassadorPreferencesGQLServices.saveAmbassadorServicePreferences(
                    SaveCustomerPreferenceAmbassadorInput(
                            customerId = ambassadorServiceModel.customerId,
                            contactMethod = mapToContactMethodOptions(
                                    ambassadorServiceModel.contactMethod?.baseServiceModel?.code.orEmpty()
                            ).toOptional(),
                            bestContactTime = mapToContactTimeOptions(
                                    ambassadorServiceModel.contactTimes
                            ).toOptional(),
                            favoriteBusinessBrands = mapToBusinessBrand(
                                    ambassadorServiceModel.favoriteBusinessBrands
                            ).toOptional(),
                            favoriteLeisureBrands = mapToLeisureBrand(
                                    ambassadorServiceModel.favoriteLeisureBrands
                            ).toOptional()
                    )
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError &&
                        data.value.response?.saveAmbassadorPreferences?.status?.isSuccessCode().getOrDefault()
                ) {
                    Either.Success(data.value.response?.saveAmbassadorPreferences)
                } else {
                    Either.Failure(
                            ApiError(
                                    data.value.response?.saveAmbassadorPreferences?.status?.firstOrNull()
                                            ?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun List<AndroidSaveAmbassadorServicePreferencesMutation.Status?>.isSuccessCode() = this.any {
        it?.responseStatus?.code == SUCCESS_STATUS_CODE
    }

    private fun mapToContactMethodOptions(contactMethodOption: String): CustomerPreferenceAmbassadorContactMethodOptionsCodes {
        return if (contactMethodOption.isNotEmpty()) {
            CustomerPreferenceAmbassadorContactMethodOptionsCodes.safeValueOf(contactMethodOption)
        } else {
            CustomerPreferenceAmbassadorContactMethodOptionsCodes.safeValueOf(
                    CustomerPreferenceAmbassadorContactMethodOptionsCodes.NONE.rawValue
            )
        }
    }

    private fun mapToContactTimeOptions(contactTimeOptions: List<AmbassadorServiceModel.ContactTime>): List<CustomerPreferenceAmbassadorContactTimeOptionsCodes> =
            contactTimeOptions.map {
                CustomerPreferenceAmbassadorContactTimeOptionsCodes.safeValueOf(it.baseServiceModel.code)
            }

    private fun mapToBusinessBrand(businessBrands: List<AmbassadorServiceModel.BusinessBrand>): List<BrandCodes> =
            businessBrands.map {
                BrandCodes.safeValueOf(it.baseServiceModel.code)
            }

    private fun mapToLeisureBrand(leisureBrands: List<AmbassadorServiceModel.LeisureBrand>): List<BrandCodes> =
            leisureBrands.map {
                BrandCodes.safeValueOf(it.baseServiceModel.code)
            }

    private fun mapResponseToAmbassadorServiceLookUpsModel(
            response: AndroidGetAmbassadorServicePreferencesLookUpsQuery.Data?
    ) = AmbassadorServiceLookUpsModel(
            label = "AmbassadorServiceLookUp",
            contactMethodOptions = response?.contactMethodOptions?.ambassadorServiceLookupsFragment?.lookups
                    ?.mapNotNull { it.mapToContactMethodOptions() }.orEmpty(),
            contactTimeOptions = response?.contactTimeOptions?.ambassadorServiceLookupsFragment?.lookups
                    ?.mapNotNull { it.mapToContactTimeOptions() }.orEmpty()

    )

    private fun AmbassadorServiceLookupsFragment.Lookup?.mapToContactMethodOptions() =
            AmbassadorServiceLookUpsModel.ContactMethodOptions(
                    AmbassadorServiceLookUpsModel.BaseLookUpsModel(
                            code = this?.code.getOrDefault(),
                            label = this?.label,
                            description = this?.description
                    )
            )

    private fun AmbassadorServiceLookupsFragment.Lookup?.mapToContactTimeOptions() =
            AmbassadorServiceLookUpsModel.ContactTimeOptions(
                    AmbassadorServiceLookUpsModel.BaseLookUpsModel(
                            code = this?.code.getOrDefault(),
                            label = this?.label,
                            description = this?.description
                    )
            )

    private fun mapResponseToAmbassadorServiceModel(
            customerId: String,
            response: AndroidGetAmbassadorPreferencesQuery.Data?,
            existingModel: AmbassadorServiceModel?
    ) = AmbassadorServiceModel(
            customerId = customerId,
            contactMethod = toContactMethod(
                    response?.customer?.featuresByGroup?.ambassadorPreferences?.contactMethod,
                    existingModel
            ),
            contactTimes = response?.customer?.featuresByGroup?.ambassadorPreferences?.bestContactTimes?.contactTimes?.mapNotNull {
                it.mapToContactTimes()
            } ?: existingModel?.contactTimes.orEmpty(),
            favoriteBusinessBrands = response?.customer?.featuresByGroup?.ambassadorPreferences?.favoriteBusinessBrands?.businessBrands?.mapNotNull {
                it.mapToFavoriteBusinessBrands()
            } ?: existingModel?.favoriteBusinessBrands.orEmpty(),
            favoriteLeisureBrands = response?.customer?.featuresByGroup?.ambassadorPreferences?.favoriteLeisureBrands?.leisureBrands?.mapNotNull {
                it.mapToFavoriteLeisureBrands()
            } ?: existingModel?.favoriteLeisureBrands.orEmpty()
    )

    private fun defaultAmbassadorServiceModel(customerId: String, existingModel: AmbassadorServiceModel?): AmbassadorServiceModel =
            AmbassadorServiceModel(
                    customerId = customerId,
                    contactMethod = existingModel?.contactMethod,
                    contactTimes = existingModel?.contactTimes ?: emptyList(),
                    favoriteBusinessBrands = existingModel?.favoriteBusinessBrands ?: emptyList(),
                    favoriteLeisureBrands = existingModel?.favoriteLeisureBrands ?: emptyList()
            )

    private fun toContactMethod(contactMethod: AndroidGetAmbassadorPreferencesQuery.ContactMethod?, existingModel: AmbassadorServiceModel?) =
            AmbassadorServiceModel.ContactMethod(
                    AmbassadorServiceModel.BaseServiceModel(
                            code = contactMethod?.code.getOrDefault(
                                    existingModel?.contactMethod?.baseServiceModel?.code
                            ),
                            value = contactMethod?.value?.rawValue.toString()
                    )
            )

    private fun AndroidGetAmbassadorPreferencesQuery.ContactTime?.mapToContactTimes() =
            AmbassadorServiceModel.ContactTime(
                    AmbassadorServiceModel.BaseServiceModel(
                            code = this?.code?.getOrDefault().orEmpty(),
                            value = this?.value?.rawValue.toString()
                    )
            )

    private fun AndroidGetAmbassadorPreferencesQuery.BusinessBrand?.mapToFavoriteBusinessBrands() =
            AmbassadorServiceModel.BusinessBrand(
                    AmbassadorServiceModel.BaseServiceModel(
                            code = this?.code?.rawValue.toString(),
                            value = this?.value?.rawValue.toString()
                    )
            )

    private fun AndroidGetAmbassadorPreferencesQuery.LeisureBrand?.mapToFavoriteLeisureBrands() =
            AmbassadorServiceModel.LeisureBrand(
                    AmbassadorServiceModel.BaseServiceModel(
                            code = this?.code?.rawValue.toString(),
                            value = this?.value?.rawValue.toString()
                    )
            )

    //Get Sports , Music and Other events list
    suspend fun getAmbassadorExperience(): Either<List<AmbassadorExperienceModel>, ApiError> {
        return when (
            val data = ambassadorPreferencesGQLServices.fetchAmbassadorExperienceLookUp(
                    type = LookupType.SPORTS_LIST,
                    typeTwo = LookupType.MUSIC_OPTIONS,
                    typeThree = LookupType.OTHER_EVENTS
            )
        ) {
            is Either.Success -> {
                if (data.value.hasError) {
                    val errorMessage = data.value.error?.firstOrNull()?.message
                    CrashReporter.logInfo(
                            message = AMBASSADOR_ELITE_PREFERENCE_EXPERIENCE_LOOKUP_EVENT,
                            properties = mapOf(
                                    Pair(
                                            AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_KEY,
                                            errorMessage
                                                    ?: AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_DEFAULT_VALUE
                                    )
                            )
                    )
                    Either.Failure(ApiError(message = data.value.error?.firstOrNull()?.message))
                } else {
                    Either.Success(data.value.response.mapToAmbassadorExperienceModel())
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    //Get user selected Sports , Music and Other events list
    suspend fun getAmbassadorUserSelectedExperience(
            customerId: String
    ): Either<List<AmbassadorUserSelectedExperience>, ApiError> {
        return when (
            val updatedResponse = ambassadorPreferencesGQLServices.fetchAmbassadorUserSelectedExperience(
                    customerId = customerId
            )
        ) {
            is Either.Success -> {
                if (updatedResponse.value.hasError) {
                    val errorMessage = updatedResponse.value.error?.firstOrNull()?.message
                    CrashReporter.logInfo(
                            message = AMBASSADOR_ELITE_PREFERENCE_CUSTOMER_PREFERENCE_EXPERIENCE_LOOKUP_EVENT,
                            properties = mapOf(
                                    Pair(
                                            AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_KEY,
                                            errorMessage
                                                    ?: AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_DEFAULT_VALUE
                                    )
                            )
                    )
                    Either.Success(defaultExperienceModel())
                } else {
                    Either.Success(updatedResponse.value.response.mapToAmbassadorUserSelectedExperienceModel())
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(updatedResponse.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    /**
     * This function responsible to save the updated preferences to Remote Server as well as Local DB
     */
    suspend fun saveAmbassadorExperiencePreferences(
            customerId: String,
            list: List<AmbassadorUserSelectedExperience>
    ): Either<Unit, ApiError> {
        return when (
            val data = ambassadorPreferencesGQLServices.saveAmbassadorExperiencePreferences(
                    SaveCustomerPreferenceExperienceInput(
                            customerId = customerId,
                            liveEvents = list.mapToExperiencePreferenceInput()
                    )
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError &&
                        data.value.response?.saveCustomerExperiencePreferences?.status
                                ?.firstOrNull()?.responseStatus?.code == SUCCESS_STATUS_CODE
                ) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    data.value.response?.saveCustomerExperiencePreferences?.status?.firstOrNull()
                                            ?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun defaultExperienceModel(): List<AmbassadorUserSelectedExperience> =
            listOf(
                    AmbassadorUserSelectedExperience(
                            label = SPORTS,
                            events = emptyList()
                    ),
                    AmbassadorUserSelectedExperience(
                            label = MUSIC,
                            events = emptyList()
                    ),
                    AmbassadorUserSelectedExperience(
                            label = OTHER,
                            events = emptyList()
                    )
            )

    private fun AndroidCustomerPreferenceExperienceQuery.Data?.mapToAmbassadorUserSelectedExperienceModel(): List<AmbassadorUserSelectedExperience> {
        val response = mutableListOf<AmbassadorUserSelectedExperience>()
        this?.customer?.featuresByGroup?.experience?.liveEvents.let {
            response += AmbassadorUserSelectedExperience(
                    label = SPORTS,
                    events = it?.sports?.mapNotNull { sport ->
                        AmbassadorUserSelectedExperience.Events(
                                code = sport?.code.orEmpty(),
                                label = sport?.value?.toString(),
                        )
                    }.orEmpty()
            )

            response += AmbassadorUserSelectedExperience(
                    label = MUSIC,
                    events = it?.music?.mapNotNull { music ->
                        AmbassadorUserSelectedExperience.Events(
                                code = music?.code.orEmpty(),
                                label = music?.value?.toString(),
                        )
                    }.orEmpty()
            )

            response += AmbassadorUserSelectedExperience(
                    label = OTHER,
                    events = it?.otherEvents?.mapNotNull { other ->
                        AmbassadorUserSelectedExperience.Events(
                                code = other?.code.orEmpty(),
                                label = other?.value?.toString(),
                        )
                    }.orEmpty()
            )
        }

        return response
    }

    private fun List<AmbassadorUserSelectedExperience>.mapToExperiencePreferenceInput(): CustomerPreferenceExperienceInput {
        val musicOptions = this.firstOrNull { it.label == MUSIC }?.events?.map {
            CustomerPreferenceExperienceMusicOptionsCodes.safeValueOf(it.code)
        }.orEmpty()

        val sportsOptions = this.firstOrNull { it.label == SPORTS }?.events?.map {
            CustomerPreferenceExperienceSportsOptionsCodes.safeValueOf(it.code)
        }.orEmpty()

        val otherEventsOptions = this.firstOrNull { it.label == OTHER }?.events?.map {
            CustomerPreferenceExperienceOtherEventsOptionsCodes.safeValueOf(it.code)
        }.orEmpty()

        return CustomerPreferenceExperienceInput(
                music = musicOptions,
                sports = sportsOptions,
                otherEvents = otherEventsOptions
        )
    }

    private fun AndroidCustomerQuery.Data?.mapToAmbassadorExperienceModel(): List<AmbassadorExperienceModel> {
        val response = mutableListOf<AmbassadorExperienceModel>()
        this?.sportsOption?.lookupsFragment?.let {
            response += AmbassadorExperienceModel(
                    label = MUSIC,
                    experienceItems = it.lookups?.mapNotNull { musicItemData ->
                        DataItems(
                                code = musicItemData?.code ?: "",
                                label = musicItemData?.label,
                                description = musicItemData?.description,
                        )
                    }.orEmpty()
            )
        }
        this?.musicOptions?.lookupsFragment?.let {
            response += AmbassadorExperienceModel(
                    label = SPORTS,
                    experienceItems = it.lookups?.mapNotNull { sportsItemData ->
                        DataItems(
                                code = sportsItemData?.code ?: "",
                                label = sportsItemData?.label,
                                description = sportsItemData?.description,
                        )
                    }.orEmpty()
            )
        }

        this?.otherEvents?.lookupsFragment?.let {
            response += AmbassadorExperienceModel(
                    label = OTHER,
                    experienceItems = it.lookups?.mapNotNull { othersItemData ->
                        DataItems(
                                code = othersItemData?.code ?: "",
                                label = othersItemData?.label,
                                description = othersItemData?.description,
                        )
                    }.orEmpty()
            )
        }
        return response
    }

    /**
     * To fetch the Ambassador PersonalInfo Preferences
     */
    suspend fun getPersonalInfoPreferences(
            existingModel: AmbassadorPersonalInfoModel?,
            customerId: String
    ): Either<AmbassadorPersonalInfoModel, ApiError> = withContext(Dispatchers.IO) {
        when (val response = ambassadorPreferencesGQLServices.fetchPersonalInfoPreferences(customerId)) {
            is Either.Success -> {
                if (!response.value.hasError) {
                    Either.Success(
                            mapResponseToAmbassadorPersonalInfoModel(customerId, response.value.response, existingModel)
                    )
                } else {
                    Either.Success(
                            defaultAmbassadorPersonalInfoModel(customerId = customerId, existingModel = existingModel)
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(
                        ApiError(
                                response.reason.errors?.firstOrNull()?.message
                                        ?: "Something went wrong"
                        )
                )
            }

        }
    }

    /**
     * To fetch the Ambassador PersonalInfo Lookups
     */
    suspend fun getPersonalInfoLookUps(
            existingLookupModel: AmbassadorPersonalInfoLookUpsModel?
    ): Either<AmbassadorPersonalInfoLookUpsModel, ApiError> = withContext(
            Dispatchers.IO
    ) {
        when (val response = ambassadorPreferencesGQLServices.fetchAmbassadorPersonalInfoLookUps()) {
            is Either.Success -> {
                if (!response.value.hasError) {
                    Either.Success(
                            mapResponseToAmbassadorPersonalInfoLookupModel(response.value.response, existingLookupModel)
                    )
                } else {
                    Either.Failure(ApiError(message = response.value.error?.firstOrNull()?.message))
                }
            }

            is Either.Failure -> {
                Either.Failure(
                        ApiError(
                                message = response.reason.errors?.firstOrNull()?.message
                                        ?: "Something went wrong"
                        )
                )
            }

        }
    }

    suspend fun getAgentInformation(
            existingModel: AmbassadorConciergeAgentModel?,
            customerId: String
    ): Either<AmbassadorConciergeAgentModel, ApiError> = withContext(Dispatchers.IO) {
        when (val response = ambassadorPreferencesGQLServices.fetchAgentInfo(customerId = customerId)) {
            is Either.Success -> {
                if (response.value.hasError) {
                    Either.Failure(ApiError(message = response.value.error?.firstOrNull()?.message))
                } else {
                    Either.Success(mapResponseToAgentModel(customerId, response.value.response, existingModel))
                }
            }

            is Either.Failure -> {
                Either.Failure(
                        ApiError(
                                message = response.reason.errors?.firstOrNull()?.message
                                        ?: "Something went wrong"
                        )
                )
            }

        }
    }

    private fun mapResponseToAgentModel(customerId: String, response: AndroidAmbassadorConciergeQuery.Data?, existingModel: AmbassadorConciergeAgentModel?) =
            AmbassadorConciergeAgentModel(
                    customerId = customerId,
                    agentName = response?.customer?.loyaltyInformation?.rewards?.ambassadorInfo?.name.getOrDefault(
                            existingModel?.agentName
                    ),
                    agentEmail = response?.customer?.loyaltyInformation?.rewards?.ambassadorInfo?.email.getOrDefault(
                            existingModel?.agentEmail
                    ),
                    agentNumber = response?.customer?.loyaltyInformation?.rewards?.ambassadorInfo?.phone.getOrDefault(
                            existingModel?.agentNumber
                    ),
                    agentSupportTime = response?.customer?.loyaltyInformation?.rewards?.ambassadorInfo?.workHours?.map {
                        it?.schedule
                    }?.joinToString("\n").getOrDefault(existingModel?.agentSupportTime)
            )

    private fun defaultAmbassadorPersonalInfoModel(customerId: String, existingModel: AmbassadorPersonalInfoModel?): AmbassadorPersonalInfoModel {
        return AmbassadorPersonalInfoModel(
                customerId = customerId,
                preferredName = existingModel?.preferredName.orEmpty(),
                partner = existingModel?.partner.orEmpty(),
                industryOccupation = existingModel?.industryOccupation,
                pets = existingModel?.pets,
                children = existingModel?.children
        )
    }

    private fun mapResponseToAmbassadorPersonalInfoLookupModel(
            response: AndroidGetAmbassadorPersonalInfoPreferencesLookUpsQuery.Data?,
            existingLookupModel: AmbassadorPersonalInfoLookUpsModel?
    ) = AmbassadorPersonalInfoLookUpsModel(
            label = "AmbassadorPersonalInfoLookUp",
            industryOccupationList = response?.industryOccupationList?.ambassadorPersonalInfoLookupsFragment?.lookups
                    ?.mapNotNull(::mapToIndustryOccupationList)
                    ?: existingLookupModel?.industryOccupationList.orEmpty(),
            petTypeList = response?.petsTypeList?.ambassadorPersonalInfoLookupsFragment?.lookups
                    ?.mapNotNull(::mapToPetTypeList)
                    ?: existingLookupModel?.petTypeList.orEmpty(),
            petOptions = response?.petsOptionsList?.ambassadorPersonalInfoLookupsFragment?.lookups
                    ?.mapNotNull(::mapToPetOptionsList)
                    ?: existingLookupModel?.petOptions.orEmpty()
    )

    private fun mapToIndustryOccupationList(ambassadorPersonalInfoOccupationLookUp: AmbassadorPersonalInfoLookupsFragment.Lookup?) =
            AmbassadorPersonalInfoLookUpsModel.IndustryOccupationLookup(
                    code = ambassadorPersonalInfoOccupationLookUp?.code.getOrDefault(),
                    label = ambassadorPersonalInfoOccupationLookUp?.label,
                    description = ambassadorPersonalInfoOccupationLookUp?.description
            )

    private fun mapToPetTypeList(ambassadorPersonalInfoPetTypeLookUp: AmbassadorPersonalInfoLookupsFragment.Lookup?) =
            AmbassadorPersonalInfoLookUpsModel.PetTypeLookup(
                    code = ambassadorPersonalInfoPetTypeLookUp?.code.getOrDefault(),
                    label = ambassadorPersonalInfoPetTypeLookUp?.label,
                    description = ambassadorPersonalInfoPetTypeLookUp?.description
            )

    private fun mapToPetOptionsList(ambassadorPersonalInfoPetOptionsLookUp: AmbassadorPersonalInfoLookupsFragment.Lookup?) =
            AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup(
                    code = ambassadorPersonalInfoPetOptionsLookUp?.code.getOrDefault(),
                    label = ambassadorPersonalInfoPetOptionsLookUp?.label,
                    description = ambassadorPersonalInfoPetOptionsLookUp?.description
            )

    private fun mapResponseToAmbassadorPersonalInfoModel(customerId: String, response: AndroidGetPersonalInfoPreferncesQuery.Data?, existingModel: AmbassadorPersonalInfoModel?): AmbassadorPersonalInfoModel {
        val personalInfoPreference = response?.customer?.featuresByGroup?.personalInfo
        return AmbassadorPersonalInfoModel(
                customerId = customerId,
                preferredName = personalInfoPreference?.preferredName?.value.orEmpty(),
                partner = personalInfoPreference?.partner?.value.orEmpty(),
                industryOccupation = mapToIndustryOccupationPreference(
                        existingModel,
                        personalInfoPreference?.industryOccupation
                ),
                pets = personalInfoPreference?.pets?.value?.mapNotNull(::mapToPetsPreference)
                        ?: existingModel?.pets,
                children = personalInfoPreference?.children?.value?.mapNotNull(::mapToChildrenPreference)
                        ?: existingModel?.children
        )
    }

    private fun mapToIndustryOccupationPreference(existingModel: AmbassadorPersonalInfoModel?, industryOccupation: AndroidGetPersonalInfoPreferncesQuery.IndustryOccupation?) =
            AmbassadorPersonalInfoModel.IndustryOccupation(
                    code = industryOccupation?.code.getOrDefault(
                            existingModel?.industryOccupation?.code
                    ),
                    value = industryOccupation?.value?.rawValue.toString()
            )

    private fun mapToPetsPreference(petsPreference: AndroidGetPersonalInfoPreferncesQuery.Value1?) =
            AmbassadorPersonalInfoModel.Pet(
                    name = petsPreference?.petName.orEmpty(),
                    type = AmbassadorPersonalInfoModel.PetType(
                            code = petsPreference?.petType?.code.orEmpty(),
                            value = petsPreference?.petType?.value?.rawValue.orEmpty()
                    ),
                    travelWithPet = AmbassadorPersonalInfoModel.TravelsWithPet(
                            code = petsPreference?.travelsWithPet?.code.orEmpty(),
                            value = petsPreference?.travelsWithPet?.value?.rawValue.orEmpty()
                    )
            )

    private fun mapToChildrenPreference(childrenPreference: AndroidGetPersonalInfoPreferncesQuery.Value?) =
            AmbassadorPersonalInfoModel.Children(
                    name = childrenPreference?.name.orEmpty(),
                    age = childrenPreference?.age
            )

}
