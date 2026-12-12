package com.marriott.mrt.v10.features.booking.common

import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Utility class containing constants and functions related to Rate Type Codes
 */
object RateTypeCode {
    /**
     * Request Rate Types
     */
    const val CODE_STANDARD = "standard"
    const val CODE_PREPAY = "prepay"
    const val CODE_PACKAGES = "packages"
    const val CODE_SPECIAL = "special"
    const val CODE_EXCLUSIVE = "exclusive"
    const val CODE_REDEMPTION = "redemption"
    const val CODE_GROUP = "group"
    const val CODE_CORP = "corp"

    const val CODE_SPECIAL_DTT = "Special"
    const val CODE_STANDARD_DTT = "StandardRates"
    const val CODE_REDEMPTION_DTT = "Redemption"
    const val CODE_PACKAGES_DTT = "Packages"
    const val CODE_PREPAY_DTT = "Prepay"

    /**
     * Cluster Codes
     */
    const val CODE_POINTS = "MW1"
    const val CODE_MRM = "MRM"
    const val CODE_POINTS_SAVERS = "P17"
    const val CASH_AND_POINTS = "39E"
    const val CODE_MRW = "MRW"

    const val CODE_AAA = "AAA"
    const val CODE_GOV = "GOV"
    const val CODE_SENIOR = "S9R"

    /**
     * List of all points redemption links including standard (MW1 & MRW), cash and points (39E)
     * and Points Savers (P17)
     */
    val ALL_REDEMPTION_RATES = listOf(
        CODE_POINTS,
        CODE_POINTS_SAVERS,
        CASH_AND_POINTS,
        CODE_MRW,
        CODE_REDEMPTION
    )

    /**
     * List of standard rates currently MW1 and MRW.
     */
    val POINTS_ONLY_REDEMPTION_RATES = listOf(CODE_POINTS, CODE_MRW)

    /**
     * List of Packages Rates (packages & MRM) used in RLM (v2/queries/products)
     */
    val PACKAGE_RATES = listOf(CODE_PACKAGES, CODE_MRM)

    /**
     * Determines if the rate category is a special category rate
     * (not in standard, prepay, points, or packages)
     */
    fun isSpecialCategory(rateCategoryCode: String?) =
        rateCategoryCode !in listOf(CODE_STANDARD, CODE_PREPAY) &&
            isInPointsOnlyRedemptionRates(rateCategoryCode).not() &&
            rateCategoryCode !in PACKAGE_RATES

    fun isInPointsOnlyRedemptionRates(rateTypeCode: String?) =
        rateTypeCode?.uppercase() in POINTS_ONLY_REDEMPTION_RATES

    fun isInAllRedemptionRates(rateTypeCode: String?) =
        rateTypeCode?.uppercase() in ALL_REDEMPTION_RATES

    /**
     * Removes the trailing " (clusterCode)" suffix from a rate display name, e.g.
     * "IBM CORPORATE RATES (IBM)" -> "IBM CORPORATE RATES".
     *
     * CNAPP-6441: Search Results property cards and Room List tiles must not display the
     * cluster code.
     *
     * The removal is anchored to the rate's own [clusterCode] and is case-insensitive, so
     * parentheses that are part of the name itself are never touched:
     * "Summer Sale (Limited Time)" with clusterCode "IBM" is left unchanged.
     */
    fun stripTrailingClusterCode(displayName: String, clusterCode: String): String {
        val suffix = Regex(
            "\\s*\\(\\s*${Regex.escape(clusterCode)}\\s*\\)\\s*$",
            RegexOption.IGNORE_CASE
        )
        return displayName.replace(suffix, "")
    }

    /**
     * Returns `true` when a separator space must be kept before the "可用" suffix, i.e. when
     * [text] does NOT end with a Chinese character.
     *
     *   "AAA Rate"                 -> "AAA Rate 可用"          (ends with `e`)
     *   "Marriott Employee Rate"   -> "Marriott Employee Rate 可用"
     *   "万豪员工探索房价"          -> "万豪员工探索房价可用"     (ends with `价`)
     *   "限时特惠（周末）"          -> "限时特惠（周末）可用"     (ends with `）`)
     *
     * Used by Search Results property cards and Room List tiles when appending the
     * "可用" suffix to a rate display name.
     */
    fun needsSeparatorSpace(text: String): Boolean {
        val trimmed = text.trimEnd()
        if (trimmed.isEmpty()) return false
        // codePointBefore (instead of last()) so supplementary-plane ideographs (Ext B..F),
        // which are stored as a surrogate pair, are evaluated as a single code point.
        val lastCodePoint = trimmed.codePointBefore(trimmed.length)
        return !isChineseCodePoint(lastCodePoint)
    }

    private const val CJK_SYMBOLS_AND_PUNCTUATION_START = 0x3000
    private const val CJK_SYMBOLS_AND_PUNCTUATION_END = 0x303F
    private const val CJK_IDEOGRAPHS_EXT_A_START = 0x3400
    private const val CJK_IDEOGRAPHS_EXT_A_END = 0x4DBF
    private const val CJK_IDEOGRAPHS_START = 0x4E00
    private const val CJK_IDEOGRAPHS_END = 0x9FFF
    private const val CJK_COMPAT_IDEOGRAPHS_START = 0xF900
    private const val CJK_COMPAT_IDEOGRAPHS_END = 0xFAFF
    private const val CJK_COMPATIBILITY_FORMS_START = 0xFE30
    private const val CJK_COMPATIBILITY_FORMS_END = 0xFE4F
    private const val FULLWIDTH_FORMS_START = 0xFF01
    private const val FULLWIDTH_FORMS_END = 0xFF65
    private const val CJK_IDEOGRAPHS_EXT_B_START = 0x20000
    private const val CJK_IDEOGRAPHS_EXT_B_END = 0x2FA1F

    /**
     * @return true when [codePoint] is a Chinese ideograph or Chinese / full-width punctuation -
     * characters that are never followed by a space in Chinese typography.
     */
    private fun isChineseCodePoint(codePoint: Int): Boolean = when {
        // CJK Symbols and Punctuation（、。「」《》）
        codePoint in CJK_SYMBOLS_AND_PUNCTUATION_START..CJK_SYMBOLS_AND_PUNCTUATION_END -> true
        // CJK Unified Ideographs Extension A
        codePoint in CJK_IDEOGRAPHS_EXT_A_START..CJK_IDEOGRAPHS_EXT_A_END -> true
        // CJK Unified Ideographs (常用汉字)
        codePoint in CJK_IDEOGRAPHS_START..CJK_IDEOGRAPHS_END -> true
        // CJK Compatibility Ideographs
        codePoint in CJK_COMPAT_IDEOGRAPHS_START..CJK_COMPAT_IDEOGRAPHS_END -> true
        // CJK Compatibility Forms
        codePoint in CJK_COMPATIBILITY_FORMS_START..CJK_COMPATIBILITY_FORMS_END -> true
        // Full-width forms（，。（）！）
        codePoint in FULLWIDTH_FORMS_START..FULLWIDTH_FORMS_END -> true
        // CJK Unified Ideographs Extension B..F
        codePoint in CJK_IDEOGRAPHS_EXT_B_START..CJK_IDEOGRAPHS_EXT_B_END -> true
        else -> false
    }

    /**
     * @return the string resource to use for the "<rate name> 可用" label, picking the variant
     * with a separator space only when [displayName] does not end with a Chinese character.
     */
    @StringRes
    fun singleSpecialRateLabelRes(displayName: String): Int =
            if (needsSeparatorSpace(displayName)) {
                R.string.ROOM_TILE_BOTTOM_BANNER_SINGLE_SPECIAL_RATE_LABEL
            } else {
                R.string.ROOM_TILE_BOTTOM_BANNER_SINGLE_SPECIAL_RATE_LABEL_NO_SPACE
            }

    /**
     * This function maps the rate codes returned by the DTT UXL to what we currently
     * have in place for RLM.
     *
     * Mapping logic:
     * If rate code is "StandardRates", return "standard"
     * If rate code is "Redemption", return "redemption"
     * If rate code is "Prepay", return "prepay"
     * If rate code is "Packages", return "packages"
     * If rate code is "Special", return "special"
     * If rate code is empty or rate code is not changed in DTT, return the rate code
     *
     * @param rateCategoryCode the rate code returned by the DTT UXL
     */
    fun mapDTTRatesToRLM(rateCategoryCode: String): String {
        return when (rateCategoryCode) {
            CODE_STANDARD_DTT -> CODE_STANDARD
            CODE_REDEMPTION_DTT -> CODE_REDEMPTION
            CODE_PREPAY_DTT -> CODE_PREPAY
            CODE_PACKAGES_DTT -> CODE_PACKAGES
            CODE_SPECIAL_DTT -> CODE_SPECIAL
            else -> rateCategoryCode
        }
    }
}
