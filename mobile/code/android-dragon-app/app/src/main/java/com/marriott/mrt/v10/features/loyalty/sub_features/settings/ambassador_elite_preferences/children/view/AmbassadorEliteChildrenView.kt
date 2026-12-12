package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenViewModel.Companion.ADD_CHILD_MAX_LENGTH
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.DropdownPreferenceSkeletonLoaderView
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.TextPreferenceSkeletonLoaderView

@Composable
fun AmbassadorEliteChildrenView(
        viewModel: AmbassadorEliteChildrenViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AmbassadorEliteChildrenViewContent(
            state,
            onChildNameChanged = viewModel::onChildNameChanged,
            onChildAgeChanged = viewModel::onChildAgeChanged,
            onSaveClicked = viewModel::onSaveClicked,
            onUpClicked = viewModel::onBackClicked
    )
}

@Composable
private fun AmbassadorEliteChildrenViewContent(
        state: AmbassadorEliteChildrenState,
        onChildNameChanged: (name: String, item: AmbassadorEliteChildrenItem) -> Unit,
        onChildAgeChanged: (age: Int, item: AmbassadorEliteChildrenItem) -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    val context = LocalContext.current
    val maxNameLength = remember { context.resources.getInteger(R.integer.last_name_max_length) }
    val childAgeList = state.childAgeOptions

    CollapsibleHeaderLayout(
            stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_CREATE_CHILDREN_HEADER),
            onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            LazyColumn(
                    Modifier.weight(1f).testTag("pageScroll"), contentPadding = PaddingValues(
                    horizontal = BonvoyTheme.generalDimens.space_xlarge,
                    vertical = BonvoyTheme.generalDimens.space_large
            ), verticalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_xxlarge
            )
            ) {
                item {
                    Text(
                            stringResource(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_CREATE_CHILDREN_DESCRIPTION
                            ),
                            Text.Type.BODY,
                            Text.Size.MEDIUM,
                            modifier = Modifier.testTag("pageDescription")
                    )
                }
                if (state.ambassadorEliteChildList.isEmpty()) {
                    items(ADD_CHILD_MAX_LENGTH) {
                        AmbassadorEliteChildrenSkeletonLoaderView(it)
                    }
                }
                items(state.ambassadorEliteChildList) { item ->
                    Column(
                            verticalArrangement = Arrangement.spacedBy(
                                    BonvoyTheme.generalDimens.space_large
                            )
                    ) {
                        TextField(
                                text = item.childName,
                                onValueChange = {
                                    onChildNameChanged(
                                            it.take(maxNameLength), item
                                    )
                                },
                                type = TextField.Type.CLEAR,
                                enabled = item.enabled,
                                error = item.errorMessage?.let { stringResource(it) },
                                hint = item.childNameHint,
                                modifier = Modifier.testTag("nameField")
                        )
                        TextField(
                                text = childAgeList.getOrNull(item.selectedAge) ?: "",
                                onValueChange = { },
                                enabled = item.enabled,
                                dropdownItems = childAgeList,
                                onDropdownItemSelected = { index, _ ->
                                    onChildAgeChanged(index, item)
                                },
                                type = TextField.Type.DROPDOWN,
                                hint = item.childAgeHint,
                                modifier = Modifier.testTag("ageField")
                        )
                    }
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_PET_SAVE),
                    enabled = state.areAllInputsValid,
                    isLoading = state.isLoading,
                    loadingText = stringResource(
                            R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_ADD_SAVE
                    ),
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("saveButton")
            ) {
                onSaveClicked()
            }
        }
    }
}

@Composable
private fun AmbassadorEliteChildrenSkeletonLoaderView(index: Int) {
    Column(
            verticalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_large
            )
    ) {
        TextPreferenceSkeletonLoaderView(
                stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_NAME_HINT, index + 1)
        )
        DropdownPreferenceSkeletonLoaderView(
                stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_CHILD_AGE_HINT, index + 1)
        )
    }
}

@Preview
@Composable
private fun AmbassadorEliteChildrenSkeletonLoaderViewPreview() {
    BonvoyTheme {
        Column {
            AmbassadorEliteChildrenSkeletonLoaderView(0)
            AmbassadorEliteChildrenSkeletonLoaderView(1)
            AmbassadorEliteChildrenSkeletonLoaderView(2)
        }
    }
}

@Preview
@Composable
private fun AmbassadorEliteChildrenViewPreview() {
    BonvoyTheme {
        AmbassadorEliteChildrenViewContent(
                AmbassadorEliteChildrenState(), { _, _ -> }, { _, _ -> }, {}, {})
    }
}