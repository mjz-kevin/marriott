package com.marriott.mrt.v10.core.repositories.lookups

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.common.models.Data
import com.marriott.mrt.core.network.common.models.LookupData
import com.marriott.mrt.core.network.common.models.LookupType
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule.DSAP_ENDPOINT
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.lookups.LookupsResponse
import com.marriott.mrt.v10.core.networking.lookups.LookupsService
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.ResourceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

class LookupsBuilder @Inject constructor(
        @ApplicationContext private val context: Context,
        @Named(DSAP_ENDPOINT) private val endpoint: RetrofitEndpoint
) {
    private val tag = LookupsBuilder::class.java.simpleName

    suspend fun build(
            existingModel: LookupModel?,
            include: String,
            sort: (List<DataItem>) -> List<DataItem>,
    ): Either<LookupModel, ApiError> = withContext(Dispatchers.IO) {
        // get response - use API if successful, otherwise use fallback data
        val lookupsResponse: LookupsResponse? =
                when (
                    val lookupsResponseEither = executeModelProviderRequest {
                        endpoint.service<LookupsService>().getLookups(include)
                    }
                ) {
                    is Either.Success ->
                        lookupsResponseEither.value

                    is Either.Failure -> {
                        CrashReporter.leaveBreadCrumb(
                                currentClass = LookupsBuilder::class.java,
                                methodName = "build",
                                details = "Lookup API Failed for $include - Fallback triggered"
                        )
                        getFallbackResponse(context, existingModel)
                    }
                }

        val lookupModel = lookupsResponse?.getLookup(include, sort) ?: existingModel

        return@withContext if (lookupModel != null) {
            Either.Success(lookupModel)
        } else {
            TLogger.w(
                    tag,
                    "Failed to fetch Lookup data. This should never happen. " +
                            "Ensure lookups_response.json has fallback data for $include."
            )
            Either.Failure(ApiError("Couldn't get Lookup $include"))
        }
    }

    /**
     * If the API call has failed and no previously cached existing model is available, load the
     * fallback data that ships with the app so it can be used as the response. This will return null
     * if an existing model is available since the Builder can just return that model.
     */
    private fun getFallbackResponse(
            context: Context,
            existingModel: LookupModel?
    ): LookupsResponse? =
            if (existingModel == null || existingModel.modelLanguage != LocaleUtils.getDeviceLanguageOrTag()) {
                // no previously cached model available - use fallback data
                ResourceUtils.readJsonResourceFile(
                        context,
                        R.raw.lookups_response,
                        LookupsResponse::class.java
                )
            } else {
                // we have an existing model - use that instead of fallback data
                null
            }
}

private fun LookupsResponse.getLookup(
        include: String,
        sort: (List<DataItem>) -> List<DataItem>
) =
        this.getLookupType(include)?.toLookup(include, sort)

private fun LookupsResponse.getLookupType(id: String) =
        when (id) {
            LookupsRequestInclude.ADDRESS_TYPES -> this.addressTypes
            LookupsRequestInclude.CREDIT_CARD_TYPES -> this.creditCardTypes
            LookupsRequestInclude.PURPOSE_TYPES -> this.purposeTypes
            LookupsRequestInclude.COUNTRY_REGION_TYPES -> this.countryRegionTypes
            LookupsRequestInclude.COUNTRY_TYPES -> this.countryTypes
            LookupsRequestInclude.COUNTRY_DIALING_CODE_TYPES -> this.countryDialCodeTypes
            LookupsRequestInclude.LANGUAGE_TYPES -> this.languageTypes
            LookupsRequestInclude.REWARDS_LEVEL_TYPE_TYPES -> this.rewardsLevelTypeTypes
            LookupsRequestInclude.COMMUNICATION_OPTIONS_TYPE_TYPES -> this.communicationOptionsTypeTypes
            LookupsRequestInclude.REWARDS_CURRENCY_TYPES -> this.rewardsCurrencyTypes
            LookupsRequestInclude.PARTNER_TYPES -> this.partnerTypes
            LookupsRequestInclude.PILLOW_TYPES -> this.pillowTypes
            LookupsRequestInclude.ACCESSIBILITY -> this.accessibility
            LookupsRequestInclude.ROOM_AMENITY -> this.roomAmenity
            LookupsRequestInclude.BED_TYPES -> this.bedTypes
            LookupsRequestInclude.ROOM_PREFERENCE_PRIORITY -> this.roomPreferencePriority
            LookupsRequestInclude.ROOM_ATTRIBUTE_SMOKING -> this.roomType
            LookupsRequestInclude.ROOM_ATTRIBUTE_LOCATION -> this.roomLocation
            LookupsRequestInclude.GENDER_TYPE -> this.genderType
            else -> {
                null
            }
        }

private fun LookupType.toLookup(id: String, sort: (List<DataItem>) -> List<DataItem>) =
        LookupModel(
                typeId = id,
                dataItemList = sort(data.map(::toDataItem)),
                label = label
        )

private fun toDataItem(data: Data) = DataItem(
        code = data.code,
        description = data.description,
        label = data.label,
        country = data.country,
        level = data.level,
        nightsRequired = data.nightsRequired.toString()
)

fun LookupData.toDataItem() = DataItem(
        code = this.code,
        description = this.description,
        label = this.label
)
