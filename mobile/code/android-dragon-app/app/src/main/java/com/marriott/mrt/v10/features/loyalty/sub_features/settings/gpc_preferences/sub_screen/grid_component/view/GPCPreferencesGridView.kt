package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ButtonFilterChip
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridTileItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GPCPreferencesGridView(
        title: String,
        preferences: List<GPCPreferencesGridTileItem>,
        subTitle: String? = null,
        isLoading: Boolean = false,
        onUpClicked: () -> Unit,
        onItemClicked: (GPCPreferencesGridTileItem) -> Unit,
        onSaveClicked: () -> Unit
) {
    CollapsibleHeaderLayout(title, onLeftIconClicked = onUpClicked) {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            Column(
                    Modifier
                            .weight(1f)
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
                subTitle?.let {
                    Text(
                            it, Text.Type.BODY, Text.Size.SMALL,
                            Modifier.padding(
                                    vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                    )
                }
                FlowRow(Modifier.fillMaxSize()) {
                    preferences.forEach {
                        ButtonFilterChip(
                                it.labelTile,
                                it.isOptIn
                        ) {
                            onItemClicked(it)
                        }
                    }
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    isLoading = isLoading,
                    loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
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


@Preview
@Composable
private fun GPCPreferencesGridViewPreview() {
    BonvoyTheme {
        GPCPreferencesGridView(
                title = "Activities",
                subTitle = "Select which activities you enjoy.",
                preferences = listOf(
                        GPCPreferencesGridTileItem("Cooking"),
                        GPCPreferencesGridTileItem("Kids Activities"),
                        GPCPreferencesGridTileItem("Shopping")
                ),
                onUpClicked = {},
                onItemClicked = {},
                onSaveClicked = {}
        )
    }
}