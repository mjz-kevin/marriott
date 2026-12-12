package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.R

/**
 * Rate Types in the desired display order on Rate List
 * https://confluence.marriott.com/display/DBU4/RLM+Redesign%3A+Product+Requirements+Document
 *
 * @param label The label for the section ex. "Offers" / "Standard"
 * @param prioritySectionDisplayOrder Used to highlight a section at the top, if conditions are met.
 *              Standard rates are ONLY prioritized to 0 when the Standard Rates toggle is enabled.
 *              When null, means that section is ordered by lowest rate available.
 */
enum class RateType(
        val label: Int,
        val prioritySectionDisplayOrder: Int? = null
) {
    GROUP(R.string.RATE_TYPE_GROUP_DESCRIPTION_TITLE, PRIORITY_ORDER_ZERO),
    STANDARD(R.string.RATE_TYPE_STANDARD_DESCRIPTION_TITLE, PRIORITY_ORDER_ONE),
    OFFERS(R.string.RATE_TYPE_OFFERS_DESCRIPTION_TITLE, PRIORITY_ORDER_TWO),
    POINTS_MORE(R.string.POINTS_AND_MORE_LABEL, PRIORITY_ORDER_THREE),
    SPECIAL(R.string.RATE_TYPE_SPECIAL_DESCRIPTION_TITLE),
    PREPAY(R.string.RATE_TYPE_PRE_PAY_DESCRIPTION_TITLE),
    PACKAGE(R.string.RATE_TYPE_PACKAGE_DESCRIPTION_TITLE)
}

private const val PRIORITY_ORDER_ZERO = 0
private const val PRIORITY_ORDER_ONE = 1
private const val PRIORITY_ORDER_TWO = 2
private const val PRIORITY_ORDER_THREE = 3
