package com.marriott.mrt.v10.core.repositories.loyalty_qrv

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserCorporateRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserRelationshipFields
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.ifNullOrEmpty
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.user.HOTEL_OWNER_CODES
import com.marriott.mrt.v10.core.persistence.models.user.QualifiedRateDetail
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_ACTIVE
import com.marriott.mrt.v10.core.persistence.models.user.RESIDENCE_STATUS_PENDING
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationshipInformationModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRelationshipBuilder @Inject constructor(
    private val service: UserGQLService
) {

    companion object {
        const val CORPORATE_PARTNER_CODE = "corporatePartner"
    }

    /**
     * Grab raw data from the service and convert to domain level data model
     *
     * @param customerId user's CID
     * @param isCorporateEnabled ff check to see if we should make call to gql for corporate object
     * @return Either UserRelationshipInformationModel or ApiError IF there's and api error OR success but null data
     */
    suspend fun buildUserRelationshipInformation(
        customerId: String,
        isCorporateEnabled: Boolean
    ): Either<UserRelationshipInformationModel, ApiError> = withContext(Dispatchers.IO) {
        var corporateData: AndroidUserCorporateRelationshipInformationQuery.Data? = null
        when (val userData = service.getUserRelationshipInformation(customerId)) {
            is Either.Success -> {
                if (isCorporateEnabled) {
                    service.getUserCorporateRelationshipInformation(customerId).mapSuccess {
                        corporateData = it.response
                    }
                }
                val corporateRelationshipFields =
                    corporateData?.customer?.qualifiedRateValidation?.onQualifiedRateValidation?.corporate?.onQrvCorporateParticipant?.corporatePartner?.onQrvCorporatePartner
                val isCorporatePartner: Boolean = corporateRelationshipFields?.companyName != null
                val corporateRateName =
                    if (corporateRelationshipFields?.emailDomainValidated == true) {
                        corporateRelationshipFields.companyName
                    } else {
                        null
                    }
                val qualifiedRateValidation =
                    userData.value.response?.customer?.qualifiedRateValidation
                        ?.onQualifiedRateValidation?.explore

                val userRelationshipFields =
                    userData.value.response?.customer?.partnerRelationshipConnection?.userRelationshipFields

                if (qualifiedRateValidation?.participant?.onResponseError != null || qualifiedRateValidation?.friendOrFamily?.onResponseError != null) {
                    Either.Failure(
                        ApiError(
                            message = qualifiedRateValidation.participant?.onResponseError?.code.ifNullOrEmpty {
                                qualifiedRateValidation.friendOrFamily?.onResponseError?.code.orEmpty()
                            }
                        )
                    )
                } else {
                    Either.Success(
                        toUserRelationshipInformationModel(
                            customerId = customerId,
                            exploreParticipantDiscountGroup = qualifiedRateValidation?.participant
                                ?.onQrvExploreParticipant?.exploreDiscountGroup,
                            exploreFriendOrFamilyDiscountGroup = qualifiedRateValidation?.friendOrFamily
                                ?.onQrvExploreFriendOrFamily?.exploreDiscountGroup,
                            corporateRateName = corporateRateName,
                            isCorporatePartner = isCorporatePartner,
                            userRelationshipFields = userRelationshipFields,
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(userData.reason.toApiError())
            }
        }

    }

    /**
     * Converts the network layer class into domain level model
     *
     * @param exploreParticipantDiscountGroup the groupCode for a user
     * @param userRelationshipFields holds information for club member, user franchise and user resident associations
     * @param corporateRateName Rate name for a corporate user
     * @param isCorporatePartner boolean to check if we should add group code to the list
     *
     * @return UserRelationshipInformationModel for the user
     */
    private fun toUserRelationshipInformationModel(
        customerId: String,
        exploreParticipantDiscountGroup: AndroidUserRelationshipInformationQuery.ExploreDiscountGroup1?,
        exploreFriendOrFamilyDiscountGroup: AndroidUserRelationshipInformationQuery.ExploreDiscountGroup?,
        corporateRateName: String?,
        isCorporatePartner: Boolean,
        userRelationshipFields: UserRelationshipFields?,
    ): UserRelationshipInformationModel {
        val canAddFriendsAndFamily = exploreParticipantDiscountGroup?.canAddFriendsAndFamily.getOrDefault()
        val userResidenceStatus =
            userRelationshipFields?.residence?.userResidentAssociations?.status?.rawValue
        val userResidentCode =
            if (userResidenceStatus == RESIDENCE_STATUS_ACTIVE || userResidenceStatus == RESIDENCE_STATUS_PENDING) {
                userRelationshipFields.residence?.userResidentAssociations?.relationshipType?.rawValue
            } else {
                null
            }

        return UserRelationshipInformationModel(
            customerId = customerId.getOrDefault(),
            groupCodes = listOfNotNull(
                exploreParticipantDiscountGroup?.groupCode?.code?.ifEmpty { null },
                userRelationshipFields?.associations?.clubMemberAssociations?.ritzCarltonClubMember?.associationCode,
                if (HOTEL_OWNER_CODES.contains(exploreParticipantDiscountGroup?.groupCode?.code)) {
                    null
                } else {
                    userRelationshipFields?.associations?.userFranchiseAssociations?.franchiseOwner?.associationCode
                },
                userResidentCode,
                if (isCorporatePartner) CORPORATE_PARTNER_CODE else null
            ),
            groupDescription = exploreParticipantDiscountGroup?.groupCode?.description.getOrDefault(),
            rates = getEligibleRates(
                participantRates = exploreParticipantDiscountGroup?.eligibleRateCodes,
                friendOrFamilyRates = exploreFriendOrFamilyDiscountGroup?.eligibleRateCodes,
                corporateRateName = corporateRateName,
                canAddFriendsAndFamily = canAddFriendsAndFamily
            ).toList(),
            canAddFriendsAndFamily = canAddFriendsAndFamily
        )
    }

    /**
     * Maps network model data to our domain model. This value will take a description and map the correct config model key
     *
     * @param participantRates List of eligible rate codes from gql participant object
     * @param friendOrFamilyRates List of eligible rate codes from gql friends and family object
     * @param corporateRateName The name of the corporate partner rate for the user
     * @param canAddFriendsAndFamily Boolean for if user should be expose manage rate cta for rates
     *
     * @return a list of [QualifiedRateDetail] objects
     */
    private fun getEligibleRates(
        participantRates: List<AndroidUserRelationshipInformationQuery.EligibleRateCode1>?,
        friendOrFamilyRates: List<AndroidUserRelationshipInformationQuery.EligibleRateCode>?,
        corporateRateName: String?,
        canAddFriendsAndFamily: Boolean
    ): List<QualifiedRateDetail> {
        val participantDescriptions = participantRates?.mapNotNull {
            it.description?.let { description ->
                QualifiedRateDetail(
                    description = description,
                    manageRateUrlConfigKey = if (canAddFriendsAndFamily) {
                        ConfigModelKeys.KEY_QRV_PORTAL_PARTICIPANT_URL
                    } else {
                        null
                    }
                )
            }
        }.orEmpty()

        val friendOrFamilyDescriptions = friendOrFamilyRates?.mapNotNull {
            it.description?.let { description ->
                QualifiedRateDetail(
                    description = description,
                    manageRateUrlConfigKey = null
                )
            }
        }.orEmpty()

        return buildList {
            addAll(participantDescriptions)
            addAll(friendOrFamilyDescriptions)
            corporateRateName?.let {
                add(
                    QualifiedRateDetail(
                        description = it,
                        manageRateUrlConfigKey = ConfigModelKeys.KEY_QRV_PORTAL_CORPORATE_URL
                    )
                )
            }
        }.distinctBy { it.description }
    }
}
