package com.marriott.mrt.v10.core.persistence.models.shared_key

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Users are able to share their Mobile key tied to their room. Users can share up to 3 keys at a time.
 * This class gathers the pending invites that can be used to re-share the User's key
 *
 * @param confirmationNumber - tripId
 * @param pendingInvites - List of PendingInvites
 */
@Entity
data class SharedKeyInvitesModel(
        @PrimaryKey
        val confirmationNumber: String,
        val pendingInvites: List<PendingInvite>
) : BaseModel(currentModelVersion = 1)

/**
 * This class stores the pending invites shared by main user(sender)
 */
data class PendingInvite(val shareKeyToken: String, val deepLinkUrl: String)
