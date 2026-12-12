package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountProgramPartnersQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.CoBrandPartner
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.Relationship
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLProgramPartnersBuilder @Inject constructor(
        private val service: UserGQLService
) {
    suspend fun build(
            existingModel: MyProgramPartners?,
            customerId: String
    ): Either<MyProgramPartners, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            when (val data = service.fetchUserAccountProgramPartners(customerId)) {
                is Either.Success -> {
                    if (data.value.hasError) {
                        Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                    } else {
                        if (data.value.response?.loyaltyInformation?.programPartners != null) {
                            Either.Success(
                                    mapToModel(
                                            customerId = customerId,
                                            response = data.value.response,
                                            existingModel = existingModel,
                                    )
                            )
                        } else {
                            Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                        }
                    }

                }

                is Either.Failure -> {
                    Either.Failure(data.reason.toApiError())
                }
            }
        }
    }

    private fun mapToModel(
            customerId: String,
            response: AndroidUserAccountProgramPartnersQuery.Data?,
            existingModel: MyProgramPartners?
    ): MyProgramPartners {
        val programPartnerInfo = response?.loyaltyInformation
        val programPartner = programPartnerInfo?.programPartners

        return MyProgramPartners(
                altCustomerId = customerId,
                relationships = toRelationships(programPartner) ?: existingModel?.relationships,
                cobrandPartners = toCobrandPartners(programPartner)
                        ?: existingModel?.cobrandPartners
        )
    }

    private fun toRelationships(
            programPartner: AndroidUserAccountProgramPartnersQuery.ProgramPartners?,
    ) = programPartner?.relationshipList?.onProgramPartnerRelationshipList?.let {
        it.relationships.map { detail ->
            detail.let { relationObj ->
                Relationship(
                        relationshipId = relationObj.relationshipId.getOrDefault(),
                        relationshipTypeCode = relationObj.relationshipType?.code.getOrDefault(),
                        relatedEntityId = relationObj.relatedEntityId.getOrDefault()
                )
            }
        }

    }

    private fun toCobrandPartners(
            programPartner: AndroidUserAccountProgramPartnersQuery.ProgramPartners?,
    ) = programPartner?.coBrands?.let {
        it.map { detail ->
            detail.let { programPartnerObj ->
                CoBrandPartner(
                        code = programPartnerObj?.partner?.code.getOrDefault(),
                        description = programPartnerObj?.partner?.description.getOrDefault(),
                        label = programPartnerObj?.partner?.label.getOrDefault()
                )
            }
        }
    }
}
