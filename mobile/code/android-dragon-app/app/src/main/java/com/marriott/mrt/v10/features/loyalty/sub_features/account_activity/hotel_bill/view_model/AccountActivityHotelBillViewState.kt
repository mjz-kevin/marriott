package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model

import com.marriott.mrt.v10.core.persistence.models.folio.FolioModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view.AccountActivityHotelBillDateSection
import com.marriott.mrt.v10.model.property.PropertyInfoModel

data class AccountActivityHotelBillViewState(
        val title: String = "",
        val address: String = "",
        val phone: String? = "",
        val guestAddress: String = "",
        val checkInDate: String = "",
        val checkOutDate: String = "",
        val roomNumber: String = "",
        val guestNumber: String = "",
        val memberNumber: String = "",
        val groupNumber: String = "",
        val brandCode: String? = null,
        val checkInDateContentDescription: String = "",
        val checkOutDateContentDescription: String = "",
        val roomNumberContentDescription: String = "",
        val guestNumberContentDescription: String = "",
        val memberNumberContentDescription: String = "",
        val groupNumberContentDescription: String = "",
        val showReferenceNumber: Boolean = false,
        val currencySymbol: String = "",
        val totalBalance: String? = null,
        val totalCharges: String? = null,
        val hotelBillList: List<AccountActivityHotelBillDateSection> = listOf(),
        val propertyInfoModel: PropertyInfoModel? = null,
        val folioModel: FolioModel? = null
)
