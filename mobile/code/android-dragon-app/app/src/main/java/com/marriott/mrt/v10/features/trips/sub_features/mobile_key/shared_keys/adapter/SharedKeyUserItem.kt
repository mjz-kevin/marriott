package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus

/**
 * A tile showing the guest name and status the user has shared a key with.
 *
 * @param name - the given name of the guest
 * @param alias - the user friendly name given by the sender
 * @param sharedKeyToken - the token of the shared key
 * @param status - the [SharedKeyStatus] of the shared key
 * @param actions - the actions taken when user clicks on More Options or Review Request button
 */
class SharedKeyUserItem(
        name: String? = null,
        alias: String? = null,
        val sharedKeyToken: String,
        val status: SharedKeyStatus,
        val actions: SharedKeyUserItemAction
) : GenericItem() {

    /**
     * The recipient's given name.
     *
     * The given name will not be provided until after recipient accepts the shared key invitation,
     * so we use alias (ie. nickname) for [name] while shared key is still pending.
     */
    val name = when (status) {
        SharedKeyStatus.INVITED -> alias.orEmpty()
        else -> name
    }

    /**
     * The alias wrapped in parentheses.
     *
     * We only display this during accepted state so sender recognizes the given name.
     */
    val formattedAlias = when (status) {
        SharedKeyStatus.ACCEPTED -> alias?.let { "($alias)" }
        else -> null
    }

    /**
     * Whether this key has been accepted by recipient and needs to be approved or denied by sender.
     */
    val isReviewRequestVisible
        get() = status == SharedKeyStatus.ACCEPTED

    /**
     * Whether the overflow menu is available for this key.
     * The overflow menu has options to review requests and delete invitations.
     */
    val isMoreOptionsVisible = when (status) {
        SharedKeyStatus.INVITED,
        SharedKeyStatus.ACCEPTED -> true

        else -> false
    }

    @DrawableRes
    val statusIconRes: Int = when (status) {
        SharedKeyStatus.APPROVED -> R.drawable.ic_check_small_10
        else -> R.drawable.ic_clock_10
    }

    @ColorRes
    val statusIconColorRes: Int = when (status) {
        SharedKeyStatus.APPROVED -> R.color.success_text
        else -> R.color.icon_alt
    }

    @StringRes
    val statusStringRes: Int? = when (status) {
        SharedKeyStatus.INVITED -> R.string.MOBILE_KEY_SHARING_PENDING_STATUS
        SharedKeyStatus.APPROVED -> R.string.MOBILE_KEY_SHARING_ACTIVE_STATUS
        else -> null
    }

    override fun getLayoutId(): Int = R.layout.nomad_list_item_shared_key_user_tile_10
    override fun getItemActionCallback(): SharedKeyUserItemAction = actions
}

interface SharedKeyUserItemAction : GenericItemActionCallback {
    fun onMoreOptionsClicked(item: SharedKeyUserItem)
    fun onReviewRequestClicked(name: String, sharedKeyToken: String)
}
