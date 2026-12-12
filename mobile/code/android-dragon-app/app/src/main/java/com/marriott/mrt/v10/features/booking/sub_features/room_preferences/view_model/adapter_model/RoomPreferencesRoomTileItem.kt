package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * This tile item is a row item that contains a clickable layout that
 * show the Room + Number. The tile can toggle clickable and enable to
 * simulate a tab.
 */
data class RoomPreferencesRoomTileItem(
        val roomNumber: Int,
        private val initialEnabled: Boolean = false,
        private val initialClickable: Boolean = false,
        private val action: RoomPreferencesRoomTileActions,
) : GenericItem() {

    override fun getLayoutId() = R.layout.commerce_list_item_room_preferences_room_tile_10
    override fun getItemActionCallback(): GenericItemActionCallback = action

    private val _isEnabled = MutableLiveData<Boolean>().apply { value = initialEnabled }
    val isEnabled: LiveData<Boolean> = _isEnabled

    private val _indicatorColorRes = MutableLiveData<Int>().apply { value = indicatorColor() }
    val indicatorColorRes: LiveData<Int> = _indicatorColorRes

    private val _textColorRes = MutableLiveData<Int>().apply { value = textColor() }
    val textColorRes: LiveData<Int> = _textColorRes

    private val _isClickable = MutableLiveData<Boolean>().apply { value = initialClickable }
    val isClickable: LiveData<Boolean> = _isClickable

    fun setEnabled(enabled: Boolean) {
        isEnabled.value?.let { _isEnabled.value = enabled }

        _indicatorColorRes.value = indicatorColor()
        _textColorRes.value = textColor()
    }

    fun setClickable(isClickable: Boolean) {
        _isClickable.value = isClickable
    }

    private fun indicatorColor(): Int =
            if (_isEnabled.value == true) {
                R.color.accent_10
            } else {
                R.color.content_background
            }

    private fun textColor(): Int =
            if (_isEnabled.value == true) {
                R.color.action_background
            } else {
                R.color.action_disabled
            }
}

interface RoomPreferencesRoomTileActions : GenericItemActionCallback {
    fun onRoomTileClicked(roomNumber: Int)
}
