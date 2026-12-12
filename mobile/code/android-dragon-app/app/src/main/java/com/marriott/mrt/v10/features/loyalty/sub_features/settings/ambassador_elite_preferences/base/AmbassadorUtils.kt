package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.ValidationUtils

private const val SUMMARY_ELLIPSIS = "..."
private const val SUMMARY_TXT_LENGTH = 40
private const val SUMMARY_FIELDS_SHOW_COUNT = 4
private const val SUMMARY_FIELD_SEPARATOR = ", "

/**
 * Summary spec is as follows:
 * Summarize 1st four fields
 * 40 character max
 * Truncate last field
 * If summary exceeds 40 char and 4 fields, use ellipses to indicate additional fields
 */
fun composeBodyText(bodyText: MutableList<String?>) =
        if (bodyText.size > SUMMARY_FIELDS_SHOW_COUNT) {
            bodyText.dropLast(bodyText.size - SUMMARY_FIELDS_SHOW_COUNT)
                    .filterNot { it.isNullOrEmpty() }
                    .joinToString(SUMMARY_FIELD_SEPARATOR)
                    .let {
                        if (it.length > SUMMARY_TXT_LENGTH) {
                            it.take(SUMMARY_TXT_LENGTH).plus(SUMMARY_ELLIPSIS)
                        } else {
                            it.plus(SUMMARY_ELLIPSIS)
                        }
                    }
        } else {
            bodyText.filterNot { it.isNullOrEmpty() }
                    .joinToString(SUMMARY_FIELD_SEPARATOR)
                    .let {
                        if (it.length > SUMMARY_TXT_LENGTH) {
                            it.take(SUMMARY_TXT_LENGTH).plus(SUMMARY_ELLIPSIS)
                        } else {
                            it
                        }
                    }
        }

fun isNameValidForOptionalField(name: String): Boolean =
        (ValidationUtils.isInputValid(name, ValidationUtils.REGEX_NAME_VALIDATION) && name.length >= 2 && name.length <= 25) || name.isEmpty()

/**
 * Function to return error Resource Id based on error validation criteria
 */
fun nameValidationErrorResourceId(name: String): Int =
        when {
            name.length == 1 && ValidationUtils.isInputValid(name, ValidationUtils.REGEX_NAME_VALIDATION) -> R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_MINIMUM_CHAR_ERROR
            ValidationUtils.isInputValid(
                    name,
                    ValidationUtils.REGEX_NAME_VALIDATION
            ).not() -> R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_ERROR

            else -> R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_PREFERRED_ERROR
        }
