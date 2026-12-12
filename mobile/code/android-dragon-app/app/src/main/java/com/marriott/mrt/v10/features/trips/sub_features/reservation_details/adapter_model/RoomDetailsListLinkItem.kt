package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse

data class RoomDetailsListLinkItem(
        val brandCode: String?,
        val nonRoomProducts: String? = null,
        val isInitialRequestNUAVisible: Boolean = false,
        var isInitialRoomUpgradeVisible: Boolean = false,
        val isInitialCustomizeYourStayVisible: Boolean = false,
        val action: RoomUpgradeLinksAction,
) : GenericItem() {
    private val _isRequestNUAVisible = MutableLiveData(isInitialRequestNUAVisible)
    val isRequestNUAVisible: LiveData<Boolean> = _isRequestNUAVisible

    private val _isRoomUpgradeVisible = MutableLiveData(isInitialRoomUpgradeVisible)
    val isRoomUpgradeVisible: LiveData<Boolean> = _isRoomUpgradeVisible

    private val _isCustomizeYourStayVisible = MutableLiveData(isInitialCustomizeYourStayVisible)
    val isCustomizeYourStayVisible: LiveData<Boolean> = _isCustomizeYourStayVisible

    private val _nonRoomProductsSelected = MutableLiveData(nonRoomProducts)
    val nonRoomProductsSelected: LiveData<String?> = _nonRoomProductsSelected

    private val _isRoomUpgradeDividerVisible = MutableLiveData(
            isInitialRoomUpgradeVisible && (isInitialCustomizeYourStayVisible || isInitialRequestNUAVisible)
    )
    val isRoomUpgradeDividerVisible: LiveData<Boolean> = _isRoomUpgradeDividerVisible

    private val _isRequestNUADividerVisible =
            MutableLiveData(isInitialRequestNUAVisible && isInitialCustomizeYourStayVisible)
    val isRequestNUADividerVisible: LiveData<Boolean> = _isRequestNUADividerVisible

    private val _bottomMargin by lazy {
        val initialMarginRes = getBottomMargin(
                isInitialRequestNUAVisible ||
                        isInitialRoomUpgradeVisible || isInitialCustomizeYourStayVisible
        )
        MutableLiveData<Int>().apply {
            value = initialMarginRes
        }
    }
    val bottomMargin: LiveData<Int> = _bottomMargin

    fun setRoomUpgradeVisibility(isVisible: Boolean) {
        _isRoomUpgradeVisible.value = isVisible
        updateBottomMargin()
        updateDividerVisibility()
    }

    fun setRequestNUAVisibility(isVisible: Boolean) {
        _isRequestNUAVisible.value = isVisible
        updateBottomMargin()
        updateDividerVisibility()
    }

    fun setCustomizeYourStayVisibility(isVisible: Boolean) {
        _isCustomizeYourStayVisible.value = isVisible
        updateBottomMargin()
        updateDividerVisibility()
    }

    fun setNonRoomProducts(nrpString: String) {
        _nonRoomProductsSelected.value = nrpString
    }

    private fun updateBottomMargin() {
        _bottomMargin.value = getBottomMargin(
                isRequestNUAVisible.value.getOrFalse() ||
                        isRoomUpgradeVisible.value.getOrFalse() || isCustomizeYourStayVisible.value.getOrFalse()
        )
    }

    private fun getBottomMargin(hasVisibleItems: Boolean) = if (hasVisibleItems) {
        R.dimen.space_xlarge
    } else {
        R.dimen.space_large
    }

    private fun updateDividerVisibility() {
        _isRoomUpgradeDividerVisible.value =
                _isRoomUpgradeVisible.value.getOrFalse() &&
                        (_isCustomizeYourStayVisible.value.getOrFalse() || _isRequestNUAVisible.value.getOrFalse())

        _isRequestNUADividerVisible.value =
                _isRequestNUAVisible.value.getOrFalse() && _isCustomizeYourStayVisible.value.getOrFalse()
    }

    override fun getLayoutId() = R.layout.trips_item_reservation_details_room_upgrade_links_item_10
    override fun getItemActionCallback() = action
}

interface RoomUpgradeLinksAction : GenericItemActionCallback {
    fun onRequestNUALinkClicked()
    fun onRoomUpgradeLinkClicked()
    fun onCustomizeYourStayClicked()
}
