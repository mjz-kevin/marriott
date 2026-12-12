package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class ReservationDetailsStayInformationItem(
        val message: Message? = null,
        val isModifiable: Boolean,
        val numberOfNights: String,
        val roomDescription: String,
        val reservationDetailsNumberOfRoomsText: String,
        private val actions: ReservationDetailsStayInformationActions
) : GenericItem() {

    val messageHeader: String?
        get() = message?.headerText

    val messageBody: String?
        get() = message?.bodyText

    val showMessage: Boolean
        get() = !messageHeader.isNullOrEmpty() || !messageBody.isNullOrEmpty()

    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_stay_information_10
    override fun getItemActionCallback(): GenericItemActionCallback = actions

    data class Message(val headerText: String?, val bodyText: String?)
}

interface ReservationDetailsStayInformationActions : GenericItemActionCallback {
    fun onModifyClicked()
}
