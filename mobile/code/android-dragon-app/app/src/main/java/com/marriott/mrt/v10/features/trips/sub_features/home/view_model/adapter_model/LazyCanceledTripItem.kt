package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withStarted
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Canceled Trip item that lazily loads content in.
 */
data class LazyCanceledTripItem(
        private val confirmationNumber: String,
        private val cancellationNumber: String,
        private val startDate: String,
        private val endDate: String,
        private val propertyCode: String,
        private val dependencies: TripDependencyProvider,
        private val actions: CanceledTripItemActions
) : MarriottStateGenericItem<CanceledTripState>(), TripDependencyProvider by dependencies {

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            withStarted {
                launch { loadPropertyInfo() }
            }
        }
    }

    override fun getLayoutId(): Int = R.layout.trips_item_lazy_canceled_trip_10

    override fun getItemActionCallback(): GenericItemActionCallback = actions

    override fun buildInitialState() = CanceledTripState(
        confirmationNumber = confirmationNumber,
        cancellationNumber = cancellationNumber,
        showCancellationNumber = cancellationNumber.isNotEmpty(),
        confirmationNumberContentDescription = confirmationNumber.chunked(1)
                    .joinToString(separator = " "),
        cancellationNumberContentDescription = cancellationNumber.chunked(1)
                    .joinToString(separator = " "),
        reservationDates = dateResolver.stayDateFormatter(
                    startDate = startDate,
                    endDate = endDate,
                    useShortFormat = false
            ),
        propertyCode = propertyCode
    )

    private suspend fun loadPropertyInfo() =
            propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty().filterTerminalValues().distinctUntilChanged()
                    .first().value(false)?.let { propertyInfo ->
                        updateState {
                            copy(
                                    propertyName = propertyInfo.propertyName,
                                    propertyCode = propertyInfo.propertyCode
                            )
                        }
                    }
}

interface CanceledTripItemActions : GenericItemActionCallback {
    fun onBookAgainClicked(propertyCode: String)
}

data class CanceledTripState(
        val confirmationNumber: String,
        val cancellationNumber: String,
        val showCancellationNumber: Boolean,
        val confirmationNumberContentDescription: String,
        val cancellationNumberContentDescription: String,
        val reservationDates: String,
        val propertyCode: String,
        val propertyName: String? = null,
)
