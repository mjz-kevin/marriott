package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model

import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.view_extensions.setPaddingVertical
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemProfileHubMemberRelationshipTile10Binding
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils

/**
 * This is a tile item class for Partner Relationships
 * @property relationshipImage - Icon according to relationShip for ex: Residence Owner Image,
 * Franchise Owner Image, Club Member Image
 * @property relationshipText - Partner relation text like Residence Owner, Hotel Owner, Residences club member
 * @property totalNights - It will show the total nights
 * @property totalNightsVisibility - total nights should be hide when it doesn't required for other tile item
 * @property dividerVisibility - Divider visibility of each item
 * @property designationPriority - Priority level used to sort designations
 * @property actions - function callback
 */
data class ProfileHubMemberRelationshipTileItem(
        @DrawableRes val relationshipImage: Int,
        val relationshipText: String,
        val totalNights: String = "",
        val totalNightsVisibility: Boolean = false,
        val dividerVisibility: Boolean = true,
        val contentDescription: String,
        val designationPriority: QrvUtils.DesignationPriority = QrvUtils.DesignationPriority.NONE,
        val actions: ProfileHubMemberRelationshipTileActions? = null
) : GenericItem() {
    private val _isDividerVisible = MutableLiveData<Boolean>().apply { value = dividerVisibility }
    val isDividerVisible: LiveData<Boolean> = _isDividerVisible
    override fun getLayoutId() = R.layout.loyalty_list_item_profile_hub_member_relationship_tile_10

    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? LoyaltyListItemProfileHubMemberRelationshipTile10Binding)?.let {
            if (totalNightsVisibility) {
                it.profileHubRelationshipLinearButtonLayout.visibility = View.VISIBLE
                it.profileHubRelationshipLinearParentLayout.setPaddingVertical(R.dimen.space_medium)
            } else {
                it.profileHubRelationshipLinearButtonLayout.visibility = View.GONE
                it.profileHubRelationshipLinearParentLayout.setPaddingVertical(R.dimen.shadow_03)
            }

            // Added for ADA so that items which are not clickable don't read out "double tap to activate"
            it.profileHubRootLayout.isClickable = actions != null
        }
    }

    fun setDividerVisibility(visibility: Boolean) {
        isDividerVisible.value?.let { _isDividerVisible.value = visibility }
    }

    fun setLifetimeStatusItemClick() {
        if (totalNightsVisibility) {
            actions?.onTotalNightsClicked()
        }
    }
}

interface ProfileHubMemberRelationshipTileActions : GenericItemActionCallback {
    fun onTotalNightsClicked()
}
