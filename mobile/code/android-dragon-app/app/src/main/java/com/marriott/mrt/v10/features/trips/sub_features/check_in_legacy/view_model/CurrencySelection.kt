package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model

/**
 * The available options for currency during check-in.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
enum class CurrencySelection {
    NONE,
    LOCAL,
    ALTERNATIVE
}
