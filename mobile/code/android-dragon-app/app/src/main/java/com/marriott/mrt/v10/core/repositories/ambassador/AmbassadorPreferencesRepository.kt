package com.marriott.mrt.v10.core.repositories.ambassador

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorConciergeAgentDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorExperienceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoLookupDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorPersonalInfoPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorServiceLookupsDao
import com.marriott.mrt.v10.core.persistence.daos.ambassador.AmbassadorUserSelectedExperienceDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.core.repositories.updateRemote
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for data very closely related to a ambassador preferences and their status.
 *
 * All data fetching and modification related to a ambassador preferences should go
 * through this repository.
 */

/**
 * Generic Policies for AmbassadorPreferencesRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyOneWeek

/**
 * Observer for fetching AmbassadorServicePreferences
 */
fun <T : BaseModel> MRTModelState<T>.observedAmbassadorService(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        refreshPolicy,
)

/**
 * This observer should used when we need to fetch the experienceLookup and userSelected-events
 */
fun <T : List<U>, U : BaseModel> MRTModelState<T>.observeExperience(expectedSize: Int? = null): Flow<LoadingState<T>> {
    return observeList(
            expirePolicy,
            refreshPolicy,
            expectedSize
    )
}

@Singleton
class AmbassadorPreferencesRepository @Inject constructor(
        private val ambassadorServiceDao: AmbassadorServiceDao,
        private val ambassadorServiceLookUpsDao: AmbassadorServiceLookupsDao,
        private val ambassadorPreferenceBuilder: AmbassadorPreferenceBuilder,
        private val personalInfoPreferencesDao: AmbassadorPersonalInfoPreferencesDao,
        private val agentDao: AmbassadorConciergeAgentDao,
        private val personalInfoLookupDao: AmbassadorPersonalInfoLookupDao,
        private val ambassadorExperienceLookUpDao: AmbassadorExperienceDao,
        private val ambassadorExperienceDao: AmbassadorUserSelectedExperienceDao,
        private val gqlUpdateAmbassadorPersonalInfoBuilder: GQLUpdateAmbassadorPersonalInfoBuilder,
        private val authManager: AuthManager,
        private val mrtModelStateManager: MRTModelStateManager
) {

    /**
     * This will fetch the ambassador services preferences from given Class name [AmbassadorServiceModel].
     * Makes a network call to fetches the data in case of no cache/expired for a given Class name [AmbassadorServiceModel].
     *
     * @return [AmbassadorServiceModel]
     */
    val ambassadorServicesPreferences: MRTCustomerModelState<AmbassadorServiceModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = ambassadorServiceDao::ambassadorServiceFlow,
                modelBuilder = ambassadorPreferenceBuilder::buildAmbassadorServicePreferences,
                persist = ambassadorServiceDao::insert,
                cacheKey = "AmbassadorServiceModel"
        )
    }

    /**
     * This will fetch the ambassador services lookUps from given Class name [AmbassadorServiceLookUpsModel].
     * Makes a network call to fetches the data in case of no cache/expired for a given Class name [AmbassadorServiceLookUpsModel].
     *
     * @return [AmbassadorServiceLookUpsModel]
     */
    val ambassadorServiceLookUps by lazy {
        mrtModelStateManager.mrtModelState(
                model = {
                    ambassadorServiceLookUpsDao.getAmbassadorServiceLookupsFlow(label = "AmbassadorServiceLookUp")
                },
                modelBuilder = {
                    ambassadorPreferenceBuilder.buildAmbassadorServiceLookUps()
                },
                persist = { ambassadorServiceLookUpsDao.insert(it) },
                cacheKey = "AmbassadorServiceLookUpsModel"
        )
    }

    /**
     * function to fetch the events list for experience from given class name [AmbassadorExperienceModel].
     * @return [AmbassadorExperienceModel]
     */
    val getExperiencesLookUp by lazy {
        mrtModelStateManager.mrtModelStateList(
                sort = { it },
                model = {
                    ambassadorExperienceLookUpDao.getAmbassadorExperienceFlow()
                },
                modelBuilder = {
                    ambassadorPreferenceBuilder.getAmbassadorExperience()
                },
                persist = {
                    ambassadorExperienceLookUpDao.insert(it)
                },
                cacheKey = "AmbassadorExperiencesLookUpModel"
        )
    }

    /**
     * function to fetch the selected events of the user from given class name [AmbassadorUserSelectedExperience].
     * @return [AmbassadorUserSelectedExperience]
     */
    val getUserSelectedExperiences by lazy {
        mrtModelStateManager.mrtCustomerModelStateList(
                sort = { it },
                model = {
                    ambassadorExperienceDao.getAmbassadorExperienceFlow()
                },
                modelBuilder = { _, customerID ->
                    ambassadorPreferenceBuilder.getAmbassadorUserSelectedExperience(customerID)
                },
                persist = {
                    ambassadorExperienceDao.insert(it)
                },
                cacheKey = "AmbassadorExperienceModel"
        )
    }

    val personalInfoPreference: MRTCustomerModelState<AmbassadorPersonalInfoModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = personalInfoPreferencesDao::ambassadorPersonalInfoPreferencesFlow,
                modelBuilder = ambassadorPreferenceBuilder::getPersonalInfoPreferences,
                persist = personalInfoPreferencesDao::insert,
                cacheKey = "AmbassadorPersonalInfoModel"
        )
    }

    fun getAgentInfo(): MRTCustomerModelState<AmbassadorConciergeAgentModel> =
            mrtModelStateManager.mrtCustomerModelState(
                    model = agentDao::ambassadorConciergeAgentModelFlow,
                    modelBuilder = ambassadorPreferenceBuilder::getAgentInformation,
                    persist = agentDao::insert,
                    cacheKey = "AmbassadorConciergeAgentModel ${authManager.customerIdOrEmpty}"
            )

    val personalInfoLookups by lazy {
        mrtModelStateManager.mrtModelState(
                model = {
                    personalInfoLookupDao.getAmbassadorPersonalInfoLookupsFlow(label = "AmbassadorPersonalInfoLookUp")
                },
                modelBuilder = { existingLookupModel ->
                    ambassadorPreferenceBuilder.getPersonalInfoLookUps(existingLookupModel)
                },
                persist = { personalInfoLookupDao.insert(it) },
                cacheKey = "AmbassadorPersonalInfoLookUpsModel"
        )
    }

    fun updateAmbassadorServicePreferences(preferences: AmbassadorServiceModel) = updateRemote(
            updateRemote = {
                ambassadorPreferenceBuilder.saveAmbassadorServicePreferences(preferences).mapSuccess {}
            },
            updateLocal = {
                ambassadorServiceDao.insert(preferences)
                Either.Success(it).mapSuccess {}
            }
    )

    fun updateAmbassadorExperiencePreferences(list: List<AmbassadorUserSelectedExperience>) = updateRemote(
            updateRemote = {
                ambassadorPreferenceBuilder.saveAmbassadorExperiencePreferences(
                        customerId = authManager.customerIdOrEmpty,
                        list = list
                )
            },
            updateLocal = {
                ambassadorExperienceDao.insert(list)
                Either.Success(it)
            }
    )

    /**
     * Function to submit Ambassador Personal info request.
     * @param personalInfoModel Ambassador personal info model data
     */
    fun updateAmbassadorPersonalInfoRequest(
            personalInfoModel: AmbassadorPersonalInfoModel
    ) = updateRemote(
            updateRemote = {
                gqlUpdateAmbassadorPersonalInfoBuilder.submitAmbassadorPersonalInfoRequest(
                        customerChildrenInfo = personalInfoModel.children.orEmpty(),
                        customerId = authManager.customerIdOrEmpty,
                        customerIndustrialOccupation = personalInfoModel.industryOccupation,
                        partnerName = personalInfoModel.partner.orEmpty(),
                        customerPetsInfo = personalInfoModel.pets.orEmpty(),
                        preferredName = personalInfoModel.preferredName.orEmpty()
                ).mapSuccess {}
            },
            updateLocal = {
                personalInfoPreferencesDao.insert(
                        AmbassadorPersonalInfoModel(
                                customerId = authManager.customerIdOrEmpty,
                                preferredName = personalInfoModel.preferredName,
                                partner = personalInfoModel.partner,
                                industryOccupation = personalInfoModel.industryOccupation,
                                pets = personalInfoModel.pets,
                                children = personalInfoModel.children
                        ).addDefaultModelData()
                ).run {
                    Either.Success(it).mapSuccess {}
                }
            }
    )

    /**
     * Clear all the cache data during SingOut
     */
    suspend fun signOut() {
        ambassadorServiceDao.clearAll()
        ambassadorServiceLookUpsDao.clearAll()
        ambassadorExperienceLookUpDao.clearAll()
        ambassadorExperienceDao.clearAll()
        agentDao.clearAll()
        personalInfoPreferencesDao.clearAll()
        personalInfoLookupDao.clearAll()
    }
}
