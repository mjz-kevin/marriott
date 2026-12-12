package com.marriott.mrt.v10.core.networking.lookups

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.common.models.LookupType
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRequestInclude

data class LookupsResponse(
        @SerializedName(LookupsRequestInclude.ADDRESS_TYPES) val addressTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.CREDIT_CARD_TYPES
        ) val creditCardTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.PURPOSE_TYPES) val purposeTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.COUNTRY_REGION_TYPES
        ) val countryRegionTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.COUNTRY_TYPES) val countryTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.COUNTRY_DIALING_CODE_TYPES
        ) val countryDialCodeTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.LANGUAGE_TYPES
        ) val languageTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.REWARDS_LEVEL_TYPE_TYPES
        ) val rewardsLevelTypeTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.COMMUNICATION_OPTIONS_TYPE_TYPES
        ) val communicationOptionsTypeTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.PARTNER_TYPES) val partnerTypes: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.REWARDS_CURRENCY_TYPES
        ) val rewardsCurrencyTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.PILLOW_TYPES) val pillowTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.BED_TYPES) val bedTypes: LookupType? = null,
        @SerializedName(LookupsRequestInclude.ACCESSIBILITY) val accessibility: LookupType? = null,
        @SerializedName(LookupsRequestInclude.ROOM_AMENITY) val roomAmenity: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.ROOM_PREFERENCE_PRIORITY
        ) val roomPreferencePriority: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.ROOM_ATTRIBUTE_SMOKING
        ) val roomType: LookupType? = null,
        @SerializedName(
                LookupsRequestInclude.ROOM_ATTRIBUTE_LOCATION
        ) val roomLocation: LookupType? = null,
        @SerializedName(LookupsRequestInclude.GENDER_TYPE) val genderType: LookupType? = null
)
