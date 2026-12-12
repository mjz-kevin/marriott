package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.search.PickUpWhereYouLeftOffDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.persistence.models.search.toPUWYLOModel
import com.marriott.mrt.v10.core.util.DateUtils.getTodayCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides methods to retrieve and modify pick up where you left off records.
 *
 * Documentation on behaviors of PUWYLO can be found here:
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/395739889/PUWYLO+Technical+Summary
 */
@Singleton
class PickUpWhereYouLeftOffRepository @Inject constructor(
        private val authManager: AuthManager,
        private val pickUpWhereYouLeftOffDao: PickUpWhereYouLeftOffDao
) {
    private val currentDate = getTodayCalendar().timeInMillis

    /**
     * Observe the Pick Up Where You Left off model data.
     */
    suspend fun getPickUpWhereYouLeftOffFlow(): Flow<PickUpWhereYouLeftOffModel> =
            withContext(Dispatchers.IO) {
                authManager.customerIdFlow.flatMapLatest { customerId ->
                    pickUpWhereYouLeftOffDao.getPickUpWhereYouLeftOffItem(customerId, currentDate)
                }
            }

    /**
     * If there is a puwylo record, delete any models that are not valid
     */
    suspend fun deleteInvalidRecords(propertyCodes: List<String>) = withContext(Dispatchers.IO) {
        pickUpWhereYouLeftOffDao.deleteInvalidRecords(
                customerId = authManager.customerIdOrEmpty,
                propertyCodes = propertyCodes
        )
    }

    /**
     * Inserts the Pick Up Where You Left entry so a user can re-enter booking flow by retrieving the stored record.
     * If there is a previous Pick Up Where You Left Off entry, delete it.
     */
    suspend fun storePUWYLORecord(booking: BookingModel) = withContext(Dispatchers.IO) {
        //if a user has a previous puwylo record, we delete it as we only want one puwylo record at a time per puwylo documentation
        pickUpWhereYouLeftOffDao.deletePickUpWhereYouLeftOffRecord(authManager.customerIdOrEmpty)
        booking.toPUWYLOModel(currentDate, authManager.customerIdOrEmpty)?.addDefaultModelData()
                ?.apply {
                    pickUpWhereYouLeftOffDao.insert(this)
                }
    }

    /**
     * Delete the pick up where you left off record, used when a user completes any booking.
     */
    suspend fun deletePickUpWhereYouLeftOffRecord() = withContext(Dispatchers.IO) {
        pickUpWhereYouLeftOffDao.deletePickUpWhereYouLeftOffRecord(
                authManager.customerIdOrEmpty
        )
    }
}
