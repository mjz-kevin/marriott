package com.marriott.mrt.v10.core.repositories.user

import android.content.SharedPreferences
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRewardsInformationQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.persistence.SharedPreferencesConstants
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.RewardsNumberPrefs.Keys.REWARDS_NUMBER
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.user.AvailableOrExpired
import com.marriott.mrt.v10.core.persistence.models.user.Details
import com.marriott.mrt.v10.core.persistence.models.user.EliteTenure
import com.marriott.mrt.v10.core.persistence.models.user.FreeNightsCertificates
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.TenureDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toGenericError
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder calls the fetches the user's reward information from backend
 * via UPL (GraphQL) layer
 */
class GQLUserRewardsBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
        @param:Named(SharedPreferencesConstants.RewardsNumberPrefs.NAME) private val mRewardSharedPrefs:
        SharedPreferences,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver
) {
    suspend fun build(
            existingModel: UserRewardsModel?,
            customerId: String
    ): Either<UserRewardsModel, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            when (val data = userGQLService.fetchUserRewardsInfo(customerId)) {
                is Either.Success -> {
                    if (data.value.response?.loyaltyInformation?.rewards != null) {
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

                is Either.Failure -> {
                    Either.Failure(data.reason.toGenericError(contentResolver))
                }
            }
        }

    }

    /**
     * Method to map the
     */
    private fun mapToModel(
            customerId: String,
            response: AndroidUserRewardsInformationQuery.Data?,
            existingModel: UserRewardsModel?
    ): UserRewardsModel {
        val loyaltyInformation = response?.loyaltyInformation
        val rewards = loyaltyInformation?.rewards
        val rewardSummaryYearSummary =
                loyaltyInformation?.rewardsSummary?.yearly?.getOrNull(0)
        val suiteNightAwards = loyaltyInformation?.suiteNightAwards
        val certificates = loyaltyInformation?.certificates
        val partner = loyaltyInformation?.rewards?.partners?.firstOrNull()

        //Remember username for sign in again
        mRewardSharedPrefs.edit().putString(
                REWARDS_NUMBER,
                rewards?.number.getOrDefault(existingModel?.rewardsNumber)
        ).apply()

        return UserRewardsModel(
                altCustomerId = customerId,
                currentLevelCode = rewards?.level?.code.getOrDefault(
                        existingModel?.currentLevelCode
                ),
                currentLevelDescription = rewards?.level?.description.getOrDefault(
                        existingModel?.currentLevelDescription
                ),
                eliteLifetimeCode = rewards?.eliteLifetimeLevel?.code.getOrDefault(
                        existingModel?.eliteLifetimeCode
                ),
                eliteLifeTimeLevel = rewards?.eliteLifetimeLevel?.description.getOrDefault(
                        existingModel?.eliteLifeTimeLevel
                ),
                eliteLifeTimeLevelDescription = rewards?.eliteLifetimeLevel?.description.getOrDefault(
                        existingModel?.eliteLifeTimeLevelDescription
                ),
                nextLevelCode = rewards?.nextLevel?.code.getOrDefault(
                        existingModel?.nextLevelCode
                ),
                nextLifeTimeLevel = rewards?.eliteLifetimeNights.getOrDefault(
                        existingModel?.nextLifeTimeLevel
                ),
                nextLevelDescription = rewards?.nextLevel?.description.getOrDefault(
                        existingModel?.nextLevelDescription
                ),
                //Silver, Gold, Platinum
                nextLevelTypeDescription = rewards?.nextLevelType?.description.getOrDefault(
                        existingModel?.nextLevelTypeDescription
                ),
                totalRevenue = rewards?.totalRevenue.getOrDefault(
                        existingModel?.totalRevenue
                ),
                eliteNightsToRenewCurrent = rewards?.eliteNightsToRenewCurrent.getOrDefault(
                        existingModel?.eliteNightsToRenewCurrent
                ),
                currentLevelType = rewards?.levelType?.code.getOrDefault(
                        existingModel?.currentLevelType
                ),
                enrollmentDate = rewards?.enrollmentDate as String?,
                nextLevelTypeCode = rewards?.nextLevelType?.code.getOrDefault(existingModel?.nextLevelTypeCode),
                currentLevelTypeDescription = rewards?.levelType?.description.getOrDefault(
                        existingModel?.currentLevelTypeDescription
                ),
                eliteNightsToAchieveNext = rewards?.eliteNightsToAchieveNext.getOrDefault(
                        existingModel?.eliteNightsToAchieveNext
                ),
                rewardsSummaryYear = rewardSummaryYearSummary?.year.getOrDefault(existingModel?.rewardsSummaryYear),
                totalNightsThisYear = rewardSummaryYearSummary?.totalNights.getOrDefault(
                        existingModel?.totalNightsThisYear
                ),
                stayNightsThisYear = rewardSummaryYearSummary?.stayNights.getOrDefault(
                        existingModel?.stayNightsThisYear
                ),
                paidNightsThisYear = rewardSummaryYearSummary?.paidNights.getOrDefault(
                        existingModel?.paidNightsThisYear
                ),
                redemptionNightsThisYear = rewardSummaryYearSummary?.redemptionNights.getOrDefault(
                        existingModel?.redemptionNightsThisYear
                ),
                totalNonStayNights = rewardSummaryYearSummary?.nonStayNights.getOrDefault(
                        existingModel?.totalNonStayNights
                ),
                promotional = nonStayNightDetails(rewardSummaryYearSummary, "Promotion").getOrDefault(
                        existingModel?.promotional
                ),
                creditCardRewards = nonStayNightDetails(rewardSummaryYearSummary, "Visa").getOrDefault(
                        existingModel?.creditCardRewards
                ),
                rewardsEvents = nonStayNightDetails(rewardSummaryYearSummary, "Rwd Event").getOrDefault(
                        existingModel?.rewardsEvents
                ),
                nightsRequired = 0, //TODO: Missing in GQL  //lookupsResponse.rewardsCurrencyTypes?.data?.first()?.nightsRequired ?: existingModel?.nightsRequired ?: 0,
                preferredEarnCurrencyCode = loyaltyInformation?.rewards?.currency?.code.getOrDefault(
                        existingModel?.preferredEarnCurrencyCode
                ),
                preferredEarnCurrencyDescription = loyaltyInformation?.rewards?.currency?.description.getOrDefault(
                        existingModel?.preferredEarnCurrencyDescription
                ),
                programCode = rewards?.programs?.getOrNull(0)?.code.getOrDefault(
                        existingModel?.programCode
                ),
                isActive = true,
                availablePoints = rewards?.currentPointBalance.getOrDefault(existingModel?.availablePoints),
                totalSNAPoints = suiteNightAwards?.total.getOrDefault(existingModel?.totalSNAPoints),
                totalFNCPoints = certificates?.total.getOrDefault(existingModel?.totalFNCPoints),
                totalLifeTimeNights = rewards?.eliteLifetimeNights?.getOrDefault(existingModel?.totalLifeTimeNights),
                rewardsNumber = rewards?.number.getOrDefault(existingModel?.rewardsNumber),
                nightsForNextLevel = rewards?.eliteNightsToAchieveNext.getOrDefault(existingModel?.nightsForNextLevel),
                eliteTenure = eliteTenure(rewards) ?: existingModel?.eliteTenure,
                availableSNA = availableSNA(suiteNightAwards),
                expiredSNA = expiredSNA(suiteNightAwards),
                expiredDate = rewards?.datePointsExpire?.toString(),
                lastQualifyingActivityDate = rewards?.lastQualifyingActivityDate?.toString()
                        .getOrDefault(existingModel?.lastQualifyingActivityDate),
                certificates = freeNightCertificates(certificates),
                partner = getPartner(partner),
                vistanaPointsExpired = rewards?.vistanaPointsExpired,
                achieveLevelReasonCode = rewards?.achieveLevelReasonCode.getOrDefault()
        )
    }

    private fun eliteTenure(
            rewards: AndroidUserRewardsInformationQuery.Rewards?,
    ) = rewards?.eliteTenure?.let {
        EliteTenure(
                tenureDetailsList = it.details?.map { detail ->
                    detail?.let { tenureObj ->
                        TenureDetails(
                                years = tenureObj.years.getOrDefault(0),
                                code = tenureObj.code.getOrDefault(""),
                                description = tenureObj.description.getOrDefault("")
                        )
                    }
                }
        )
    }

    private fun nonStayNightDetails(
            rewardSummaryYearSummary: AndroidUserRewardsInformationQuery.Yearly?,
            key: String
    ): Int? =
            rewardSummaryYearSummary?.nonStayNightsDetails?.filter { key.equals(it?.code, true) }
                    ?.getOrNull(0)?.subtotal

    private fun availableSNA(
            suiteNightAwards: AndroidUserRewardsInformationQuery.SuiteNightAwards?
    ) = suiteNightAwards?.available.let { available ->
        val details = available?.details?.mapNotNull {
            Details(
                count = it?.count,
                issueDate = it?.issueDate as String?,
                expirationDate = it?.expirationDate as String?,
            )
        }.orEmpty()
        val activeDetails = filterActiveSNADetails(details)
        AvailableOrExpired(
            count = activeDetails.sumOf { it.count.getOrDefault() },
            details = activeDetails,
        )
    }

    private fun filterActiveSNADetails(details: List<Details>): List<Details> {
        val todayString = LocalDate.now().format(
            DateTimeFormatter.ofPattern(MRTDateResolverImpl.API_DATE_FORMAT),
        )
        return details.filter { detail ->
            val expirationDate = detail.expirationDate ?: return@filter false
            runCatching {
                DateUtils.isEqualOrAfterDate(
                    startDate = expirationDate,
                    endDate = todayString,
                    pattern = MRTDateResolverImpl.API_DATE_FORMAT,
                )
            }.getOrDefault(false)
        }
    }

    private fun expiredSNA(
            suiteNightAwards: AndroidUserRewardsInformationQuery.SuiteNightAwards?
    ) = suiteNightAwards?.expired.let { expired ->
        AvailableOrExpired(
                expired?.count,
                details = expired?.details?.mapNotNull { it ->
                    Details(it?.count, it?.issueDate as String?, it?.expirationDate as String?)
                }
        )
    }

    private fun freeNightCertificates(
            freeNightsCertificates: AndroidUserRewardsInformationQuery.Certificates?
    ) = freeNightsCertificates?.edges.let { certificates ->
        FreeNightsCertificates(
                details = certificates?.let { list ->
                    list.mapNotNull { edge ->
                        edge?.let {
                            FreeNightAwardModel(
                                    matchType = null, // no match types on user rewards query
                                    certificateKey = it.node?.certificateKey?.toIntOrNull().getOrDefault(),
                                    certificateNumber = it.node?.certificateNumber?.toIntOrNull().getOrDefault(),
                                    benefitKey = it.node?.benefitKey?.toIntOrNull().getOrDefault(),
                                    _issueDate = dateResolver.genericDateParse(it.node?.issueDate?.toString().orEmpty())?.time
                                            ?: Date().time,
                                    _expirationDate = dateResolver.genericDateParse(it.node?.expirationDate?.toString().orEmpty())?.time
                                            ?: Date().time,
                                    isCancellable = it.node?.isCancellable.getOrFalse(),
                                    awardTypeCode = it.node?.awardType?.code.orEmpty(),
                                    awardTypeDescription = it.node?.awardType?.description.orEmpty(),
                                    typeCode = it.node?.types?.firstOrNull()?.code?.orNull(),
                                    typeDescription = it.node?.types?.firstOrNull()?.description?.orNull(),
                                    points = it.node?.points.getOrDefault(),
                                    numberOfNights = it.node?.numberOfNights.getOrDefault()
                            )
                        }
                    }
                }.orEmpty()
        )
    }

    private fun getPartner(
            partner: AndroidUserRewardsInformationQuery.Partner?
    ) = Partner(partner?.account, partner?.code, partner?.preferred)

}
