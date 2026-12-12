package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.separateEachCharacter
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.SharedKeyDependencyProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * A SharedKey Active card in Trips that contains text, room number and CTA's applicable to this SharedKey.
 *
 * @param sharedKeyToken - shared key token for the active card
 * @param confirmationNumber - the trip's confirmation number
 * @param startDate the trip's start dates.
 * @param endDate the trip's end date
 * @param roomNumber of the shared mobile key.
 * @param isRoomNumberHidden whether the room number should be displayed/hidden.
 * @param propertyCode the property code where the key is shared
 * @param displayShowYourId whether Show Yor Id option should be displayed.
 * @param provider the data provider for displaying the tile
 * @param actions the callback actions supported by this item.
 */
data class LazySharedKeyActiveCardItem(
        private val sharedKeyToken: String,
        private val confirmationNumber: String,
        private val startDate: String,
        private val endDate: String,
        private val roomNumber: String?,
        private val isRoomNumberHidden: Boolean,
        private val propertyCode: String,
        private val displayShowYourId: Boolean = false,
        private val provider: SharedKeyDependencyProvider,
        private val actions: SharedKeyActiveCardItemActions
) : MarriottStateGenericItem<SharedKeyActiveCardState>(), SharedKeyDependencyProvider by provider {

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launchWhenResumed {
            async { loadPropertyInfo() }
            async { loadRoomVisibility(sharedKeyToken) }
        }
    }

    override fun hashCode(): Int {
        var result = sharedKeyToken.hashCode()
        result = 31 * result + confirmationNumber.hashCode()
        result = 31 * result + startDate.hashCode()
        result = 31 * result + endDate.hashCode()
        result = 31 * result + roomNumber.hashCode()
        result = 31 * result + propertyCode.hashCode()
        result = 31 * result + displayShowYourId.hashCode()
        result = 31 * result + provider.hashCode()
        result = 31 * result + actions.hashCode()
        return result
    }

    override fun getLayoutId(): Int = R.layout.nomad_list_item_shared_key_active_card_trips
    override fun getItemActionCallback(): SharedKeyActiveCardItemActions = actions
    override fun equals(other: Any?): Boolean {
        return other is LazySharedKeyActiveCardItem &&
                other.confirmationNumber == this.confirmationNumber &&
                other.startDate == this.startDate &&
                other.endDate == this.endDate &&
                other.displayShowYourId == this.displayShowYourId &&
                other.sharedKeyToken == this.sharedKeyToken &&
                other.roomNumber == this.roomNumber &&
                other.propertyCode == this.propertyCode
    }

    override fun buildInitialState() = SharedKeyActiveCardState(
            confirmationNumber = this.confirmationNumber,
            sharedKeyToken = this.sharedKeyToken,
            roomNumber = this.roomNumber,
            isRoomNumberHidden = this.isRoomNumberHidden,
            displayShowYourId = this.displayShowYourId,
            propertyCode = this.propertyCode,
            dateString = dateResolver.stayDateFormatter(startDate, endDate),
            confirmationNumberContentDescription = contentResolver.getString(
                    R.string.RESERVATION_NUMBER_SHORT_FORMAT,
                    confirmationNumber.separateEachCharacter()
            )
    )

    fun onSharedKeyRoomNumberVisibilityToggled(confirmationNumber: String, isVisible: Boolean) {
        lifecycleScope.launchWhenResumed {
            sharedKeyRepository.setSharedKeyRoomVisibility(sharedKeyToken, isVisible)
        }

        updateState {
            copy(isRoomNumberHidden = isVisible)
        }
    }

    private suspend fun loadPropertyInfo() =
            propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty()
                    .filterTerminalValues()
                    .first().value()?.let { propertyInfoModel ->
                        updateState {
                            copy(
                                    propertyName = propertyInfoModel.propertyName,
                                    brandCode = propertyInfoModel.brandCode.orEmpty()
                            )
                        }
                    }

    private suspend fun loadRoomVisibility(sharedKeyToken: String) =
            sharedKeyRepository.recipientSharedKeyRoomVisibilityFlow(sharedKeyToken).filterNotNull().collect {
                updateState {
                    copy(
                            isRoomNumberHidden = it
                    )
                }
            }

}

interface SharedKeyActiveCardItemActions : GenericItemActionCallback {
    fun onSharedKeyShowIdInfoClicked(brandCode: String)
    fun onSharedKeyClicked(confirmationNumber: String, sharedKeyToken: String)
    fun onSharedKeyHotelDetailsClicked(propertyCode: String)
}

/**
 * State for the Shared Key Active Card Item
 */
data class SharedKeyActiveCardState(
        val confirmationNumber: String,
        val sharedKeyToken: String,
        val roomNumber: String?,
        val isRoomNumberHidden: Boolean,
        val displayShowYourId: Boolean,
        val dateString: String,
        val propertyCode: String,
        val propertyName: String? = null,
        val brandCode: String? = null,
        val confirmationNumberContentDescription: String
)
