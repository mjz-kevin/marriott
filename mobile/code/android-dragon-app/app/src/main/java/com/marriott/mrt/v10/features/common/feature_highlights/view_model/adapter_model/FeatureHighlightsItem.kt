package com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.RawRes
import androidx.annotation.StringRes

/**
 * Item that represents a feature to be shown as a feature highlight
 *
 * @param imageResId The image to show for this feature
 * @param lottieAnimationResId The lottie animation image resource to use for this feature
 * @param titleResId The title to show for this feature
 * @param messageResId The body text to show for this feature
 * @param appVersion The version when this feature is being highlighted.
 * Should be in the format #.#.# (ex. 10.1.0) If the user has already seen the feature highlights
 * UI for this version, this item won't be shown again.
 */
data class FeatureHighlightsItem(
        @DrawableRes val imageResId: Int?,
        @RawRes val lottieAnimationResId: Int?,
        @StringRes val titleResId: Int?,
        @StringRes val messageResId: Int?,
        val appVersion: String,
        val appDestination: AppSource = AppSource.DEFAULT
)

@Keep
enum class AppSource {
    ACCOUNT,
    DEFAULT
}
