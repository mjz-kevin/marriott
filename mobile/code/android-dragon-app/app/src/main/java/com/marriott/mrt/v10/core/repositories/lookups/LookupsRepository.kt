package com.marriott.mrt.v10.core.repositories.lookups

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.lookup.LookupsDao
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWENTY_FOUR_HOURS
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.dynamicCachePolicy
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository.Companion.LOOKUPS_EXPIRY_TIME
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

fun MRTModelState<LookupModel>.observeLookup(): Flow<LoadingState<LookupModel>> = observe(
        cachePolicyNoExpire,
        dynamicCachePolicy(LOOKUPS_EXPIRY_TIME)
)

@Singleton
class LookupsRepository @Inject constructor(
        private val lookupsBuilder: LookupsBuilder,
        private val lookupsDao: LookupsDao,
        private val mrtModelStateManager: MRTModelStateManager
) {

    companion object {
        var LOOKUPS_EXPIRY_TIME: Long = CACHE_EXP_TWENTY_FOUR_HOURS
    }

    val accessibilityTypes: MRTModelState<LookupModel> = lookupModelState(LookupsRequestInclude.ACCESSIBILITY)
    val roomLocation: MRTModelState<LookupModel> = lookupModelState(LookupsRequestInclude.ROOM_ATTRIBUTE_LOCATION)
    val bedTypes: MRTModelState<LookupModel> = lookupModelState(LookupsRequestInclude.BED_TYPES)
    val roomTypes: MRTModelState<LookupModel> = lookupModelState(LookupsRequestInclude.ROOM_ATTRIBUTE_SMOKING)
    val pillowTypes: MRTModelState<LookupModel> = lookupModelState(LookupsRequestInclude.PILLOW_TYPES)

    val rewardLevelTypes: MRTModelState<LookupModel> =
            lookupModelState(LookupsRequestInclude.REWARDS_LEVEL_TYPE_TYPES)
    val creditCardTypes: MRTModelState<LookupModel> =
            lookupModelState(LookupsRequestInclude.CREDIT_CARD_TYPES)
    val purposeTypes: MRTModelState<LookupModel> =
            lookupModelState(LookupsRequestInclude.PURPOSE_TYPES)

    val partnerTypes: MRTModelState<LookupModel> =
            lookupModelState(LookupsRequestInclude.PARTNER_TYPES)

    val currencyTypes: MRTModelState<LookupModel> =
            lookupModelState(LookupsRequestInclude.REWARDS_CURRENCY_TYPES)

    val countryDialingCode: MRTModelState<LookupModel> =
            lookupModelState(
                    LookupsRequestInclude.COUNTRY_DIALING_CODE_TYPES,
                    sort = { list -> list.sortedBy { it.description } }
            )

    val sortedCountryList = lookupModelState(
            LookupsRequestInclude.COUNTRY_TYPES,
            sort = { list -> list.sortedBy { it.description } }
    )
    val countryRegionList = lookupModelState(LookupsRequestInclude.COUNTRY_REGION_TYPES)
    val countryDialingCodeList = lookupModelState(LookupsRequestInclude.COUNTRY_DIALING_CODE_TYPES)
    val addressTypes = lookupModelState(LookupsRequestInclude.ADDRESS_TYPES)
    val communicationOptionsTypes = lookupModelState(LookupsRequestInclude.COMMUNICATION_OPTIONS_TYPE_TYPES)
    val languageTypes = lookupModelState((LookupsRequestInclude.LANGUAGE_TYPES))

    private fun lookupModelState(
            include: String,
            sort: (List<DataItem>) -> List<DataItem> = { it }
    ): MRTModelState<LookupModel> = mrtModelStateManager.mrtModelState(
            model = { lookupsDao.getLookupFlow(include) },
            modelBuilder = { existingModel -> lookupsBuilder.build(existingModel, include, sort) },
            persist = lookupsDao::insert,
            cacheKey = include.hashCode().toString()
    )
}
