package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model

data class PrivacyAccountMgmtState(
        val isUsMember: Boolean = false,
        val isChineseMainland: Boolean = false,
        val isShowRedDotOnPrivacyCenterItem: Boolean = false
)
