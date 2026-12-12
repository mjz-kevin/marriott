package com.marriott.mrt.v10.core.repositories.gpc_lookups

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.gpc_lookup.GPCLookupsDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.FoodAndBeverage
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.InterestAndHobbies
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.PreferenceGrid
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.PreferenceRadio
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.PreferenceRadioFolio
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * This observer should used when we need to fetch the information about only list of lookup
 */
fun <GPCLookupsModel : List<U>, U : BaseModel> MRTModelState<GPCLookupsModel>.observeGPCLookup(
        expectedSize: Int? = null
): Flow<LoadingState<GPCLookupsModel>> {
    return observeList(
            cachePolicyNoCache,
            cachePolicyNoCache,
            expectedSize
    )
}

/**
 * Repository that provides accessors for GPC Lookups
 */
class GPCLookupsRepository @Inject constructor(
        private val dao: GPCLookupsDao,
        private val builder: GPCLookupsBuilder,
        private val mrtModelStateManager: MRTModelStateManager
) {

    // List of lookups type for Interest & Hobbies
    private val interestAndHobbiesLookupsTypes = listOf(
            LookupType.SPA_OPTIONS,
            LookupType.SPA_OPTIONS_GPC8,
            LookupType.GOLF_INTEREST_OPTIONS,
            LookupType.GOLF_INTEREST_OPTIONS_GPC8,
            LookupType.ACTIVITY_OPTIONS,
            LookupType.ACTIVITY_OPTIONS_GPC8,
            LookupType.HOBBIES_OPTIONS,
            LookupType.FITNESS_OPTIONS,
            LookupType.FITNESS_OPTIONS_GPC8
    )

    // List of lookups type for Food & Beverage
    private val foodAndBeverageLookupsTypes = listOf(
            LookupType.FOOD_PREFERENCES_OPTIONS,
            LookupType.FOOD_PREFERENCES_OPTIONS_GPC8,
            LookupType.DIETARY_ALERTS,
            LookupType.DIETARY_ALERTS_GPC8,
            LookupType.BEVERAGE_NON_ALCOHOL_OPTIONS,
            LookupType.BEVERAGE_NON_ALCOHOL_OPTIONS_GPC8,
            LookupType.BEVERAGE_ALCOHOL_OPTIONS,
            LookupType.BEVERAGE_ALCOHOL_OPTIONS_GPC8
    )

    // List of lookups type for Gpc Preference Grid View
    private val gpcPreferenceGridViewLookupsTypes = listOf(
            LookupType.ACTIVITY_OPTIONS,
            LookupType.ACTIVITY_OPTIONS_GPC8,
            LookupType.HOBBIES_OPTIONS,
            LookupType.FITNESS_OPTIONS,
            LookupType.FITNESS_OPTIONS_GPC8,
            LookupType.FOOD_PREFERENCES_OPTIONS,
            LookupType.FOOD_PREFERENCES_OPTIONS_GPC8,
            LookupType.DIETARY_ALERTS,
            LookupType.DIETARY_ALERTS_GPC8,
            LookupType.BEVERAGE_NON_ALCOHOL_OPTIONS,
            LookupType.BEVERAGE_NON_ALCOHOL_OPTIONS_GPC8,
            LookupType.BEVERAGE_ALCOHOL_OPTIONS,
            LookupType.BEVERAGE_ALCOHOL_OPTIONS_GPC8
    )

    // List of lookups type for Gpc Preference Radio View
    private val gpcPreferenceRadioViewLookupsTypes = listOf(
            LookupType.SPA_OPTIONS,
            LookupType.SPA_OPTIONS_GPC8,
            LookupType.GOLF_INTEREST_OPTIONS,
            LookupType.GOLF_INTEREST_OPTIONS_GPC8
    )

    // List of lookups type for Folio Delivery
    private val folioDeliveryLookupsTypes = listOf(
            LookupType.FOLIO_OPTIONS
    )

    /**
     * Returns all GPC options for a given [GPCViewType].
     *
     * If the options are cached, the cached options will be returned.
     * Else, options will be fetched remotely.
     * All options fetched remotely will be added to the cache.
     *
     * @param gpcLookupType determines what options are returned
     *
     * @return the GPC options
     */
    fun loadGPCLookups(
            gpcLookupType: GPCViewType
    ): MRTModelState<List<GPCLookupsModel>> = mrtModelStateManager.mrtModelStateList(
            sort = { it },
            model = { dao.getGPCLookupsFlow() },
            modelBuilder = { builder.build(getLookupTypeList(gpcLookupType)) },
            persist = dao::insert,
            cacheKey = "GPCLookupsModel$gpcLookupType"
    )

    private fun getLookupTypeList(gpcLookupType: GPCViewType): List<LookupType> {
        return when (gpcLookupType) {
            InterestAndHobbies -> interestAndHobbiesLookupsTypes
            FoodAndBeverage -> foodAndBeverageLookupsTypes
            PreferenceGrid -> gpcPreferenceGridViewLookupsTypes
            PreferenceRadio -> gpcPreferenceRadioViewLookupsTypes
            PreferenceRadioFolio -> folioDeliveryLookupsTypes
        }
    }

}
