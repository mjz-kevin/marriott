package com.marriott.mrt.v10.core.persistence.models.reservation

import android.os.Parcelable
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

/**
 * Room add ons available for a specific room/rate. Feather pillows, pull away, etc.
 *
 * @property id unique id
 * @property ordinal used to tag an add-on to a specific product
 * @property description Description about the add-on
 * @property categoryCode code for type of add on
 * @property categoryDescription the add on type's description
 * @property statusCode status code of add
 * @property statusDescription status description of add on such as request only or is guaranteed
 * @property startDate Start date when the specific add-on was requested
 * @property endDate End date when the add-on is no longer needed
 */
@Parcelize
data class RoomAddOn(
        val id: String,
        val ordinal: String?,
        val description: String,
        val categoryCode: String?,
        val categoryDescription: String? = null,
        val statusCode: String?,
        val statusDescription: String? = null,
        val startDate: String,
        val endDate: String
) : Parcelable {

    companion object {
        private const val ADD_ON_STATUS_CODE_GUARANTEED = "guaranteed"
        const val PREFERENCES_APPLY_TO_ALL_ROOMS = "1"
    }

    @IgnoredOnParcel
    val isGuaranteed: Boolean = statusCode.equals(ADD_ON_STATUS_CODE_GUARANTEED, true)

    @IgnoredOnParcel
    val applyToAllRooms: Boolean = this.ordinal == PREFERENCES_APPLY_TO_ALL_ROOMS

    /**
     * Checks the id of the preference and returns its DTT description if one exists,
     * otherwise returns its default description
     */
    fun getAppropriateDescription(contentResolver: MRTContentResolver): String =
        RoomPreferences.byId(this.id)?.let {
            contentResolver.getString(it.textResId)
        } ?: this.description
}

/**
 * Returns true if this list has any pet-friendly room add-ons.
 */
fun List<RoomAddOn>.hasPetAddOn(): Boolean = this.any { it.id == RoomPreferences.PETS_IN_ROOM.requestCode }
