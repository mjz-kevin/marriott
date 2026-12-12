package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

/**
 * Test for the Taxes and Fees Toggle Item
 */
class TaxesAndFeesToggleItemTest {

    private val contentResolver = mockk<MRTContentResolver>(relaxed = true)

    private fun mockContentResolver() {
        every {
            contentResolver.getString(R.string.SELECTED_STATE_ADA)
        } returns "Selected"

        every {
            contentResolver.getString(R.string.UNSELECTED_STATE_ADA)
        } returns "Unselected"

        every {
            contentResolver.getString(R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL)
        } returns "Include Taxes & Fees"
    }

    @Test
    fun `initial state check & correct layout`() {
        mockContentResolver()

        val item = TaxesAndFeesToggleItem(
            isFullPrice = true,
            contentResolver = contentResolver
        )

        item.currentState isEqualTo TaxesAndFeesToggleState(
            isFullPrice = true,
            contentDescription = "Selected,Include Taxes & Fees"
        )
    }

    @Test
    fun `toggle full price to off and back on`() {
        mockContentResolver()

        val item = TaxesAndFeesToggleItem(
            isFullPrice = true,
            contentResolver = contentResolver
        )

        val capturedIntents = mutableListOf<RateListIntent>()

        item.onToggleChanged { capturedIntents.add(it) }

        item.currentState isEqualTo TaxesAndFeesToggleState(
            isFullPrice = false,
            contentDescription = "Unselected,Include Taxes & Fees"
        )

        capturedIntents.single() isEqualTo RateListIntent.OnTaxesAndFeesToggleChanged(false)

        item.onToggleChanged { capturedIntents.add(it) }

        item.currentState isEqualTo TaxesAndFeesToggleState(
            isFullPrice = true,
            contentDescription = "Selected,Include Taxes & Fees"
        )

        capturedIntents[1] isEqualTo RateListIntent.OnTaxesAndFeesToggleChanged(true)
    }
}
