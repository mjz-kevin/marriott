package com.marriott.mrt.v10.core.repositories.filter

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.filter.FilterDao
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors and modifiers for filters used in Booking flow.
 */
@Singleton
class FilterRepository @Inject constructor(
    private val filterDao: FilterDao,
    private val authManager: AuthManager
) {
    companion object {
        private val TAG by lazy { FilterRepository::class.simpleName }
    }

    /**
     * Restores state of user's filter preferences if any were saved, otherwise creates a default filters object.
     *
     * As of ticket CNAPP-5133, we won't save user's filter to DB, this change will ignore user's saved filter in DB.
     */
    fun getUserFiltersFlow(): Flow<UserFiltersModel> = flowOf(
        UserFiltersModel(
            customerId = authManager.customerId ?: UserFiltersModel.DEFAULT_CUSTOMER_ID_FOR_BOOKING
        )
    )

    suspend fun updateSavedFilters(model: UserFiltersModel) {
        filterDao.deleteFiltersByCustomerId(authManager.customerIdOrEmpty)
        populateDefaultModelData(model)
        filterDao.insert(model)
    }

    suspend fun clearFilters() = withContext(Dispatchers.IO) {
        filterDao.deleteFiltersByCustomerId(authManager.customerIdOrEmpty)
    }
}
