package com.marriott.mrt.v10.core.repositories.gpc_lookups

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGPCLookupsByTypesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.GPCLookupsGQLService
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GPCLookupsBuilder @Inject constructor(
        val service: GPCLookupsGQLService
) {

    /**
     * Returns a success or failure response from fetching the GPC lookups remotely.
     *
     * @param lookupTypes the list of GPC types to fetch
     *
     * @return a success with the list of GPC look ups if response is 2xx. Else, failure.
     */
    suspend fun build(
            lookupTypes: List<LookupType>
    ): Either<List<GPCLookupsModel>, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = service.fetchGPCLookups(
                    lookupTypes
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError) {
                    Either.Success(data.value.response.toGPCLookUpsModel())
                } else {
                    val errorMessage = data.value.error?.firstOrNull()?.message
                    Either.Failure(ApiError(errorMessage))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun AndroidGPCLookupsByTypesQuery.Data?.toGPCLookUpsModel(): List<GPCLookupsModel> {
        val response = mutableListOf<GPCLookupsModel>()
        this?.lookupsByTypes?.forEach { lookup ->
            response += GPCLookupsModel(
                    label = lookup?.label.orEmpty(),
                    dataItem = lookup?.lookups?.mapNotNull { lookupData ->
                        DataItems(
                                code = lookupData?.code.orEmpty(),
                                label = lookupData?.label,
                                description = lookupData?.description
                        )
                    }.orEmpty()
            )
        }

        return response
    }
}
