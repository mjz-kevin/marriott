package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.TaxesAndFeesToggleItemView
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

class TaxesAndFeesToggleItem(
    private val isFullPrice: Boolean,
    private val contentResolver: MRTContentResolver
) : RateListComposeItem {

    private fun buildInitialState(): TaxesAndFeesToggleState = TaxesAndFeesToggleState(
        isFullPrice = isFullPrice,
        contentDescription = getToggleContentDescription(isFullPrice)
    )

    private var uiState by mutableStateOf(buildInitialState())

    val currentState: TaxesAndFeesToggleState get() = uiState

    @Composable
    override fun Content(processIntent: (RateListIntent) -> Unit) {
        TaxesAndFeesToggleItemView(
            isFullPrice = uiState.isFullPrice,
            modifier = Modifier,
            onToggleChanged = { onToggleChanged(processIntent) }
        )
    }

    /**
     * Callback invoked when the state of the toggle has been changed.
     */
    fun onToggleChanged(processIntent: (RateListIntent) -> Unit) {
        val newState: Boolean = uiState.isFullPrice?.not().getOrTrue()
        uiState = uiState.copy(
            isFullPrice = newState,
            contentDescription = getToggleContentDescription(newState)
        )

        processIntent(RateListIntent.OnTaxesAndFeesToggleChanged(newState))
    }

    /**
     * method used to get read out the state and text of
     * the switch
     */
    private fun getToggleContentDescription(isFullPrice: Boolean): String =
        StringBuilder().apply {
            append(
                contentResolver.getString(
                    if (isFullPrice) {
                        R.string.SELECTED_STATE_ADA
                    } else {
                        R.string.UNSELECTED_STATE_ADA
                    }
                )
            )
            append(",")
            append(contentResolver.getString(R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL))
        }.toString()
}

data class TaxesAndFeesToggleState(
    val isFullPrice: Boolean? = null, // making this null by default so we can wait to show on UI while still loading the initial value
    val contentDescription: String
)
