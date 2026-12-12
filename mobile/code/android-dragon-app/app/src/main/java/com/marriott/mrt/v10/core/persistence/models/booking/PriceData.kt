package com.marriott.mrt.v10.core.persistence.models.booking

/**
 * Descriptive label and price parts of a grand total, styled separately in UI.
 * (ex. labelPart = "2间3晚含税总价", pricePart = "¥1,666")
 */
data class GrandTotalLabelParts(
    val labelPart: String,
    val pricePart: String,
)

/**
 * Class for holding and passing price related data. Used in RateList
 * and Rate Details Screens
 *
 * @param basePrice - primary price displayed (can be cash or points)  and the currency symbol
 *              when cash, is the nightly average excluding T&F (ex. $250)
 * @param fullPrice - primary price displayed (can be cash or points) and the currency symbol
 *              when cash, is the nightly average including T&F (ex. $300)
 * @param primaryRateLabel - label displayed next to primary rate on rate details screen CTA section
 *              for mixed redemption rates, contains the cash part (ex. "USD/Night")
 * @param rateLabel - label displayed underneath the rates on rate cards in the rate list page
 *              shows mixed currency (ex. "USD/Night" OR "USD + Points/Stay")
 * @param secondaryRate - used to display mixed currencies, containing the points part (ex. "+ 18,800")
 * @param secondaryRateLabel - label displayed next to secondary rate on rate details screen CTA section
 *              for mixed redemption rates, contains the points part (ex. Points/Stay)
 * @param grandTotal - grand total including T&F (multi-night / multi-room cash-only ONLY)
 * @param grandTotalExclTax - grand total excluding T&F (multi-night / multi-room cash-only ONLY)
 */
data class PriceData(
    val basePrice: String,
    val fullPrice: String?,
    val secondaryRate: String?,
    val rateLabel: String?,
    val primaryRateLabel: String?,
    val secondaryRateLabel: String?,
    val grandTotal: GrandTotalLabelParts?,
    val grandTotalExclTax: GrandTotalLabelParts?,
)
