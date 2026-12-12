package com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model

import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviateNumber
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalytics
import kotlinx.coroutines.launch

/**
 * Represents a room upgrade card with image, room description and rate difference
 *
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalts7cl016z01zp36e9eqmj/play
 */
data class RoomUpgradeCardItem(
        val model: RoomUpgradeModel,
        private val contentResolver: MRTContentResolver,
        private val actions: RoomUpgradeCardActions,
        private val cardPosition: Int,
        private val analytics: RoomUpgradeAnalytics?,
        private val trackingPageName: String? = null,
        val applyHorizontalMargin: Boolean = false
) : MarriottStateGenericItem<RoomUpgradeCardState>() {

    companion object {
        const val UPGRADE_OPTIONS_CARD_HORIZONTAL_MARGIN = 32
    }

    private val rateDifference = model.rateDifference
                    ?.let { contentResolver.abbreviateNumber(it.toString()) }

    /**
     * Returns the rate difference, formatted with NO decimal places, and abbreviates.
     * ex. "+1.5k"
     */
    val formattedRateDifference: String = "+$rateDifference"

    /**
     * Returns the currency per night label text
     * ex. "USD/Night"
     */
    val formattedCurrencyDescription = contentResolver.getString(
            R.string.CURRENCY_PER_NIGHT_SHORT,
            model.rate.originCurrency
    )

    /**
     * Returns the Additional USD(ex. 588) content description
     * ex. "Additional 588 USD per night"
     */
    private val formattedRateContentDescription: String =
            rateDifference?.let {
                contentResolver.getString(
                        R.string.CURRENCY_PER_NIGHT_ADA,
                        it,
                        model.rate.originCurrency
                )
            }.orEmpty()

    /**
     * Returns the image URL for the room.
     * TODO: APP-22358 - URL should be nullable and handled on fallback / placeholder image
     */
    val imageUrl: String = model.imageURL // TODO: this should be null AND then handled on with fallback / placeholder image

    /**
     * Returns the room upgrade description, used as the primary label text for the card.
     */
    val description: String = model.description

    /**
     * Returns horizontalMargin to be applied based on whether the caller needs
     * to apply margin for this card item
     */
    val horizontalMargin: Int =
            if (applyHorizontalMargin) UPGRADE_OPTIONS_CARD_HORIZONTAL_MARGIN.px() else 0

    val cardContentDescription = mutableListOf(
            description,
            formattedRateContentDescription
    ).joinToString()

    val upgradeButtonContentDescription = mutableListOf(
            formattedRateContentDescription,
            contentResolver.getString(R.string.ROOM_UPGRADE_BUTTON_LABEL)
    ).joinToString()

    override fun getLayoutId() = R.layout.upsell_list_item_room_upgrade_card

    override fun buildInitialState() = RoomUpgradeCardState(model = model)

    override fun getItemId() = model.description.hashCode()

    /**
     * Called when the user clicks on the room photo of the Room Upgrade option.
     * Should open the image in full screen.
     */
    fun onRoomUpgradeImageClicked() {
        actions.onRoomUpgradeImageClicked(model.roomType, imageUrl, model.propertyCode, model.propertyName)
    }

    /**
     * Called when the user clicks on the room photo of the Room Upgrade option.
     * Should open the image in full screen.
     */
    fun onRoomUpgradeDetailsClicked() {
        actions.onRoomUpgradeDetailsClicked(model.propertyCode, model.roomType)
    }

    /**
     * Called when the user clicks on the "Upgrade" button of the room upgrade card.
     */
    fun onRoomUpgradeButtonClicked() {
        updateProcessingState(isProcessing = true)
        val positionForAnalyticsReporting = cardPosition + 1
        analytics?.trackClick(
                upsellCardAnalyticsInfo = "Card $positionForAnalyticsReporting|$description",
                cardPositionInList = positionForAnalyticsReporting,
                propertyCode = model.propertyCode,
                pageName = trackingPageName
        )
        actions.onRoomUpgradeButtonClicked(model, positionForAnalyticsReporting)
    }

    /**
     * Update the processing state
     *
     * Note: setting the launch coroutine here because this method is called from both main thread and IO.
     *
     * @param isProcessing true if processing should shown on button false if not processing
     */
    fun updateProcessingState(isProcessing: Boolean) = lifecycleScope.launch {
        updateState {
            copy(
                    isProcessing = isProcessing
            )
        }
    }
}

interface RoomUpgradeCardActions : GenericItemActionCallback {
    fun onRoomUpgradeButtonClicked(model: RoomUpgradeModel, cardPosition: Int)
    fun onRoomUpgradeImageClicked(roomType: String, imageURL: String, propertyCode: String, propertyName: String)
    fun onRoomUpgradeDetailsClicked(propertyCode: String, roomType: String)
}

data class RoomUpgradeCardState(
        val model: RoomUpgradeModel,
        val isProcessing: Boolean = false
)
