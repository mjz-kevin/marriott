package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferenceBuilder.Companion.MUSIC
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferenceBuilder.Companion.OTHER
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferenceBuilder.Companion.SPORTS
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observeExperience
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *  View model for AmbassadorExperiencesFragment
 *  */
@HiltViewModel
class AmbassadorExperiencesViewModel @Inject constructor(
        private val analytics: AmbassadorExperiencesAnalytics,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository
) : MarriottBaseViewModel<AmbassadorExperiencesState, AmbassadorExperiencesEvent>(analytics) {
    private var originalExperiences: List<AmbassadorExperiencesCategory> = emptyList()

    //Get sports, music and other Events list
    private val ambassadorExperienceFlow by lazy {
        ambassadorPreferencesRepository.getExperiencesLookUp.observeExperience()
                .filterTerminalValues()
    }

    //Get userSelected sports, music and other Events
    private val ambassadorUserSelectedExperienceFlow by lazy {
        ambassadorPreferencesRepository.getUserSelectedExperiences.observeExperience()
                .filterTerminalValues()
    }

    init {
        viewModelScope.launch {
            combine(
                    ambassadorExperienceFlow,
                    ambassadorUserSelectedExperienceFlow
            ) { ambassadorExperienceResult, ambassadorUserSelectedExperienceResult ->
                Pair(ambassadorExperienceResult, ambassadorUserSelectedExperienceResult)
            }.collect { pair ->
                if (pair.first.isSuccess || pair.second.isSuccess) {
                    val experienceLookUpResult = pair.first.value()
                    val eventsSelectedData = pair.second.value()
                    //To build events item based on  selected event
                    processExperiences(experienceLookUpResult, eventsSelectedData)
                } else {
                    sendEvent(
                            AmbassadorExperiencesEvent.ShowErrorEvent(pair.first.getApiError()?.message.getOrDefault())
                    )
                }
            }
        }
    }

    override fun buildInitialState(): AmbassadorExperiencesState = AmbassadorExperiencesState(
            categoryList = listOf(
                    AmbassadorExperiencesCategory(
                            titleResourceId = R.string.AMBASSADOR_PREFERENCES_SPORTS_TITLE,
                            preferencesList = null
                    ),
                    AmbassadorExperiencesCategory(
                            titleResourceId = R.string.AMBASSADOR_PREFERENCES_MUSIC_TITLE,
                            preferencesList = null
                    ),
                    AmbassadorExperiencesCategory(
                            titleResourceId = R.string.AMBASSADOR_PREFERENCES_OTHER_EVENTS_TITLE,
                            preferencesList = null
                    )
            )
    )

    fun onItemSelected(item: GPCPreferencesGridTileItem, category: AmbassadorExperiencesCategory) {
        updateState {
            copy(
                    categoryList = currentState.categoryList.replace(
                            category, category.copy(
                            preferencesList = category.preferencesList?.replace(
                                    item, item.copy(
                                    isOptIn = !item.isOptIn
                            ))
                    ))
            )
        }
    }

    fun onBackClicked() = if (isValueChanged()) {
        if (currentState.showExitConfirmationDialog) {
            sendEvent(AmbassadorExperiencesEvent.NavigateBackEvent)
        } else {
            updateState { copy(showExitConfirmationDialog = true)}
        }
    } else {
        sendEvent(AmbassadorExperiencesEvent.NavigateBackWhenNoPrefsSelectedEvent)
    }

    /**
     * On SaveButton clicked to save the Experience.
     */
    fun onSaveButtonClicked() {

        fun List<GPCPreferencesGridTileItem>?.toEvents(): List<AmbassadorUserSelectedExperience.Events> =
                this?.filter { it.isOptIn }?.map {
                    AmbassadorUserSelectedExperience.Events(
                            it.code.orEmpty(), it.labelTile.uppercase()
                    )
                } ?: emptyList()

        if (isValueChanged()) {
            viewModelScope.launch {
                val list = listOf(
                        AmbassadorUserSelectedExperience(
                                label = MUSIC,
                                events = currentState.categoryList.find {
                                    it.titleResourceId == R.string.AMBASSADOR_PREFERENCES_MUSIC_TITLE
                                }?.preferencesList.toEvents()
                        ).addDefaultModelData(),

                        AmbassadorUserSelectedExperience(
                                label = SPORTS,
                                events = currentState.categoryList.find {
                                    it.titleResourceId == R.string.AMBASSADOR_PREFERENCES_SPORTS_TITLE
                                }?.preferencesList.toEvents()
                        ).addDefaultModelData(),

                        AmbassadorUserSelectedExperience(
                                label = OTHER,
                                events = currentState.categoryList.find {
                                    it.titleResourceId == R.string.AMBASSADOR_PREFERENCES_OTHER_EVENTS_TITLE
                                }?.preferencesList.toEvents()
                        ).addDefaultModelData()
                )

                updateState { copy(isLoading = true) }

                ambassadorPreferencesRepository.updateAmbassadorExperiencePreferences(list = list)
                        .filterTerminalValues().first().let {
                            if (it.isSuccess) {
                                updateState { copy(isLoading = false) }
                                sendEvent(AmbassadorExperiencesEvent.ShowSuccessEvent)
                            } else if (it.isError) {
                                sendEvent(
                                        AmbassadorExperiencesEvent.ShowErrorEvent(
                                                it.getApiError()?.message.orEmpty()
                                        )
                                )
                                updateState { copy(isLoading = false) }
                            }
                        }
                analytics.trackSaveButtonClick()
            }
        } else {
            sendEvent(AmbassadorExperiencesEvent.NavigateBackWhenNoPrefsSelectedEvent)
        }
    }

    private fun processExperiences(
            ambassadorExperiences: List<AmbassadorExperienceModel>?,
            ambassadorUserSelectedExperiences: List<AmbassadorUserSelectedExperience>?
    ) {
        fun List<AmbassadorExperienceModel>?.toGridTileItem(label: String): List<GPCPreferencesGridTileItem> {
            return this?.first { it.label == label }?.experienceItems?.map { item ->
                GPCPreferencesGridTileItem(
                        labelTile = item.label.orEmpty(),
                        isOptIn = ambassadorUserSelectedExperiences?.any { userExperience ->
                            userExperience.events.any { it.code == item.code }
                        }.getOrDefault(),
                        code = item.code
                )
            } ?: emptyList()
        }

        val eventList = listOf(
                AmbassadorExperiencesCategory(
                        titleResourceId = R.string.AMBASSADOR_PREFERENCES_SPORTS_TITLE,
                        preferencesList = ambassadorExperiences.toGridTileItem(SPORTS)
                ),
                AmbassadorExperiencesCategory(
                        titleResourceId = R.string.AMBASSADOR_PREFERENCES_MUSIC_TITLE,
                        preferencesList = ambassadorExperiences.toGridTileItem(MUSIC)
                ),
                AmbassadorExperiencesCategory(
                        titleResourceId = R.string.AMBASSADOR_PREFERENCES_OTHER_EVENTS_TITLE,
                        preferencesList = ambassadorExperiences.toGridTileItem(OTHER)
                )
        )
        originalExperiences = eventList
        updateState {
            copy(categoryList = eventList)
        }
    }

    private fun isValueChanged(): Boolean = originalExperiences != currentState.categoryList
}
