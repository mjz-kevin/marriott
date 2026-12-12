package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel

const val CONSENT_YES = "Y"
const val CONSENT_NO = "N"
const val COMMA_SPACE_STRING = ", "
const val ALLOW_TARGETED_ADVERTISING_CODE = "allow-targeted-advertising"
const val TARGETED_ADVERTISING_CODE = "allow_targeted_advertising"

/**
 * This function is responsible to get the [FeatureModel] based on
 * EnumCode = OPTED_OUT_PERSONALIZATION
 */
fun UserInfoModel.getOptedOutPersonalizationModel(): FeatureModel? =
        this.featuresByGroup?.preferencesFeatures?.firstOrNull {
            it.feature?.enumCode == ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue
        }

/**
 * This function is to look for if allowed targeted advertising
 * backend for some reason is giving us two possible values so we have to check both
 */
fun UserInfoModel.getPersonalizedAdsModel(): FeatureModel? =
        this.featuresByGroup?.privacyConsentFeatures?.firstOrNull {
            it.feature?.code.equals(ALLOW_TARGETED_ADVERTISING_CODE) ||
                    it.feature?.code.equals(TARGETED_ADVERTISING_CODE)
        }
