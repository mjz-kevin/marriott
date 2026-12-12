package com.marriott.mrt.network.monitoring.internal.ui.transaction

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.marriott.mrt.network.monitoring.R

internal sealed class ProtocolResources(
    @DrawableRes val icon: Int,
    @ColorRes val color: Int,
) {
    class Http : ProtocolResources(R.drawable.networkmonitoring_ic_http, R.color.networkmonitoring_color_error)

    class Https : ProtocolResources(R.drawable.networkmonitoring_ic_https, R.color.networkmonitoring_color_primary)
}
