package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model

import com.marriott.mrt.v10.core.persistence.models.folio.Items

/**
 * Data Class to hold charges and credit items data in the table.
 */
data class PDFChargesAndCreditsTableContentItem(
        val hotelBillItems: MutableList<Items>,
        val dividerRequired: Boolean
) : PDFBaseItem(PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_CONTENT)
