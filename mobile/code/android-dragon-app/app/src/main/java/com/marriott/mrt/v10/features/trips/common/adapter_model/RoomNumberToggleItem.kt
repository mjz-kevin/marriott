package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.StyleRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.core.extensions.separateEachCharacter

/**
 * A room number toggle item that displays text and a toggle to hide or show the text.
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckqn0novya96801xep6gi5xm3/play
 *
 * @param header - the title before the room number
 * @param roomNumber - the room number or name
 * @param isRoomNumberObscured - the initial value if the room number should be obscured.
 * @param isCellVisible - if the background cell should be visible
 * @param isDividerVisible - if the horizontal divider should be visible
 * @param textStyle - the style res for the text
 * @param action - the room number toggle
 */
data class RoomNumberToggleItem(
        val header: String,
        val roomNumber: String,
        val isRoomNumberObscured: Boolean = true,
        val isCellVisible: Boolean = false,
        val isDividerVisible: Boolean = false,
        @StyleRes val textStyle: Int = R.style.Text_SubTitle_Small,
        val action: RoomNumberToggleItemActions? = null
) : GenericItem() {

    private val roomNumberContentDescription: String
        get() = "$header ${
            if (roomNumber.isNumeric()) {
                roomNumber.separateEachCharacter()
            } else {
                roomNumber
            }
        }"
    private val toggleContentDescription: Int
        get() = if (isNumberTextObscured.value == true) {
            R.string.TRIPS_STAY_ROOM_NUMBER_SHOW_BUTTON_ACCESSIBILITY_TEXT
        } else {
            R.string.TRIPS_STAY_ROOM_NUMBER_HIDE_BUTTON_ACCESSIBILITY_TEXT
        }

    private val itemContentDescription: String?
        get() = if (isNumberTextObscured.value == true) {
            null
        } else {
            roomNumberContentDescription
        }

    private val roomNumberString: String
        get() = if (isNumberTextObscured.value == true) {
            "•".repeat(roomNumber.length)
        } else {
            roomNumber
        }

    private val _isNumberTextObscured = MutableLiveData<Boolean>().apply { value = isRoomNumberObscured }
    val isNumberTextObscured: LiveData<Boolean> = _isNumberTextObscured

    private val _numberTextToDisplay = MutableLiveData<String>().apply {
        value = roomNumberString
    }
    val numberTextToDisplay: LiveData<String> = _numberTextToDisplay

    private val _contentDescription = MutableLiveData<String>().apply { value = itemContentDescription }
    val contentDescription: LiveData<String> = _contentDescription

    private val _contentDescriptionToggle = MutableLiveData<Int>().apply { value = toggleContentDescription }
    val contentDescriptionToggle: LiveData<Int> = _contentDescriptionToggle

    override fun getLayoutId() = R.layout.trips_layout_room_number_toggle_item

    override fun getItemActionCallback(): GenericItemActionCallback? = action

    /**
     * Called when the toggle is clicked.
     * - Sets the content description to Section and Toggle Button based on Hide/Show status.
     * - Sets the number text based on Hide/Show
     */
    fun onHideOrShowClicked() {
        val isRoomNumberVisible = isNumberTextObscured.value?.not().getOrFalse()
        _isNumberTextObscured.value = isRoomNumberVisible
        _numberTextToDisplay.value = roomNumberString
        _contentDescription.value = itemContentDescription
        _contentDescriptionToggle.value = toggleContentDescription

        action?.onRoomNumberToggle(isRoomNumberVisible)
    }

}

interface RoomNumberToggleItemActions : GenericItemActionCallback {
    fun onRoomNumberToggle(isHidden: Boolean)
}
