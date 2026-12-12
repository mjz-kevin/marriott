package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

abstract class SearchResultsFiltersContentBaseItem<T : Any> : GenericComposeItem<SearchResultsFiltersIntent> {

    private val _viewState: MutableState<T?> = mutableStateOf(null)

    protected val currentState: T
        get() = viewState

    var viewState: T
        get() = _viewState.value ?: buildInitialState().also { _viewState.value = it }
        private set(value) {
            _viewState.value = value
        }

    protected fun updateState(transform: T.() -> T) {
        _viewState.value = viewState.transform()
    }

    abstract fun buildInitialState(): T
}
