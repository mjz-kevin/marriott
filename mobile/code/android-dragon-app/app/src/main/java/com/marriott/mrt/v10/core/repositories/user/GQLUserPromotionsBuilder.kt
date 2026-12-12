package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.IdListItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RegisterLoyaltyPromotionsInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import javax.inject.Inject

class GQLUserPromotionsBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {
    suspend fun build(
            customerId: String,
            id: String
    ): Either<UserPromotionsModel, ApiError> {
        return when (
            val data = userGQLService.registerLoyaltyPromotion(
                    RegisterLoyaltyPromotionsInput(
                            customerId,
                            listOf(IdListItemInput(id))
                    )
            )
        ) {
            is Either.Success -> {
                if (data.value.response?.registerLoyaltyPromotions?.promotions != null) {
                    val model = mapToModel(customerId, data.value.response?.registerLoyaltyPromotions?.promotions)
                    Either.Success(model)
                } else {
                    val error = data.value.response?.registerLoyaltyPromotions?.status?.firstOrNull()
                            ?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message.orEmpty()
                    Either.Failure(ApiError(error))
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    private fun mapToModel(customerId: String, promotionsEdges: AndroidRegisterLoyaltyPromotionsMutation.Promotions?): UserPromotionsModel {
        val promotions = mutableListOf<PromotionsModel>()
        promotionsEdges?.edges?.map {
            val promotionsModel = PromotionsModel(
                    promotionId = it?.node?.id.getOrDefault(),
                    customerId = customerId,
                    promotionState = it?.node?.state?.code.getOrDefault(),

                    )
            promotions.add(promotionsModel)
        }
        return UserPromotionsModel(customerId, promotions)
    }
}
