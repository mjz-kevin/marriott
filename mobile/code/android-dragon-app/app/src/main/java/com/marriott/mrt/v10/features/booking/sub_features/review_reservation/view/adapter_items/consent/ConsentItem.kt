package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.consent

import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ConsentType
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

interface ConsentItem : GenericComposeItem<ReviewReservationConsentIntent> {
    val consentType: ConsentType
}

internal interface ConsentCheckBoxComposeItem : ConsentItem {
    val isChecked: Boolean
    val showErrorColor: Boolean
}

internal val ConsentCheckBoxComposeItem.showsCheckboxError: Boolean
    get() = showErrorColor && !isChecked

/**
 * Updates agreement checkbox error visibility.
 * Skips the CN "agree all" row since it is not a required individual consent.
 */
internal fun ConsentItem.withAgreementErrorState(
    isVisible: Boolean,
) = when (this) {
    is ConsentAgreementLinkComposeItem -> copy(showErrorColor = isVisible)
    is ConsentAgreementComposeItem -> if (!isAgreeAll) copy(showErrorColor = isVisible) else this
    else -> this
}

internal fun ConsentAgreementLinkComposeItem.applyConsentChecked(
    intent: ReviewReservationConsentIntent.OnConsentChecked,
): ConsentAgreementLinkComposeItem {
    val shouldUpdate = key(index = 0) == intent.consentKey ||
        (intent.isAgreeAll && consentType == ConsentType.CHINA_CONSENT)
    return if (shouldUpdate) {
        copy(isChecked = intent.isChecked, showErrorColor = false)
    } else {
        this
    }
}

internal fun ConsentAgreementComposeItem.applyConsentChecked(
    intent: ReviewReservationConsentIntent.OnConsentChecked,
): ConsentAgreementComposeItem {
    val shouldUpdate = key(index = 0) == intent.consentKey ||
        (intent.isAgreeAll && consentType == ConsentType.CHINA_CONSENT && !isAgreeAll)
    return if (shouldUpdate) {
        copy(isChecked = intent.isChecked, showErrorColor = false)
    } else {
        this
    }
}

/**
 * Preserves checkbox state when consent lists are rebuilt.
 * Uses type-specific [copy] so link items keep [ConsentAgreementLinkComposeItem.linkList].
 */

sealed interface ReviewReservationConsentIntent {
    data class OnConsentChecked(
        val consentKey: Any,
        val isChecked: Boolean,
        val isAgreeAll: Boolean = false,
    ) : ReviewReservationConsentIntent

    data class OnConsentUrlClicked(
        val url: String?,
        val isTermsSubScreen: Boolean = false,
    ) : ReviewReservationConsentIntent
}

internal fun List<ConsentItem>.preserveConsentInstances(
    newItems: List<ConsentItem>,
): List<ConsentItem> =
    newItems.mapIndexed { index, newItem ->
        val newKey = newItem.key(index)
        val matches = filter { existing ->
            existing::class == newItem::class && existing.key(index) == newKey
        }
        when {
            matches.isEmpty() || matches.size > 1 -> newItem
            else -> {
                val existing = matches.first()
                when {
                    existing is ConsentAgreementLinkComposeItem && newItem is ConsentAgreementLinkComposeItem ->
                        newItem.copy(
                            isChecked = existing.isChecked,
                            showErrorColor = existing.showErrorColor,
                        )

                    existing is ConsentAgreementComposeItem && newItem is ConsentAgreementComposeItem ->
                        newItem.copy(
                            isChecked = existing.isChecked,
                            showErrorColor = existing.showErrorColor,
                        )

                    else -> newItem
                }
            }
        }
    }
