package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RewardsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RewardsPartnerInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateLoyaltyRewardsInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import javax.inject.Inject

class GQLEarnPreferencesBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {
    suspend fun build(
            customerId: String,
            eTag: String,
            isHpCurrencySelected: Boolean,
            currencyCode: String,
            accountNumber: String,
            airLineCode: String
    ): Either<Unit, ApiError> {
        return when (
            val data = userGQLService.updateLoyaltyRewards(
                    UpdateLoyaltyRewardsInput(
                            customerId = customerId,
                            revisionToken = eTag,
                            rewards = getRewards(
                                    isHpCurrencySelected = isHpCurrencySelected,
                                    currencyCode = currencyCode,
                                    accountNumber = accountNumber,
                                    airLineCode = airLineCode
                            )
                    )
            )
        ) {
            is Either.Success -> {
                if (data.value.response?.updateLoyaltyRewards?.status?.firstOrNull()?.responseStatus?.httpStatus == 200) {
                    Either.Success(Unit)
                } else {
                    val error = data.value.response?.updateLoyaltyRewards?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message ?: ""
                    Either.Failure(ApiError(error))
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    private fun getRewards(isHpCurrencySelected: Boolean, currencyCode: String, accountNumber: String, airLineCode: String): RewardsInput = if (isHpCurrencySelected) {
        RewardsInput(Optional.presentIfNotNull(currencyCode), Optional.absent(), Optional.absent())
    } else {
        val partnerList: List<RewardsPartnerInput> =
                arrayListOf(
                        RewardsPartnerInput(
                                account = Optional.presentIfNotNull(accountNumber),
                                code = Optional.presentIfNotNull(airLineCode),
                                preferred = Optional.presentIfNotNull(true)
                        )
                )
        RewardsInput(Optional.presentIfNotNull(currencyCode), Optional.presentIfNotNull(partnerList), Optional.absent())
    }
}
