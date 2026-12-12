package com.marriott.mrt.v10.features.common.feature_highlights.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.AppSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for the Feature Highlights feature
 */
@HiltViewModel
class FeatureHighlightsViewModel @Inject constructor(
        private val featureHighlightsRepository: FeatureHighlightsRepository,
        private val analytics: FeatureHighlightsAnalytics
) : MarriottBaseViewModel<FeatureHighlightsState, FeatureHighlightsEvents>(analytics) {

    private var lastTrackedCarouselMove: Int = -1

    override fun buildInitialState(): FeatureHighlightsState {
        val featureHighlightItems = featureHighlightsRepository.getFeatureHighlightsToShow()
        featureHighlightsRepository.updateLastShownFeatureHighlightsVersion()
        return FeatureHighlightsState(
                featureHighlightsItems = featureHighlightItems,
                nextTextResId = if (featureHighlightItems.size > 1) {
                    R.string.FEATURE_HIGHLIGHTS_NEXT
                } else {
                    R.string.FEATURE_HIGHLIGHTS_DONE
                }
        )
    }

    fun buildFeatureHighlightItemsList(appDestination: AppSource) {
        val featureHighlightItems = featureHighlightsRepository.getFeatureHighlightsToShow(
                appDestination
        )

        updateState {
            copy(
                    featureHighlightsItems = featureHighlightItems,
                    nextTextResId = if (featureHighlightItems.size > 1) {
                        R.string.FEATURE_HIGHLIGHTS_NEXT
                    } else {
                        R.string.FEATURE_HIGHLIGHTS_DONE
                    }
            )
        }
    }

    fun onClickBack() {
        sendEvent(FeatureHighlightsEvents.NavigateBackToApp)
    }

    fun onClickNext(position: Int) {
        sendEvent(FeatureHighlightsEvents.NavigateToNextItem(position))
    }

    fun handleItemScroll(position: Int) {
        if (position != lastTrackedCarouselMove) {
            lastTrackedCarouselMove = position
            analytics.trackCarouselMove(position + 1)
        }

        // Set the button text to "Done" when on the last item, otherwise set it to "Next"
        if (position == currentState.featureHighlightsItems.size - 1) {
            updateState { copy(nextTextResId = R.string.FEATURE_HIGHLIGHTS_DONE) }
        } else {
            updateState { copy(nextTextResId = R.string.FEATURE_HIGHLIGHTS_NEXT) }
        }
    }
}
