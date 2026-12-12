package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model

/**
 * Data Class to hold charges and credits header data in the table.
 */
data class PDFChargesAndCreditsTableHeaderItem(val dividerRequired: Boolean) : PDFBaseItem(
        PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_HEADER
)
