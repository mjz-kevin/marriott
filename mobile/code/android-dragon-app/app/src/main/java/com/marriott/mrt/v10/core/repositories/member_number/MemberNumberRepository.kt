package com.marriott.mrt.v10.core.repositories.member_number

import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that used for network call for look up member number
 */
@Singleton
class MemberNumberRepository @Inject constructor(private val memberNumberBuilder: GQLMemberNumberBuilder) {

    suspend fun performLookUpMemberNumber(
            rewardOrEmail: String,
            firstName: String,
            lastName: String,
            country: String
    ) =
            memberNumberBuilder.build(rewardOrEmail, firstName, lastName, country).mapToLoadingState()
}
