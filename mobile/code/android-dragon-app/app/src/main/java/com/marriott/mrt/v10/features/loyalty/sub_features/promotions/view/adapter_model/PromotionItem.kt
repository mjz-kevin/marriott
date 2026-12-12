package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * The "MyAccountMyPromotionItem" is a row item that displayed in My account screen
 * @param badgeCount string value
 * @param badgeVisible boolean value
 * @param isLoading
 * @param actions MyAccountMyPromotionActions
 */
data class MyAccountMyPromotionItem(
        val badgeCount: String = "0",
        val badgeVisible: Boolean = false,
        val isLoading: Boolean = false,
        private val actions: MyAccountMyPromotionActions,
) : GenericItem() {
    private val _badgeCountText = MutableLiveData<String>().apply { value = badgeCount }
    val badgeCountText: LiveData<String> = _badgeCountText

    private val _isBadgeVisible = MutableLiveData<Boolean>().apply { value = badgeVisible }
    val isBadgeVisible: LiveData<Boolean> = _isBadgeVisible

    private val _isLoaderVisible = MutableLiveData<Boolean>().apply { value = isLoading }
    val isLoaderVisible: LiveData<Boolean> = _isLoaderVisible

    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_my_promotions_10
    override fun getItemActionCallback() = actions

    /**
     * Updating the value for Skeleton loader component
     * @param isLoading
     */
    fun setSkeletonLoaderState(isLoading: Boolean) {
        _isLoaderVisible.value = isLoading
    }

    /**
     * Updating the value for Promotion & Offers tile component
     * @param badgeCount
     * @param isBadgeVisible
     */
    fun setPromotionBadgeCountWithVisibility(badgeCount: String, isBadgeVisible: Boolean) {
        _badgeCountText.value = badgeCount
        _isBadgeVisible.value = isBadgeVisible
    }

}

interface MyAccountMyPromotionActions : GenericItemActionCallback {
    fun onMyPromotionsCLicked()
}
