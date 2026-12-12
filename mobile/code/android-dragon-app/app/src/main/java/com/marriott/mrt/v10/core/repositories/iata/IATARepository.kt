package com.marriott.mrt.v10.core.repositories.iata

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.iata.IATADao
import com.marriott.mrt.v10.core.persistence.models.iata.IATAModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors for IATA number data.
 */
@Singleton
class IATARepository @Inject constructor(
        private val authManager: AuthManager,
        private val iataDao: IATADao
) {

    /**
     * Returns a flow of the valid IATA number associated to the user's account, if available.
     * Deletes any expired IATAs and if a free IATA is available, updates it to be associated
     * to the signed in user's account.
     */
    suspend fun iataFlow(): Flow<String?> = authManager.customerIdFlow.flatMapLatest { customerId ->
        iataDao.iataFlow(customerId).flatMapLatest { list ->
            // only allow non-expired IATA numbers
            val validIatasList = list.filter { it.expiryDate > System.currentTimeMillis() }

            // delete expired entries if there are any expired IATAs
            if (validIatasList.size < list.size) {
                iataDao.deleteExpiredEntries(customerId)
            }

            val userIata = validIatasList.firstOrNull { it.customerId == customerId }
            val freeIata = validIatasList.firstOrNull { it.customerId == "" }

            val iataNumber = userIata?.iataNumber ?: run {
                // associate free IATAs to the signed in user's account
                if (freeIata != null && customerId.isNotEmpty()) {
                    val updatedIata = freeIata.copy(customerId = customerId)
                    populateDefaultModelData(updatedIata)
                    iataDao.update(updatedIata)
                }
                freeIata?.iataNumber
            }

            flow { emit(iataNumber) }
        }
    }

    /**
     * Stores the [iataNumber] with association to the user's customer ID and a one week validity.
     * Deletes any existing IATAs, as we always prioritize using the newest IATA number.
     */
    suspend fun storeIataNumber(iataNumber: String) {
        // If user already has an IATA # for their customer ID (or free IATA), delete it.
        val existingIatas = iataDao.iataFlow(authManager.customerIdOrEmpty).first()
        existingIatas.forEach { iataDao.delete(it) }

        // store the new IATA # with expiry date 1 week from now
        val oneWeekInMillis = System.currentTimeMillis() + (1000 * 60 * 60 * 24 * 7)
        val model = IATAModel(iataNumber, authManager.customerIdOrEmpty, oneWeekInMillis)
        populateDefaultModelData(model)
        iataDao.insert(model)
    }
}
