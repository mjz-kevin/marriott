package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import java.util.regex.Pattern

/**
 * Utility class to validate user inputs.
 */
object ValidationUtils {

    /**
     * Following Email Regex accepts following characters: A-Z , a-z ,0-9 and special characters :
     * .,-,_ . White space is not accepted.
     * <p>
     * It supports general domains like .com,.gov.,.info,edu,and .co.in,
     */
    private const val REGEX_EMAIL_ADDRESS =
            "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)])"

    const val REGEX_NAME_VALIDATION = "[a-zA-Z .'-]+"

    const val REGEX_WISHLIST_NAME_VALIDATION = "[a-zA-Z0-9 ,'-]+"

    const val REGEX_PASSWORD_VALIDATION = "[a-zA-Z0-9\$!#&@?%=_-]+"

    /**
     * Determines if the [input] string is valid based on the [regexExpression].
     */
    fun isInputValid(input: String, regexExpression: String): Boolean {
        val pattern = Pattern.compile(regexExpression, Pattern.CASE_INSENSITIVE)
        return (
                regexExpression.isNotEmpty() &&
                        input.isNotEmpty() &&
                        pattern.matcher(input).matches()
                )
    }

    /**
     * Determines if the [list] of input strings are from Latin-Script languages only.
     */
    fun isInputsLatinScript(list: List<String>): Boolean =
            list.filter { it.isNotBlank() }
                    .all { !isChineseInput(it) && !isJapaneseInput(it) && !isKoreanInput(it) }

    /**
     * if the emailString is null or empty, assume it isn't valid
     */
    fun isEmailValidFormat(emailString: String?): Boolean =
            if (emailString?.isBlank() == true) {
                false
            } else {
                Pattern.compile(REGEX_EMAIL_ADDRESS, Pattern.CASE_INSENSITIVE)
                        .matcher(emailString.orEmpty()).matches()
            }

    /**
     * Determines if any of the unicode blocks in [str] represent simplified Chinese,
     * which is the only version of Chinese currently supported in the app.
     */
    fun isChineseInput(str: String): Boolean {
        if (str.isNotEmpty()) {
            for (ch in str.toCharArray()) {
                when (Character.UnicodeBlock.of(ch)) {
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS,
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A,
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B,
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_C,
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_D,
                    Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS,
                    Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS_SUPPLEMENT,
                    -> return true
                }
            }
        }
        return false
    }

    /**
     * Determines if any of the unicode blocks in [str] represent Japanese.
     */
    fun isJapaneseInput(str: String): Boolean {
        if (str.isNotEmpty()) {
            for (ch in str.toCharArray()) {
                when (Character.UnicodeBlock.of(ch)) {
                    Character.UnicodeBlock.HIRAGANA,
                    Character.UnicodeBlock.KATAKANA,
                    Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                    -> return true
                }
            }
        }
        return false
    }

    /**
     * Determines if any of the unicode blocks in [str] represent Korean.
     */
    fun isKoreanInput(str: String): Boolean {
        if (str.isNotEmpty()) {
            for (ch in str.toCharArray()) {
                when (Character.UnicodeBlock.of(ch)) {
                    Character.UnicodeBlock.HANGUL_JAMO,
                    Character.UnicodeBlock.HANGUL_JAMO_EXTENDED_A,
                    Character.UnicodeBlock.HANGUL_JAMO_EXTENDED_B,
                    Character.UnicodeBlock.HANGUL_COMPATIBILITY_JAMO,
                    Character.UnicodeBlock.HANGUL_SYLLABLES -> return true
                }
            }
        }
        return false
    }

    fun extractPasswordRules(rules: Rules?): ArrayList<String> {
        val rulesList = ArrayList<String>()
        rules?.let {
            rulesList.add(it.characterRequirement)
            rulesList.add(it.lowerCaseRequirement)
            rulesList.add(it.upperCaseRequirement)
            rulesList.add(it.specialCharacterRequirement)
        }
        return rulesList
    }

    /**
     * Checks if the index of the dropdown selection is within a valid range.
     */
    internal fun isDropdownSelectionValid(index: Int, numOptions: Int): Boolean =
            index in 0 until numOptions

    /**
     * Validates password string if the set of rules are followed or not. If the Rule is satisfied,
     * then respective passwordCriteriaMatchIcon is set as ic_password_criteria_match_valid_10 or
     * else ic_password_criteria_match_invalid_10 will be set and the callback with the updated list
     * and isValid is invoked
     * @param password - User enterd text for password field
     * @param passwordRuleListWrapper - wrapper of the passwordRuleList
     * @param callback - callback method
     */
    fun validatePassword(
            password: String,
            passwordRuleListWrapper: PasswordRulesListWrapper,
            callback: (PasswordRulesListWrapper, Boolean) -> Unit
    ) {
        var isValid = true
        val list = passwordRuleListWrapper.passwordRulesList.map { it.copy() }

        if (list.isEmpty()) {
            isValid = false
            callback.invoke(PasswordRulesListWrapper(list), isValid)
        }
        list.getOrNull(0).let {
            if (password.isValidPasswordLength()) {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_valid_10
            } else {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_invalid_10
                isValid = false
            }
        }

        list.getOrNull(1).let {
            if (password.isPasswordHasLowerCase()) {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_valid_10
            } else {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_invalid_10
                isValid = false
            }
        }

        list.getOrNull(2).let {
            if (password.isPasswordHasUpperCase()) {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_valid_10
            } else {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_invalid_10
                isValid = false
            }
        }

        list.getOrNull(3).let {
            if (password.isPasswordHasNumberOrAcceptableChar()) {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_valid_10
            } else {
                it?.passwordCriteriaMatchIcon = R.drawable.ic_password_criteria_match_invalid_10
                isValid = false
            }
        }

        callback.invoke(PasswordRulesListWrapper(list), isValid)
    }

    /**
     * @return true if all of the provided Strings are null.
     */
    fun allAreNull(vararg strings: String?): Boolean = listOfNotNull(*strings).isEmpty()

    private fun String.isValidPasswordLength(): Boolean = length in 8..20
    private fun String.isPasswordHasUpperCase(): Boolean = contains("[A-Z]".toRegex())
    private fun String.isPasswordHasLowerCase(): Boolean = contains("[a-z]".toRegex())
    private fun String.isPasswordHasNumberOrAcceptableChar(): Boolean =
            isInputValid(this, REGEX_PASSWORD_VALIDATION) &&
                    (contains("[0-9]".toRegex()) || contains("[$!#&@?%=_-]".toRegex()))
}
