package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidYearlyQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.UserPreviousYearsNightsDetailSummaryModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPreviousYearsNightsDetailSummaryBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {
    /**
     * Builder calls the fetches the user's previous years nights details information from backend
     * via UPL (GraphQL) layer
     * @param customerId
     * @param startYear
     * @param endYear
     */
    suspend fun build(
            customerId: String,
            startYear: Int,
            endYear: Int
    ): Either<UserPreviousYearsNightsDetailSummaryModel, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = userGQLService.fetchPreviousYearsNightsDetailsSummery(
                    customerId = customerId,
                    startYear = Optional.presentIfNotNull(startYear),
                    endYear = Optional.presentIfNotNull(endYear)
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError) {
                    Either.Success(
                            mapResponseToUserPreviousYearsNightsDetailSummaryModel(data.value.response)
                    )
                } else {
                    Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    /**
     * Method to map the response to `UserPreviousYearsNightsDetailSummeryModel`
     * @param response
     * @return UserPreviousYearsNightsDetailSummeryModel
     */
    private fun mapResponseToUserPreviousYearsNightsDetailSummaryModel(
            response: AndroidYearlyQuery.Data?
    ): UserPreviousYearsNightsDetailSummaryModel {
        val rewardsSummary = response?.customer?.loyaltyInformation?.rewardsSummary
        val yearly = rewardsSummary?.yearly?.getOrNull(0)
        return UserPreviousYearsNightsDetailSummaryModel(
                year = yearly?.year.getOrDefault(0),
                nonStayNights = yearly?.nonStayNights.getOrDefault(0),
                paidNights = yearly?.paidNights.getOrDefault(0),
                redemptionNights = yearly?.redemptionNights.getOrDefault(0),
                stayNights = yearly?.stayNights.getOrDefault(0),
                totalNights = yearly?.totalNights.getOrDefault(0),
                totalRevenue = yearly?.totalRevenue.getOrDefault(0),
                promotional = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Promotion"
                )?.subtotal.getOrDefault(0),
                creditCardRewards = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Visa"
                )?.subtotal.getOrDefault(0),
                rewardsEvents = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Rwd Event"
                )?.subtotal.getOrDefault(0),
                promotionalDescription = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Promotion"
                )?.description.getOrDefault(),
                creditCardRewardsDescription = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Visa"
                )?.description.getOrDefault(),
                rewardsEventsDescription = nonStayNightDetails(
                        rewardSummaryYearly = yearly,
                        key = "Rwd Event"
                )?.description.getOrDefault()
        )
    }

    /**
     * Non stay night details
     * @param rewardSummaryYearly
     * @param key
     * @return nonStayNightDetails
     */
    private fun nonStayNightDetails(
            rewardSummaryYearly: AndroidYearlyQuery.Yearly?,
            key: String
    ): AndroidYearlyQuery.NonStayNightsDetail? =
            rewardSummaryYearly?.nonStayNightsDetails?.filter { key.equals(it?.code, true) }
                    ?.getOrNull(0)
}
