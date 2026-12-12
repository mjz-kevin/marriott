package com.marriott.mrt.v10.core.persistence.models.shared_key

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus

/**
 * Holds details for recipient shared key.
 *
 * @param sharedKeyToken the shared key token
 * @param roomNumber the room number of the shared key
 * @param lockVendor the mobile key vendor.
 * @param digitalKeyStatus the mobile key status.
 * @param sharedKeyRegistrationStatus the device registration status.
 * @param sharedKeyStatus the shared key status.
 * @param isPhotoIdRequired whether photo ID check is required at front desk.
 * @param isRoomNumberHidden whether the room number should be hidden
 * @param nonRoomAccessInformation access to non room information
 * @param directions directions to room
 */
@Entity
data class RecipientSharedKeyDetailsModel(
        @PrimaryKey
        val sharedKeyToken: String,
        val roomNumber: String?,
        val lockVendor: MobileKeyVendor,
        val digitalKeyStatus: MobileKeyStatus?,
        val keyIssuedTimestamp: String?,
        val sharedKeyRegistrationStatus: DeviceRegistrationStatus,
        val sharedKeyStatus: SharedKeyStatus,
        val isPhotoIdRequired: Boolean,
        val isRoomNumberHidden: Boolean,
        val nonRoomAccessInformation: List<String>,
        val directions: String?
) : BaseModel(currentModelVersion = 1) {

    /**
     * Whether to display the active shared key card after this key is approved.
     *
     * This card has a disabled state when ID verification is required at front desk.
     * This is indicated by [RecipientSharedKeyDetailsModel.isPhotoIdRequired]. For these
     * shared keys, we always show the active key card once approved by sender.
     */
    val isSharedKeyActiveCard: Boolean
        get() = sharedKeyStatus == SharedKeyStatus.APPROVED &&
                (isPhotoIdRequired || digitalKeyStatus == MobileKeyStatus.KEY_READY)

    /**
     * Whether the shared key is on the way.
     */
    val isSharedKeyOnTheWay: Boolean
        get() = sharedKeyStatus == SharedKeyStatus.ACCEPTED ||
                (sharedKeyStatus == SharedKeyStatus.APPROVED && digitalKeyStatus == MobileKeyStatus.KEY_REQUESTED && !isPhotoIdRequired)

}
