package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationTypes
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builds a [UserCommunicationPreferencesModel] from lookup data
 *
 * TODO - Keeping this for 10.0 to reduce risk near end of Regression period. After 10.0, this can
 *  be removed and LookupsRepository can be directly used to access this data in ViewModels.
 */
class CommunicationPreferencesBuilder @Inject constructor(
        private val lookupsRepository: LookupsRepository
) {

    /**
     * Fetches communication options, related lookups, and language types. Combines all of these
     * into [UserCommunicationPreferencesModel].
     */
    suspend fun build(
            existingModel: UserCommunicationPreferencesModel?,
            customerId: String
    ): Either<UserCommunicationPreferencesModel, ApiError> = withContext(Dispatchers.IO) {
        val languageLookupTypesModel = lookupsRepository.languageTypes.observeLookup()
                .filterTerminalValues().firstOrNull()?.value()
        val communicationOptionsTypesModel = lookupsRepository.communicationOptionsTypes.observeLookup()
                .filterTerminalValues().firstOrNull()?.value()

        return@withContext if (languageLookupTypesModel == null || communicationOptionsTypesModel == null) {
            // should never happen since we fallback to local data
            Either.Failure(ApiError("Error fetching communication options"))
        } else {
            buildCommunicationOptions(
                    languageLookupTypesModel,
                    communicationOptionsTypesModel,
                    customerId
            )
        }
    }
}

private fun buildCommunicationOptions(
        languageLookupTypesModel: LookupModel,
        communicationOptionsTypesModel: LookupModel,
        customerId: String
): Either<UserCommunicationPreferencesModel, ApiError> {
    val availableLanguages = languageLookupTypesModel.dataItemList.map {
        UserCommunicationPreferencesLanguageModel(
                code = it.code,
                name = it.label.orEmpty()
        )
    }

    val communicationOptionsTypes = communicationOptionsTypesModel.dataItemList.map {
        UserCommunicationTypes(
                code = it.code,
                label = it.label.orEmpty(),
                description = it.description.orEmpty()
        )
    }

    return Either.Success(
            UserCommunicationPreferencesModel(
                    customerId,
                    communicationOptionsTypes,
                    availableLanguages
            )
    )
}
