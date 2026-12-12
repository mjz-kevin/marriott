package com.marriott.mrt.v10.core.repositories.loyalty_compass

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.loyalty_compass.LoyaltyCompassDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoyaltyCompassRepository @Inject constructor(
        private val dao: LoyaltyCompassDao,
        private val builder: LoyaltyCompassBuilder,
        private val authManager: AuthManager
) {
    suspend fun populateLoyaltyCompassDatabase() = withContext(Dispatchers.IO) {
        dao.insert(
                builder.getLoyaltyCompassItems(authManager.customerIdOrEmpty).map {
                    it.addDefaultModelData()
                }
        )

    }

    fun getLoyaltyCompassItems(): List<LoyaltyCompassModel> =
            dao.getLoyaltyCompassItems(authManager.customerIdOrEmpty)
}
