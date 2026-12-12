package com.marriott.mrt.v10.core.persistence.models.nightly_upgrade

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.APPROVED
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.DENIED
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.ELIGIBLE
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.NOT_ELIGIBLE
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.PENDING

/**
 * Model that represents the status for a Trip. This Status can be specific to the trip or
 * may also be NoNUA or Disabled in the event they have no awards or its feature flagged off.
 */
@Entity
data class NUATripStatusModel(
        @PrimaryKey val tripId: String,
        val status: NUATripStatus,
        val upgradeOptions: List<UpgradeOption> = emptyList(),
        val hideNUAStatus: Boolean = false
) : BaseModel(currentModelVersion = 1) {

    /**
     * Returns the header text for this NUA status.
     */
    fun getHeaderText(): Int? {
        return when (this.status) {
            ELIGIBLE -> R.string.SNA_STATUS_HEADER_ELIGIBLE
            NOT_ELIGIBLE -> R.string.NUA_STATUS_HEADER_INELIGIBLE
            APPROVED -> R.string.NUA_STATUS_HEADER_APPROVED
            DENIED -> R.string.SNA_STATUS_HEADER_DENIED
            PENDING -> R.string.SNA_STATUS_HEADER_PENDING
            else -> null
        }
    }

    /**
     * Returns the body text for this NUA status.
     */
    fun getBodyText(): Int? {
        return when (this.status) {
                ELIGIBLE -> R.string.NUA_STATUS_BODY_ELIGIBLE
                NOT_ELIGIBLE -> R.string.NUA_STATUS_BODY_INELIGIBLE
                APPROVED -> R.string.NUA_STATUS_BODY_APPROVED
                DENIED -> R.string.NUA_STATUS_BODY_DENIED
                PENDING -> R.string.NUA_STATUS_BODY_PENDING
                else -> null
            }
    }

    /**
     * Returns the button text for this NUA status.
     */
    fun getButtonText(): Int? {
        return when (this.status) {
            ELIGIBLE -> R.string.SNA_STATUS_BUTTON_ELIGIBLE
            NOT_ELIGIBLE -> R.string.GENERAL_DISMISS_BUTTON
            APPROVED -> R.string.GENERAL_DISMISS_BUTTON
            DENIED -> R.string.GENERAL_DISMISS_BUTTON
            PENDING -> R.string.SNA_STATUS_BUTTON_PENDING
            else -> null
        }
    }
}

/**
 * Upgrade Options carry the roomId that is available for upgrade and whether it was already requested by the user.
 * Previously requested would be true in the event that the user has already submitted a request and
 * this roomId was on their request list.
 */
data class UpgradeOption(val roomId: String, val previouslyRequested: Boolean)

enum class NUATripStatus(val ids: List<String> = emptyList()) {
    APPROVED(ids = listOf("guaranteed")),
    DENIED(ids = listOf("denied")),
    PENDING(ids = listOf("pending", "requested")),
    ELIGIBLE,
    NOT_ELIGIBLE,
    NO_NUA,
    REMOVED(ids = listOf("removed"));

    companion object {
        fun getStatus(id: String): NUATripStatus? = entries.firstOrNull {
            it.ids.contains(id.lowercase())
        }
    }
}
