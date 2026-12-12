package com.marriott.mrt.v10.core.repositories.program_partner

import android.net.Uri
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionDao
import com.marriott.mrt.v10.core.persistence.daos.hvmb.PartnerSessionRedirectDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val expirePolicy = cachePolicyNoCache
private val refreshPolicy = cachePolicyNoCache

fun <T : BaseModel> MRTModelState<T>.observeResponse(): Flow<LoadingState<T>> = observe(
    expirePolicy,
    refreshPolicy,
)

@Singleton
class PartnerSessionRepository @Inject constructor(
    private val partnerSessionBuilder: PartnerSessionBuilder,
    private val partnerSessionDao: PartnerSessionDao,
    private val partnerSessionRedirectDao: PartnerSessionRedirectDao,
    private val mrtModelStateManager: MRTModelStateManager
) {

    /**
     * Method to get redirect URI.
     *
     * @param requestUri got from HVMB session api call.
     */
    suspend fun getRedirectUri(
        requestUri: String,
        destinationUrl: String? = null,
        seamlessAuthPartner: SeamlessAuthPartner
    ): MRTModelState<PartnerSessionRedirect> =
        mrtModelStateManager.mrtModelState(
            model = { partnerSessionRedirectDao.getPartnerRedirectUri() },
            modelBuilder = {
                partnerSessionBuilder.buildAuthenticateUserForPartner(
                   requestUri = requestUri,
                   destinationUrl = destinationUrl,
                   seamlessAuthPartner = seamlessAuthPartner
                )
            },
            persist = {
                partnerSessionRedirectDao.deleteAllPartnerRedirectUris()
                partnerSessionRedirectDao.insert(it)
            },
            cacheKey = "PartnerRedirectUri$requestUri"
        )

    // Method to get request URI
    suspend fun getPartnerSession(
        seamlessAuthPartner: SeamlessAuthPartner,
        destinationUrl: String
    ): MRTModelState<PartnerSession> =
        mrtModelStateManager.mrtModelState(
            model = { partnerSessionDao.getPartnerSession() },
            modelBuilder = {
                partnerSessionBuilder.buildPartnerSession(
                    seamlessAuthPartner,
                    Uri.encode(destinationUrl)
                )
            },
            persist = {
                partnerSessionDao.deleteAllPartnerSessions()
                partnerSessionDao.insert(it)
            },
            cacheKey = "PartnerSession" + (
                partnerSessionDao.getPartnerSession()
                    .first()?.requestUri ?: ""
                )
        )

    suspend fun signOut() {
        partnerSessionDao.deleteAllPartnerSessions()
        partnerSessionRedirectDao.deleteAllPartnerRedirectUris()
    }
}
