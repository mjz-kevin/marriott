package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.isNameValidForOptionalField
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.nameValidationErrorResourceId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * [AmbassadorEliteChildrenViewModel] ViewModel for the AmbassadorEliteChildrenFragment
 */
@HiltViewModel
class AmbassadorEliteChildrenViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: AmbassadorEliteChildrenAnalytics,
        ambassadorPreferencesRepository: AmbassadorPreferencesRepository
) : MarriottBaseViewModel<AmbassadorEliteChildrenState, AmbassadorEliteChildrenEvent>(analytics) {

    companion object {
        const val ADD_CHILD_MAX_LENGTH = 6
        const val CHILD_AGE_UNSELECTED_INDEX = -1
        const val CHILD_AGE_SELECT_MAX_VALUE = 17
    }

    private val childAgeOptions = List(CHILD_AGE_SELECT_MAX_VALUE + 1) {
        if (it == 0) {
            mrtContentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
        } else {
            it.toString()
        }
    }

    /**
     * Fetching Ambassador PersonalInfo Preferences
     */
    private val ambassadorPersonalInfoPreferences =
            ambassadorPreferencesRepository.personalInfoPreference
                    .observedAmbassadorService().filterTerminalValues()

    override fun buildInitialState() = AmbassadorEliteChildrenState(childAgeOptions = childAgeOptions)

    fun onChildNameChanged(name: String, item: AmbassadorEliteChildrenItem) {
        val errorMessage = if (isNameValidForOptionalField(name)) {
            null
        } else {
            nameValidationErrorResourceId(name)
        }
        updateState {
            var enabledIndex = 0
            copy(
                    ambassadorEliteChildList = currentState.ambassadorEliteChildList.mapIndexed { index, child ->
                        if (child == item) {
                            enabledIndex = index // enable if field has value
                            item.copy(
                                    childName = name,
                                    errorMessage = errorMessage
                            )
                        } else {
                            child.copy(
                                    enabled = index <= enabledIndex + 1 // enable 1 additional field
                            )
                        }
                    }
            ).validateInputs()
        }
    }

    private fun AmbassadorEliteChildrenState.validateInputs(): AmbassadorEliteChildrenState {
        return copy(
                areAllInputsValid = this.ambassadorEliteChildList.all { it.errorMessage == null }
        )
    }

    fun onChildAgeChanged(age: Int, item: AmbassadorEliteChildrenItem) {
        updateState {
            copy(
                ambassadorEliteChildList = currentState.ambassadorEliteChildList.replace(
                    old = item,
                    new = item.copy(selectedAge = age)
                )
            )
        }
    }

    fun initChildren(children: List<AmbassadorPersonalInfoModel.Children>?) {
        /**
         * Calling personalInfo preference GQL
         */
        viewModelScope.launch {
            if (children.isNullOrEmpty().not()) {
                populateAmbassadorEliteChildListIntoRecyclerview(children)
            } else {
                ambassadorPersonalInfoPreferences.collect { loadingState ->
                    when {
                        loadingState.isSuccess -> {
                            populateAmbassadorEliteChildListIntoRecyclerview(loadingState.value()?.children)
                        }

                        loadingState.isError -> {
                            loadingState.getApiError()?.let {
                                sendEvent(AmbassadorEliteChildrenEvent.ApiFailureEvent(it.message.getOrDefault()))
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Adding header and 6 child items to recyclerview list
     * @param savedChildrenList is coming from GQL end
     */
    private fun populateAmbassadorEliteChildListIntoRecyclerview(
            savedChildrenList: List<AmbassadorPersonalInfoModel.Children>?
    ) {
        val recyclerviewItems: MutableList<AmbassadorEliteChildrenItem> = ArrayList()

        for (childIndex in 1..ADD_CHILD_MAX_LENGTH) {
            val childName = savedChildrenList?.getOrNull(childIndex - 1)?.name ?: ""
            val childAge = when (val savedAge = savedChildrenList?.getOrNull(childIndex - 1)?.age) {
                null -> CHILD_AGE_UNSELECTED_INDEX
                in 0..CHILD_AGE_SELECT_MAX_VALUE -> savedAge
                else -> CHILD_AGE_UNSELECTED_INDEX
            }

            recyclerviewItems.add(
                    AmbassadorEliteChildrenItem(
                            childNameHint = mrtContentResolver.getString(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_NAME_HINT,
                                    childIndex
                            ),
                            childAgeHint = mrtContentResolver.getString(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_AGE_HINT,
                                    childIndex
                            ),
                            childName = childName,
                            selectedAge = childAge,
                            enabled = childName.isNotEmpty() || childIndex - 1 <= (savedChildrenList?.size ?: 0)
                    )
            )
        }
        updateState {
            copy(
                ambassadorEliteChildList = recyclerviewItems,
                childAgeOptions = childAgeOptions,
                isLoading = false,
            )
        }
    }

    /**
     * This function responsible to send an event to Navigate back
     */
    fun onBackClicked() {
        sendEvent(AmbassadorEliteChildrenEvent.NavigateBack)
    }

    /**
     * On SaveButton clicked to save the Ambassador Children Info
     */
    fun onSaveClicked() {
        val ambassadorChildren: MutableList<AmbassadorPersonalInfoModel.Children> = mutableListOf()
        currentState.ambassadorEliteChildList.filter {
            it.childName.isNotEmpty()
        }.forEachIndexed { _, child ->
            ambassadorChildren.add(
                    AmbassadorPersonalInfoModel.Children(
                            child.childName,
                            if (child.selectedAge == CHILD_AGE_UNSELECTED_INDEX) {
                                null
                            } else {
                                child.selectedAge
                            }
                    )
            )
        }
        sendEvent(AmbassadorEliteChildrenEvent.SavedChildrenEvent(ambassadorChildren))
        analytics.trackSaveButtonClick()
    }
}
