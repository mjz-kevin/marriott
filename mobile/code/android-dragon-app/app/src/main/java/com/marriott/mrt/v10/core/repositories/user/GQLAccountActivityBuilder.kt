package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountActivityQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.MonthlyBalance
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject

class GQLAccountActivityBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
        private val dateResolver: MRTDateResolver
) {
    private companion object {
        private const val LOYALTY_ACCOUNT_ACTIVITY = "LoyaltyAccountActivity"
        private const val LOYALTY_ACCOUNT_AWARD_ACTIVITY = "LoyaltyAccountAwardActivity"
    }

    suspend fun build(
            existingModel: UserAccountActivityModel?,
            customerId: String,
            numberOfMonths: Int
    ): Either<UserAccountActivityModel, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            when (
                val data = userGQLService.fetchUserAccountActivities(
                        customerId,
                        numberOfMonths
                )
            ) {
                is Either.Success -> {
                    Either.Success(
                            mapToModel(
                                    customerId = customerId,
                                    response = data.value.response,
                                    existingModel = existingModel,
                            )
                    )
                }

                is Either.Failure -> {
                    Either.Failure(data.reason.toApiError())
                }
            }
        }

    }

    private fun mapToModel(
            customerId: String,
            response: AndroidUserAccountActivityQuery.Data?,
            existingModel: UserAccountActivityModel?
    ): UserAccountActivityModel {
        val parseDate: (String?) -> Date? = { string ->
            string?.let {
                try {
                    dateResolver.genericDateParse(string)
                } catch (e: Exception) {
                    null
                }
            }
        }

        val loyaltyInformation = response?.loyaltyInformation
        val rewardSummary =
                loyaltyInformation?.rewardsSummary?.yearly?.getOrNull(0)

        return UserAccountActivityModel(
                customerId,
                nightsThisYear = rewardSummary?.totalNights.getOrDefault(existingModel?.nightsThisYear)
                        .getOrDefault(existingModel?.nightsThisYear),
                monthlyBalances = buildMonthlyBalance(loyaltyInformation?.rewardsSummary, parseDate),
                details = buildAccountActivity(loyaltyInformation?.accountActivity?.edges, parseDate)
        )
    }

    private fun buildAccountActivity(
            edges: List<AndroidUserAccountActivityQuery.Edge?>?,
            parseDate: (String?) -> Date?
    ) = edges?.mapNotNull { edge ->
            when (edge?.node?.__typename) {
                LOYALTY_ACCOUNT_ACTIVITY -> {
                    edge.node?.onLoyaltyAccountActivity.let {
                        AccountActivityDetails(
                                description = it?.description.getOrDefault(),
                                _startDate = parseDate(it?.startDate as String?)?.time
                                        ?: return@mapNotNull null,
                                _postDate = parseDate(it?.postDate as String?)?.time
                                        ?: return@mapNotNull null,
                                _endDate = parseDate(it?.endDate as String?)?.time,
                                type = AccountActivityDetails.Type(
                                        code = it?.type?.code.getOrDefault(),
                                        description = it?.type?.description.getOrDefault()
                                ),
                                pointsEarned = it?.totalEarning.getOrDefault().toInt(),
                                propertyId = getPropertiesId(it?.properties),
                                activity = mapToLoyaltyActivity(it, parseDate),
                        )
                    }
                }

                LOYALTY_ACCOUNT_AWARD_ACTIVITY -> {
                    edge.node?.onLoyaltyAccountAwardActivity.let {
                        AccountActivityDetails(
                                description = it?.description.getOrDefault(),
                                _startDate = parseDate(it?.startDate as String?)?.time
                                        ?: return@mapNotNull null,
                                _postDate = parseDate(it?.postDate as String?)?.time
                                        ?: return@mapNotNull null,
                                _endDate = parseDate(it?.endDate as String?)?.time,
                                type = AccountActivityDetails.Type(
                                        code = AccountActivityDetails.ACTIVITY_TYPE_AWARDS,
                                        description = it?.type?.description.getOrDefault()
                                ),
                                propertyId = getLoyaltyAwardPropertiesId(it?.properties),
                                awardActivity = mapToLoyaltyAwardActivity(it)
                        )
                    }
                }

                else -> null
            }
        } ?: emptyList()

    private fun mapToLoyaltyAwardActivity(
            loyaltyAccountAwardActivity: AndroidUserAccountActivityQuery.OnLoyaltyAccountAwardActivity?,
    ): AccountActivityDetails.LoyaltyAwardActivity =
            AccountActivityDetails.LoyaltyAwardActivity(
                    count = loyaltyAccountAwardActivity?.count.getOrDefault(),
                    awardType = AccountActivityDetails.Type(
                            code = loyaltyAccountAwardActivity?.awardType?.code.getOrDefault(),
                            description = loyaltyAccountAwardActivity?.awardType?.description.getOrDefault()
                    ),
                    awardActions = mapToAwardActions(loyaltyAccountAwardActivity?.actions)
            )

    private fun mapToLoyaltyActivity(
            loyaltyActivity: AndroidUserAccountActivityQuery.OnLoyaltyAccountActivity?,
            parseDate: (String?) -> Date?
    ): AccountActivityDetails.LoyaltyActivity =
            AccountActivityDetails.LoyaltyActivity(
                    isQualifyingActivity = loyaltyActivity?.isQualifyingActivity.getOrDefault(),
                    baseEarning = loyaltyActivity?.baseEarning.getOrDefault().toInt(),
                    eliteEarning = loyaltyActivity?.eliteEarning.getOrDefault().toInt(),
                    extraEarning = loyaltyActivity?.extraEarning.getOrDefault().toInt(),
                    actions = getActions(loyaltyActivity?.actions, parseDate)
            )

    private fun buildMonthlyBalance(
            rewardsSummary:
            AndroidUserAccountActivityQuery.RewardsSummary?,
            parseDate: (String?) -> Date?
    ): List<MonthlyBalance> =
            rewardsSummary?.monthly?.mapNotNull {
                MonthlyBalance(
                        startDate = parseDate(it?.startDate as String?) ?: return@mapNotNull null,
                        endDate = parseDate(it?.endDate as String?) ?: return@mapNotNull null,
                        pointsEarned = it?.pointsEarned.getOrDefault().toInt(),
                        startingPointsBalance = it?.previousPointsBalance.getOrDefault().toInt(),
                        endingPointsBalance = it?.endingPointsBalance.getOrDefault().toInt()
                )
            } ?: emptyList()

    private fun getLoyaltyAwardPropertiesId(properties: List<AndroidUserAccountActivityQuery.Property1?>?) =
            properties?.map { property ->
                if (property?.id?.isNotEmpty() == true) {
                    property.id
                } else {
                    null
                }
            }?.firstOrNull()

    private fun getPropertiesId(properties: List<AndroidUserAccountActivityQuery.Property2?>?): String? {
        return properties?.map { property ->
            if (property?.id?.isNotEmpty() == true) {
                property.id
            } else {
                null
            }
        }?.firstOrNull()
    }

    private fun getActions(
            actions: List<AndroidUserAccountActivityQuery.Action1?>?,
            parseDate: (String?) -> Date?
    ) =
            actions?.mapNotNull { action ->
                AccountActivityDetails.Action(
                        _actionDate = parseDate(action?.actionDate as String?)?.time
                                ?: return@mapNotNull null,
                        totalEarning = action?.totalEarning?.toInt().getOrDefault(),
                        type = AccountActivityDetails.Type(
                                code = action?.type?.code.getOrDefault(),
                                description = action?.type?.description.getOrDefault()
                        )
                )
            } ?: emptyList()

    private fun mapToAwardActions(
            actions: List<AndroidUserAccountActivityQuery.Action?>?,
    ) = actions?.map { action ->
        AccountActivityDetails.Type(
                code = action?.status?.code.getOrDefault(),
                description = action?.status?.description.getOrDefault()
        )
    } ?: emptyList()
}
