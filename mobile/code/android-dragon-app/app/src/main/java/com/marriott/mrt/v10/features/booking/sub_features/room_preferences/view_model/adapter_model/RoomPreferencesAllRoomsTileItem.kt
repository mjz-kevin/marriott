package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * This tile item is a row item that contains a All Rooms button that can be
 * disabled, but clickable.
 */
data class RoomPreferencesAllRoomsTileItem(
        private val action: RoomPreferencesAllRoomsTileActions,
        private val initialIsDisabled: Boolean = false,
) : GenericItem() {
    override fun getLayoutId() = R.layout.commerce_list_item_room_preferences_all_room_tile_10
    override fun getItemActionCallback(): GenericItemActionCallback = action

    private val _isDisabled = MutableLiveData<Boolean>().apply { value = initialIsDisabled }
    val isDisabled: LiveData<Boolean> = _isDisabled

    private val _iconRes = MutableLiveData<Int>().apply {
        value = if (initialIsDisabled) Int.MIN_VALUE else R.drawable.ic_check_small_10
    }
    val iconRes: LiveData<Int> = _iconRes

    private val _buttonColorRes = MutableLiveData<Int>().apply {
        value = if (initialIsDisabled) R.color.action_disabled else R.color.action_background
    }
    val buttonColorRes: LiveData<Int> = _buttonColorRes

    fun onButtonClicked() {
        isDisabled.value?.let { setDisabled(!it) }
        action.onAllRoomsButtonClicked()
    }

    fun setDisabled(disabled: Boolean) {
        _isDisabled.value = disabled
        _iconRes.value = if (!disabled) {
            R.drawable.ic_check_small_10
        } else {
            Int.MIN_VALUE
        }
        _buttonColorRes.value = if (!disabled) {
            R.color.action_background
        } else {
            R.color.action_disabled
        }
    }
}

interface RoomPreferencesAllRoomsTileActions : GenericItemActionCallback {
    fun onAllRoomsButtonClicked()
}
