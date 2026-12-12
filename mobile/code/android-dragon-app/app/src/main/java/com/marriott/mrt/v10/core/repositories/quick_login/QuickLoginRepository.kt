package com.marriott.mrt.v10.core.repositories.quick_login

import com.marriott.mrt.v10.core.persistence.daos.quick_login.QuickLoginDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.quick_login.QuickLoginCredentialModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuickLoginRepository @Inject constructor(
        private val dao: QuickLoginDao
) {
    fun getQuickLoginCredentials(): Flow<List<QuickLoginCredentialModel>> {
        return dao.quickLoginCredentials()
    }

    // Clear all
    suspend fun clearQuickLoginCredentials() {
        dao.deleteAllQuickLoginCredentials()
    }

    // Clear current credentials and import list. Going to be used for json import
    suspend fun importQuickLoginCredentials(quickLoginItems: List<QuickLoginCredentialModel>) {
        clearQuickLoginCredentials()
        addQuickLoginCredential(quickLoginItems)
    }

    // Add single element
    suspend fun addQuickLoginCredential(quickLoginCredential: QuickLoginCredentialModel) {
        dao.insert(quickLoginCredential.addDefaultModelData())
    }

    // Add add list of elements
    private suspend fun addQuickLoginCredential(quickLoginCredential: List<QuickLoginCredentialModel>) {
        quickLoginCredential.forEach {
            dao.insert(it.addDefaultModelData())
        }
    }

}
