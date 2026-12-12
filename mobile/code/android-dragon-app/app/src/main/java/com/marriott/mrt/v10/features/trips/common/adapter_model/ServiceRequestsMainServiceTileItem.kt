package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * This tile item has following Parameters:
 * @param titleResourceId
 * @param iconResourceId
 * @param brandCodeForIcon
 * @param onItemClick
 */
data class ServiceRequestsMainServiceTileItem(
        @StringRes val titleResourceId: Int,
        @DrawableRes val iconResourceId: Int,
        val brandCodeForIcon: String?,
        val onItemClick: () -> Unit
) : ServiceRequestItem

interface ServiceRequestItem

class ServiceRequestSkeletonLoaderItem : ServiceRequestItem