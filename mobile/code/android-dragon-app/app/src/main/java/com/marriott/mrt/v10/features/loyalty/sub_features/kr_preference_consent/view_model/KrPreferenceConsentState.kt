package com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model

/**
 * State for the KrPreferenceConsent
 */
data class KrPreferenceConsentState(
        val errorMsg: String = "",
        val joinKrPrefsAllSelected: Boolean = false,
        var joinKrConsentCollectionSelected: Boolean = false,
        var joinKrConsentProvisionSelected: Boolean = false,
        var joinKrConsentCrossBorderProvisionSelected: Boolean = false,
        var joinKrConsentElectronicSelected: Boolean = false,
        var personalDataUseMarketingUrl: String = "",
        var marketingChannelUrl: String = "",
        var provisionDataUseMarketingUrl: String = "",
        var provisionCrossBorderDataUseMarketingUrl: String = "",
        val isSaveKrConsentLoading: Boolean = false,
        var isJoinKrConsentProvisionPersonalizedSelected: Boolean = false,
        var isJoinKrConsentCollectionPersonalizedSelected: Boolean = false,
        var isJoinKrConsentProvisionCrossBorderPersonalizedSelected: Boolean = false
)
