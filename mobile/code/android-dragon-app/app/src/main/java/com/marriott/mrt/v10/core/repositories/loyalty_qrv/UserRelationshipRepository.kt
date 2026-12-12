package com.marriott.mrt.v10.core.repositories.loyalty_qrv

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.user.UserRelationshipDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationshipInformationModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

private val expirePolicy = cachePolicyNoCache
private val refreshPolicy = cachePolicyNoCache

fun <T : BaseModel> MRTModelState<T>.observeUserRelationships(): Flow<LoadingState<T>> = observe(
    hasExpired = expirePolicy,
    shouldRefresh = refreshPolicy
)

@Singleton
class UserRelationshipRepository @Inject constructor(
    private val userRelationshipBuilder: UserRelationshipBuilder,
    private val userRelationshipDao: UserRelationshipDao,
    private val mrtModelStateManager: MRTModelStateManager,
    private val authManager: AuthManager
) {

    /**
     * Get the user relationship model for a specific user
     *
     * @return LoadingState<UserRelationshipInformationModel>
     */
    fun getUserRelationships(
        isCorporateEnabled: Boolean
    ): MRTCustomerModelState<UserRelationshipInformationModel> =
        mrtModelStateManager.mrtCustomerModelState(
            model = userRelationshipDao::userRelationshipInformationFlow,
            modelBuilder = { _, customerId ->
                userRelationshipBuilder.buildUserRelationshipInformation(
                    customerId = customerId,
                    isCorporateEnabled = isCorporateEnabled
                )
            },
            persist = userRelationshipDao::insert,
            cacheKey = "UserRelationshipModel ${authManager.customerIdOrEmpty}"
        )

    suspend fun signOut() {
        userRelationshipDao.clearAll()
    }
}
