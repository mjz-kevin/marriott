package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model

/**
 *  An abstract super class for all the data classes representing PDF items.
 */
abstract class PDFBaseItem(
        open val itemType: PDFItemType
)

enum class PDFItemType {
    PDF_ITEM_TYPE_HEADER,
    PDF_ITEM_TYPE_FOOTER,
    PDF_ITEM_TYPE_SUMMARY_TITLE,
    PDF_ITEM_TYPE_GUEST_INFO,
    PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_HEADER,
    PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_CONTENT,
    PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_TOTAL_CONTENT,
    PDF_ITEM_TYPE_IMPORTANT_INFO
}
