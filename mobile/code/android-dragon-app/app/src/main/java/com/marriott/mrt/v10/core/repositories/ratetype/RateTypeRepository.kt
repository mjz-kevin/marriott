package com.marriott.mrt.v10.core.repositories.ratetype

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.LocaleToLanguageHeaderString.getLanguageHeaderString
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.daos.booking.DefaultRateTypesDao
import com.marriott.mrt.v10.core.persistence.daos.booking.RateTypeDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.HIGH_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.LOW_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.core.persistence.models.rate_type.DefaultRateTypesModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for RateTypeRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyTwentyFourHours

/**
 * This observer should used when we need to fetch the information about rate types.
 */
fun <T : BaseModel> MRTModelState<T>.observeRateType(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        refreshPolicy
)

/**
 * Repository that provides accessors and modifiers for booking path data
 */
@Singleton
class RateTypeRepository @Inject constructor(
        private val rateTypeDao: RateTypeDao,
        private val defaultRateTypesDao: DefaultRateTypesDao,
        private val ratesBuilder: RateTypeBuilder,
        private val defaultRateTypesBuilder: DefaultRateTypesBuilder,
        private val authManager: AuthManager,
        private val localeManager: LocaleManager,
        private val contentResolver: MRTContentResolver,
        private val mrtModelStateManager: MRTModelStateManager
) {

    private val locale by lazy { localeManager.getApplicationLocale() }
    private val customerId: String
        get() = authManager.customerIdOrEmpty

    companion object {
        private val TAG: String by lazy { RateTypeRepository::class.java.simpleName }
    }

    /**
     * Returns a [MRTModelState] wrapping the [DefaultRateTypesModel].
     */
    private val defaultRateTypesModelState: MRTModelState<DefaultRateTypesModel> by lazy {
        mrtModelStateManager.mrtModelState(
                model = {
                    defaultRateTypesDao.defaultRateTypesFlow(
                            getLanguageHeaderString(locale)
                    )
                },
                modelBuilder = {
                    defaultRateTypesBuilder.buildDefaultRateTypes(
                            getLanguageHeaderString(locale)
                    )
                },
                persist = { persistRateTypeValues(it) },
                cacheKey = "$locale DefaultRateTypesModel"
        )
    }

    /**
     * Returns a [MRTModelState] wrapping the [RateTypeModel].
     */
    fun getRateCodeType(rateCode: String): MRTModelState<RateTypeModel> =
            mrtModelStateManager.mrtModelState(
                    model = { rateTypeDao.rateTypeForRateCode(rateCode, customerId) },
                    modelBuilder = {
                        if (CODE_POINTS_SAVERS.equals(rateCode, true)) {
                            Either.Success(
                                    RateTypeModel(
                                            rateCode,
                                            displayName = contentResolver.getString(
                                                    R.string.POINTSAVERS_REWARD
                                            ),
                                            customerId = customerId
                                    )
                            )
                        } else {
                            ratesBuilder.buildRateTypeCollection(rateCode, customerId)
                        }
                    },
                    persist = { rateTypeDao.insert(it) },
                    cacheKey = getCacheKey(rateCode)
            )

    /**
     * Returns the manually entered rate codes AND default rate codes for this user.
     */
    suspend fun getRateTypes(): Flow<List<RateTypeModel>> = withContext(Dispatchers.IO) {
        setupDefaultRateTypes()
        rateTypeDao.rateTypesForUserFlow(
                customerId,
                locale.language,
                locale.country,
                getLanguageHeaderString(locale)
        )
    }

    suspend fun deleteRateCode(rateName: String) = withContext(Dispatchers.IO) {
        rateTypeDao.getByDisplayName(customerId, rateName)?.let {
            mrtModelStateManager.removeCache(getCacheKey(it.code))
        }
        rateTypeDao.deleteRateCode(rateName, customerId)
    }

    private fun getCacheKey(code: String) = "$code $customerId RateTypeModel"

    /**
     * Hides the rate type with a given [rateName]. Updates the [RateTypeModel.isDisplayed]
     * property to signal that the rate type should not be displayed.
     */
    suspend fun hideRateName(rateName: String) = withContext(Dispatchers.IO) {
        rateTypeDao.toggleRateVisibility(rateName, customerId, false)
    }

    /**
     * Show the rate type with a given [rateCode]. Updates the [RateTypeModel.isDisplayed]
     * property to signal that the rate type should be displayed.
     */
    suspend fun showRateName(rateName: String) = withContext(Dispatchers.IO) {
        rateTypeDao.toggleRateVisibility(rateName, customerId, true)
    }

    /**
     * Used to generate the default rates when initializing the BookingModel
     */
    suspend fun getDefaultRates(): List<RateTypeModel> = withContext(Dispatchers.IO) {
        setupDefaultRateTypes()
        rateTypeDao.defaultRatesForUser(
                customerId,
                locale.language,
                locale.country,
                getLanguageHeaderString(locale)
        )
    }

    suspend fun getRateCodesForName(rateNames: List<String>): List<RateTypeModel> =
            withContext(Dispatchers.IO) {
                rateTypeDao.rateCodesForNames(customerId, rateNames)
            }

    suspend fun saveDefaultSetting(rateNames: List<String>) = withContext(Dispatchers.IO) {
        val userRates = getRateTypes().first()

        //Set the isDefault to false for rates that are no longer selected.
        rateTypeDao.setDefaultForIds(
                0,
                userRates.filter {
                    it.isDefault && !rateNames.contains(
                            it.displayName
                    )
                }.map { it.id }
        )
        //Set default for the select IDs
        rateTypeDao.setDefaultForIds(
                1,
                userRates.filter {
                    !it.isDefault && rateNames.contains(
                            it.displayName
                    )
                }.map { it.id }
        )
    }

    fun generateDefaultRateTypes(): List<RateTypeModel> {
        val defaultRateTypes: MutableList<RateTypeModel> = mutableListOf()

        //Add Rates that apply to all users
        val standard = RateTypeModel(
                code = CODE_STANDARD,
                customerId = customerId,
                isDefault = true,
                displayName = contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR),
                displayPriority = HIGH_PRIORITY
        )

        val rewards = RateTypeModel(
                code = CODE_POINTS,
                customerId = customerId,
                displayName = contentResolver.getString(R.string.SEARCH_RATE_POINTS),
                displayPriority = HIGH_PRIORITY
        )

        defaultRateTypes.apply {
            add(standard)
            add(rewards)
        }

        val seniorRate = RateTypeModel(
                code = RateTypeCode.CODE_SENIOR,
                displayName = contentResolver.getString(R.string.SEARCH_RATE_SENIOR_DISCOUNT),
                customerId = customerId,
                displayPriority = HIGH_PRIORITY
        )
        val govRate = RateTypeModel(
                code = RateTypeCode.CODE_GOV,
                displayName = contentResolver.getString(R.string.SEARCH_RATE_GOVERNMENT_MILITARY),
                customerId = customerId,
                displayPriority = LOW_PRIORITY
        )
        val aaaRate = RateTypeModel(
                code = RateTypeCode.CODE_AAA,
                displayName = contentResolver.getString(R.string.SEARCH_RATE_AAA_CAA),
                customerId = customerId,
                displayPriority = LOW_PRIORITY
        )

        defaultRateTypes.apply {
            //Language Based Rate Codes
            add(seniorRate.copy(locale = LocaleManager.ES.language))
            add(seniorRate.copy(locale = LocaleManager.JAPAN.language))
            add(seniorRate.copy(locale = LocaleManager.SIMPLIFIED_CHINESE.language))
            add(seniorRate.copy(locale = LocaleManager.KOREA.language))
            //Country Based Rate Codes
            //German Rates
            add(seniorRate.copy(locale = LocaleManager.GERMANY.country))
            add(govRate.copy(locale = LocaleManager.GERMANY.country))
            add(aaaRate.copy(locale = LocaleManager.GERMANY.country))
            //UK Discounts
            add(seniorRate.copy(locale = LocaleManager.UK.country))
            add(govRate.copy(locale = LocaleManager.UK.country))
            //France discounts
            add(seniorRate.copy(locale = LocaleManager.FRANCE.country))
            add(aaaRate.copy(locale = LocaleManager.FRANCE.country))
            //US Discounts
            add(seniorRate.copy(locale = LocaleManager.US.country))
            add(govRate.copy(locale = LocaleManager.US.country))
            add(aaaRate.copy(locale = LocaleManager.US.country))
        }

        defaultRateTypes.forEach {
            it.addDefaultModelData()
        }
        return defaultRateTypes
    }

    /**
     * Updates the rateTypeDao's rateTypeModels with the DefaultRateTypesModel
     */
    private suspend fun updateRateTypeModelWithDefaults(
            defaultRateTypes: DefaultRateTypesModel,
            locale: String
    ) {
        val defaultRateTypesList = defaultRateTypes.getRateTypeModelList(
                locale
        ).toMutableList().apply {
            // Add Standard and Points Rates that apply to all users
            val standard = RateTypeModel(
                    code = CODE_STANDARD,
                    customerId = customerId,
                    isDefault = true,
                    displayName = contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR),
                    displayPriority = HIGH_PRIORITY
            )

            val rewards = RateTypeModel(
                    code = CODE_POINTS,
                    customerId = customerId,
                    displayName = contentResolver.getString(R.string.SEARCH_RATE_POINTS),
                    displayPriority = HIGH_PRIORITY,
            )

            add(0, rewards)
            add(0, standard)
        }

        defaultRateTypesList.forEach {
            it.addDefaultModelData()
        }

        rateTypeDao.insert(defaultRateTypesList)
    }

    /**
     * Sets up the DefaultRateTypesModel. The dao should load from an API response based on locale
     * but if model state failed to fetch defaults (the API call fails), then fallback to hardcoded
     * rate type defaults
     */
    private suspend fun setupDefaultRateTypes() {
        // init the model state for the default rate types,
        defaultRateTypesModelState.observeRateType().filterTerminalValues().first()

        if (rateTypeDao.rateTypeCountForUser(customerId) == 0) {
            rateTypeDao.insert(generateDefaultRateTypes())
        }
    }

    /**
     * Updates the [DefaultRateTypesModel] with default values and stores the entity locally.
     * defaultRateTypesDao contains the locale based rateTypes returned from an API call.
     * Whereas updateRateTypeModelWithDefaults updates the rateTypeDao which contains all of the
     * rate type codes (potentially including hard coded default rates).
     */
    private suspend fun persistRateTypeValues(model: DefaultRateTypesModel) {
        updateRateTypeModelWithDefaults(model, getLanguageHeaderString(locale))
        defaultRateTypesDao.insert(model)
    }
}
