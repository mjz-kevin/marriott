package com.marriott.mrt.v10.core.util.payments

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.util.payments.CreditCardType.Companion.getCreditCardTypeFromNumber

/**
 * Enum class defining the support payment credit card codes, logos, and descriptions.
 * @param code - identifying code for card type
 * @param dttCode - identifying code for card type from DTT UXL products call
 * @param logoRes - resource for card logo
 * @param cardName - name for the card, used for ADA
 * @param identifyingPattern - regex used to identify the card type based on card number
 *
 * Note - [identifyingPattern] is provided for credit card types with known IIN's (issuer identification number)
 *
 * Note - the below list of card types is ordered to have types with more specific [identifyingPattern]s below types with more generic [identifyingPattern]s.
 * This ordering is implicitly used by [getCreditCardTypeFromNumber] to try and match against more specific [identifyingPattern]s first.
 */
enum class CreditCardType(
        val code: String?,
        val dttCode: String?,
        @DrawableRes val logoRes: Int,
        @StringRes val cardName: Int,
        val identifyingPattern: String? = null
) {
    AMERICAN_EXPRESS(
            code = "A",
            dttCode = "AMERICAN_EXPRESS",
            logoRes = R.drawable.ic_card_art_american_express_10,
            cardName = R.string.AMERICAN_EXPRESS_CARD_ADA,
            identifyingPattern = "^3[47][0-9]{0,13}$" // https://www.americanexpress.com/content/dam/amex/hk/en/staticassets/merchant/pdf/support-and-services/useful-information-and-downloads/GuidetoCheckingCardFaces.pdf
    ),
    DISCOVER(
            code = "R",
            dttCode = "DISCOVER_CARD",
            logoRes = R.drawable.ic_card_art_discover_10,
            cardName = R.string.DISCOVER_CARD_ADA,
            identifyingPattern = "^6[0-9]{0,15}$" // https://www.discoverglobalnetwork.com/content/dam/discover/en_us/dgn/docs/card-identification-features.pdf
    ),
    MASTERCARD(
            code = "M",
            dttCode = "MASTER_CARD",
            logoRes = R.drawable.ic_card_art_mastercard_10,
            cardName = R.string.MASTERCARD_ADA,
            identifyingPattern = "^5[1-5][0-9]{0,14}$" // https://en.wikipedia.org/wiki/Payment_card_number
    ),
    VISA(
            code = "V",
            dttCode = "VISA",
            logoRes = R.drawable.ic_card_art_visa_10,
            cardName = R.string.VISA_CARD_ADA,
            identifyingPattern = "^4[0-9]{0,15}$" // https://en.wikipedia.org/wiki/Payment_card_number
    ),
    DINERS_CLUB(
            code = "D",
            dttCode = "DINERS_CLUB",
            logoRes = R.drawable.ic_card_art_diners_club_10,
            cardName = R.string.DINERS_CLUB_CARD_ADA,
            identifyingPattern = "^(?:30|36|38|39)[0-9]{0,14}" // https://www.discoverglobalnetwork.com/content/dam/discover/en_us/dgn/docs/card-identification-features.pdf
    ),
    CHINA_UNIONPAY(
            code = "UP",
            dttCode = "UNION_PAY",
            logoRes = R.drawable.ic_card_art_unionpay_10,
            cardName = R.string.CHINA_UNIONPAY_CARD_ADA,
            identifyingPattern = "^62[0-9]{0,14}" // https://www.discoverglobalnetwork.com/content/dam/discover/en_us/dgn/docs/card-identification-features.pdf
    ),
    CARTE_BLANCHE(
            code = "C",
            dttCode = null,
            logoRes = R.drawable.ic_card_art_carte_blanche_10,
            cardName = R.string.CARTE_BLANCHE_CARD_ADA
    ),
    ENROUTE(
            code = "E",
            dttCode = null,
            logoRes = R.drawable.ic_card_art_enroute_10,
            cardName = R.string.ENROUTE_CARD_ADA
    ),
    JAPANESE_CREDIT_BUREAU(
            code = "J",
            dttCode = "JAPAN_CREDIT_BUREAU",
            logoRes = R.drawable.ic_card_art_jcb_10,
            cardName = R.string.JAPANESE_CREDIT_BUREAU_CARD_ADA
    ),
    AIR_PLUS(
            code = "P",
            dttCode = null,
            logoRes = R.drawable.ic_card_art_airplus_10,
            cardName = R.string.AIRPLUS_CARD_ADA
    ),
    MARRIOTT_REWARDS_VISA(
            code = "MR",
            dttCode = null,
            logoRes = R.drawable.ic_card_art_marriott_visa_10,
            cardName = R.string.MARRIOTT_REWARD_VISA_CARD_ADA
    ),
    UNKNOWN(
            code = null,
            dttCode = null,
            logoRes = R.drawable.ic_card_art_unidentified_card_10,
            cardName = R.string.UNKNOWN_CARD_ADA
    );

    companion object {

        /**
         * Returns the [CreditCardType] with a matching code. This checks both [code] and [dttCode]
         * to see if there is a match to support existing BAU and new DTT UXL.
         * Defaults to [UNKNOWN] if no matches are found or if the code is null.
         */
        fun getCreditCardTypeFromCode(code: String?): CreditCardType =
                code?.let {
                    entries.firstOrNull {
                        it.code == code || it.dttCode == code
                    }
                } ?: UNKNOWN

        /**
         * Returns the [CreditCardType] corresponding to the provided number, matching against the card type identifying pattern.
         * Defaults to [UNKNOWN] if no match is found.
         */
        fun getCreditCardTypeFromNumber(number: String): CreditCardType {
            // match against regex
            return number.filterNot { it.isWhitespace() }.let { cardNumber ->
                entries.lastOrNull { cardType ->
                    cardType.identifyingPattern?.let { pattern ->
                        Regex(pattern).containsMatchIn(cardNumber)
                    } ?: false
                } ?: UNKNOWN
            }
        }

        /**
         * Returns the appropriate logo drawable resource ID given the credit card code.
         * @param code: credit card code (ex. "A" -> logo resource for American Express)
         */
        private fun getLogoResFromCode(code: String?): Int =
                getCreditCardTypeFromCode(code).logoRes.getOrDefault(R.drawable.alternate_card)

        /**
         * Returns the appropriate logo drawable resource ID given the credit card code.
         * If the card is CoBrand we have to use a separate icon.
         * ex. "A" -> R.drawable.card_art_american_express
         */
        fun getLogoResConsideringCoBrand(code: String?, isCoBrand: Boolean?) =
                if (isCoBrand == true) {
                    R.drawable.ic_card_art_cobrand_10
                } else {
                    getLogoResFromCode(code)
                }

        /**
         * Returns the appropriate card name string resource ID given the credit card code.
         * ex. "A" -> R.string.american_express_card_ada
         */
        fun getCardNameFromCode(code: String?): Int = getCreditCardTypeFromCode(code).cardName
    }
}
