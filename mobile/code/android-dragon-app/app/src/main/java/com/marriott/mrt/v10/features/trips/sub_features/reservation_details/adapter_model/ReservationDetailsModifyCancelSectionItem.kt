package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.ui.common.views.MListExpandableView

/**
 * Generic item that loads Modify and Cancellation policy and also provide options for Modify,
 * Cancel the reservation and Book Another Room.
 *
 * @property isCancellable If The trip is cancellable.
 * @property isModifiable If the trip is modifiable.
 * @property canBookAnotherRoom If the user can book another room.
 * @property actions The actions to be performed when the links are clicked.
 * @property title the Title for the section.
 * @property modifyPolicyText the ModifyCancelPolicy text.
 * @property showCancelModifyPolicy Whether to show the cancellation and modification policy.
 */
data class ReservationDetailsModifyCancelSectionItem(
        val brandCode: String?,
        val isCancellable: Boolean,
        val isModifiable: Boolean,
        val canBookAnotherRoom: Boolean,
        val actions: ReservationDetailsModifyCancelActions,
        private val title: String,
        private val modifyPolicyText: String,
        val showCancelModifyPolicy: Boolean = true,
) : GenericItem() {

    var modifyCancelPolicyItem: MListExpandableView? =
        if (showCancelModifyPolicy) {
            MListExpandableView(
                title = title,
                subtitle = "",
                description = modifyPolicyText,
                expandedText = R.string.MENU_OPTION_LESS,
                collapsedText = R.string.MENU_OPTION_MORE,
                paddingTop = R.dimen.space_xlarge,
                colorBackground = R.color.content_background
            )
        } else {
            null
        }

    override fun getLayoutId() = R.layout.trips_item_reservation_details_modify_cancel_10

    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10

    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface ReservationDetailsModifyCancelActions : GenericItemActionCallback {
    fun onModifyCancelSectionItemClicked(itemType: ReservationDetailsLinksItemTypes)
}

enum class ReservationDetailsLinksItemTypes {
    BOOK_ANOTHER_ROOM,
    MODIFY_RESERVATION,
    CANCEL_RESERVATION
}
