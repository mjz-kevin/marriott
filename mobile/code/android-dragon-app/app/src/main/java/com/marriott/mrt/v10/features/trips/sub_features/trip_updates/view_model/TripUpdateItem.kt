package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType

/**
 * A row tile containing an icon, title, subtitle, time, and unread indicator
 */
data class TripUpdateItem(
        val title: String,
        val description: String,
        @DrawableRes val iconRes: Int,
        val tripUpdateType: TripUpdateType,
        val isRead: Boolean = false,
        @StringRes val buttonTitleRes: Int? = null,
        val brandCode: String? = null,
        val memberLevelType: String? = null
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TripUpdateItem

        if (title != other.title) return false
        if (description != other.description) return false
        if (iconRes != other.iconRes) return false
        if (buttonTitleRes != other.buttonTitleRes) return false
        if (brandCode != other.brandCode) return false
        if (memberLevelType != other.memberLevelType) return false
        return isRead == other.isRead
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + iconRes
        result = 31 * result + (buttonTitleRes ?: 0)
        result = 31 * result + (brandCode?.hashCode() ?: 0)
        result = 31 * result + (memberLevelType?.hashCode() ?: 0)
        result = 31 * result + (isRead.hashCode())
        return result
    }
}