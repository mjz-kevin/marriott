package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.ui.common.compose.LifeCycleComposeItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Used to track the initialization status of this item's critical content.
 * This is used to determine whether or not all of the critical content on ReviewReservation
 * has been initialized and the screen should be navigable for the user to continue in
 * the booking reservation flow.
 */
abstract class ReviewReservationContentBaseItem<T : Any> : LifeCycleComposeItem<ReviewReservationIntent>() {

    /**
     * Tracks whether or not this item's critical content has been initialized.
     */
    private val initStatusFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)

    /**
     * Used to subscribe to changes to this item's initialization status.
     */
    fun getInitStatusFlow(): StateFlow<Boolean> = initStatusFlow

    /**
     * Updates this item's critical content initialization status.
     */
    protected fun setInitialized(isInit: Boolean) {
        initStatusFlow.value = isInit
    }

    protected var viewState by mutableStateOf(buildInitialState())

    protected abstract fun buildInitialState(): T

    protected fun updateState(updateFunction: T.() -> T) {
        viewState = viewState.updateFunction()
    }
}
