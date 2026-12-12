package com.marriott.mrt.v10.features.web

import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import javax.inject.Inject
import javax.inject.Singleton

data class PendingSeamlessAuth(
    val destinationUrl: String,
    val partner: SeamlessAuthPartner,
)

@Singleton
class PendingSeamlessAuthStore @Inject constructor() {

    @Volatile
    private var pending: PendingSeamlessAuth? = null

    fun set(destinationUrl: String, partner: SeamlessAuthPartner) {
        pending = PendingSeamlessAuth(
            destinationUrl = destinationUrl,
            partner = partner,
        )
    }

    fun consume(): PendingSeamlessAuth? {
        val current = pending
        pending = null
        return current
    }
}
