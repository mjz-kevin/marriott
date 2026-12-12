package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ButtonFilterChip
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesCategory
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridTileItem

@Composable
fun AmbassadorExperiencesView(
        viewModel: AmbassadorExperiencesViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    AmbassadorExperiencesViewContent(
            state, viewModel::onItemSelected, viewModel::onSaveButtonClicked,
            viewModel::onBackClicked
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbassadorExperiencesViewContent(
        state: AmbassadorExperiencesState,
        onItemClicked: (item: GPCPreferencesGridTileItem, category: AmbassadorExperiencesCategory) -> Unit,
        onSaveClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        CollapsibleHeaderLayout(
                stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER),
                onLeftIconClicked = onUpClicked
        ) {
            Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
                Text(
                        stringResource(R.string.AMBASSADOR_PREFERENCES_SUBTITLE), Text.Type.BODY,
                        Text.Size.SMALL,
                        Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge,
                                vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                )
                LazyColumn(
                        Modifier
                                .weight(1f)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                ) {
                    items(state.categoryList) { category ->
                        Text(
                                stringResource(category.titleResourceId),
                                Text.Type.LABEL,
                                Text.Size.X_SMALL,
                                modifier = Modifier.padding(
                                        top = BonvoyTheme.generalDimens.space_xlarge,
                                        bottom = BonvoyTheme.generalDimens.space_large
                                )
                        )
                        if (category.preferencesList == null) {
                            // Skeleton loader
                            FlowRow(
                                    Modifier.fillMaxSize(), maxItemsInEachRow = 3,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_large
                                    )
                            ) {
                                val itemCount = when (category.titleResourceId) {
                                    R.string.AMBASSADOR_PREFERENCES_SPORTS_TITLE -> 12
                                    R.string.AMBASSADOR_PREFERENCES_MUSIC_TITLE -> 9
                                    else -> 6
                                }
                                repeat(itemCount) {
                                    SkeletonLoaderText(
                                            Modifier.width(98.dp), size = SkeletonSize.LARGE
                                    )
                                }
                            }
                        } else {
                            FlowRow(Modifier.fillMaxSize()) {
                                category.preferencesList.forEach { item ->
                                    ButtonFilterChip(
                                            item.labelTile,
                                            item.isOptIn
                                    ) {
                                        onItemClicked(item, category)
                                    }
                                }
                            }
                        }
                    }

                }
                Divider()
                PrimaryButton(
                        label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                        isLoading = state.isLoading,
                        loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                        modifier = Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                ) {
                    onSaveClicked()
                }
            }
        }
        if (state.showExitConfirmationDialog) {
            Dialog(
                    title = stringResource(R.string.SAVE_PREFERENCES_CONFIRMATION_TITLE),
                    message = stringResource(R.string.SAVE_PREFERENCES_CONFIRMATION_BODY),
                    positiveAction = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    negativeAction = stringResource(R.string.BUTTON_ACCESSIBILITY_LABEL_EXIT),
                    cancelable = false
            ) { dialogSelection ->
                when (dialogSelection) {
                    DialogSelection.Positive -> {
                        onSaveClicked()
                    }

                    DialogSelection.Negative -> {
                        onUpClicked()
                    }

                    else -> {}
                }
            }
        }
    }
}

@Preview
@Composable
private fun AmbassadorExperiencesViewContentPreview() {
    BonvoyTheme {
        AmbassadorExperiencesViewContent(AmbassadorExperiencesState(), { _, _ -> }, {}, {})
    }
}

@Preview
@Composable
private fun AmbassadorExperiencesViewContentSkeletonLoaderPreview() {
    BonvoyTheme {
        AmbassadorExperiencesViewContent(AmbassadorExperiencesState(
                categoryList = listOf(
                        AmbassadorExperiencesCategory(
                                R.string.AMBASSADOR_PREFERENCES_MUSIC_TITLE,
                                null
                )
                )
        ), { _, _ -> }, {}, {})
    }
}