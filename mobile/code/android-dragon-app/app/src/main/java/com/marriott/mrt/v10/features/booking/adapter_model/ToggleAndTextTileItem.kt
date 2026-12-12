package com.marriott.mrt.v10.features.booking.adapter_model

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.databinding.PlatformItemToggleAndTextTile10Binding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A two label and SwitchView for a selectable filter.
 */
data class ToggleAndTextTileItem(
        @StringRes val labelResId: Int = R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL,
        val initialState: Boolean = false,
        val roomTypesText: String,
        val hideToggle: Boolean = false,
        val contentResolver: MRTContentResolver,
        private val actions: ToggleAndTextTileActions,
) : GenericItem() {

    val accessibilityManager = MainApplication.getInstance().getSystemService(
            Context.ACCESSIBILITY_SERVICE
    ) as AccessibilityManager

    private val _isChecked = MutableLiveData<Boolean>().apply { value = initialState }
    val isChecked: LiveData<Boolean> = _isChecked

    private var userTriggeredChange = false

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as PlatformItemToggleAndTextTile10Binding).listToggleLayout.let { view ->
            if (accessibilityManager.isEnabled) {
                isChecked.observe(this) {
                    lifecycleScope.launch {
                        // avoids announcing on the initial screen loading and on screen refresh.
                        if (!userTriggeredChange) {
                            return@launch
                        }
                        // work around for handling RLM tab label + Toggle label
                        delay(500)
                        // announcing before updating contentDescription to avoid interruption
                        view.announceForAccessibility(getToggleContentDescription())
                        view.contentDescription = getToggleContentDescription()
                        userTriggeredChange = false
                    }
                }
            }
        }
    }

    override fun getLayoutId() = R.layout.platform_item_toggle_and_text_tile_10
    override fun getItemActionCallback() = actions

    /**
     * Callback invoked when the state of the toggle has been changed.
     */
    fun onToggleChanged() {
        isChecked.value?.let {
            userTriggeredChange = true
            _isChecked.value = !it
            actions.onToggleChanged(!it)
        }
    }

    /**
     * Function to update the toggle state.
     * ex: We need to update all the fullPrice toggles on RoomRates screen when one is updated
     */
    fun setToggle(enabled: Boolean) {
        _isChecked.value = enabled
    }

    fun getToggleContentDescription(): String = isChecked.value?.let {
        StringBuilder().apply {
            append(
                    contentResolver.getString(
                            if (it) {
                                R.string.SELECTED_STATE_ADA
                            } else {
                                R.string.UNSELECTED_STATE_ADA
                            }
                    )
            )
            append(contentResolver.getString(labelResId))
        }.toString()
    }.orEmpty()
}

interface ToggleAndTextTileActions : GenericItemActionCallback {
    fun onToggleChanged(isChecked: Boolean)
}
