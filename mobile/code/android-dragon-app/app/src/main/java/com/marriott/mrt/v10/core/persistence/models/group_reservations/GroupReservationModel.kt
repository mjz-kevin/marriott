package com.marriott.mrt.v10.core.persistence.models.group_reservations

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkEventType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.toDate

/**
 * Holds information required to display the group reservation landing page and allow the user to proceed with booking.
 *
 *  @param eventId - ID associated with this event, parsed from a deep link
 *  @param eventType - [GroupsReslinkType] associated with the event
 *  @param eventName - Name of the event
 *  @param eventDescription - Text description for this event
 *  @param eventLinks - External URLs to be presented for this event
 *  @param eventImages - Images to be presented for this event
 *  @param eventStartDate - The start date for the event
 *  @param isActive - Flag for whether the event is active
 *  @param hotels - Information for properties that may be booked for this event
 */
@Entity
data class GroupReservationModel(
        @PrimaryKey val eventId: String,
        val eventType: GroupsReslinkType,
        val eventName: String,
        val eventDescription: String?,
        val eventLinks: List<GroupReservationEventLink>?,
        val eventImages: List<GroupReservationEventImage>?,
        val eventStartDate: Long?,
        val eventEndDate: Long?,
        val isActive: Boolean,
        val hotels: List<GroupReservationHotel>
) : BaseModel(currentModelVersion = 1) {
    val isExpired: Boolean
        get() = !(eventEndDate?.toDate()?.isInFuture() ?: false)
}

enum class GroupEventType(val queryGroupTypeCode: String, val groupsReslinkType: GroupsReslinkType) {
    RESLINKCORP("corp", GroupsReslinkType.RESLINK_CORPORATE),
    RESLINKGROUP("grp", GroupsReslinkType.RESLINK_GROUP);

    companion object {

        /**
         * Returns the [GroupEventType] matching the given [GroupsReslinkType].
         */
        fun fromGroupsReslinkType(type: GroupsReslinkType?): GroupEventType =
            entries.firstOrNull { it.groupsReslinkType == type } ?: RESLINKGROUP

        /**
         * Returns the [GroupsReslinkType] with a matching raw value (String) of GroupsReslinkType
         * or with a matching group type query value.
         */
        fun fromString(
            groupsReslinkType: String?
        ): GroupEventType = groupsReslinkType?.let {
            GroupEventType.entries.firstOrNull {
                it.groupsReslinkType.rawValue.equals(groupsReslinkType, ignoreCase = true) ||
                        it.queryGroupTypeCode.equals(groupsReslinkType, ignoreCase = true)
            } ?: RESLINKGROUP
        } ?: RESLINKGROUP
    }

    /**
     * Converts this [GroupEventType] to its corresponding [GroupsReslinkType].
     */
    fun toGroupsReslinkType(): GroupsReslinkType = this.groupsReslinkType

    /**
     * Converts this [GroupEventType] to its corresponding [GroupsReslinkEventType],
     * assuming both enums share the same names and raw values.
     */
    fun toGroupsReslinkEventType(): GroupsReslinkEventType =
        GroupsReslinkEventType.valueOf(this.groupsReslinkType.name)
}
