package com.marriott.mrt.v10.core.repositories.ambassador

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveCustomerPersonalInfoPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoChildrenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoPetInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoPetList
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferencePersonalInfoPetTravelOptionsCodes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SaveCustomerPreferencePersonalInfoInput
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.graphql_services.services.AmbassadorPreferencesGQLServices
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLUpdateAmbassadorPersonalInfoBuilder @Inject constructor(
        private val ambassadorPreferencesGQLServices: AmbassadorPreferencesGQLServices,
        private val contentResolver: MRTContentResolver
) {
    companion object {
        private const val SUCCESS_STATUS_CODE = "SUCCESS"
    }

    suspend fun submitAmbassadorPersonalInfoRequest(
            customerChildrenInfo: List<AmbassadorPersonalInfoModel.Children>,
            customerId: String,
            customerIndustrialOccupation: AmbassadorPersonalInfoModel.IndustryOccupation?,
            partnerName: String,
            customerPetsInfo: List<AmbassadorPersonalInfoModel.Pet>,
            preferredName: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = ambassadorPreferencesGQLServices.saveAmbassadorPersonalInfoPreferences(
                    SaveCustomerPreferencePersonalInfoInput(
                            children = mapToPersonalInfoChildren(customerChildrenInfo).toOptional(),
                            customerId = customerId,
                            industryOccupation = mapToIndustrialOccupation(customerIndustrialOccupation).toOptional(),
                            partner = partnerName.toOptional(),
                            pets = mapToPersonalInfoPet(customerPetsInfo).toOptional(),
                            preferredName = preferredName.toOptional()
                    )
            )
        ) {
            is Either.Success ->
                handleAmbassadorPersonalInfoRequestSuccess(data.value)

            is Either.Failure ->
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
        }
    }

    private fun handleAmbassadorPersonalInfoRequestSuccess(data: GQLResponse<AndroidSaveCustomerPersonalInfoPreferencesMutation.Data>): Either<Unit, ApiError> {
        val isSuccess = data.hasError.not()
        val response = data.response?.saveCustomerPersonalInfoPreferences

        return if (isSuccess && response?.status?.isSuccessCode().getOrDefault()) {
            Either.Success(Unit)
        } else {
            val message = response?.status?.firstOrNull()?.responseStatus?.messages?.lastOrNull()?.user?.responseMessage?.message.orEmpty()
            Either.Failure(ApiError(message))
        }
    }

    private fun mapToPersonalInfoChildren(customerChildrenInfo: List<AmbassadorPersonalInfoModel.Children>) =
            customerChildrenInfo.map {
                CustomerPreferencePersonalInfoChildrenInput(
                        age = Optional.presentIfNotNull(it.age),
                        lastModifiedDate = DateUtils.getCurrentDate(
                                contentResolver.getString(R.string.DATE_TIME_WITH_TIME_ZONE)
                        ),
                        name = it.name
                )
            }

    private fun mapToIndustrialOccupation(customerIndustrialOccupation: AmbassadorPersonalInfoModel.IndustryOccupation?) =
            CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes.safeValueOf(
                    customerIndustrialOccupation?.code
                            ?: CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes.NONE.rawValue
            )

    private fun mapToPersonalInfoPet(customerPetsInfo: List<AmbassadorPersonalInfoModel.Pet>) =
            customerPetsInfo.map {
                CustomerPreferencePersonalInfoPetInput(
                        petName = it.name,
                        petType = if (it.type?.code?.isNotEmpty() == true) {
                            Optional.presentIfNotNull(
                                    CustomerPreferencePersonalInfoPetList.safeValueOf(
                                            it.type.code
                                    )
                            )
                        } else {
                            Optional.absent()
                        },
                        travelsWithPet = if (it.travelWithPet?.code?.isNotEmpty() == true) {
                            Optional.presentIfNotNull(
                                    CustomerPreferencePersonalInfoPetTravelOptionsCodes.safeValueOf(
                                            it.travelWithPet.code
                                    )
                            )
                        } else {
                            Optional.absent()
                        }
                )
            }

    private fun List<AndroidSaveCustomerPersonalInfoPreferencesMutation.Status?>.isSuccessCode() = this.any {
        it?.responseStatus?.code == SUCCESS_STATUS_CODE
    }
}
